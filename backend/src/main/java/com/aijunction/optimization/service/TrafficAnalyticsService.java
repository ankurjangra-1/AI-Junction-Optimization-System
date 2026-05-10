package com.aijunction.optimization.service;

import org.springframework.stereotype.Service;

import com.aijunction.optimization.dto.AnalyticsDto;

@Service
public class TrafficAnalyticsService {

    public AnalyticsDto calculate(int totalVehicles, double densityScore, double averageWaitSeconds, double predictedDensityScore) {
        double baselineWait = (18 + (densityScore * 0.82) + (totalVehicles * 0.45));
        double waitReduction = baselineWait <= 0 ? 0 : Math.max(0, ((baselineWait - averageWaitSeconds) / baselineWait) * 100.0);
        double fuelSaved = Math.max(0, (waitReduction / 100.0) * totalVehicles * 0.11);
        double co2Reduced = fuelSaved * 2.31;
        double throughputGain = Math.min(45, (waitReduction * 0.58) + (predictedDensityScore * 0.08));
        double congestionScore = Math.min(100, (densityScore * 0.7) + (averageWaitSeconds * 0.45));

        return AnalyticsDto.builder()
                .estimatedWaitReductionPercent(round(waitReduction))
                .fuelSavedLitersPerHour(round(fuelSaved))
                .co2ReducedKgPerHour(round(co2Reduced))
                .throughputGainPercent(round(throughputGain))
                .averageWaitSeconds(round(averageWaitSeconds))
                .congestionScore(round(congestionScore))
                .build();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
