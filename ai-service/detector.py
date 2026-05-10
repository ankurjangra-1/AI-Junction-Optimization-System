from __future__ import annotations

import base64
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path
from time import perf_counter

import numpy as np

from scenario_engine import ScenarioEngine

try:
    import cv2
except ModuleNotFoundError:  # pragma: no cover - resolved at runtime
    cv2 = None

try:
    from ultralytics import YOLO
except ModuleNotFoundError:  # pragma: no cover - resolved at runtime
    YOLO = None


TARGET_MAP = {
    "car": "car",
    "truck": "truck",
    "bus": "bus",
    "motorcycle": "bike",
    "bicycle": "bike",
}


@dataclass
class DetectionResult:
    payload: dict
    yolo_ready: bool


class JunctionDetector:
    def __init__(self) -> None:
        self.scenario_engine = ScenarioEngine()
        self.model = None
        self.model_error = None
        self.model_path = self._resolve_model_path()
        self._load_model()

    def _resolve_model_path(self) -> Path | None:
        configured = Path(__file__).resolve().parent / "models" / "yolov8n.pt"
        if configured.exists():
            return configured
        return None

    def _load_model(self) -> None:
        if YOLO is None:
            self.model_error = "Ultralytics is not installed."
            return

        if self.model_path is None:
            self.model_error = "Local YOLO weights not found at ai-service/models/yolov8n.pt. Running scenario simulation mode."
            return

        try:
            self.model = YOLO(str(self.model_path))
        except Exception as exc:  # pragma: no cover - depends on local model cache/network
            self.model_error = str(exc)
            self.model = None

    @property
    def yolo_ready(self) -> bool:
        return self.model is not None and cv2 is not None

    def detect(self, request_data: dict) -> DetectionResult:
        scenario = request_data.get("scenario")
        image_base64 = request_data.get("imageBase64")

        if image_base64 and self.yolo_ready:
            try:
                return DetectionResult(payload=self._run_yolo(image_base64, scenario, request_data), yolo_ready=True)
            except Exception:
                pass

        return DetectionResult(payload=self.scenario_engine.simulate(scenario).to_dict(), yolo_ready=self.yolo_ready)

    def _run_yolo(self, image_base64: str, scenario: str | None, request_data: dict) -> dict:
        started = perf_counter()
        frame = self._decode_image(image_base64)
        result = self.model.predict(frame, verbose=False, conf=0.3)[0]

        vehicle_counts = {name: 0 for name in ["car", "truck", "bike", "bus", "ambulance"]}
        queue_lengths = {"north": 0, "east": 0, "south": 0, "west": 0}
        detected_classes: list[str] = []
        red_light_violations = 0
        wrong_side_driving = 0

        height, width = frame.shape[:2]
        center_x = width / 2
        center_y = height / 2
        central_box = (width * 0.35, width * 0.65, height * 0.35, height * 0.65)
        signal_state = (request_data.get("signalState") or "NORTH").upper()

        for box in result.boxes:
            class_id = int(box.cls[0].item())
            label = result.names[class_id]
            mapped = TARGET_MAP.get(label)
            if not mapped:
                continue

            detected_classes.append(mapped)
            vehicle_counts[mapped] += 1

            x1, y1, x2, y2 = [float(v) for v in box.xyxy[0]]
            cx = (x1 + x2) / 2
            cy = (y1 + y2) / 2
            direction = self._assign_direction(cx, cy, center_x, center_y)
            queue_lengths[direction] += 1

            if central_box[0] < cx < central_box[1] and central_box[2] < cy < central_box[3]:
                if direction in {"east", "west"} and signal_state in {"NORTH", "SOUTH"}:
                    red_light_violations += 1
                if direction in {"north", "south"} and signal_state in {"EAST", "WEST"}:
                    red_light_violations += 1

            if (direction == "north" and cx > center_x + (width * 0.12)) or (
                direction == "south" and cx < center_x - (width * 0.12)
            ):
                wrong_side_driving += 1

        ambulance_detected = self._ambulance_heuristic(frame, scenario, vehicle_counts)
        if ambulance_detected:
            vehicle_counts["ambulance"] = max(vehicle_counts["ambulance"], 1)
            detected_classes.append("ambulance")

        density_score = self._density_score(vehicle_counts, queue_lengths, width * height)
        inference_millis = (perf_counter() - started) * 1000

        priority_direction = max(queue_lengths, key=queue_lengths.get)
        if ambulance_detected and scenario == "AMBULANCE_PRIORITY":
            priority_direction = "east"

        return {
            "timestamp": datetime.now().isoformat(),
            "vehicleCounts": vehicle_counts,
            "queueLengths": queue_lengths,
            "densityScore": round(density_score, 2),
            "ambulanceDetected": ambulance_detected,
            "violationMetrics": {
                "redLightJumping": red_light_violations,
                "wrongSideDriving": wrong_side_driving,
            },
            "priorityDirection": priority_direction.upper(),
            "detectedClasses": sorted(set(detected_classes)),
            "inferenceMillis": round(inference_millis, 2),
            "source": "yolo-live",
        }

    def _decode_image(self, image_base64: str) -> np.ndarray:
        if cv2 is None:
            raise RuntimeError("OpenCV not available.")

        payload = image_base64.split(",", 1)[-1]
        buffer = base64.b64decode(payload)
        np_buffer = np.frombuffer(buffer, dtype=np.uint8)
        frame = cv2.imdecode(np_buffer, cv2.IMREAD_COLOR)
        if frame is None:
            raise ValueError("Could not decode image payload.")
        return frame

    def _assign_direction(self, cx: float, cy: float, center_x: float, center_y: float) -> str:
        dx = cx - center_x
        dy = cy - center_y
        if abs(dx) > abs(dy):
            return "east" if dx > 0 else "west"
        return "south" if dy > 0 else "north"

    def _density_score(self, vehicle_counts: dict[str, int], queue_lengths: dict[str, int], frame_area: float) -> float:
        weighted_vehicle_load = (
            vehicle_counts["car"] * 1.0
            + vehicle_counts["truck"] * 2.3
            + vehicle_counts["bike"] * 0.7
            + vehicle_counts["bus"] * 2.7
            + vehicle_counts["ambulance"] * 3.2
        )
        queue_pressure = sum(queue_lengths.values()) * 1.6
        density = min(100.0, (weighted_vehicle_load * 2.0) + queue_pressure)
        return density if frame_area > 0 else 0.0

    def _ambulance_heuristic(self, frame: np.ndarray, scenario: str | None, vehicle_counts: dict[str, int]) -> bool:
        if scenario and scenario.upper() == "AMBULANCE_PRIORITY":
            return True

        if cv2 is None:
            return False

        hsv = cv2.cvtColor(frame, cv2.COLOR_BGR2HSV)
        red_mask_a = cv2.inRange(hsv, (0, 70, 100), (12, 255, 255))
        red_mask_b = cv2.inRange(hsv, (160, 70, 100), (180, 255, 255))
        white_mask = cv2.inRange(hsv, (0, 0, 180), (180, 40, 255))
        red_ratio = float(np.count_nonzero(red_mask_a | red_mask_b)) / float(frame.size / 3)
        white_ratio = float(np.count_nonzero(white_mask)) / float(frame.size / 3)
        return vehicle_counts["car"] + vehicle_counts["bus"] > 0 and red_ratio > 0.03 and white_ratio > 0.18
