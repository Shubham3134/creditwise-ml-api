package com.shubham.creditwise.ml;

/**
 * Z-score normalisation: (x - mean) / standard deviation, learned on the training data only.
 */
public final class StandardScaler {

    private double[] mean;
    private double[] std;

    public StandardScaler fit(double[][] x) {
        int n = x.length;
        int d = x[0].length;
        mean = new double[d];
        std = new double[d];
        for (double[] row : x) {
            for (int j = 0; j < d; j++) {
                mean[j] += row[j];
            }
        }
        for (int j = 0; j < d; j++) {
            mean[j] /= n;
        }
        for (double[] row : x) {
            for (int j = 0; j < d; j++) {
                double diff = row[j] - mean[j];
                std[j] += diff * diff;
            }
        }
        for (int j = 0; j < d; j++) {
            std[j] = Math.sqrt(std[j] / n);
            if (std[j] == 0) {
                std[j] = 1; // constant column: avoid division by zero
            }
        }
        return this;
    }

    public double[] transform(double[] row) {
        if (mean == null) {
            throw new IllegalStateException("StandardScaler must be fitted before transform");
        }
        if (row.length != mean.length) {
            throw new IllegalArgumentException("Expected " + mean.length + " features but got " + row.length);
        }
        double[] out = new double[row.length];
        for (int j = 0; j < row.length; j++) {
            out[j] = (row[j] - mean[j]) / std[j];
        }
        return out;
    }

    public double[][] transform(double[][] x) {
        double[][] out = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            out[i] = transform(x[i]);
        }
        return out;
    }
}
