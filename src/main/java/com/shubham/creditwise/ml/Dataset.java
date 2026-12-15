package com.shubham.creditwise.ml;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A numeric tabular dataset: a feature matrix X, a binary label vector y and the feature names.
 */
public final class Dataset {

    private final String[] featureNames;
    private final double[][] features;
    private final int[] labels;

    public Dataset(String[] featureNames, double[][] features, int[] labels) {
        if (features.length != labels.length) {
            throw new IllegalArgumentException("features and labels must have the same number of rows");
        }
        this.featureNames = featureNames.clone();
        this.features = features;
        this.labels = labels;
    }

    /**
     * Reads a CSV file with a header row. Every column except {@code labelColumn} is a numeric feature.
     */
    public static Dataset fromCsv(InputStream in, String labelColumn) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("CSV file is empty");
            }
            String[] columns = header.trim().split(",");
            int labelIndex = Arrays.asList(columns).indexOf(labelColumn);
            if (labelIndex < 0) {
                throw new IOException("Label column '" + labelColumn + "' not found in header");
            }

            String[] names = new String[columns.length - 1];
            for (int c = 0, f = 0; c < columns.length; c++) {
                if (c != labelIndex) {
                    names[f++] = columns[c];
                }
            }

            List<double[]> rows = new ArrayList<>();
            List<Integer> ys = new ArrayList<>();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] cells = line.split(",");
                if (cells.length != columns.length) {
                    throw new IOException("Line " + lineNumber + " has " + cells.length + " values, expected " + columns.length);
                }
                double[] row = new double[names.length];
                for (int c = 0, f = 0; c < cells.length; c++) {
                    if (c == labelIndex) {
                        ys.add(Integer.parseInt(cells[c].trim()));
                    } else {
                        row[f++] = Double.parseDouble(cells[c].trim());
                    }
                }
                rows.add(row);
            }

            int[] y = ys.stream().mapToInt(Integer::intValue).toArray();
            return new Dataset(names, rows.toArray(new double[0][]), y);
        }
    }

    /**
     * Stratified train/test split: keeps the same share of positive labels in both parts.
     *
     * @return element 0 = train set, element 1 = test set
     */
    public Dataset[] stratifiedSplit(double testRatio, long seed) {
        List<Integer> positives = new ArrayList<>();
        List<Integer> negatives = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            (labels[i] == 1 ? positives : negatives).add(i);
        }
        Random random = new Random(seed);
        Collections.shuffle(positives, random);
        Collections.shuffle(negatives, random);

        int testPos = (int) Math.round(positives.size() * testRatio);
        int testNeg = (int) Math.round(negatives.size() * testRatio);

        List<Integer> test = new ArrayList<>(positives.subList(0, testPos));
        test.addAll(negatives.subList(0, testNeg));
        List<Integer> train = new ArrayList<>(positives.subList(testPos, positives.size()));
        train.addAll(negatives.subList(testNeg, negatives.size()));
        Collections.shuffle(train, random);

        return new Dataset[]{subset(train), subset(test)};
    }

    private Dataset subset(List<Integer> indices) {
        double[][] x = new double[indices.size()][];
        int[] y = new int[indices.size()];
        for (int i = 0; i < indices.size(); i++) {
            x[i] = features[indices.get(i)];
            y[i] = labels[indices.get(i)];
        }
        return new Dataset(featureNames, x, y);
    }

    public String[] featureNames() {
        return featureNames.clone();
    }

    public double[][] features() {
        return features;
    }

    public int[] labels() {
        return labels;
    }

    public int size() {
        return labels.length;
    }

    public double positiveRate() {
        return Arrays.stream(labels).average().orElse(0);
    }
}
