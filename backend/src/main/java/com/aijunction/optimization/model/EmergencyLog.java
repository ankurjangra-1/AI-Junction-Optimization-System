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
@Table(name = "emergency_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String junctionId;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    private String emergencyType;

    @Enumerated(EnumType.STRING)
    private EmergencyStatus status;

    private double priorityScore;
    private String details;
}
