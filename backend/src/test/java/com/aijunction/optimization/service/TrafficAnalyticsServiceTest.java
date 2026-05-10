package com.aijunction.optimization.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.aijunction.optimization.dto.AnalyticsDto;

class TrafficAnalyticsServiceTest {

    private final TrafficAnalyticsService service = new TrafficAnalyticsService();

    @Test
    void shouldProducePositiveSavingsForOptimizedTraffic() {
        AnalyticsDto analytics = service.calculate(42, 68, 28, 72);

        assertThat(analytics.getEstimatedWaitReductionPercent()).isGreaterThan(0);
        assertThat(analytics.getFuelSavedLitersPerHour()).isGreaterThan(0);
        assertThat(analytics.getCo2ReducedKgPerHour()).isGreaterThan(0);
    }
}
