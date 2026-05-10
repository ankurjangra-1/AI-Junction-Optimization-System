package com.aijunction.optimization.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.EmergencyStatusDto;
import com.aijunction.optimization.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/emergency")
@RequiredArgsConstructor
public class EmergencyController {

    private final DashboardService dashboardService;

    @GetMapping("/active")
    public EmergencyStatusDto active(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        EmergencyStatusDto currentEmergency = dashboardService.getOverview(junctionId).getCurrentSnapshot() != null
                ? dashboardService.getOverview(junctionId).getCurrentSnapshot().getEmergency()
                : null;
        return currentEmergency == null ? EmergencyStatusDto.builder().active(false).details("No emergency data available yet.").build() : currentEmergency;
    }

    @GetMapping("/history")
    public List<EmergencyStatusDto> history(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId).getEmergencyHistory();
    }
}
