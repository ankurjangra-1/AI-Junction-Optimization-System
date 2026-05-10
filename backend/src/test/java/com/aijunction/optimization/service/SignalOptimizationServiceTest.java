package com.aijunction.optimization.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aijunction.optimization.dto.AiDetectionResponse;
import com.aijunction.optimization.dto.SignalPlanDto;
import com.aijunction.optimization.model.Direction;
import com.aijunction.optimization.model.SignalMode;

class SignalOptimizationServiceTest {

    private final SignalOptimizationService service = new SignalOptimizationService();

    @Test
    void shouldPrioritizeAmbulanceDirectionWithGreenCorridor() {
        AiDetectionResponse detection = AiDetectionResponse.builder()
                .densityScore(72)
                .ambulanceDetected(true)
                .priorityDirection("east")
                .queueLengths(Map.of("north", 12, "east", 25, "south", 11, "west", 9))
                .build();

        SignalPlanDto plan = service.optimize(detection);

        assertThat(plan.getMode()).isEqualTo(SignalMode.GREEN_CORRIDOR);
        assertThat(plan.getGreenDirection()).isEqualTo(Direction.EAST);
        assertThat(plan.isGreenCorridorActive()).isTrue();
        assertThat(plan.getEastSeconds()).isGreaterThan(plan.getNorthSeconds());
    }

    @Test
    void shouldAllocateMostGreenTimeToBusiestDirection() {
        AiDetectionResponse detection = AiDetectionResponse.builder()
                .densityScore(84)
                .ambulanceDetected(false)
                .queueLengths(Map.of("north", 35, "east", 16, "south", 10, "west", 8))
                .build();

        SignalPlanDto plan = service.optimize(detection);

        assertThat(plan.getMode()).isEqualTo(SignalMode.NORMAL);
        assertThat(plan.getGreenDirection()).isEqualTo(Direction.NORTH);
        assertThat(plan.getNorthSeconds()).isGreaterThan(plan.getEastSeconds());
        assertThat(plan.getCycleLengthSeconds()).isEqualTo(140);
    }
}
