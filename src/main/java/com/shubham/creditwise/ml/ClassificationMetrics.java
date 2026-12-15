package com.shubham.creditwise.ml;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Standard binary-classification metrics.
 *
 * @param accuracy  (TP + TN) / all
 * @param precision TP / (TP + FP): of the applicants flagged risky, how many really defaulted
 * @param recall    TP / (TP + FN): of the applicants who defaulted, how many were flagged
 * @param f1        harmonic mean of precision and recall
 * @param rocAuc    probability that a random defaulter is scored higher than a random non-defaulter
 */
public record ClassificationMetrics(double accuracy, double precision, double recall, double f1, double rocAuc,
                                    int truePositives, int falsePositives, int trueNegatives, int falseNegatives) {

    public static ClassificationMetrics evaluate(int[] labels, double[] probabilities, double threshold) {
        int tp = 0, fp = 0, tn = 0, fn = 0;
        for (int i = 0; i < labels.length; i++) {
            boolean predicted = probabilities[i] >= threshold;
            if (predicted && labels[i] == 1) tp++;
            else if (predicted) fp++;
            else if (labels[i] == 1) fn++;
            else tn++;
        }
        double accuracy = (double) (tp + tn) / labels.length;
        double precision = tp + fp == 0 ? 0 : (double) tp / (tp + fp);
        double recall = tp + fn == 0 ? 0 : (double) tp / (tp + fn);
        double f1 = precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall);
        return new ClassificationMetrics(round(accuracy), round(precision), round(recall), round(f1),
                round(rocAuc(labels, probabilities)), tp, fp, tn, fn);
    }

    /**
     * ROC-AUC with the rank-sum (Mann-Whitney U) formula; tied scores get their average rank.
     */
    public static double rocAuc(int[] labels, double[] scores) {
        int n = labels.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingDouble(i -> scores[i]));

        double[] ranks = new double[n];
        int i = 0;
        while (i < n) {
            int j = i;
            while (j + 1 < n && scores[order[j + 1]] == scores[order[i]]) j++;
            double averageRank = (i + j) / 2.0 + 1; // ranks start at 1
            for (int k = i; k <= j; k++) ranks[order[k]] = averageRank;
            i = j + 1;
        }

        long positives = Arrays.stream(labels).filter(l -> l == 1).count();
        long negatives = n - positives;
        if (positives == 0 || negatives == 0) {
            return Double.NaN;
        }
        double rankSum = 0;
        for (int k = 0; k < n; k++) {
            if (labels[k] == 1) rankSum += ranks[k];
        }
        return (rankSum - positives * (positives + 1) / 2.0) / ((double) positives * negatives);
    }

    private static double round(double v) {
        return Double.isNaN(v) ? v : Math.round(v * 1000) / 1000.0;
    }
}
