package com.aijunction.optimization.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.SignalTimelineDto;
import com.aijunction.optimization.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/signals")
@RequiredArgsConstructor
public class SignalController {

    private final DashboardService dashboardService;

    @GetMapping("/history")
    public List<SignalTimelineDto> history(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId).getSignalHistory();
    }
}
