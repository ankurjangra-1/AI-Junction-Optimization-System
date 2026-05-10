package com.aijunction.optimization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDetectionRequest {
    @NotBlank
    private String junctionId;
    private String scenario;
    private String signalState;
    private Double historicalTrendFactor;
    private String imageBase64;
}
