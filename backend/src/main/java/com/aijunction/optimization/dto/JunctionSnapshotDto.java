package com.aijunction.optimization.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.aijunction.optimization.model.CongestionLevel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JunctionSnapshotDto {
    private LocalDateTime timestamp;
    private String junctionId;
    private VehicleCountsDto vehicleCounts;
    private DirectionLoadDto directionLoad;
    private double densityScore;
    private CongestionLevel congestionLevel;
    private SignalPlanDto signalPlan;
    private AnalyticsDto analytics;
    private PredictionDto prediction;
    private EmergencyStatusDto emergency;
    private ViolationMetricsDto violations;
    private List<String> alerts;
    private String source;
}
