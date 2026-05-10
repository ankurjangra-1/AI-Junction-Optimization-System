package com.aijunction.optimization.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.aijunction.optimization.dto.TrafficIngestRequest;
import com.aijunction.optimization.service.TrafficManagementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/traffic")
@Validated
@RequiredArgsConstructor
public class TrafficController {

    private final TrafficManagementService trafficManagementService;

    @PostMapping("/ingest")
    public JunctionSnapshotDto ingest(@RequestBody @Valid TrafficIngestRequest request) {
        return trafficManagementService.processDetection(request.getJunctionId(), request.getDetection());
    }
}
