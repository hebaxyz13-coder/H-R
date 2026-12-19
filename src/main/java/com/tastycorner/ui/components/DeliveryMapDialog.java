package com.tastycorner.ui.components;

import com.tastycorner.data.AppState;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

/**
 * Interactive offline delivery map dialog where users can click or drag a Pin
 * to pick their delivery location, view the auto-resolved neighborhood & coordinates,
 * or edit the street address manually before pressing Confirm Location.
 */
public class DeliveryMapDialog extends JDialog {
    private static class Zone {
        final double nx, ny;
        final String enName;
        final String arName;
        final String enStreet;
        final String arStreet;

        Zone(double nx, double ny, String enName, String arName, String enStreet, String arStreet) {
            this.nx = nx;
            this.ny = ny;
            this.enName = enName;
            this.arName = arName;
            this.enStreet = enStreet;
            this.arStreet = arStreet;
        }
    }

    private static final Zone[] ZONES = {
            new Zone(0.22, 0.34, "Al-Mansour", "المنصور", "14th Ramadan Street", "شارع 14 رمضان"),
            new Zone(0.32, 0.66, "Al-Jadriya", "الجادرية", "University Avenue", "شارع الجامعة"),
            new Zone(0.55, 0.50, "Al-Karrada", "الكرادة", "Karrada Inside St.", "شارع الكرادة داخل"),
            new Zone(0.46, 0.24, "Al-Adhamiya", "الأعظمية", "Al-Akhtal Street", "شارع الأخطل"),
            new Zone(0.76, 0.34, "Al-Zayouna", "زيونة", "Al-Rubaie Street", "شارع الربيعي"),
            new Zone(0.78, 0.68, "Baghdad Al Jadeeda", "بغداد الجديدة", "Al-Mashtal Main Rd.", "الشارع العام"),
            new Zone(0.24, 0.16, "Al-Kadhimiya", "الكاظمية", "Bab Al-Murad St.", "شارع باب المراد"),
            new Zone(0.52, 0.78, "Al-Dora", "الدورة", "Al-Mikanik Street", "شارع الميكانيك")
    };

    private final AppState state;
    private double pinX;
    private double pinY;
    private boolean confirmed = false;

    private final JTextField addressField = new JTextField();
    private final JLabel coordsLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();

