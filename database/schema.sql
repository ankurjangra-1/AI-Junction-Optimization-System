CREATE DATABASE IF NOT EXISTS traffic_ai_system;
USE traffic_ai_system;

CREATE TABLE IF NOT EXISTS traffic_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    junction_id VARCHAR(80) NOT NULL,
    captured_at DATETIME NOT NULL,
    car_count INT NOT NULL,
    truck_count INT NOT NULL,
    bike_count INT NOT NULL,
    bus_count INT NOT NULL,
    ambulance_count INT NOT NULL,
    north_queue INT NOT NULL,
    east_queue INT NOT NULL,
    south_queue INT NOT NULL,
    west_queue INT NOT NULL,
    density_score DOUBLE NOT NULL,
    average_wait_seconds DOUBLE NOT NULL,
    congestion_level VARCHAR(20) NOT NULL,
    red_light_violations INT NOT NULL,
    wrong_side_violations INT NOT NULL,
    emergency_detected BIT NOT NULL,
    source VARCHAR(80) NOT NULL,
    INDEX idx_traffic_logs_junction_time (junction_id, captured_at)
);

CREATE TABLE IF NOT EXISTS signal_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    junction_id VARCHAR(80) NOT NULL,
    changed_at DATETIME NOT NULL,
    green_direction VARCHAR(20) NOT NULL,
    north_green_seconds INT NOT NULL,
    east_green_seconds INT NOT NULL,
    south_green_seconds INT NOT NULL,
    west_green_seconds INT NOT NULL,
    cycle_length_seconds INT NOT NULL,
    mode VARCHAR(40) NOT NULL,
    density_score DOUBLE NOT NULL,
    reason VARCHAR(255) NOT NULL,
    INDEX idx_signal_logs_junction_time (junction_id, changed_at)
);

CREATE TABLE IF NOT EXISTS emergency_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    junction_id VARCHAR(80) NOT NULL,
    detected_at DATETIME NOT NULL,
    resolved_at DATETIME NULL,
    direction VARCHAR(20) NOT NULL,
    emergency_type VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL,
    priority_score DOUBLE NOT NULL,
    details VARCHAR(255) NOT NULL,
    INDEX idx_emergency_logs_junction_time (junction_id, detected_at)
);

CREATE TABLE IF NOT EXISTS congestion_predictions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    junction_id VARCHAR(80) NOT NULL,
    generated_at DATETIME NOT NULL,
    predicted_level VARCHAR(20) NOT NULL,
    predicted_density_score DOUBLE NOT NULL,
    expected_wait_seconds DOUBLE NOT NULL,
    confidence DOUBLE NOT NULL,
    trend_score DOUBLE NOT NULL,
    recommended_action VARCHAR(255) NOT NULL,
    INDEX idx_predictions_junction_time (junction_id, generated_at)
);
