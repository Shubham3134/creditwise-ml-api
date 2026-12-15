package com.shubham.creditwise.dto;

import com.shubham.creditwise.ml.ClassificationMetrics;

import java.util.Map;

/**
 * Description of the deployed model.
 *
 * @param algorithm   model type
 * @param threshold   probability at or above which an applicant is HIGH risk
 * @param weights     learned weight per standardised feature (sign shows direction of risk)
 * @param testMetrics metrics on the held-out 20% test set
 */
public record ModelInfoResponse(String algorithm, int trainSize, int testSize, double threshold,
                                Map<String, Double> weights, ClassificationMetrics testMetrics) {
}
