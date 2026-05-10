package com.aijunction.optimization.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aijunction.optimization.dto.AiDetectionResponse;
import com.aijunction.optimization.dto.AnalyticsDto;
import com.aijunction.optimization.dto.DirectionLoadDto;
import com.aijunction.optimization.dto.EmergencyStatusDto;
import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.PredictionDto;
import com.aijunction.optimization.dto.SignalPlanDto;
import com.aijunction.optimization.dto.VehicleCountsDto;
import com.aijunction.optimization.dto.ViolationMetricsDto;
import com.aijunction.optimization.model.CongestionLevel;
import com.aijunction.optimization.model.CongestionPrediction;
import com.aijunction.optimization.model.Direction;
import com.aijunction.optimization.model.EmergencyLog;
import com.aijunction.optimization.model.EmergencyStatus;
import com.aijunction.optimization.model.SignalLog;
import com.aijunction.optimization.model.TrafficLog;
import com.aijunction.optimization.repository.CongestionPredictionRepository;
import com.aijunction.optimization.repository.EmergencyLogRepository;
import com.aijunction.optimization.repository.SignalLogRepository;
import com.aijunction.optimization.repository.TrafficLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrafficManagementService {

    private final TrafficLogRepository trafficLogRepository;
    private final SignalLogRepository signalLogRepository;
    private final EmergencyLogRepository emergencyLogRepository;
    private final CongestionPredictionRepository congestionPredictionRepository;
    private final SignalOptimizationService signalOptimizationService;
    private final CongestionPredictionService congestionPredictionService;
    private final TrafficAnalyticsService trafficAnalyticsService;
    private final LiveUpdateBroadcaster liveUpdateBroadcaster;

    private final AtomicReference<JunctionSnapshotDto> latestSnapshot = new AtomicReference<>();

    @Transactional
    public JunctionSnapshotDto processDetection(String junctionId, AiDetectionResponse detection) {
        AiDetectionResponse normalizedDetection = normalize(detection);
        SignalPlanDto signalPlan = signalOptimizationService.optimize(normalizedDetection);
        DirectionLoadDto directionLoad = directionLoadFrom(normalizedDetection);
        VehicleCountsDto vehicleCounts = vehicleCountsFrom(normalizedDetection);
        double averageWaitSeconds = computeAverageWait(normalizedDetection, signalPlan, directionLoad, vehicleCounts);
        CongestionLevel congestionLevel = classifyCongestion(normalizedDetection.getDensityScore());

        List<TrafficLog> historicalLogs = trafficLogRepository.findTop12ByJunctionIdOrderByCapturedAtDesc(junctionId);
        PredictionDto prediction = congestionPredictionService.predict(
                normalizedDetection.getDensityScore(),
                averageWaitSeconds,
                historicalLogs,
                normalizedDetection.isAmbulanceDetected());
        AnalyticsDto analytics = trafficAnalyticsService.calculate(
                vehicleCounts.getTotal(),
                normalizedDetection.getDensityScore(),
                averageWaitSeconds,
                prediction.getPredictedDensityScore());
        ViolationMetricsDto violations = violationMetricsFrom(normalizedDetection);
        EmergencyStatusDto emergency = handleEmergency(junctionId, normalizedDetection, signalPlan);
        LocalDateTime timestamp = normalizedDetection.getTimestamp() == null ? LocalDateTime.now() : normalizedDetection.getTimestamp();

        TrafficLog trafficLog = trafficLogRepository.save(TrafficLog.builder()
                .junctionId(junctionId)
                .capturedAt(timestamp)
                .carCount(vehicleCounts.getCar())
                .truckCount(vehicleCounts.getTruck())
                .bikeCount(vehicleCounts.getBike())
                .busCount(vehicleCounts.getBus())
                .ambulanceCount(vehicleCounts.getAmbulance())
                .northQueue(directionLoad.getNorth())
                .eastQueue(directionLoad.getEast())
                .southQueue(directionLoad.getSouth())
                .westQueue(directionLoad.getWest())
                .densityScore(normalizedDetection.getDensityScore())
                .averageWaitSeconds(averageWaitSeconds)
                .congestionLevel(congestionLevel)
                .redLightViolations(violations.getRedLightJumping())
                .wrongSideViolations(violations.getWrongSideDriving())
                .emergencyDetected(normalizedDetection.isAmbulanceDetected())
                .source(normalizedDetection.getSource())
                .build());

        signalLogRepository.save(SignalLog.builder()
                .junctionId(junctionId)
                .changedAt(timestamp)
                .greenDirection(signalPlan.getGreenDirection())
                .northGreenSeconds(signalPlan.getNorthSeconds())
                .eastGreenSeconds(signalPlan.getEastSeconds())
                .southGreenSeconds(signalPlan.getSouthSeconds())
                .westGreenSeconds(signalPlan.getWestSeconds())
                .cycleLengthSeconds(signalPlan.getCycleLengthSeconds())
                .mode(signalPlan.getMode())
                .densityScore(normalizedDetection.getDensityScore())
                .reason(signalPlan.getReasoning())
                .build());

        congestionPredictionRepository.save(CongestionPrediction.builder()
                .junctionId(junctionId)
                .generatedAt(timestamp)
                .predictedLevel(prediction.getPredictedLevel())
                .predictedDensityScore(prediction.getPredictedDensityScore())
                .expectedWaitSeconds(prediction.getExpectedWaitSeconds())
                .confidence(prediction.getConfidence())
                .trendScore(prediction.getTrendScore())
                .recommendedAction(prediction.getRecommendedAction())
                .build());

        JunctionSnapshotDto snapshot = JunctionSnapshotDto.builder()
                .timestamp(trafficLog.getCapturedAt())
                .junctionId(junctionId)
                .vehicleCounts(vehicleCounts)
                .directionLoad(directionLoad)
                .densityScore(round(normalizedDetection.getDensityScore()))
                .congestionLevel(congestionLevel)
                .signalPlan(signalPlan)
                .analytics(analytics)
                .prediction(prediction)
                .emergency(emergency)
                .violations(violations)
                .alerts(buildAlerts(congestionLevel, normalizedDetection, violations, signalPlan))
                .source(normalizedDetection.getSource())
                .build();

        latestSnapshot.set(snapshot);
        liveUpdateBroadcaster.broadcast(snapshot);
        return snapshot;
    }

    public JunctionSnapshotDto getLatestSnapshot() {
        return latestSnapshot.get();
    }

    private AiDetectionResponse normalize(AiDetectionResponse detection) {
        detection.setVehicleCounts(detection.getVehicleCounts() == null ? Map.of() : detection.getVehicleCounts());
        detection.setQueueLengths(detection.getQueueLengths() == null ? Map.of() : detection.getQueueLengths());
        detection.setViolationMetrics(detection.getViolationMetrics() == null ? Map.of() : detection.getViolationMetrics());
        detection.setSource(detection.getSource() == null ? "ai-service" : detection.getSource());
        detection.setTimestamp(detection.getTimestamp() == null ? LocalDateTime.now() : detection.getTimestamp());
        return detection;
    }

    private DirectionLoadDto directionLoadFrom(AiDetectionResponse detection) {
        return DirectionLoadDto.builder()
                .north(detection.getQueueLengths().getOrDefault("north", 0))
                .east(detection.getQueueLengths().getOrDefault("east", 0))
                .south(detection.getQueueLengths().getOrDefault("south", 0))
                .west(detection.getQueueLengths().getOrDefault("west", 0))
                .build();
    }

    private VehicleCountsDto vehicleCountsFrom(AiDetectionResponse detection) {
        int car = detection.getVehicleCounts().getOrDefault("car", 0);
        int truck = detection.getVehicleCounts().getOrDefault("truck", 0);
        int bike = detection.getVehicleCounts().getOrDefault("bike", 0);
        int bus = detection.getVehicleCounts().getOrDefault("bus", 0);
        int ambulance = detection.getVehicleCounts().getOrDefault("ambulance", 0);
        return VehicleCountsDto.builder()
                .car(car)
                .truck(truck)
                .bike(bike)
                .bus(bus)
                .ambulance(ambulance)
                .total(car + truck + bike + bus + ambulance)
                .build();
    }

    private ViolationMetricsDto violationMetricsFrom(AiDetectionResponse detection) {
        return ViolationMetricsDto.builder()
                .redLightJumping(detection.getViolationMetrics().getOrDefault("redLightJumping", 0))
                .wrongSideDriving(detection.getViolationMetrics().getOrDefault("wrongSideDriving", 0))
                .build();
    }

    private double computeAverageWait(
            AiDetectionResponse detection,
            SignalPlanDto signalPlan,
            DirectionLoadDto directionLoad,
            VehicleCountsDto vehicleCounts) {
        double queuePressure = (directionLoad.getNorth() + directionLoad.getEast() + directionLoad.getSouth() + directionLoad.getWest()) / 4.0;
        double signalBoost = signalPlan.isGreenCorridorActive() ? 14 : signalPlan.getCycleLengthSeconds() / 12.0;
        double wait = 8 + (detection.getDensityScore() * 0.36) + (queuePressure * 1.1) + (vehicleCounts.getTotal() * 0.18) - signalBoost;
        return round(Math.max(6, Math.min(120, wait)));
    }

    private CongestionLevel classifyCongestion(double densityScore) {
        if (densityScore >= 80) {
            return CongestionLevel.CRITICAL;
        }
        if (densityScore >= 60) {
            return CongestionLevel.HIGH;
        }
        if (densityScore >= 35) {
            return CongestionLevel.MEDIUM;
        }
        return CongestionLevel.LOW;
    }

    private EmergencyStatusDto handleEmergency(String junctionId, AiDetectionResponse detection, SignalPlanDto signalPlan) {
        if (detection.isAmbulanceDetected() || detection.getVehicleCounts().getOrDefault("ambulance", 0) > 0) {
            Direction direction = signalPlan.getGreenDirection();
            EmergencyLog emergencyLog = emergencyLogRepository.save(EmergencyLog.builder()
                    .junctionId(junctionId)
                    .detectedAt(detection.getTimestamp())
                    .direction(direction)
                    .emergencyType("AMBULANCE")
                    .status(EmergencyStatus.ACTIVE)
                    .priorityScore(98.0)
                    .details("Ambulance detected on " + direction + " approach. Green corridor active.")
                    .build());

            return EmergencyStatusDto.builder()
                    .active(true)
                    .direction(emergencyLog.getDirection())
                    .type(emergencyLog.getEmergencyType())
                    .status(emergencyLog.getStatus())
                    .priorityScore(emergencyLog.getPriorityScore())
                    .details(emergencyLog.getDetails())
                    .detectedAt(emergencyLog.getDetectedAt())
                    .build();
        }

        List<EmergencyLog> activeLogs = emergencyLogRepository.findByJunctionIdAndStatus(junctionId, EmergencyStatus.ACTIVE);
        for (EmergencyLog activeLog : activeLogs) {
            activeLog.setStatus(EmergencyStatus.RESOLVED);
            activeLog.setResolvedAt(LocalDateTime.now());
        }
        if (!activeLogs.isEmpty()) {
            emergencyLogRepository.saveAll(activeLogs);
        }

        return EmergencyStatusDto.builder()
                .active(false)
                .direction(signalPlan.getGreenDirection())
                .type("NONE")
                .status(EmergencyStatus.RESOLVED)
                .priorityScore(0)
                .details("No active emergency vehicle detected.")
                .detectedAt(detection.getTimestamp())
                .build();
    }

    private List<String> buildAlerts(
            CongestionLevel congestionLevel,
            AiDetectionResponse detection,
            ViolationMetricsDto violations,
            SignalPlanDto signalPlan) {
        List<String> alerts = new ArrayList<>();
        if (congestionLevel == CongestionLevel.HIGH || congestionLevel == CongestionLevel.CRITICAL) {
            alerts.add("Congestion alert: " + congestionLevel + " density detected at the junction.");
        }
        if (signalPlan.isGreenCorridorActive()) {
            alerts.add("Emergency alert: green corridor enabled for " + signalPlan.getGreenDirection() + ".");
        }
        if (violations.getRedLightJumping() > 0) {
            alerts.add("Violation alert: " + violations.getRedLightJumping() + " red-light jumping events detected.");
        }
        if (violations.getWrongSideDriving() > 0) {
            alerts.add("Violation alert: " + violations.getWrongSideDriving() + " wrong-side driving events detected.");
        }
        if (alerts.isEmpty()) {
            alerts.add("Traffic flowing within adaptive thresholds.");
        }
        return alerts;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
