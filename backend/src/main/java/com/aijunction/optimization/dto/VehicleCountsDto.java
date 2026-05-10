package com.aijunction.optimization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleCountsDto {
    private int car;
    private int truck;
    private int bike;
    private int bus;
    private int ambulance;
    private int total;
}
