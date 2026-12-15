package com.shubham.creditwise.dto;

import com.shubham.creditwise.entity.LoanPrediction;
import com.shubham.creditwise.entity.RiskBand;

import java.time.Instant;
import java.util.List;

/**
 * Result of a risk prediction.
 *
 * @param defaultProbability probability of default between 0 and 1
 * @param riskBand           LOW, MEDIUM or HIGH
 * @param decision           APPROVE, MANUAL_REVIEW or REJECT
 * @param topFactors         features with the largest effect on this prediction (empty in history lists)
 * @param explanation        plain-English explanation
 */
public record PredictionResponse(Long id, double defaultProbability, RiskBand riskBand, String decision,
                                 List<RiskFactor> topFactors, String explanation, Instant createdAt) {

    public static PredictionResponse from(LoanPrediction p, List<RiskFactor> topFactors) {
        return new PredictionResponse(p.getId(), p.getDefaultProbability(), p.getRiskBand(), p.getDecision(),
                topFactors, p.getExplanation(), p.getCreatedAt());
    }
}
