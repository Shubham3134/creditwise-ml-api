package com.shubham.creditwise.dto;

/** Admin dashboard numbers across all predictions. */
public record PortfolioStats(long totalPredictions, long lowRisk, long mediumRisk, long highRisk,
                             double averageDefaultProbability) {
}
