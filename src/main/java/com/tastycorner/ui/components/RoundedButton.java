package com.tastycorner.ui.components;

import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Accessible rounded button with hover feedback for clear visual affordance.
 */
public class RoundedButton extends JButton {
    private Color normalBg;
    private Color hoverBg;
    private Color borderColor;
    private final int arc;
    private boolean hovered = false;

    public RoundedButton(String text, Color bg, Color hoverBg, Color fg) {
        this(text, bg, hoverBg, fg, null, 12);
    }

    public RoundedButton(String text, Color bg, Color hoverBg, Color fg, Color borderColor, int arc) {
        super(text);
        this.normalBg = bg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;
        this.arc = arc;

        setForeground(fg);
        setFont(Theme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setStyle(Color bg, Color hoverBg, Color fg, Color borderColor) {
        this.normalBg = bg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;
        setForeground(fg);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Color bg = !isEnabled() ? new Color(0xCB, 0xD5, 0xE1) : (hovered ? hoverBg : normalBg);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    public static RoundedButton primary(String text) {
        return new RoundedButton(text, Theme.PRIMARY, Theme.PRIMARY_DARK, Color.WHITE);
    }

    public static RoundedButton accent(String text) {
        return new RoundedButton(text, Theme.ACCENT, Theme.ACCENT_DARK, Color.WHITE);
    }

    public static RoundedButton outline(String text) {
        return new RoundedButton(text, Color.WHITE, Theme.BG_LIGHT, Theme.PRIMARY_DARK, Theme.PRIMARY, 12);
    }
}
