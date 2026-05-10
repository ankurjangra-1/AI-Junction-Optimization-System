package com.aijunction.optimization.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrafficIngestRequest {
    @NotBlank
    private String junctionId;

    @Valid
    @NotNull
    private AiDetectionResponse detection;
}
