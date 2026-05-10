package com.aijunction.optimization.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.SimulationTickRequest;
import com.aijunction.optimization.service.SimulationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/simulation")
@RequiredArgsConstructor
public class SimulationController {

    private final SimulationService simulationService;

    @PostMapping("/tick")
    public JunctionSnapshotDto tick(@RequestBody(required = false) SimulationTickRequest request) {
        return simulationService.runTick(request == null ? SimulationTickRequest.builder().build() : request);
    }
}
