package com.aijunction.optimization.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.AnalyticsDto;
import com.aijunction.optimization.dto.HistoryPointDto;
import com.aijunction.optimization.service.DashboardService;
import com.aijunction.optimization.service.SimulationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final DashboardService dashboardService;
    private final SimulationService simulationService;

    @GetMapping("/summary")
    public AnalyticsDto summary(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        if (dashboardService.getOverview(junctionId).getCurrentSnapshot() == null) {
            simulationService.runTick(com.aijunction.optimization.dto.SimulationTickRequest.builder().junctionId(junctionId).build());
        }
        return dashboardService.getOverview(junctionId).getCurrentSnapshot().getAnalytics();
    }

    @GetMapping("/history")
    public List<HistoryPointDto> history(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId).getRecentHistory();
    }
}
