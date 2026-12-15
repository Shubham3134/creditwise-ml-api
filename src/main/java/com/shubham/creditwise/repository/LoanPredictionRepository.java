package com.shubham.creditwise.repository;

import com.shubham.creditwise.entity.LoanPrediction;
import com.shubham.creditwise.entity.RiskBand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LoanPredictionRepository extends JpaRepository<LoanPrediction, Long> {

    Page<LoanPrediction> findByCreatedByOrderByCreatedAtDesc(String createdBy, Pageable pageable);

    long countByRiskBand(RiskBand riskBand);

    @Query("select avg(p.defaultProbability) from LoanPrediction p")
    Double averageDefaultProbability();

    List<LoanPrediction> findTop10ByOrderByCreatedAtDesc();
}