    public DeliveryMapDialog(Window owner, AppState state) {
        super(owner,
                I18n.t("Select Delivery Location", "تحديد موقع التوصيل"),
                ModalityType.APPLICATION_MODAL);
        this.state = state;
        this.pinX = state.getPinNormX();
        this.pinY = state.getPinNormY();

        boolean ar = I18n.isArabic();
        setSize(780, 590);
        setResizable(false);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG_LIGHT);
        setLayout(new BorderLayout(0, 10));

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        JLabel title = new JLabel(ar ? "اختر موقع التوصيل على الخريطة التفاعلية" : "Select Your Delivery Location on the Map");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        JLabel hint = new JLabel(ar ? "انقر أو اسحب الدبوس البرتقالي لتحديد العنوان" : "Click or drag the orange pin to set your location");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.PRIMARY_SOFT);
        header.add(title, BorderLayout.NORTH);
        header.add(hint, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Interactive Map Canvas
        MapCanvas canvas = new MapCanvas();
        JPanel mapWrapper = new JPanel(new BorderLayout());
        mapWrapper.setOpaque(false);
        mapWrapper.setBorder(BorderFactory.createEmptyBorder(4, 16, 0, 16));
        RoundedPanel mapCard = new RoundedPanel(16, Color.WHITE, Theme.BORDER, 1);
        mapCard.setLayout(new BorderLayout());
        mapCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        mapCard.add(canvas, BorderLayout.CENTER);
        mapWrapper.add(mapCard, BorderLayout.CENTER);
        add(mapWrapper, BorderLayout.CENTER);

        // Bottom controls: Auto-filled address (editable manually) + Confirm Location + Cancel
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 18, 16, 18));

        JPanel infoRow = new JPanel(new BorderLayout(10, 0));
        infoRow.setOpaque(false);
        JLabel addrLbl = new JLabel(ar ? "العنوان المحدد (قابل للتعديل اليدوي):" : "Selected Address (editable manually):");
        addrLbl.setFont(Theme.FONT_SMALL_BOLD);
        addrLbl.setForeground(Theme.TEXT_PRIMARY);
        coordsLabel.setFont(Theme.FONT_TINY);
        coordsLabel.setForeground(Theme.PRIMARY_DARK);
        infoRow.add(addrLbl, BorderLayout.LINE_START);
        infoRow.add(coordsLabel, BorderLayout.LINE_END);

        addressField.setFont(Theme.FONT_BODY);
        addressField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        addressField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.HEALTHY);

        JPanel btnRow = new JPanel(new BorderLayout());
        btnRow.setOpaque(false);
        RoundedButton cancelBtn = RoundedButton.outline(ar ? "إلغاء" : "Cancel");
        cancelBtn.addActionListener(e -> dispose());

        RoundedButton confirmBtn = RoundedButton.accent(ar ? "تأكيد الموقع  ✓" : "Confirm Location  ✓");
        confirmBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        confirmBtn.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        confirmBtn.addActionListener(e -> {
            String addr = addressField.getText().trim();
            if (addr.length() < 5) {
                statusLabel.setForeground(Theme.DANGER);
                statusLabel.setText(ar
                        ? "يرجى تحديد موقع على الخريطة أو كتابة عنوان واضح (5 أحرف على الأقل)."
                        : "Please drop a pin or type a valid address (at least 5 characters).");
                return;
            }
            state.setPinNormX(pinX);
            state.setPinNormY(pinY);
            state.setCustomerAddress(addr);
            state.setLocationCoords(formatCoords(pinX, pinY));
            state.setLocationConfirmed(true);
            confirmed = true;
            dispose();
        });

        btnRow.add(statusLabel, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 10, 0));
        actions.setOpaque(false);
        actions.add(cancelBtn);
        actions.add(confirmBtn);
        btnRow.add(actions, BorderLayout.LINE_END);

        bottom.add(infoRow);
        bottom.add(Box.createVerticalStrut(4));
        bottom.add(addressField);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(btnRow);
        add(bottom, BorderLayout.SOUTH);

        // Initialize address & orientation
        if (!state.getCustomerAddress().isEmpty()) {
            addressField.setText(state.getCustomerAddress());
            coordsLabel.setText(formatCoords(pinX, pinY));
        } else {
            updateFromPin();
        }
        statusLabel.setText(ar ? "وضع الخريطة المحلية (يعمل 100% دون إنترنت)" : "Offline interactive map ready (manual edit supported)");

        applyComponentOrientation(I18n.getOrientation());
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private String formatCoords(double nx, double ny) {
        double lat = 33.39 - (ny * 0.14);
        double lon = 44.31 + (nx * 0.21);
        return String.format(Locale.US, "%.4f° N, %.4f° E", lat, lon);
    }

    private Zone findNearestZone(double nx, double ny) {
        Zone best = ZONES[0];
        double bestDist = Double.MAX_VALUE;
        for (Zone z : ZONES) {
            double dx = z.nx - nx;
            double dy = z.ny - ny;
            double d = dx * dx + dy * dy;
            if (d < bestDist) {
                bestDist = d;
                best = z;
            }
        }
        return best;
    }

    private void updateFromPin() {
        Zone z = findNearestZone(pinX, pinY);
        String coords = formatCoords(pinX, pinY);
        coordsLabel.setText(coords);
        if (I18n.isArabic()) {
            addressField.setText(z.arName + "، " + z.arStreet + " (قرب الدبوس المحدد)");
            statusLabel.setForeground(Theme.HEALTHY);
            statusLabel.setText("تم تحديث العنوان تلقائياً حسب موقع الدبوس.");
        } else {
            addressField.setText(z.enName + ", " + z.enStreet + " (Near pinned location)");
            statusLabel.setForeground(Theme.HEALTHY);
            statusLabel.setText("Address updated automatically from your dropped pin.");
        }
    }

    private class MapCanvas extends JPanel {
        MapCanvas() {
            setPreferredSize(new Dimension(720, 340));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { movePin(e.getX(), e.getY()); }
                @Override
                public void mouseDragged(MouseEvent e) { movePin(e.getX(), e.getY()); }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
        }

        private void movePin(int mx, int my) {
            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());
            pinX = Math.max(0.05, Math.min(0.95, (double) mx / w));
            pinY = Math.max(0.07, Math.min(0.93, (double) my / h));
            updateFromPin();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Soft city land background matching light-blue theme
            g2.setColor(new Color(0xF1, 0xF7, 0xFB));
            g2.fillRect(0, 0, w, h);

            // Subtle green park patches
            g2.setColor(new Color(0xDC, 0xF3, 0xE6));
            g2.fillRoundRect((int)(w*0.10), (int)(h*0.44), (int)(w*0.14), (int)(h*0.16), 22, 22);
            g2.fillRoundRect((int)(w*0.62), (int)(h*0.14), (int)(w*0.13), (int)(h*0.14), 22, 22);
            g2.fillRoundRect((int)(w*0.37), (int)(h*0.72), (int)(w*0.11), (int)(h*0.14), 18, 18);

            // Soft curved sky-blue river (Tigris-inspired)
            g2.setColor(new Color(0xBA, 0xE6, 0xFD));
            g2.setStroke(new BasicStroke(24, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int[] rx = { (int)(w*0.36), (int)(w*0.44), (int)(w*0.40), (int)(w*0.50), (int)(w*0.62) };
            int[] ry = { -10, (int)(h*0.25), (int)(h*0.52), (int)(h*0.76), h + 15 };
            g2.drawPolyline(rx, ry, rx.length);

            // Secondary grid roads
            g2.setColor(new Color(0xDF, 0xEC, 0xF5));
            g2.setStroke(new BasicStroke(2));
            for (int i = 1; i < 10; i++) {
                int gx = (w * i) / 10;
                g2.drawLine(gx, 0, gx, h);
            }
            for (int i = 1; i < 7; i++) {
                int gy = (h * i) / 7;
                g2.drawLine(0, gy, w, gy);
            }

            // Major arterial roads
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(0, (int)(h*0.34), w, (int)(h*0.34));
            g2.drawLine(0, (int)(h*0.66), w, (int)(h*0.66));
            g2.drawLine((int)(w*0.24), 0, (int)(w*0.24), h);
            g2.drawLine((int)(w*0.56), 0, (int)(w*0.56), h);
            g2.drawLine((int)(w*0.78), 0, (int)(w*0.78), h);

            // Subtle blue road center outlines
            g2.setColor(new Color(0xCB, 0xDF, 0xEE));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(0, (int)(h*0.34), w, (int)(h*0.34));
            g2.drawLine(0, (int)(h*0.66), w, (int)(h*0.66));
            g2.drawLine((int)(w*0.24), 0, (int)(w*0.24), h);
            g2.drawLine((int)(w*0.56), 0, (int)(w*0.56), h);

            // Neighborhood dots & labels
            boolean ar = I18n.isArabic();
            g2.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
            for (Zone z : ZONES) {
                int zx = (int) (z.nx * w);
                int zy = (int) (z.ny * h);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(zx - 4, zy - 4, 8, 8);
                String label = ar ? z.arName : z.enName;
                FontMetrics fm = g2.getFontMetrics();
                int lw = fm.stringWidth(label) + 12;
                int lx = Math.max(4, Math.min(w - lw - 4, zx - lw / 2));
                int ly = zy + 8;
                g2.setColor(new Color(255, 255, 255, 225));
                g2.fillRoundRect(lx, ly, lw, 19, 8, 8);
                g2.setColor(Theme.PRIMARY_DARK);
                g2.drawString(label, lx + 6, ly + 13);
            }

            // Active orange delivery Pin marker
            int px = (int) (pinX * w);
            int py = (int) (pinY * h);

            // Soft pulse ring
            g2.setColor(new Color(0xF9, 0x73, 0x16, 55));
            g2.fillOval(px - 22, py - 22, 44, 44);
            g2.setColor(new Color(0xF9, 0x73, 0x16, 120));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(px - 22, py - 22, 44, 44);

            // Shadow
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillOval(px - 8, py - 3, 16, 7);

            // Pin body (teardrop)
            g2.setColor(Theme.ACCENT);
            Polygon tip = new Polygon();
            tip.addPoint(px, py);
            tip.addPoint(px - 10, py - 18);
            tip.addPoint(px + 10, py - 18);
            g2.fillPolygon(tip);
            g2.fillOval(px - 12, py - 34, 24, 24);
            g2.setColor(Color.WHITE);
            g2.fillOval(px - 5, py - 27, 10, 10);

            g2.dispose();
        }
    }
}
