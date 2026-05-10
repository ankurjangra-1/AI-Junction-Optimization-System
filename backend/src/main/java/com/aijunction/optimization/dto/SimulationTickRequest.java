package com.aijunction.optimization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulationTickRequest {
    private String junctionId;
    private String scenario;
    private Double historicalTrendFactor;
}
