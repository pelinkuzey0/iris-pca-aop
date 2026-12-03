package com.pca;

import com.pca.aspect.AppLogger;
import com.pca.aspect.MetricsCollector;
import com.pca.core.DataPreprocessor;
import com.pca.core.DatasetInfo;
import com.pca.core.EigenResult;
import com.pca.core.IrisData;
import com.pca.core.IrisDataLoader;
import com.pca.core.PCA;
import com.pca.core.ResultVisualizer;
import java.util.Arrays;
import java.util.logging.Logger;

/** Iris veri seti uzerinde PCA - AspectJ ile izleme, loglama ve performans analizi. */
public class Main {

    private static final Logger LOG = AppLogger.get();

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            // 1) Veri yukleme
            IrisDataLoader loader = new IrisDataLoader();
            IrisData iris = loader.loadIris("/iris.csv");

            // 2) Veri setinin kapsami
            System.out.println("=== VERI SETI OZETI ===");
            System.out.println(new DatasetInfo().describe(iris));

            // 3) On isleme
            DataPreprocessor prep = new DataPreprocessor();
            double[][] scaled = prep.standardize(iris.features());

            // 4) PCA
            PCA pca = new PCA();
            double[][] cov = pca.computeCovarianceMatrix(scaled);
            EigenResult eig = pca.computeEigenDecomposition(cov);
            double[] ratio = pca.computeExplainedVarianceRatio(eig.eigenvalues());
            double[][] projected = pca.project(scaled, eig.eigenvectors(), 2);

            System.out.println("=== PCA SONUCLARI ===");
            System.out.println("Ozdegerler            : " + fmt(eig.eigenvalues()));
            System.out.println("Aciklanan varyans orani: " + fmt(ratio));
            for (int i = 0; i < 2; i++) {
                System.out.println("PC" + (i + 1) + " bileseni          : " + fmt(eig.eigenvectors()[i]));
            }

            // 5) Gorsellestirme
            ResultVisualizer viz = new ResultVisualizer();
            viz.saveScatterPlot(projected, iris.labels(), ratio, "output/pca_scatter.png");
            viz.saveVarianceBarChart(ratio, "output/explained_variance.png");
            viz.saveProjectionCsv(projected, iris.labels(), "output/pca_projection.csv");
            System.out.println("Grafikler output/ klasorune kaydedildi.");

            // 6) Hata yonetimi gosterimi: gecersiz (NaN iceren) veri
            double[][] bad = {{1.0, 2.0}, {Double.NaN, 4.0}};
            try {
                prep.standardize(bad);
            } catch (IllegalArgumentException e) {
                System.out.println("Beklenen hata yakalandi: " + e.getMessage());
            }
        } catch (Exception e) {
            LOG.severe("Program hatayla sonlandi: " + e);
        } finally {
            // 7) Performans raporu
            System.out.println("\n=== PERFORMANS RAPORU ===");
            System.out.println(MetricsCollector.report());
            try {
                MetricsCollector.saveCsv("output/performance_report.csv");
            } catch (Exception e) {
                LOG.warning("Performans raporu yazilamadi: " + e.getMessage());
            }
        }
    }

    private static String fmt(double[] a) {
        return Arrays.toString(Arrays.stream(a).map(v -> Math.round(v * 10000) / 10000.0).toArray());
    }
}
