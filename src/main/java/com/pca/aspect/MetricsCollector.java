package com.pca.aspect;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Performans ve hata metriklerini toplar, rapor olarak yazdirir / CSV'ye kaydeder. */
public final class MetricsCollector {

    private static final class Stat {
        long count;
        long totalNanos;
        long minNanos = Long.MAX_VALUE;
        long maxNanos;
        long memoryDeltaBytes;
        int errors;
    }

    private static final Map<String, Stat> STATS = new LinkedHashMap<>();

    private MetricsCollector() {
    }

    public static synchronized void record(String method, long nanos, long memoryDelta) {
        Stat s = STATS.computeIfAbsent(method, k -> new Stat());
        s.count++;
        s.totalNanos += nanos;
        s.minNanos = Math.min(s.minNanos, nanos);
        s.maxNanos = Math.max(s.maxNanos, nanos);
        s.memoryDeltaBytes += memoryDelta;
    }

    public static synchronized void recordError(String method) {
        STATS.computeIfAbsent(method, k -> new Stat()).errors++;
    }

    public static synchronized String report() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-42s %6s %10s %10s %10s %8s%n",
                "Metot", "Cagri", "Toplam ms", "Ort. ms", "Maks ms", "Hata"));
        for (Map.Entry<String, Stat> e : STATS.entrySet()) {
            Stat s = e.getValue();
            double total = s.totalNanos / 1e6;
            double avg = s.count == 0 ? 0 : total / s.count;
            sb.append(String.format(Locale.US, "%-42s %6d %10.3f %10.3f %10.3f %8d%n",
                    e.getKey(), s.count, total, avg, s.maxNanos / 1e6, s.errors));
        }
        return sb.toString();
    }

    public static synchronized void saveCsv(String path) throws IOException {
        File f = new File(path);
        f.getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(f, "UTF-8")) {
            pw.println("method,calls,total_ms,avg_ms,min_ms,max_ms,memory_delta_bytes,errors");
            for (Map.Entry<String, Stat> e : STATS.entrySet()) {
                Stat s = e.getValue();
                double total = s.totalNanos / 1e6;
                pw.printf(Locale.US, "%s,%d,%.3f,%.3f,%.3f,%.3f,%d,%d%n", e.getKey(), s.count, total,
                        s.count == 0 ? 0 : total / s.count,
                        s.minNanos == Long.MAX_VALUE ? 0 : s.minNanos / 1e6,
                        s.maxNanos / 1e6, s.memoryDeltaBytes, s.errors);
            }
        }
    }
}
