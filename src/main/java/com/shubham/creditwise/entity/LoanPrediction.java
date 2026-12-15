package com.shubham.creditwise.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** A stored prediction: applicant inputs, model output and explanation (audit trail). */
@Entity
@Table(name = "loan_predictions")
public class LoanPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Applicant inputs
    private int age;
    private long annualIncome;
    private long loanAmount;
    private int loanTermMonths;
    private int creditScore;
    private double debtToIncome;
    private int employmentYears;
    private int numOpenLoans;
    private int pastDelinquencies;

    // Model output
    private double defaultProbability;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private RiskBand riskBand;

    @Column(length = 20)
    private String decision;

    @Column(length = 2000)
    private String explanation;

    @Column(nullable = false, length = 150)
    private String createdBy;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected LoanPrediction() {
        // for JPA
    }

    public LoanPrediction(int age, long annualIncome, long loanAmount, int loanTermMonths, int creditScore,
                          double debtToIncome, int employmentYears, int numOpenLoans, int pastDelinquencies,
                          double defaultProbability, RiskBand riskBand, String explanation, String createdBy) {
        this.age = age;
        this.annualIncome = annualIncome;
        this.loanAmount = loanAmount;
        this.loanTermMonths = loanTermMonths;
        this.creditScore = creditScore;
        this.debtToIncome = debtToIncome;
        this.employmentYears = employmentYears;
        this.numOpenLoans = numOpenLoans;
        this.pastDelinquencies = pastDelinquencies;
        this.defaultProbability = defaultProbability;
        this.riskBand = riskBand;
        this.decision = riskBand.decision();
        this.explanation = explanation;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public int getAge() {
        return age;
    }

    public long getAnnualIncome() {
        return annualIncome;
    }

    public long getLoanAmount() {
        return loanAmount;
    }

    public int getLoanTermMonths() {
        return loanTermMonths;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public double getDebtToIncome() {
        return debtToIncome;
    }

    public int getEmploymentYears() {
        return employmentYears;
    }

    public int getNumOpenLoans() {
        return numOpenLoans;
    }

    public int getPastDelinquencies() {
        return pastDelinquencies;
    }

    public double getDefaultProbability() {
        return defaultProbability;
    }

    public RiskBand getRiskBand() {
        return riskBand;
    }

    public String getDecision() {
        return decision;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
