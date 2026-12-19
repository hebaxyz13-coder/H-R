package com.tastycorner.ui.components;

import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Custom JPanel with smooth rounded corners, solid fill, and optional border.
 */
public class RoundedPanel extends JPanel {
    private final int arc;
    private Color fillColor;
    private Color borderColor;
    private int borderThickness;

    public RoundedPanel(int arc, Color fillColor) {
        this(arc, fillColor, Theme.BORDER, 1);
    }

    public RoundedPanel(int arc, Color fillColor, Color borderColor, int borderThickness) {
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        this.borderThickness = borderThickness;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderStyle(Color borderColor, int thickness) {
        this.borderColor = borderColor;
        this.borderThickness = thickness;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (borderColor != null && borderThickness > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
