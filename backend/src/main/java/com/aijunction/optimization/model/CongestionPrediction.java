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
@Table(name = "congestion_predictions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CongestionPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String junctionId;
    private LocalDateTime generatedAt;

    @Enumerated(EnumType.STRING)
    private CongestionLevel predictedLevel;

    private double predictedDensityScore;
    private double expectedWaitSeconds;
    private double confidence;
    private double trendScore;
    private String recommendedAction;
}
