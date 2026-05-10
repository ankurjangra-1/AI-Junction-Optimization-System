package com.aijunction.optimization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aijunction.optimization.model.CongestionPrediction;

public interface CongestionPredictionRepository extends JpaRepository<CongestionPrediction, Long> {
    List<CongestionPrediction> findTop10ByJunctionIdOrderByGeneratedAtDesc(String junctionId);
}
