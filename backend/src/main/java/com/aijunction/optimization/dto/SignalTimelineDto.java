package com.aijunction.optimization.dto;

import java.time.LocalDateTime;

import com.aijunction.optimization.model.Direction;
import com.aijunction.optimization.model.SignalMode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignalTimelineDto {
    private LocalDateTime timestamp;
    private Direction greenDirection;
    private SignalMode mode;
    private int cycleLengthSeconds;
    private double densityScore;
    private String reason;
}
