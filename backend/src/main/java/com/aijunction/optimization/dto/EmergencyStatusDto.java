package com.aijunction.optimization.dto;

import java.time.LocalDateTime;

import com.aijunction.optimization.model.Direction;
import com.aijunction.optimization.model.EmergencyStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyStatusDto {
    private boolean active;
    private Direction direction;
    private String type;
    private EmergencyStatus status;
    private double priorityScore;
    private String details;
    private LocalDateTime detectedAt;
}
