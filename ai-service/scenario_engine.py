from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from random import Random


TARGET_CLASSES = ["car", "truck", "bike", "bus", "ambulance"]


@dataclass
class ScenarioResponse:
    vehicle_counts: dict[str, int]
    queue_lengths: dict[str, int]
    density_score: float
    ambulance_detected: bool
    violation_metrics: dict[str, int]
    priority_direction: str
    detected_classes: list[str]
    inference_millis: float
    source: str

    def to_dict(self) -> dict:
        return {
            "timestamp": datetime.now().isoformat(),
            "vehicleCounts": self.vehicle_counts,
            "queueLengths": self.queue_lengths,
            "densityScore": round(self.density_score, 2),
            "ambulanceDetected": self.ambulance_detected,
            "violationMetrics": self.violation_metrics,
            "priorityDirection": self.priority_direction,
            "detectedClasses": self.detected_classes,
            "inferenceMillis": round(self.inference_millis, 2),
            "source": self.source,
        }


class ScenarioEngine:
    def __init__(self) -> None:
        self.random = Random(42)

    def simulate(self, scenario: str | None) -> ScenarioResponse:
        scenario_name = (scenario or "NORMAL_FLOW").strip().upper()
        return {
            "NORMAL_FLOW": self._normal_flow,
            "RUSH_HOUR": self._rush_hour,
            "EVENING_PEAK": self._evening_peak,
            "AMBULANCE_PRIORITY": self._ambulance_priority,
            "VIOLATION_SWEEP": self._violation_sweep,
        }.get(scenario_name, self._normal_flow)()

    def _normal_flow(self) -> ScenarioResponse:
        return ScenarioResponse(
            vehicle_counts={"car": 15, "truck": 3, "bike": 12, "bus": 2, "ambulance": 0},
            queue_lengths={"north": 9, "east": 11, "south": 7, "west": 8},
            density_score=45 + self.random.uniform(-2.8, 2.8),
            ambulance_detected=False,
            violation_metrics={"redLightJumping": 0, "wrongSideDriving": 0},
            priority_direction="EAST",
            detected_classes=["car", "truck", "bike", "bus"],
            inference_millis=18.5,
            source="scenario-simulator",
        )

    def _rush_hour(self) -> ScenarioResponse:
        return ScenarioResponse(
            vehicle_counts={"car": 34, "truck": 9, "bike": 26, "bus": 5, "ambulance": 0},
            queue_lengths={"north": 25, "east": 31, "south": 21, "west": 19},
            density_score=88 + self.random.uniform(-3.0, 3.0),
            ambulance_detected=False,
            violation_metrics={"redLightJumping": 1, "wrongSideDriving": 0},
            priority_direction="EAST",
            detected_classes=["car", "truck", "bike", "bus"],
            inference_millis=21.2,
            source="scenario-simulator",
        )

    def _evening_peak(self) -> ScenarioResponse:
        return ScenarioResponse(
            vehicle_counts={"car": 28, "truck": 6, "bike": 21, "bus": 4, "ambulance": 0},
            queue_lengths={"north": 18, "east": 16, "south": 28, "west": 14},
            density_score=77 + self.random.uniform(-2.6, 2.6),
            ambulance_detected=False,
            violation_metrics={"redLightJumping": 1, "wrongSideDriving": 1},
            priority_direction="SOUTH",
            detected_classes=["car", "truck", "bike", "bus"],
            inference_millis=19.8,
            source="scenario-simulator",
        )

    def _ambulance_priority(self) -> ScenarioResponse:
        return ScenarioResponse(
            vehicle_counts={"car": 21, "truck": 4, "bike": 15, "bus": 2, "ambulance": 1},
            queue_lengths={"north": 11, "east": 27, "south": 10, "west": 8},
            density_score=72 + self.random.uniform(-2.0, 2.0),
            ambulance_detected=True,
            violation_metrics={"redLightJumping": 0, "wrongSideDriving": 0},
            priority_direction="EAST",
            detected_classes=["car", "truck", "bike", "bus", "ambulance"],
            inference_millis=17.6,
            source="scenario-simulator",
        )

    def _violation_sweep(self) -> ScenarioResponse:
        return ScenarioResponse(
            vehicle_counts={"car": 19, "truck": 5, "bike": 17, "bus": 1, "ambulance": 0},
            queue_lengths={"north": 16, "east": 15, "south": 12, "west": 10},
            density_score=64 + self.random.uniform(-2.5, 2.5),
            ambulance_detected=False,
            violation_metrics={"redLightJumping": 3, "wrongSideDriving": 2},
            priority_direction="NORTH",
            detected_classes=["car", "truck", "bike", "bus"],
            inference_millis=18.9,
            source="scenario-simulator",
        )
