from __future__ import annotations

import os
from pathlib import Path

from flask import Flask, jsonify, request

BASE_DIR = Path(__file__).resolve().parent
CACHE_DIR = BASE_DIR / ".cache"
MPL_DIR = CACHE_DIR / "matplotlib"
YOLO_DIR = CACHE_DIR / "ultralytics"

MPL_DIR.mkdir(parents=True, exist_ok=True)
YOLO_DIR.mkdir(parents=True, exist_ok=True)

os.environ.setdefault("MPLCONFIGDIR", str(MPL_DIR))
os.environ.setdefault("YOLO_CONFIG_DIR", str(YOLO_DIR))

from detector import JunctionDetector


app = Flask(__name__)
detector = JunctionDetector()


@app.get("/health")
def health() -> tuple:
    return (
        jsonify(
            {
                "status": "ok",
                "ok": True,
                "yoloReady": detector.yolo_ready,
                "modelError": detector.model_error,
            }
        ),
        200,
    )


@app.post("/detect")
def detect() -> tuple:
    payload = request.get_json(silent=True) or {}
    result = detector.detect(payload)
    return jsonify(result.payload), 200


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.getenv("PORT", "5001")), debug=False)
