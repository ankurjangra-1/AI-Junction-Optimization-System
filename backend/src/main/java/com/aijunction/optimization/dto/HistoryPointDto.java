package com.aijunction.optimization.dto;

import java.time.LocalDateTime;

import com.aijunction.optimization.model.CongestionLevel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryPointDto {
    private LocalDateTime timestamp;
    private double densityScore;
    private double averageWaitSeconds;
    private int totalVehicles;
    private double fuelSavedLitersPerHour;
    private double co2ReducedKgPerHour;
    private CongestionLevel congestionLevel;
}
