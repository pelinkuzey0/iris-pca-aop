package com.pca.core;

import java.util.Arrays;

/** Temel Bilesenler Analizi (PCA) - kutuphane kullanmadan elle yazilmis gerceklestirim. */
public class PCA {

    /** Kovaryans matrisi (veri zaten ortalamasi 0 olacak sekilde standartlastirilmis olmalidir). */
    public double[][] computeCovarianceMatrix(double[][] data) {
        int n = data.length, d = data[0].length;
        double[][] cov = new double[d][d];
        for (int a = 0; a < d; a++) {
            for (int b = a; b < d; b++) {
                double s = 0;
                for (int i = 0; i < n; i++) {
                    s += data[i][a] * data[i][b];
                }
                cov[a][b] = s / (n - 1);
                cov[b][a] = cov[a][b];
            }
        }
        return cov;
    }

    /** Simetrik matris icin Jacobi yontemiyle ozdeger / ozvektor hesabi. */
    public EigenResult computeEigenDecomposition(double[][] covariance) {
        int n = covariance.length;
        double[][] a = new double[n][];
        for (int i = 0; i < n; i++) {
            a[i] = covariance[i].clone();
        }
        double[][] v = new double[n][n];
        for (int i = 0; i < n; i++) {
            v[i][i] = 1.0;
        }

        for (int sweep = 0; sweep < 100; sweep++) {
            double off = 0;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    off += a[i][j] * a[i][j];
                }
            }
            if (off < 1e-20) {
                break;
            }
            for (int p = 0; p < n - 1; p++) {
                for (int q = p + 1; q < n; q++) {
                    if (Math.abs(a[p][q]) < 1e-18) {
                        continue;
                    }
                    double theta = (a[q][q] - a[p][p]) / (2.0 * a[p][q]);
                    double t = (theta == 0) ? 1.0
                            : Math.signum(theta) / (Math.abs(theta) + Math.sqrt(theta * theta + 1.0));
                    double c = 1.0 / Math.sqrt(t * t + 1.0);
                    double s = t * c;
                    for (int k = 0; k < n; k++) {
                        double akp = a[k][p], akq = a[k][q];
                        a[k][p] = c * akp - s * akq;
                        a[k][q] = s * akp + c * akq;
                    }
                    for (int k = 0; k < n; k++) {
                        double apk = a[p][k], aqk = a[q][k];
                        a[p][k] = c * apk - s * aqk;
                        a[q][k] = s * apk + c * aqk;
                    }
                    for (int k = 0; k < n; k++) {
                        double vkp = v[k][p], vkq = v[k][q];
                        v[k][p] = c * vkp - s * vkq;
                        v[k][q] = s * vkp + c * vkq;
                    }
                }
            }
        }

        // Ozdegerleri buyukten kucuge sirala
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) {
            idx[i] = i;
        }
        final double[][] fa = a;
        Arrays.sort(idx, (x, y) -> Double.compare(fa[y][y], fa[x][x]));

        double[] values = new double[n];
        double[][] vectors = new double[n][n];
        for (int r = 0; r < n; r++) {
            int col = idx[r];
            values[r] = a[col][col];
            for (int k = 0; k < n; k++) {
                vectors[r][k] = v[k][col];
            }
            // Isaret belirsizligini gider: en buyuk mutlak degerli eleman pozitif olsun
            int maxK = 0;
            for (int k = 1; k < n; k++) {
                if (Math.abs(vectors[r][k]) > Math.abs(vectors[r][maxK])) {
                    maxK = k;
                }
            }
            if (vectors[r][maxK] < 0) {
                for (int k = 0; k < n; k++) {
                    vectors[r][k] = -vectors[r][k];
                }
            }
        }
        return new EigenResult(values, vectors);
    }

    /** Aciklanan varyans orani = ozdeger / ozdegerlerin toplami. */
    public double[] computeExplainedVarianceRatio(double[] eigenvalues) {
        double total = 0;
        for (double e : eigenvalues) {
            total += e;
        }
        double[] ratio = new double[eigenvalues.length];
        for (int i = 0; i < ratio.length; i++) {
            ratio[i] = eigenvalues[i] / total;
        }
        return ratio;
    }

    /** Veriyi ilk k bilesene izdusurur (n x d  ->  n x k). */
    public double[][] project(double[][] data, double[][] components, int k) {
        int n = data.length, d = data[0].length;
        double[][] out = new double[n][k];
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < k; c++) {
                double s = 0;
                for (int j = 0; j < d; j++) {
                    s += data[i][j] * components[c][j];
                }
                out[i][c] = s;
            }
        }
        return out;
    }
}
