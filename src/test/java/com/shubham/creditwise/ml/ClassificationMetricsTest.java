package com.shubham.creditwise.ml;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class ClassificationMetricsTest {

    @Test
    void computesConfusionMatrixAndScores() {
        int[] y = {1, 1, 1, 0, 0, 0, 0, 0};
        double[] p = {0.9, 0.8, 0.3, 0.6, 0.2, 0.1, 0.1, 0.05};

        ClassificationMetrics m = ClassificationMetrics.evaluate(y, p, 0.5);

        assertThat(m.truePositives()).isEqualTo(2);
        assertThat(m.falseNegatives()).isEqualTo(1);
        assertThat(m.falsePositives()).isEqualTo(1);
        assertThat(m.trueNegatives()).isEqualTo(4);
        assertThat(m.accuracy()).isCloseTo(0.75, offset(1e-9));
        assertThat(m.precision()).isCloseTo(0.667, offset(1e-9));
        assertThat(m.recall()).isCloseTo(0.667, offset(1e-9));
    }

    @Test
    void rocAucIsOneForPerfectRankingAndHalfForTies() {
        assertThat(ClassificationMetrics.rocAuc(new int[]{0, 0, 1, 1}, new double[]{0.1, 0.2, 0.8, 0.9})).isEqualTo(1.0);
        assertThat(ClassificationMetrics.rocAuc(new int[]{0, 1, 0, 1}, new double[]{0.5, 0.5, 0.5, 0.5})).isEqualTo(0.5);
    }

    @Test
    void logisticRegressionSeparatesSimpleData() {
        double[][] x = {{-2}, {-1.5}, {-1}, {1}, {1.5}, {2}};
        int[] y = {0, 0, 0, 1, 1, 1};

        LogisticRegression lr = new LogisticRegression(0.5, 500, 0.0).fit(x, y);

        assertThat(lr.predictProbability(new double[]{-2})).isLessThan(0.1);
        assertThat(lr.predictProbability(new double[]{2})).isGreaterThan(0.9);
        assertThat(lr.weights()[0]).isPositive();
    }

    @Test
    void sigmoidIsNumericallyStable() {
        assertThat(LogisticRegression.sigmoid(1000)).isEqualTo(1.0);
        assertThat(LogisticRegression.sigmoid(-1000)).isEqualTo(0.0);
        assertThat(LogisticRegression.sigmoid(0)).isEqualTo(0.5);
    }
}
