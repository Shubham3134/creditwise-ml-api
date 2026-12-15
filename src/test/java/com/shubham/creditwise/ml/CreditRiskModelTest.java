package com.shubham.creditwise.ml;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Trains the real model on the bundled dataset and checks quality and explanations. */
class CreditRiskModelTest {

    // Column order: age, annual_income, loan_amount, loan_term_months, credit_score,
    //               debt_to_income, employment_years, num_open_loans, past_delinquencies
    private static final double[] RISKY = {25, 300_000, 400_000, 60, 560, 0.55, 1, 4, 3};
    private static final double[] SAFE = {40, 1_500_000, 200_000, 24, 820, 0.12, 15, 1, 0};

    private static Dataset data;
    private static CreditRiskModel model;

    @BeforeAll
    static void train() throws Exception {
        try (InputStream in = CreditRiskModelTest.class.getResourceAsStream("/data/credit_data.csv")) {
            data = Dataset.fromCsv(in, "default");
        }
        model = CreditRiskModel.train(data, 42);
    }

    @Test
    void loadsAllRowsAndFeatures() {
        assertThat(data.size()).isEqualTo(10_000);
        assertThat(data.featureNames()).hasSize(9).contains("credit_score", "debt_to_income");
        assertThat(model.trainSize()).isEqualTo(8_000);
        assertThat(model.testSize()).isEqualTo(2_000);
    }

    @Test
    void stratifiedSplitKeepsClassBalance() {
        Dataset[] parts = data.stratifiedSplit(0.2, 7);
        assertThat(parts[0].positiveRate()).isCloseTo(data.positiveRate(), org.assertj.core.data.Offset.offset(0.01));
        assertThat(parts[1].positiveRate()).isCloseTo(data.positiveRate(), org.assertj.core.data.Offset.offset(0.01));
    }

    @Test
    void modelBeatsRandomGuessingOnHeldOutData() {
        ClassificationMetrics m = model.testMetrics();
        assertThat(m.rocAuc()).isGreaterThan(0.80);
        assertThat(m.recall()).isGreaterThan(0.60);
        assertThat(m.f1()).isGreaterThan(0.60);
    }

    @Test
    void riskyApplicantScoresHigherThanSafeApplicant() {
        double risky = model.predictProbability(RISKY);
        double safe = model.predictProbability(SAFE);

        assertThat(risky).isGreaterThan(safe);
        assertThat(model.isHighRisk(risky)).isTrue();
        assertThat(model.isHighRisk(safe)).isFalse();
    }

    @Test
    void learnedWeightsHaveExpectedSigns() {
        List<String> names = List.of(model.featureNames());
        double[] w = model.weights();
        assertThat(w[names.indexOf("credit_score")]).isNegative();       // higher score -> safer
        assertThat(w[names.indexOf("debt_to_income")]).isPositive();     // more debt -> riskier
        assertThat(w[names.indexOf("past_delinquencies")]).isPositive(); // missed payments -> riskier
    }

    @Test
    void explanationIsSortedByImpactAndPointsAtCreditScore() {
        List<FeatureContribution> factors = model.explain(RISKY);

        assertThat(factors).hasSize(9);
        for (int i = 1; i < factors.size(); i++) {
            assertThat(Math.abs(factors.get(i - 1).contribution()))
                    .isGreaterThanOrEqualTo(Math.abs(factors.get(i).contribution()));
        }
        assertThat(factors.get(0).feature()).isEqualTo("credit_score");
        assertThat(factors.get(0).direction()).isEqualTo("increases risk");
    }
}
