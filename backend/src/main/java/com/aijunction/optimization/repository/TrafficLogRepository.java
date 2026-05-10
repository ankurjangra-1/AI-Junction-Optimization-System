package com.aijunction.optimization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aijunction.optimization.model.TrafficLog;

public interface TrafficLogRepository extends JpaRepository<TrafficLog, Long> {
    List<TrafficLog> findTop20ByJunctionIdOrderByCapturedAtDesc(String junctionId);
    List<TrafficLog> findTop12ByJunctionIdOrderByCapturedAtDesc(String junctionId);
}
