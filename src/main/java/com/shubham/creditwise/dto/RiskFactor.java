package com.shubham.creditwise.dto;

import com.shubham.creditwise.ml.FeatureContribution;

/**
 * One explanation factor returned by the API.
 *
 * @param feature      feature name
 * @param value        applicant's value
 * @param contribution effect on the log-odds of default
 * @param direction    "increases risk" or "decreases risk"
 */
public record RiskFactor(String feature, double value, double contribution, String direction) {

    public static RiskFactor from(FeatureContribution c) {
        return new RiskFactor(c.feature(), c.value(), c.contribution(), c.direction());
    }
}
