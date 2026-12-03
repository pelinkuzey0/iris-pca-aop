package com.pca.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** Veri setinin hangi verileri kapsadigini ozetler. */
public class DatasetInfo {

    public String describe(IrisData data) {
        StringBuilder sb = new StringBuilder();
        int n = data.features().length;
        int d = data.featureNames().length;
        sb.append("Ornek sayisi   : ").append(n).append('\n');
        sb.append("Ozellik sayisi : ").append(d).append('\n');

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String l : data.labels()) {
            counts.merge(l, 1, Integer::sum);
        }
        sb.append("Siniflar       : ").append(counts).append('\n');
        sb.append(String.format("%-14s %8s %8s %8s%n", "Ozellik", "Min", "Max", "Ortalama"));
        for (int j = 0; j < d; j++) {
            double min = Double.MAX_VALUE, max = -Double.MAX_VALUE, sum = 0;
            for (double[] row : data.features()) {
                min = Math.min(min, row[j]);
                max = Math.max(max, row[j]);
                sum += row[j];
            }
            sb.append(String.format("%-14s %8.2f %8.2f %8.2f%n", data.featureNames()[j], min, max, sum / n));
        }
        return sb.toString();
    }
}
