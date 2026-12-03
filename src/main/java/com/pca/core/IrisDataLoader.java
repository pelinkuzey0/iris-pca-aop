package com.pca.core;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Iris veri setini resources klasorundeki CSV dosyasindan yukler. */
public class IrisDataLoader {

    public IrisData loadIris(String resourcePath) throws IOException {
        try (InputStream in = IrisDataLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new FileNotFoundException("Veri seti bulunamadi: " + resourcePath);
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String header = br.readLine();
            String[] cols = header.split(",");
            String[] featureNames = Arrays.copyOf(cols, cols.length - 1);

            List<double[]> rows = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split(",");
                double[] row = new double[p.length - 1];
                for (int i = 0; i < row.length; i++) {
                    row[i] = Double.parseDouble(p[i].trim());
                }
                rows.add(row);
                labels.add(p[p.length - 1].trim());
            }
            return new IrisData(featureNames, rows.toArray(new double[0][]), labels.toArray(new String[0]));
        }
    }
}
