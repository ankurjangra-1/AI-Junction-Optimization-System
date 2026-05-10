package com.aijunction.optimization.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.aijunction.optimization.dto.PredictionDto;
import com.aijunction.optimization.model.CongestionLevel;
import com.aijunction.optimization.model.TrafficLog;

class CongestionPredictionServiceTest {

    private final CongestionPredictionService service = new CongestionPredictionService();

    @Test
    void shouldRaisePredictionForEmergencyTraffic() {
        List<TrafficLog> recentLogs = List.of(
                TrafficLog.builder().densityScore(54).build(),
                TrafficLog.builder().densityScore(61).build(),
                TrafficLog.builder().densityScore(59).build());

        PredictionDto prediction = service.predict(76, 38, recentLogs, true);

        assertThat(prediction.getPredictedDensityScore()).isGreaterThan(70);
        assertThat(prediction.getPredictedLevel()).isIn(CongestionLevel.HIGH, CongestionLevel.CRITICAL);
        assertThat(prediction.getConfidence()).isBetween(0.55, 0.96);
    }
}
