package com.aijunction.optimization.dto;

import com.aijunction.optimization.model.CongestionLevel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionDto {
    private CongestionLevel predictedLevel;
    private double predictedDensityScore;
    private double expectedWaitSeconds;
    private double confidence;
    private double trendScore;
    private String recommendedAction;
}
