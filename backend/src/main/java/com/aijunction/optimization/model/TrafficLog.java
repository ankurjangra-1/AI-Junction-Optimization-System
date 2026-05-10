package com.aijunction.optimization.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "traffic_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrafficLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String junctionId;
    private LocalDateTime capturedAt;

    private int carCount;
    private int truckCount;
    private int bikeCount;
    private int busCount;
    private int ambulanceCount;

    private int northQueue;
    private int eastQueue;
    private int southQueue;
    private int westQueue;

    private double densityScore;
    private double averageWaitSeconds;

    @Enumerated(EnumType.STRING)
    private CongestionLevel congestionLevel;

    private int redLightViolations;
    private int wrongSideViolations;
    private boolean emergencyDetected;
    private String source;
}
