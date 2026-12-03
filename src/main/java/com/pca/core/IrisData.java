package com.pca.core;

/**
 * Iris veri setini tutan basit veri sinifi (record).
 * featureNames : ozellik adlari (4 adet)
 * features     : 150 x 4 sayisal veri matrisi
 * labels       : her ornegin tur adi (setosa, versicolor, virginica)
 */
public record IrisData(String[] featureNames, double[][] features, String[] labels) {
}
