package com.aijunction.optimization.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aijunction.optimization.dto.PredictionDto;
import com.aijunction.optimization.model.CongestionLevel;
import com.aijunction.optimization.model.TrafficLog;

@Service
public class CongestionPredictionService {

    public PredictionDto predict(double currentDensity, double averageWaitSeconds, List<TrafficLog> recentLogs, boolean emergency) {
        double recentAverageDensity = recentLogs.stream()
                .mapToDouble(TrafficLog::getDensityScore)
                .average()
                .orElse(currentDensity);

        double trendScore = currentDensity - recentAverageDensity;
        double emergencyBoost = emergency ? 8.0 : 0.0;
        double predictedDensity = clamp(
                (currentDensity * 0.62) + (recentAverageDensity * 0.24) + (averageWaitSeconds * 0.18) + (trendScore * 0.14)
                        + emergencyBoost,
                0,
                100);
        double expectedWait = clamp((averageWaitSeconds * 0.75) + (predictedDensity * 0.35) + emergencyBoost, 10, 140);
        double confidence = clamp(0.64 + (recentLogs.size() * 0.02) - (Math.abs(trendScore) / 250.0), 0.55, 0.96);

        CongestionLevel level = classify(predictedDensity);
        String action = switch (level) {
            case LOW -> "Maintain adaptive cycle and keep monitoring camera feeds.";
            case MEDIUM -> "Pre-emptively extend green phase for dominant queue by 8-12 seconds.";
            case HIGH -> "Trigger congestion alert, rebalance cycle, and push diversion advisory.";
            case CRITICAL -> emergency
                    ? "Keep green corridor active and notify command center for spillback management."
                    : "Activate peak-hour mitigation plan and consider manual traffic marshal support.";
        };

        return PredictionDto.builder()
                .predictedLevel(level)
                .predictedDensityScore(round(predictedDensity))
                .expectedWaitSeconds(round(expectedWait))
                .confidence(round(confidence))
                .trendScore(round(trendScore))
                .recommendedAction(action)
                .build();
    }

    private CongestionLevel classify(double densityScore) {
        if (densityScore >= 80) {
            return CongestionLevel.CRITICAL;
        }
        if (densityScore >= 60) {
            return CongestionLevel.HIGH;
        }
        if (densityScore >= 35) {
            return CongestionLevel.MEDIUM;
        }
        return CongestionLevel.LOW;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
