package com.aijunction.optimization.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.aijunction.optimization.dto.SimulationTickRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.simulation.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class SimulationScheduler {

    private final SimulationService simulationService;

    @Scheduled(
            fixedDelayString = "${app.simulation.scheduler.interval-ms}",
            initialDelayString = "${app.simulation.scheduler.initial-delay-ms}")
    public void pushLiveUpdates() {
        simulationService.runTick(SimulationTickRequest.builder().build());
    }
}
