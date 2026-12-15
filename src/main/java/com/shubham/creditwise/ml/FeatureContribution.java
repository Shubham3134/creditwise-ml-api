package com.shubham.creditwise.ml;

/**
 * How much one feature pushed a prediction up or down.
 *
 * @param feature      feature name, e.g. "credit_score"
 * @param value        the applicant's raw value
 * @param contribution effect on the log-odds of default (positive = riskier, negative = safer)
 */
public record FeatureContribution(String feature, double value, double contribution) {

    public String direction() {
        return contribution >= 0 ? "increases risk" : "decreases risk";
    }
}
