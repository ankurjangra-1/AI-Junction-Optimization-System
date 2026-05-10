package com.aijunction.optimization.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.DashboardOverviewDto;
import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.SimulationTickRequest;
import com.aijunction.optimization.service.DashboardService;
import com.aijunction.optimization.service.SimulationService;
import com.aijunction.optimization.service.TrafficManagementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final TrafficManagementService trafficManagementService;
    private final SimulationService simulationService;

    @GetMapping("/overview")
    public DashboardOverviewDto overview(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId);
    }

    @GetMapping("/live")
    public JunctionSnapshotDto live(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        JunctionSnapshotDto latest = trafficManagementService.getLatestSnapshot();
        if (latest == null) {
            return simulationService.runTick(SimulationTickRequest.builder().junctionId(junctionId).build());
        }
        return latest;
    }
}
