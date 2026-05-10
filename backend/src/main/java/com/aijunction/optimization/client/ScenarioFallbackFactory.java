package com.aijunction.optimization.client;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import com.aijunction.optimization.dto.AiDetectionRequest;
import com.aijunction.optimization.dto.AiDetectionResponse;

@Component
public class ScenarioFallbackFactory {

    public AiDetectionResponse generate(AiDetectionRequest request) {
        String scenario = request.getScenario() == null ? "NORMAL_FLOW" : request.getScenario().trim().toUpperCase();
        return switch (scenario) {
            case "RUSH_HOUR" -> buildRushHour();
            case "AMBULANCE_PRIORITY" -> buildAmbulancePriority();
            case "VIOLATION_SWEEP" -> buildViolationSweep();
            case "EVENING_PEAK" -> buildEveningPeak();
            default -> buildNormalFlow();
        };
    }

    private AiDetectionResponse buildNormalFlow() {
        return AiDetectionResponse.builder()
                .timestamp(LocalDateTime.now())
                .vehicleCounts(Map.of("car", 14, "truck", 3, "bike", 11, "bus", 2, "ambulance", 0))
                .queueLengths(Map.of("north", 8, "east", 11, "south", 6, "west", 9))
                .densityScore(withVariance(44))
                .ambulanceDetected(false)
                .violationMetrics(Map.of("redLightJumping", 0, "wrongSideDriving", 0))
                .priorityDirection("EAST")
                .source("backend-fallback")
                .inferenceMillis(15)
                .detectedClasses(List.of("car", "truck", "bike", "bus"))
                .build();
    }

    private AiDetectionResponse buildRushHour() {
        return AiDetectionResponse.builder()
                .timestamp(LocalDateTime.now())
                .vehicleCounts(Map.of("car", 31, "truck", 8, "bike", 27, "bus", 5, "ambulance", 0))
                .queueLengths(Map.of("north", 23, "east", 30, "south", 19, "west", 20))
                .densityScore(withVariance(87))
                .ambulanceDetected(false)
                .violationMetrics(Map.of("redLightJumping", 1, "wrongSideDriving", 0))
                .priorityDirection("EAST")
                .source("backend-fallback")
                .inferenceMillis(21)
                .detectedClasses(List.of("car", "truck", "bike", "bus"))
                .build();
    }

    private AiDetectionResponse buildAmbulancePriority() {
        return AiDetectionResponse.builder()
                .timestamp(LocalDateTime.now())
                .vehicleCounts(Map.of("car", 20, "truck", 4, "bike", 14, "bus", 2, "ambulance", 1))
                .queueLengths(Map.of("north", 12, "east", 26, "south", 10, "west", 9))
                .densityScore(withVariance(71))
                .ambulanceDetected(true)
                .violationMetrics(Map.of("redLightJumping", 0, "wrongSideDriving", 0))
                .priorityDirection("EAST")
                .source("backend-fallback")
                .inferenceMillis(18)
                .detectedClasses(List.of("car", "truck", "bike", "bus", "ambulance"))
                .build();
    }

    private AiDetectionResponse buildViolationSweep() {
        return AiDetectionResponse.builder()
                .timestamp(LocalDateTime.now())
                .vehicleCounts(Map.of("car", 18, "truck", 5, "bike", 16, "bus", 1, "ambulance", 0))
                .queueLengths(Map.of("north", 16, "east", 14, "south", 13, "west", 11))
                .densityScore(withVariance(63))
                .ambulanceDetected(false)
                .violationMetrics(Map.of("redLightJumping", 3, "wrongSideDriving", 2))
                .priorityDirection("NORTH")
                .source("backend-fallback")
                .inferenceMillis(17)
                .detectedClasses(List.of("car", "truck", "bike", "bus"))
                .build();
    }

    private AiDetectionResponse buildEveningPeak() {
        return AiDetectionResponse.builder()
                .timestamp(LocalDateTime.now())
                .vehicleCounts(Map.of("car", 26, "truck", 6, "bike", 19, "bus", 4, "ambulance", 0))
                .queueLengths(Map.of("north", 18, "east", 15, "south", 27, "west", 17))
                .densityScore(withVariance(78))
                .ambulanceDetected(false)
                .violationMetrics(Map.of("redLightJumping", 1, "wrongSideDriving", 1))
                .priorityDirection("SOUTH")
                .source("backend-fallback")
                .inferenceMillis(19)
                .detectedClasses(List.of("car", "truck", "bike", "bus"))
                .build();
    }

    private double withVariance(double baseValue) {
        return Math.max(10, Math.min(99, baseValue + ThreadLocalRandom.current().nextDouble(-3.5, 3.5)));
    }
}
