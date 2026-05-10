package com.aijunction.optimization.dto;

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
public class SignalPlanDto {
    private SignalMode mode;
    private Direction greenDirection;
    private int northSeconds;
    private int eastSeconds;
    private int southSeconds;
    private int westSeconds;
    private int cycleLengthSeconds;
    private boolean greenCorridorActive;
    private String reasoning;
}
