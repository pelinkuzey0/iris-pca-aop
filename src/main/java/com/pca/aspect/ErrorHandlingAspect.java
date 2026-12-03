package com.pca.aspect;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.logging.Logger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;

/** Metotlarda olusan hatalari yakalar, loglar ve hata sayacini arttirir (hata yonetimi). */
@Aspect
public class ErrorHandlingAspect {

    private static final Logger LOG = AppLogger.get();
    // Ic ice metotlarda ayni hatanin tekrar tekrar loglanmasini onler
    private static final Set<Throwable> HANDLED = Collections.newSetFromMap(new IdentityHashMap<>());

    @AfterThrowing(pointcut = "execution(public * com.pca.core..*.*(..))", throwing = "ex")
    public void handle(JoinPoint jp, Throwable ex) {
        String name = jp.getSignature().getDeclaringType().getSimpleName()
                + "." + jp.getSignature().getName();
        MetricsCollector.recordError(name);
        if (HANDLED.add(ex)) {
            LOG.severe("[HATA] " + name + " -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }
}
