USE traffic_ai_system;

INSERT INTO traffic_logs (
    junction_id, captured_at, car_count, truck_count, bike_count, bus_count, ambulance_count,
    north_queue, east_queue, south_queue, west_queue, density_score, average_wait_seconds,
    congestion_level, red_light_violations, wrong_side_violations, emergency_detected, source
) VALUES
('JUNCTION-01', NOW() - INTERVAL 15 MINUTE, 22, 5, 16, 3, 0, 12, 18, 10, 11, 69.5, 31.8, 'HIGH', 1, 0, 0, 'seed'),
('JUNCTION-01', NOW() - INTERVAL 10 MINUTE, 18, 4, 13, 2, 0, 9, 12, 8, 9, 53.2, 24.7, 'MEDIUM', 0, 1, 0, 'seed'),
('JUNCTION-01', NOW() - INTERVAL 5 MINUTE, 24, 6, 17, 4, 1, 11, 23, 10, 8, 75.1, 27.9, 'HIGH', 0, 0, 1, 'seed');

INSERT INTO signal_logs (
    junction_id, changed_at, green_direction, north_green_seconds, east_green_seconds, south_green_seconds,
    west_green_seconds, cycle_length_seconds, mode, density_score, reason
) VALUES
('JUNCTION-01', NOW() - INTERVAL 15 MINUTE, 'EAST', 22, 41, 21, 16, 100, 'NORMAL', 69.5, 'Seeded adaptive cycle based on dominant east queue'),
('JUNCTION-01', NOW() - INTERVAL 5 MINUTE, 'EAST', 15, 65, 25, 15, 120, 'GREEN_CORRIDOR', 75.1, 'Seeded green corridor for ambulance movement');

INSERT INTO emergency_logs (
    junction_id, detected_at, resolved_at, direction, emergency_type, status, priority_score, details
) VALUES
('JUNCTION-01', NOW() - INTERVAL 5 MINUTE, NULL, 'EAST', 'AMBULANCE', 'ACTIVE', 98.0, 'Seeded emergency event for UI smoke testing');

INSERT INTO congestion_predictions (
    junction_id, generated_at, predicted_level, predicted_density_score, expected_wait_seconds,
    confidence, trend_score, recommended_action
) VALUES
('JUNCTION-01', NOW() - INTERVAL 5 MINUTE, 'HIGH', 78.4, 35.2, 0.81, 7.4, 'Pre-emptively extend eastbound green by 10 seconds and hold corridor priority');
