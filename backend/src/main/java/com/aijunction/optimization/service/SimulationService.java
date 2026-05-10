package com.aijunction.optimization.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.aijunction.optimization.client.AiDetectionClient;
import com.aijunction.optimization.dto.AiDetectionRequest;
import com.aijunction.optimization.dto.AiDetectionResponse;
import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.SimulationTickRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private static final String DEFAULT_JUNCTION_ID = "JUNCTION-01";
    private final List<String> scenarios = List.of("NORMAL_FLOW", "RUSH_HOUR", "EVENING_PEAK", "VIOLATION_SWEEP", "AMBULANCE_PRIORITY");
    private final AtomicInteger scenarioIndex = new AtomicInteger(0);

    private final AiDetectionClient aiDetectionClient;
    private final TrafficManagementService trafficManagementService;

    public JunctionSnapshotDto runTick(SimulationTickRequest request) {
        String junctionId = request.getJunctionId() == null || request.getJunctionId().isBlank()
                ? DEFAULT_JUNCTION_ID
                : request.getJunctionId();
        String scenario = request.getScenario() == null || request.getScenario().isBlank()
                ? scenarios.get(scenarioIndex.getAndIncrement() % scenarios.size())
                : request.getScenario();

        AiDetectionRequest aiRequest = AiDetectionRequest.builder()
                .junctionId(junctionId)
                .scenario(scenario)
                .historicalTrendFactor(request.getHistoricalTrendFactor())
                .signalState(trafficManagementService.getLatestSnapshot() != null
                        && trafficManagementService.getLatestSnapshot().getSignalPlan() != null
                                ? trafficManagementService.getLatestSnapshot().getSignalPlan().getGreenDirection().name()
                                : "NORTH")
                .build();

        AiDetectionResponse detection = aiDetectionClient.detect(aiRequest);
        return trafficManagementService.processDetection(junctionId, detection);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedInitialDashboard() {
        if (trafficManagementService.getLatestSnapshot() == null) {
            runTick(SimulationTickRequest.builder().scenario("NORMAL_FLOW").build());
            runTick(SimulationTickRequest.builder().scenario("RUSH_HOUR").build());
            runTick(SimulationTickRequest.builder().scenario("AMBULANCE_PRIORITY").build());
        }
    }
}
