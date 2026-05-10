package com.aijunction.optimization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDto {
    private double estimatedWaitReductionPercent;
    private double fuelSavedLitersPerHour;
    private double co2ReducedKgPerHour;
    private double throughputGainPercent;
    private double averageWaitSeconds;
    private double congestionScore;
}
