package com.aijunction.optimization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aijunction.optimization.model.SignalLog;

public interface SignalLogRepository extends JpaRepository<SignalLog, Long> {
    List<SignalLog> findTop10ByJunctionIdOrderByChangedAtDesc(String junctionId);
}
