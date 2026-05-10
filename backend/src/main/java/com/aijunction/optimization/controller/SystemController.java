package com.aijunction.optimization.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.SystemStatusDto;
import com.aijunction.optimization.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {

    private final DashboardService dashboardService;

    @GetMapping("/health")
    public SystemStatusDto health() {
        return dashboardService.getOverview("JUNCTION-01").getSystemStatus();
    }
}
