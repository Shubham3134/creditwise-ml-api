package com.shubham.creditwise.ml;

/**
 * Binary logistic regression trained with full-batch gradient descent and L2 regularisation.
 *
 * <p>p(default | x) = sigmoid(w . x + b). The loss is binary cross-entropy plus (lambda / 2) * ||w||^2.
 * Written from scratch (no ML library) so every step of training is visible.</p>
 */
public final class LogisticRegression {

    private final double learningRate;
    private final int epochs;
    private final double l2;

    private double[] weights;
    private double bias;
    private double finalLoss = Double.NaN;

    public LogisticRegression(double learningRate, int epochs, double l2) {
        if (learningRate <= 0 || epochs <= 0 || l2 < 0) {
            throw new IllegalArgumentException("learningRate and epochs must be positive, l2 must be >= 0");
        }
        this.learningRate = learningRate;
        this.epochs = epochs;
        this.l2 = l2;
    }

    /** Trains on standardised features x and 0/1 labels y. */
    public LogisticRegression fit(double[][] x, int[] y) {
        int n = x.length;
        int d = x[0].length;
        weights = new double[d];
        bias = 0;

        for (int epoch = 0; epoch < epochs; epoch++) {
            double[] gradW = new double[d];
            double gradB = 0;
            double loss = 0;

            for (int i = 0; i < n; i++) {
                double p = sigmoid(dot(weights, x[i]) + bias);
                double error = p - y[i];
                for (int j = 0; j < d; j++) {
                    gradW[j] += error * x[i][j];
                }
                gradB += error;
                loss += -(y[i] * Math.log(p + 1e-12) + (1 - y[i]) * Math.log(1 - p + 1e-12));
            }

            double penalty = 0;
            for (int j = 0; j < d; j++) {
                gradW[j] = gradW[j] / n + l2 * weights[j];
                weights[j] -= learningRate * gradW[j];
                penalty += weights[j] * weights[j];
            }
            bias -= learningRate * gradB / n;
            finalLoss = loss / n + 0.5 * l2 * penalty;
        }
        return this;
    }

    /** Probability of the positive class (default) for one standardised row. */
    public double predictProbability(double[] row) {
        if (weights == null) {
            throw new IllegalStateException("Model is not trained");
        }
        return sigmoid(dot(weights, row) + bias);
    }

    public double[] predictProbabilities(double[][] x) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = predictProbability(x[i]);
        }
        return out;
    }

    public double[] weights() {
        return weights.clone();
    }

    public double bias() {
        return bias;
    }

    /** Training loss (cross-entropy + L2) after the last epoch. */
    public double finalLoss() {
        return finalLoss;
    }

    static double sigmoid(double z) {
        if (z >= 0) {
            return 1.0 / (1.0 + Math.exp(-z));
        }
        double e = Math.exp(z); // numerically stable for large negative z
        return e / (1.0 + e);
    }

    private static double dot(double[] a, double[] b) {
        double sum = 0;
        for (int j = 0; j < a.length; j++) {
            sum += a[j] * b[j];
        }
        return sum;
    }
}
