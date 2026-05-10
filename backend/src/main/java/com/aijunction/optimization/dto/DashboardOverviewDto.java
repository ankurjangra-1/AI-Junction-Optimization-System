package com.aijunction.optimization.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewDto {
    private JunctionSnapshotDto currentSnapshot;
    private List<HistoryPointDto> recentHistory;
    private List<SignalTimelineDto> signalHistory;
    private List<EmergencyStatusDto> emergencyHistory;
    private List<PredictionDto> predictionHistory;
    private SystemStatusDto systemStatus;
}
