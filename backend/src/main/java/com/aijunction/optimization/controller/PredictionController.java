package com.aijunction.optimization.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.PredictionDto;
import com.aijunction.optimization.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final DashboardService dashboardService;

    @GetMapping("/latest")
    public PredictionDto latest(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId).getCurrentSnapshot().getPrediction();
    }

    @GetMapping("/history")
    public List<PredictionDto> history(@RequestParam(defaultValue = "JUNCTION-01") String junctionId) {
        return dashboardService.getOverview(junctionId).getPredictionHistory();
    }
}
