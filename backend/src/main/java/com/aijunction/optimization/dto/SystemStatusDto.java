package com.aijunction.optimization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatusDto {
    private boolean backendUp;
    private boolean aiServiceConnected;
    private boolean databaseConnected;
    private boolean socketServerRunning;
}
