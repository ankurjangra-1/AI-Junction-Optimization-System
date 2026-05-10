package com.aijunction.optimization.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aijunction.optimization.client.AiDetectionClient;
import com.aijunction.optimization.dto.AnalyticsDto;
import com.aijunction.optimization.dto.DashboardOverviewDto;
import com.aijunction.optimization.dto.EmergencyStatusDto;
import com.aijunction.optimization.dto.HistoryPointDto;
import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.PredictionDto;
import com.aijunction.optimization.dto.SignalTimelineDto;
import com.aijunction.optimization.dto.SystemStatusDto;
import com.aijunction.optimization.model.EmergencyLog;
import com.aijunction.optimization.model.TrafficLog;
import com.aijunction.optimization.repository.CongestionPredictionRepository;
import com.aijunction.optimization.repository.EmergencyLogRepository;
import com.aijunction.optimization.repository.SignalLogRepository;
import com.aijunction.optimization.repository.TrafficLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TrafficManagementService trafficManagementService;
    private final TrafficLogRepository trafficLogRepository;
    private final SignalLogRepository signalLogRepository;
    private final EmergencyLogRepository emergencyLogRepository;
    private final CongestionPredictionRepository congestionPredictionRepository;
    private final LiveUpdateBroadcaster liveUpdateBroadcaster;
    private final AiDetectionClient aiDetectionClient;
    private final TrafficAnalyticsService trafficAnalyticsService;

    public DashboardOverviewDto getOverview(String junctionId) {
        JunctionSnapshotDto currentSnapshot = trafficManagementService.getLatestSnapshot();
        List<TrafficLog> trafficHistory = trafficLogRepository.findTop20ByJunctionIdOrderByCapturedAtDesc(junctionId);

        if (currentSnapshot == null && !trafficHistory.isEmpty()) {
            TrafficLog lastLog = trafficHistory.get(0);
            AnalyticsDto analytics = trafficAnalyticsService.calculate(
                    lastLog.getCarCount() + lastLog.getTruckCount() + lastLog.getBikeCount() + lastLog.getBusCount() + lastLog.getAmbulanceCount(),
                    lastLog.getDensityScore(),
                    lastLog.getAverageWaitSeconds(),
                    lastLog.getDensityScore());
            currentSnapshot = JunctionSnapshotDto.builder()
                    .timestamp(lastLog.getCapturedAt())
                    .junctionId(lastLog.getJunctionId())
                    .densityScore(lastLog.getDensityScore())
                    .congestionLevel(lastLog.getCongestionLevel())
                    .analytics(analytics)
                    .alerts(List.of("Recovered latest snapshot from persistent traffic logs."))
                    .source(lastLog.getSource())
                    .build();
        }

        List<HistoryPointDto> recentHistory = trafficHistory.stream()
                .sorted(Comparator.comparing(TrafficLog::getCapturedAt))
                .map(log -> HistoryPointDto.builder()
                        .timestamp(log.getCapturedAt())
                        .densityScore(log.getDensityScore())
                        .averageWaitSeconds(log.getAverageWaitSeconds())
                        .totalVehicles(log.getCarCount() + log.getTruckCount() + log.getBikeCount() + log.getBusCount() + log.getAmbulanceCount())
                        .fuelSavedLitersPerHour(trafficAnalyticsService.calculate(
                                log.getCarCount() + log.getTruckCount() + log.getBikeCount() + log.getBusCount() + log.getAmbulanceCount(),
                                log.getDensityScore(),
                                log.getAverageWaitSeconds(),
                                log.getDensityScore()).getFuelSavedLitersPerHour())
                        .co2ReducedKgPerHour(trafficAnalyticsService.calculate(
                                log.getCarCount() + log.getTruckCount() + log.getBikeCount() + log.getBusCount() + log.getAmbulanceCount(),
                                log.getDensityScore(),
                                log.getAverageWaitSeconds(),
                                log.getDensityScore()).getCo2ReducedKgPerHour())
                        .congestionLevel(log.getCongestionLevel())
                        .build())
                .toList();

        List<SignalTimelineDto> signalHistory = signalLogRepository.findTop10ByJunctionIdOrderByChangedAtDesc(junctionId)
                .stream()
                .sorted(Comparator.comparing(signalLog -> signalLog.getChangedAt()))
                .map(signalLog -> SignalTimelineDto.builder()
                        .timestamp(signalLog.getChangedAt())
                        .greenDirection(signalLog.getGreenDirection())
                        .mode(signalLog.getMode())
                        .cycleLengthSeconds(signalLog.getCycleLengthSeconds())
                        .densityScore(signalLog.getDensityScore())
                        .reason(signalLog.getReason())
                        .build())
                .toList();

        List<EmergencyStatusDto> emergencyHistory = emergencyLogRepository.findTop10ByJunctionIdOrderByDetectedAtDesc(junctionId)
                .stream()
                .sorted(Comparator.comparing(EmergencyLog::getDetectedAt))
                .map(emergency -> EmergencyStatusDto.builder()
                        .active(emergency.getStatus().name().equals("ACTIVE"))
                        .direction(emergency.getDirection())
                        .type(emergency.getEmergencyType())
                        .status(emergency.getStatus())
                        .priorityScore(emergency.getPriorityScore())
                        .details(emergency.getDetails())
                        .detectedAt(emergency.getDetectedAt())
                        .build())
                .toList();

        List<PredictionDto> predictionHistory = congestionPredictionRepository.findTop10ByJunctionIdOrderByGeneratedAtDesc(junctionId)
                .stream()
                .sorted(Comparator.comparing(prediction -> prediction.getGeneratedAt()))
                .map(prediction -> PredictionDto.builder()
                        .predictedLevel(prediction.getPredictedLevel())
                        .predictedDensityScore(prediction.getPredictedDensityScore())
                        .expectedWaitSeconds(prediction.getExpectedWaitSeconds())
                        .confidence(prediction.getConfidence())
                        .trendScore(prediction.getTrendScore())
                        .recommendedAction(prediction.getRecommendedAction())
                        .build())
                .toList();

        return DashboardOverviewDto.builder()
                .currentSnapshot(currentSnapshot)
                .recentHistory(recentHistory)
                .signalHistory(signalHistory)
                .emergencyHistory(emergencyHistory)
                .predictionHistory(predictionHistory)
                .systemStatus(SystemStatusDto.builder()
                        .backendUp(true)
                        .aiServiceConnected(aiDetectionClient.healthCheck())
                        .databaseConnected(isDatabaseConnected())
                        .socketServerRunning(liveUpdateBroadcaster.isSocketServerRunning())
                        .build())
                .build();
    }

    private boolean isDatabaseConnected() {
        try {
            trafficLogRepository.count();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
