package com.aijunction.optimization.service;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.aijunction.optimization.dto.AiDetectionResponse;
import com.aijunction.optimization.dto.SignalPlanDto;
import com.aijunction.optimization.model.Direction;
import com.aijunction.optimization.model.SignalMode;

@Service
public class SignalOptimizationService {

    public SignalPlanDto optimize(AiDetectionResponse detection) {
        Map<Direction, Integer> queues = extractQueues(detection);
        Direction selectedDirection = determineGreenDirection(detection, queues);

        if (detection.isAmbulanceDetected()) {
            int north = 15;
            int east = 15;
            int south = 15;
            int west = 15;

            switch (selectedDirection) {
                case NORTH -> {
                    north = 65;
                    south = 25;
                }
                case EAST -> {
                    east = 65;
                    west = 25;
                }
                case SOUTH -> {
                    south = 65;
                    north = 25;
                }
                case WEST -> {
                    west = 65;
                    east = 25;
                }
            }

            return SignalPlanDto.builder()
                    .mode(SignalMode.GREEN_CORRIDOR)
                    .greenDirection(selectedDirection)
                    .northSeconds(north)
                    .eastSeconds(east)
                    .southSeconds(south)
                    .westSeconds(west)
                    .cycleLengthSeconds(120)
                    .greenCorridorActive(true)
                    .reasoning("Ambulance detected. Green corridor enabled for " + selectedDirection + " approach.")
                    .build();
        }

        int cycleLength = detection.getDensityScore() >= 80 ? 140 : detection.getDensityScore() >= 60 ? 120 : 100;
        int minimumPerDirection = 15;
        int distributable = cycleLength - (minimumPerDirection * 4);
        int totalScore = queues.values().stream().mapToInt(Integer::intValue).sum();
        if (totalScore == 0) {
            totalScore = 4;
            queues = new EnumMap<>(Map.of(
                    Direction.NORTH, 1,
                    Direction.EAST, 1,
                    Direction.SOUTH, 1,
                    Direction.WEST, 1));
        }

        int north = minimumPerDirection + Math.round(distributable * (queues.get(Direction.NORTH) / (float) totalScore));
        int east = minimumPerDirection + Math.round(distributable * (queues.get(Direction.EAST) / (float) totalScore));
        int south = minimumPerDirection + Math.round(distributable * (queues.get(Direction.SOUTH) / (float) totalScore));
        int west = minimumPerDirection + Math.round(distributable * (queues.get(Direction.WEST) / (float) totalScore));
        int allocated = north + east + south + west;
        int delta = cycleLength - allocated;

        switch (selectedDirection) {
            case NORTH -> north += delta;
            case EAST -> east += delta;
            case SOUTH -> south += delta;
            case WEST -> west += delta;
        }

        return SignalPlanDto.builder()
                .mode(SignalMode.NORMAL)
                .greenDirection(selectedDirection)
                .northSeconds(north)
                .eastSeconds(east)
                .southSeconds(south)
                .westSeconds(west)
                .cycleLengthSeconds(cycleLength)
                .greenCorridorActive(false)
                .reasoning("Signal cycle optimized from direction queue pressure and density score.")
                .build();
    }

    private Direction determineGreenDirection(AiDetectionResponse detection, Map<Direction, Integer> queues) {
        if (detection.getPriorityDirection() != null && !detection.getPriorityDirection().isBlank()) {
            try {
                return Direction.fromValue(detection.getPriorityDirection());
            } catch (IllegalArgumentException ignored) {
                // fall through to queue-based selection
            }
        }

        return queues.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Direction.NORTH);
    }

    private Map<Direction, Integer> extractQueues(AiDetectionResponse detection) {
        Map<String, Integer> source = detection.getQueueLengths();
        Map<Direction, Integer> queues = new EnumMap<>(Direction.class);
        queues.put(Direction.NORTH, source.getOrDefault("north", 0));
        queues.put(Direction.EAST, source.getOrDefault("east", 0));
        queues.put(Direction.SOUTH, source.getOrDefault("south", 0));
        queues.put(Direction.WEST, source.getOrDefault("west", 0));
        return queues;
    }
}
