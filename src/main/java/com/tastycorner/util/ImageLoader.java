package com.tastycorner.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads bundled food photographs and logo from the classpath (/images/...)
 * with automatic local-folder fallbacks so images always display in IntelliJ IDEA,
 * Maven, or standalone runs — 100% offline.
 */
public final class ImageLoader {
    private static final String[] CLASSPATH_PREFIXES = {
            "/images/",
            "/main/resources/images/",
            "/resources/images/"
    };

    private static final String[] DISK_PREFIXES = {
            "src/main/resources/images/",
            "main/resources/images/",
            "resources/images/",
            "images/",
            "../src/main/resources/images/"
    };

    private static final Map<String, BufferedImage> RAW_CACHE = new HashMap<>();
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<>();

    private ImageLoader() {}

    public static BufferedImage loadRaw(String fileName) {
        if (RAW_CACHE.containsKey(fileName)) {
            return RAW_CACHE.get(fileName);
        }

        // 1. Try classpath locations (standard Maven / IntelliJ Resources Root)
        for (String prefix : CLASSPATH_PREFIXES) {
            try (InputStream is = ImageLoader.class.getResourceAsStream(prefix + fileName)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        RAW_CACHE.put(fileName, img);
                        return img;
                    }
                }
            } catch (IOException ignored) {
                // Try next location
            }
        }

        // 2. Fallback: load directly from disk if IntelliJ opened 'src' instead of root folder
        for (String prefix : DISK_PREFIXES) {
            File f = new File(prefix + fileName);
            if (f.exists() && f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        RAW_CACHE.put(fileName, img);
                        return img;
                    }
                } catch (IOException ignored) {
                    // Try next location
                }
            }
        }

        return null;
    }

    /**
     * Returns a cover-cropped, rounded-corner ImageIcon scaled smoothly to (width x height).
     */
    public static ImageIcon loadRoundedIcon(String fileName, int width, int height, int cornerRadius) {
        String key = fileName + "|" + width + "x" + height + "|r" + cornerRadius;
        if (ICON_CACHE.containsKey(key)) {
            return ICON_CACHE.get(key);
        }
        BufferedImage raw = loadRaw(fileName);
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Shape clip = new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius);
        g2.setClip(clip);

        if (raw != null) {
            double srcRatio = (double) raw.getWidth() / raw.getHeight();
            double dstRatio = (double) width / height;
            int sx, sy, sw, sh;
            if (srcRatio > dstRatio) {
                sh = raw.getHeight();
                sw = (int) Math.round(sh * dstRatio);
                sx = (raw.getWidth() - sw) / 2;
                sy = 0;
            } else {
                sw = raw.getWidth();
                sh = (int) Math.round(sw / dstRatio);
                sx = 0;
                sy = (raw.getHeight() - sh) / 2;
            }
            g2.drawImage(raw, 0, 0, width, height, sx, sy, sx + sw, sy + sh, null);
        } else {
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRect(0, 0, width, height);
            g2.setColor(Theme.PRIMARY_DARK);
            g2.setFont(Theme.FONT_SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            String msg = "Tasty Corner";
            g2.drawString(msg, (width - fm.stringWidth(msg)) / 2, (height + fm.getAscent()) / 2 - 2);
        }
        g2.dispose();

        ImageIcon icon = new ImageIcon(out);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    /**
     * Loads a logo or icon preserving its full aspect ratio with transparent background.
     */
    public static ImageIcon loadContainedIcon(String fileName, int maxWidth, int maxHeight) {
        String key = "contain|" + fileName + "|" + maxWidth + "x" + maxHeight;
        if (ICON_CACHE.containsKey(key)) {
            return ICON_CACHE.get(key);
        }
        BufferedImage raw = loadRaw(fileName);
        if (raw == null) {
            return new ImageIcon(new BufferedImage(maxWidth, maxHeight, BufferedImage.TYPE_INT_ARGB));
        }
        double scale = Math.min((double) maxWidth / raw.getWidth(), (double) maxHeight / raw.getHeight());
        int w = Math.max(1, (int) Math.round(raw.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(raw.getHeight() * scale));

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(raw, 0, 0, w, h, null);
        g2.dispose();

        ImageIcon icon = new ImageIcon(out);
        ICON_CACHE.put(key, icon);
        return icon;
    }
}
