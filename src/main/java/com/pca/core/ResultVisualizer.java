package com.pca.core;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** PCA sonuclarini PNG grafik ve CSV olarak kaydeder (harici kutuphane gerekmez). */
public class ResultVisualizer {

    private static final Color[] COLORS = {
        new Color(220, 50, 47), new Color(38, 139, 210), new Color(60, 160, 60)
    };

    /** PC1 - PC2 dagilim grafigi. */
    public void saveScatterPlot(double[][] projected, String[] labels, double[] ratio, String path)
            throws IOException {
        int w = 800, h = 600, m = 70;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);

        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minY = minX, maxY = maxX;
        for (double[] p : projected) {
            minX = Math.min(minX, p[0]);
            maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]);
            maxY = Math.max(maxY, p[1]);
        }
        double padX = (maxX - minX) * 0.05, padY = (maxY - minY) * 0.05;
        minX -= padX; maxX += padX; minY -= padY; maxY += padY;

        // eksenler
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g.drawLine(m, h - m, w - m, h - m);
        g.drawLine(m, m, m, h - m);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Iris - PCA (PC1 / PC2)", w / 2 - 80, 35);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString(String.format("PC1 (%%%.1f)", ratio[0] * 100), w / 2 - 30, h - 25);
        g.drawString(String.format("PC2 (%%%.1f)", ratio[1] * 100), 8, h / 2);

        Map<String, Color> colorOf = new LinkedHashMap<>();
        for (int i = 0; i < projected.length; i++) {
            Color c = colorOf.computeIfAbsent(labels[i], k -> COLORS[colorOf.size() % COLORS.length]);
            int x = (int) (m + (projected[i][0] - minX) / (maxX - minX) * (w - 2 * m));
            int y = (int) (h - m - (projected[i][1] - minY) / (maxY - minY) * (h - 2 * m));
            g.setColor(c);
            g.fillOval(x - 5, y - 5, 10, 10);
        }
        // aciklama
        int ly = 60;
        for (Map.Entry<String, Color> e : colorOf.entrySet()) {
            g.setColor(e.getValue());
            g.fillOval(w - 190, ly - 10, 10, 10);
            g.setColor(Color.BLACK);
            g.drawString(e.getKey(), w - 170, ly);
            ly += 22;
        }
        g.dispose();
        save(img, path);
    }

    /** Aciklanan varyans orani cubuk grafigi (scree plot). */
    public void saveVarianceBarChart(double[] ratio, String path) throws IOException {
        int w = 640, h = 480, m = 60;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2));
        g.drawLine(m, h - m, w - m, h - m);
        g.drawLine(m, m, m, h - m);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Aciklanan Varyans Orani", w / 2 - 90, 30);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        int bw = (w - 2 * m) / ratio.length;
        for (int i = 0; i < ratio.length; i++) {
            int bh = (int) (ratio[i] * (h - 2 * m));
            g.setColor(COLORS[1]);
            g.fillRect(m + i * bw + 15, h - m - bh, bw - 30, bh);
            g.setColor(Color.BLACK);
            g.drawString("PC" + (i + 1), m + i * bw + bw / 2 - 12, h - m + 20);
            g.drawString(String.format("%%%.1f", ratio[i] * 100), m + i * bw + bw / 2 - 20, h - m - bh - 6);
        }
        g.dispose();
        save(img, path);
    }

    /** Izdusum sonuclarini CSV olarak yazar. */
    public void saveProjectionCsv(double[][] projected, String[] labels, String path) throws IOException {
        File f = new File(path);
        f.getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(f, "UTF-8")) {
            pw.println("PC1,PC2,species");
            for (int i = 0; i < projected.length; i++) {
                pw.printf(java.util.Locale.US, "%.6f,%.6f,%s%n", projected[i][0], projected[i][1], labels[i]);
            }
        }
    }

    private void save(BufferedImage img, String path) throws IOException {
        File f = new File(path);
        f.getParentFile().mkdirs();
        ImageIO.write(img, "png", f);
    }
}
