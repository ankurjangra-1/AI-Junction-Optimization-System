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
@Table(name = "signal_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignalLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String junctionId;
    private LocalDateTime changedAt;

    @Enumerated(EnumType.STRING)
    private Direction greenDirection;

    private int northGreenSeconds;
    private int eastGreenSeconds;
    private int southGreenSeconds;
    private int westGreenSeconds;
    private int cycleLengthSeconds;

    @Enumerated(EnumType.STRING)
    private SignalMode mode;

    private double densityScore;
    private String reason;
}
