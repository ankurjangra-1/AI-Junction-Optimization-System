package com.aijunction.optimization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aijunction.optimization.model.EmergencyLog;
import com.aijunction.optimization.model.EmergencyStatus;

public interface EmergencyLogRepository extends JpaRepository<EmergencyLog, Long> {
    List<EmergencyLog> findTop10ByJunctionIdOrderByDetectedAtDesc(String junctionId);
    List<EmergencyLog> findByJunctionIdAndStatus(String junctionId, EmergencyStatus status);
}
