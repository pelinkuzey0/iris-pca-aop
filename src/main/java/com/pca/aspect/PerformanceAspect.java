package com.pca.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/** Metot cagrilarinin suresini ve yaklasik bellek kullanimini olcer. */
@Aspect
public class PerformanceAspect {

    @Around("execution(public * com.pca.core..*.*(..))")
    public Object measure(ProceedingJoinPoint pjp) throws Throwable {
        String name = pjp.getSignature().getDeclaringType().getSimpleName()
                + "." + pjp.getSignature().getName();
        Runtime rt = Runtime.getRuntime();
        long memBefore = rt.totalMemory() - rt.freeMemory();
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long elapsed = System.nanoTime() - start;
            long memAfter = rt.totalMemory() - rt.freeMemory();
            MetricsCollector.record(name, elapsed, memAfter - memBefore);
        }
    }
}
