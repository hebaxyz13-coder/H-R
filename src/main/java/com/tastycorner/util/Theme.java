package com.tastycorner.util;

import java.awt.*;

/**
 * Centralized light-blue & warm-orange theme palette with cross-platform Arabic/English fonts.
 */
public final class Theme {
    private Theme() {}

    // Primary Light Blue Theme
    public static final Color BG_LIGHT = new Color(0xE8, 0xF4, 0xFC);      // #E8F4FC
    public static final Color PRIMARY = new Color(0x02, 0x84, 0xC7);       // #0284C7
    public static final Color PRIMARY_DARK = new Color(0x03, 0x69, 0xA1);  // #0369A1
    public static final Color PRIMARY_SOFT = new Color(0xBA, 0xE6, 0xFD);  // #BAE6FD

    // Warm Orange Accents
    public static final Color ACCENT = new Color(0xF9, 0x73, 0x16);        // #F97316
    public static final Color ACCENT_DARK = new Color(0xEA, 0x58, 0x0C);   // #EA580C
    public static final Color ACCENT_SOFT = new Color(0xFF, 0xED, 0xD5);   // #FFEDD5

    // Neutrals & Status
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(0xCB, 0xDF, 0xEE);
    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_MUTED = new Color(0x47, 0x55, 0x69);
    public static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCCESS_SOFT = new Color(0xDC, 0xFC, 0xE7);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xE2, 0xE2);
    public static final Color HEALTHY = new Color(0x05, 0x96, 0x69);
    public static final Color HEALTHY_SOFT = new Color(0xD1, 0xFA, 0xE5);

    // Logical font "Dialog" cleanly renders both English and Arabic glyphs on Windows/macOS/Linux
    public static final String FONT_FAMILY = "Dialog";
    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_TINY = new Font(FONT_FAMILY, Font.BOLD, 11);

    public static String formatPrice(double value) {
        return String.format("$%.2f", value);
    }
}
