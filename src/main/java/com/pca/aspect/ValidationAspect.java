package com.pca.aspect;

import com.pca.core.IrisData;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

/** Veri dogrulama kontrolleri: null, bos, duzensiz (ragged) ve NaN/Infinity degerler. */
@Aspect
public class ValidationAspect {

    /** Metot cagrilmadan once double[][] tipindeki tum parametreleri kontrol eder. */
    @Before("execution(public * com.pca.core..*.*(..))")
    public void validateArguments(JoinPoint jp) {
        for (Object arg : jp.getArgs()) {
            if (arg instanceof double[][] matrix) {
                checkMatrix(matrix, jp.getSignature().getName());
            }
        }
    }

    /** Veri yukleyici geri dondugunde IrisData tutarliligini kontrol eder. */
    @AfterReturning(pointcut = "execution(public com.pca.core.IrisData com.pca.core..*.*(..))",
            returning = "data")
    public void validateLoadedData(IrisData data) {
        if (data == null || data.features().length == 0) {
            throw new IllegalStateException("Yuklenen veri seti bos.");
        }
        if (data.features().length != data.labels().length) {
            throw new IllegalStateException("Ornek sayisi ile etiket sayisi uyusmuyor.");
        }
        checkMatrix(data.features(), "loadIris");
    }

    private void checkMatrix(double[][] m, String method) {
        if (m == null) {
            throw new IllegalArgumentException(method + ": matris null olamaz.");
        }
        if (m.length == 0) {
            throw new IllegalArgumentException(method + ": matris bos olamaz.");
        }
        int cols = m[0].length;
        for (int i = 0; i < m.length; i++) {
            if (m[i] == null || m[i].length != cols) {
                throw new IllegalArgumentException(method + ": " + i + ". satirin uzunlugu hatali.");
            }
            for (int j = 0; j < cols; j++) {
                if (Double.isNaN(m[i][j]) || Double.isInfinite(m[i][j])) {
                    throw new IllegalArgumentException(
                            method + ": gecersiz sayi (NaN/Infinity) -> satir " + i + ", sutun " + j);
                }
            }
        }
    }
}
