package com.shubham.creditwise.ml;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Trained credit-risk pipeline: StandardScaler -> LogisticRegression -> tuned decision threshold.
 *
 * <p>Explanations: for a linear model with standardised inputs, weight_j * z_j is each feature's exact
 * additive contribution to the log-odds relative to an average applicant. This equals the SHAP value of
 * a linear model with independent features, so every prediction comes with a faithful explanation.</p>
 */
public final class CreditRiskModel {

    private final String[] featureNames;
    private final StandardScaler scaler;
    private final LogisticRegression classifier;
    private final double threshold;
    private final ClassificationMetrics testMetrics;
    private final int trainSize;
    private final int testSize;

    public CreditRiskModel(String[] featureNames, StandardScaler scaler, LogisticRegression classifier,
                           double threshold, ClassificationMetrics testMetrics, int trainSize, int testSize) {
        this.featureNames = featureNames.clone();
        this.scaler = scaler;
        this.classifier = classifier;
        this.threshold = threshold;
        this.testMetrics = testMetrics;
        this.trainSize = trainSize;
        this.testSize = testSize;
    }

    /** Trains the whole pipeline with an 80/20 stratified split and reports test-set metrics. */
    public static CreditRiskModel train(Dataset data, long seed) {
        Dataset[] parts = data.stratifiedSplit(0.2, seed);
        Dataset train = parts[0];
        Dataset test = parts[1];

        StandardScaler scaler = new StandardScaler().fit(train.features());
        double[][] xTrain = scaler.transform(train.features());
        LogisticRegression lr = new LogisticRegression(0.5, 800, 0.001).fit(xTrain, train.labels());

        // Pick the threshold that maximises F1 on the training data (never on the test set).
        double threshold = tuneThreshold(train.labels(), lr.predictProbabilities(xTrain));

        double[] testProba = lr.predictProbabilities(scaler.transform(test.features()));
        ClassificationMetrics metrics = ClassificationMetrics.evaluate(test.labels(), testProba, threshold);

        return new CreditRiskModel(data.featureNames(), scaler, lr, threshold, metrics, train.size(), test.size());
    }

    static double tuneThreshold(int[] labels, double[] probabilities) {
        double best = 0.5;
        double bestF1 = -1;
        for (double t = 0.10; t <= 0.90001; t += 0.01) {
            double f1 = ClassificationMetrics.evaluate(labels, probabilities, t).f1();
            if (f1 > bestF1) {
                bestF1 = f1;
                best = t;
            }
        }
        return Math.round(best * 100) / 100.0;
    }

    /** Probability of default for one applicant (raw, unscaled feature values in {@link #featureNames()} order). */
    public double predictProbability(double[] rawFeatures) {
        return classifier.predictProbability(scaler.transform(rawFeatures));
    }

    public boolean isHighRisk(double probability) {
        return probability >= threshold;
    }

    /** Per-feature contributions, largest effect first. */
    public List<FeatureContribution> explain(double[] rawFeatures) {
        double[] z = scaler.transform(rawFeatures);
        double[] w = classifier.weights();
        List<FeatureContribution> out = new ArrayList<>();
        for (int j = 0; j < w.length; j++) {
            out.add(new FeatureContribution(featureNames[j], rawFeatures[j], Math.round(w[j] * z[j] * 1000) / 1000.0));
        }
        out.sort(Comparator.comparingDouble((FeatureContribution c) -> Math.abs(c.contribution())).reversed());
        return out;
    }

    public String[] featureNames() {
        return featureNames.clone();
    }

    public double threshold() {
        return threshold;
    }

    public ClassificationMetrics testMetrics() {
        return testMetrics;
    }

    public double[] weights() {
        return classifier.weights();
    }

    public int trainSize() {
        return trainSize;
    }

    public int testSize() {
        return testSize;
    }
}
