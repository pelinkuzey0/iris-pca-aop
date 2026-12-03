package com.pca.aspect;

import java.util.logging.Logger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.DeclarePrecedence;

/**
 * Islem adimlarini loglar. En dis katmandir (en yuksek oncelik),
 * boylece her metodun baslangici ve bitisi sirayla yazilir.
 */
@Aspect
@DeclarePrecedence("com.pca.aspect.LoggingAspect, com.pca.aspect.ErrorHandlingAspect, "
        + "com.pca.aspect.ValidationAspect, com.pca.aspect.PerformanceAspect")
public class LoggingAspect {

    private static final Logger LOG = AppLogger.get();

    @Before("execution(public * com.pca.core..*.*(..))")
    public void logEntry(JoinPoint jp) {
        LOG.info("[BASLA] " + name(jp) + AppLogger.describeArgs(jp.getArgs()));
    }

    @AfterReturning(pointcut = "execution(public * com.pca.core..*.*(..))", returning = "result")
    public void logExit(JoinPoint jp, Object result) {
        LOG.info("[BITTI] " + name(jp) + " -> " + AppLogger.describe(result));
    }

    private String name(JoinPoint jp) {
        return jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
    }
}
