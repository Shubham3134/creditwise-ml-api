package com.shubham.creditwise.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

/** Loan applicant details sent for a risk prediction. Amounts are in INR. */
public record LoanApplicationRequest(
        @NotNull @Min(18) @Max(75) Integer age,
        @NotNull @Min(50_000) @Max(100_000_000) Long annualIncome,
        @NotNull @Min(10_000) @Max(100_000_000) Long loanAmount,
        @NotNull @Min(6) @Max(360) Integer loanTermMonths,
        @NotNull @Min(300) @Max(900) Integer creditScore,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double debtToIncome,
        @NotNull @Min(0) @Max(50) Integer employmentYears,
        @NotNull @Min(0) @Max(30) Integer numOpenLoans,
        @NotNull @Min(0) @Max(30) Integer pastDelinquencies
) {

    /** Feature values keyed by the column names used in the training CSV. */
    public Map<String, Double> toFeatureMap() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("age", age.doubleValue());
        m.put("annual_income", annualIncome.doubleValue());
        m.put("loan_amount", loanAmount.doubleValue());
        m.put("loan_term_months", loanTermMonths.doubleValue());
        m.put("credit_score", creditScore.doubleValue());
        m.put("debt_to_income", debtToIncome);
        m.put("employment_years", employmentYears.doubleValue());
        m.put("num_open_loans", numOpenLoans.doubleValue());
        m.put("past_delinquencies", pastDelinquencies.doubleValue());
        return m;
    }
}
