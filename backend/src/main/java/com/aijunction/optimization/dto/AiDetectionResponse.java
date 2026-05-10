package com.aijunction.optimization.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiDetectionResponse {
    private LocalDateTime timestamp;
    private Map<String, Integer> vehicleCounts;
    private Map<String, Integer> queueLengths;
    private double densityScore;
    private boolean ambulanceDetected;
    private Map<String, Integer> violationMetrics;
    private String priorityDirection;
    private String source;
    private double inferenceMillis;
    private List<String> detectedClasses;
}
