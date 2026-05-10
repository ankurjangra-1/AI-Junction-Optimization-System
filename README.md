# AI Based Junction Optimization System

Production-ready hackathon project for intelligent traffic control across a smart junction. The system combines a React live dashboard, a Spring Boot orchestration backend, and a Flask AI detection service with YOLO-compatible analysis.

## Architecture

- `frontend/` React + Vite + Tailwind CSS + Recharts + Socket.IO client
- `backend/` Spring Boot + WebSocket/STOMP + Socket.IO + JPA + analytics engine
- `ai-service/` Flask + OpenCV + Ultralytics YOLOv8 with offline-safe simulation fallback
- `database/` MySQL schema and seed data
- `samples/` ready-to-run JSON payloads for API testing

## Folder Structure

```text
AI-Junction-Optimization-System/
├── README.md
├── .env.example
├── database/
│   ├── schema.sql
│   └── sample-data.sql
├── samples/
│   ├── ai-detect-request.json
│   └── traffic-ingest-request.json
├── frontend/
├── backend/
└── ai-service/
```

## What It Does

- Real-time vehicle classification for `car`, `truck`, `bike`, `bus`, and `ambulance`
- Dynamic traffic signal optimization driven by density and directional queue pressure
- Emergency green-corridor mode for ambulances
- Violation detection for red-light jumping and wrong-side driving
- Congestion forecasting from current load, waiting time, and historical trend
- Traffic analytics for wait-time reduction, fuel savings, CO2 savings, and throughput gain
- Live React dashboard with animated junction visualization, charts, alerts, and predictions
- Real-time broadcasting over both STOMP WebSocket and Socket.IO
- Persistence for traffic logs, signal history, emergency logs, and congestion predictions

## Verified Local Runtime

