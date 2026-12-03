package com.pca.aspect;

import java.io.File;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Uygulama genelinde kullanilan logger (konsol + logs/app.log dosyasi). */
public final class AppLogger {

    private static final Logger LOGGER = Logger.getLogger("com.pca");

    static {
        LOGGER.setUseParentHandlers(false);
        Formatter fmt = new Formatter() {
            @Override
            public String format(LogRecord r) {
                return String.format("%1$tF %1$tT.%1$tL [%2$s] %3$s%n",
                        r.getMillis(), r.getLevel(), r.getMessage());
            }
        };
        java.util.logging.ConsoleHandler ch = new java.util.logging.ConsoleHandler();
        ch.setFormatter(fmt);
        LOGGER.addHandler(ch);
        try {
            new File("logs").mkdirs();
            FileHandler fh = new FileHandler("logs/app.log", false);
            fh.setFormatter(fmt);
            fh.setEncoding("UTF-8");
            LOGGER.addHandler(fh);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Log dosyasi acilamadi: " + e.getMessage());
        }
        LOGGER.setLevel(Level.INFO);
    }

    private AppLogger() {
    }

    public static Logger get() {
        return LOGGER;
    }

    /** Parametre / donus degerini kisa ve okunabilir bicimde yazar. */
    public static String describe(Object o) {
        if (o == null) {
            return "null";
        }
        if (o instanceof double[][] m) {
            return "double[" + m.length + "][" + (m.length > 0 ? m[0].length : 0) + "]";
        }
        if (o instanceof double[] a) {
            return "double[" + a.length + "]";
        }
        if (o instanceof String[] a) {
            return "String[" + a.length + "]";
        }
        if (o instanceof com.pca.core.IrisData d) {
            return "IrisData(" + d.features().length + " ornek)";
        }
        if (o instanceof com.pca.core.EigenResult e) {
            return "EigenResult(" + e.eigenvalues().length + " ozdeger)";
        }
        String s = String.valueOf(o);
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
    }

    public static String describeArgs(Object[] args) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(describe(args[i]));
        }
        return sb.append(")").toString();
    }
}
