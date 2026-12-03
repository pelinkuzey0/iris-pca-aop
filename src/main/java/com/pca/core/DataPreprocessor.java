package com.pca.core;

/** On isleme: standartlastirma (ortalama 0, standart sapma 1). */
public class DataPreprocessor {

    public double[] computeMeans(double[][] data) {
        int n = data.length, d = data[0].length;
        double[] means = new double[d];
        for (double[] row : data) {
            for (int j = 0; j < d; j++) {
                means[j] += row[j];
            }
        }
        for (int j = 0; j < d; j++) {
            means[j] /= n;
        }
        return means;
    }

    public double[] computeStdDevs(double[][] data, double[] means) {
        int n = data.length, d = data[0].length;
        double[] std = new double[d];
        for (double[] row : data) {
            for (int j = 0; j < d; j++) {
                double diff = row[j] - means[j];
                std[j] += diff * diff;
            }
        }
        for (int j = 0; j < d; j++) {
            std[j] = Math.sqrt(std[j] / (n - 1));
        }
        return std;
    }

    public double[][] standardize(double[][] data) {
        double[] means = computeMeans(data);
        double[] std = computeStdDevs(data, means);
        int n = data.length, d = data[0].length;
        double[][] result = new double[n][d];
        for (int j = 0; j < d; j++) {
            if (std[j] == 0) {
                throw new IllegalStateException("Sabit sutun bulundu, standartlastirma yapilamaz: sutun " + j);
            }
            for (int i = 0; i < n; i++) {
                result[i][j] = (data[i][j] - means[j]) / std[j];
            }
        }
        return result;
    }
}