- Frontend: [http://127.0.0.1:5173](http://127.0.0.1:5173)
- Backend REST: [http://localhost:8080](http://localhost:8080)
- Backend Socket.IO: `http://localhost:9092`
- AI service: [http://localhost:5001](http://localhost:5001)

`5001` is the default AI port because macOS often reserves `5000` for Control Center / AirPlay.

## Environment Configuration

Root `.env.example`

```env
SERVER_PORT=8080
SOCKET_IO_PORT=9092
AI_SERVICE_BASE_URL=http://localhost:5001
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/traffic_ai_system?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Kolkata
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=ankur@2004
SIMULATION_SCHEDULER_ENABLED=true
```

Frontend `.env.example`

```env
VITE_API_URL=/api
VITE_SOCKET_URL=http://localhost:9092
```

AI service `.env.example`

```env
PORT=5001
```

## Database Setup

Create the production MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS traffic_ai_system;
USE traffic_ai_system;
SOURCE database/schema.sql;
SOURCE database/sample-data.sql;
```

Tables created:

- `traffic_logs`
- `signal_logs`
- `emergency_logs`
- `congestion_predictions`

## Run Commands

### 1. AI service

```bash
cd ai-service
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
python app.py
```

Optional full YOLO mode:

- Place weights at `ai-service/models/yolov8n.pt`
- Without local weights, the service still runs in deterministic simulation mode and preserves the same API contract

### 2. Backend with MySQL

```bash
cd backend
./mvnw spring-boot:run
```

### 3. Backend local fallback profile

Use this when MySQL is unavailable locally but you still want end-to-end validation:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The `local` profile uses an H2 database in MySQL compatibility mode and was the profile used for the verified runtime on this machine because the host MySQL daemon was not startable without elevated `_mysql` ownership access.

### 4. Frontend

```bash
cd frontend
npm install
npm run dev
```

## API Documentation

### AI service

- `GET /health`
- `POST /detect`

Sample request:

```bash
curl -X POST http://localhost:5001/detect \
  -H "Content-Type: application/json" \
  -d @samples/ai-detect-request.json
```

### Backend REST

- `GET /api/system/health`
- `GET /api/dashboard/overview`
- `GET /api/dashboard/live`
- `GET /api/analytics/summary`
- `GET /api/analytics/history`
- `GET /api/emergency/active`
- `GET /api/emergency/history`
- `GET /api/predictions/latest`
- `GET /api/predictions/history`
- `GET /api/signals/history`
- `POST /api/simulation/tick`
- `POST /api/traffic/ingest`

Sample simulation tick:

```bash
curl -X POST http://localhost:8080/api/simulation/tick \
  -H "Content-Type: application/json" \
  -d '{"scenario":"AMBULANCE_PRIORITY","historicalTrendFactor":1.35}'
```

Sample external ingest:

```bash
curl -X POST http://localhost:8080/api/traffic/ingest \
  -H "Content-Type: application/json" \
  -d @samples/traffic-ingest-request.json
```

### Realtime endpoints

- STOMP endpoint: `ws://localhost:8080/ws`
- STOMP topic: `/topic/junction`
- Socket.IO endpoint: `http://localhost:9092`
- Socket.IO event: `junction:update`

## Frontend Pages

- `Dashboard`: live KPI cards, junction simulation, alerts rail, traffic history chart, signal timeline
- `Analytics`: wait reduction, throughput, fuel and CO2 metrics, congestion trend charts
- `Emergency Monitoring`: active green-corridor banner, emergency event stream, response status
- `AI Predictions`: forecast metrics, trend confidence, recommendation card, prediction chart

## Preview Description

- The dashboard opens with a dark, neon-accent operations UI, animated metric cards, a live junction crossroad simulation, and alert panels for congestion and ambulance priority.
- Analytics shows historical density, fuel savings, and average waiting time trends with Recharts line and area charts.
- Emergency Monitoring highlights ambulance priority states with red-gold status treatment and a rolling emergency event list.
- AI Predictions focuses on forecast confidence, expected waiting time, and recommended mitigation actions.

## Testing Commands Used

```bash
cd backend && ./mvnw test
cd frontend && npm run build
cd ai-service && python3 -m py_compile app.py detector.py scenario_engine.py
curl http://localhost:5001/health
curl http://localhost:8080/api/system/health
curl http://localhost:8080/api/dashboard/overview
curl http://localhost:8080/api/analytics/summary
curl http://localhost:8080/api/predictions/latest
curl http://localhost:8080/api/emergency/active
curl -X POST http://localhost:8080/api/simulation/tick -H "Content-Type: application/json" -d '{"scenario":"VIOLATION_SWEEP"}'
curl -X POST http://localhost:8080/api/traffic/ingest -H "Content-Type: application/json" -d @samples/traffic-ingest-request.json
```

## End-to-End Validation Completed

- Frontend dev server started successfully
- Frontend proxy reached backend APIs successfully
- Backend started successfully
- AI service started successfully
- Backend successfully connected to AI service
- Dashboard, analytics, prediction, and emergency APIs returned live payloads
- Manual simulation ticks updated persisted signal history and analytics
- External ingest payload successfully produced a normalized junction snapshot
- Socket.IO realtime event delivery was verified with a local client

## Debugging Fixes Performed

- Fixed offline Ultralytics startup so the AI service no longer blocks on weight download and instead falls back cleanly to scenario simulation mode
- Redirected Ultralytics and Matplotlib cache directories into the project workspace to avoid permission issues
- Moved the default AI service port to `5001` to avoid macOS Control Center conflicts on `5000`
- Added an H2-backed `local` Spring profile so the project can still be validated end to end when local MySQL is unavailable
- Fixed Socket.IO realtime broadcasting by converting `LocalDateTime` DTO fields to JSON-friendly map payloads before emit
- Removed an unnecessary H2 dialect warning from the local Spring profile
- Resolved Python dependency conflicts by pinning `numpy==1.26.4` for compatibility with `opencv-python-headless` and `ultralytics`

## Notes For Production

- Default backend profile is MySQL and is ready for a real `traffic_ai_system` instance
- For live computer-vision mode, add `ai-service/models/yolov8n.pt` and send `imageBase64` frames to `/detect`
- Replace the Flask dev server with Gunicorn or Waitress for production deployment
- Add authentication and role-based access control before deploying to the public internet
