package com.pca.core;

/**
 * Ozdeger ayristirmasinin sonucu.
 * eigenvalues  : buyukten kucuge siralanmis ozdegerler
 * eigenvectors : eigenvectors[i] = i. ozdegere ait ozvektor (bilesen)
 */
public record EigenResult(double[] eigenvalues, double[][] eigenvectors) {
}
