package com.aijunction.optimization.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.aijunction.optimization.dto.AiDetectionRequest;
import com.aijunction.optimization.dto.AiDetectionResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiDetectionClient {

    private final RestTemplate restTemplate;
    private final ScenarioFallbackFactory fallbackFactory;

    @Value("${app.ai-service.base-url}")
    private String baseUrl;

    public AiDetectionResponse detect(AiDetectionRequest request) {
        try {
            AiDetectionResponse response = restTemplate.postForObject(baseUrl + "/detect", request, AiDetectionResponse.class);
            if (response == null) {
                return fallbackFactory.generate(request);
            }
            if (response.getVehicleCounts() == null || response.getVehicleCounts().isEmpty()) {
                response.setVehicleCounts(Map.of("car", 0, "truck", 0, "bike", 0, "bus", 0, "ambulance", 0));
            }
            if (response.getQueueLengths() == null || response.getQueueLengths().isEmpty()) {
                response.setQueueLengths(Map.of("north", 0, "east", 0, "south", 0, "west", 0));
            }
            if (response.getViolationMetrics() == null || response.getViolationMetrics().isEmpty()) {
                response.setViolationMetrics(Map.of("redLightJumping", 0, "wrongSideDriving", 0));
            }
            if (response.getSource() == null) {
                response.setSource("ai-service");
            }
            return response;
        } catch (Exception ex) {
            log.warn("AI service unavailable, using fallback scenario generator: {}", ex.getMessage());
            return fallbackFactory.generate(request);
        }
    }

    public boolean healthCheck() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(baseUrl + "/health", Map.class);
            return response != null && ("ok".equals(response.get("status")) || Boolean.TRUE.equals(response.get("ok")));
        } catch (Exception ex) {
            return false;
        }
    }
}
