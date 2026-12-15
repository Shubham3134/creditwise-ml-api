package com.shubham.creditwise.entity;

/** Risk band and the recommended decision for each band. */
public enum RiskBand {
    LOW("APPROVE"),
    MEDIUM("MANUAL_REVIEW"),
    HIGH("REJECT");

    private final String decision;

    RiskBand(String decision) {
        this.decision = decision;
    }

    public String decision() {
        return decision;
    }
}
