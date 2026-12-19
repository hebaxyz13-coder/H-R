package com.tastycorner.ui.components;

import com.tastycorner.model.Order;
import com.tastycorner.model.OrderType;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Interactive live order status tracker (Received -> Preparing -> Out/Ready -> Completed).
 * Uses a Swing Timer for automatic demo progression plus a manual Advance Stage button
 * so the workflow is effortless to present in class.
 */
public class OrderTrackerDialog extends JDialog {
    private int currentStage = 0;
    private final Timer autoTimer;
    private final JLabel statusMsg = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final RoundedPanel[] stageCards = new RoundedPanel[4];
    private final JLabel[] stageTitles = new JLabel[4];
    private final JLabel[] stageSubs = new JLabel[4];

    public OrderTrackerDialog(Window owner, Order order) {
        super(owner,
                I18n.t("Live Order Tracker", "تتبع حالة الطلب مباشرة"),
                ModalityType.APPLICATION_MODAL);
        boolean ar = I18n.isArabic();
        setSize(680, 390);
        setResizable(false);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG_LIGHT);
        setLayout(new BorderLayout(0, 12));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        JLabel title = new JLabel(ar
                ? "تتبع الطلب #" + order.getOrderNumber()
                : "Tracking Order #" + order.getOrderNumber());
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(I18n.orderTypeLabel(order.getOrderType()) + "  •  " + I18n.orderTypeTime(order.getOrderType()));
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.PRIMARY_SOFT);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Center timeline
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(12, 20, 8, 20));

        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(Theme.PRIMARY_SOFT);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(620, 10));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        String thirdEn = order.getOrderType() == OrderType.DELIVERY ? "On the Way" : "Ready Soon";
        String thirdAr = order.getOrderType() == OrderType.DELIVERY ? "في الطريق" : "جاهز قريباً";

        String[][] defs = {
                { "1. Received", "Order confirmed", "1. تم الاستلام", "تأكيد الطلب" },
                { "2. Preparing", "Kitchen cooking", "2. قيد التحضير", "المطبخ يجهّز وجبتك" },
                { "3. " + thirdEn, "Almost there", "3. " + thirdAr, "أوشك على الوصول" },
                { "4. Completed", "Enjoy your meal!", "4. مكتمل", "بالعافية!" }
        };

        for (int i = 0; i < 4; i++) {
            RoundedPanel c = new RoundedPanel(14, Color.WHITE, Theme.BORDER, 1);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
            stageTitles[i] = new JLabel(ar ? defs[i][2] : defs[i][0]);
            stageTitles[i].setFont(Theme.FONT_SMALL_BOLD);
            stageTitles[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            stageSubs[i] = new JLabel(ar ? defs[i][3] : defs[i][1]);
            stageSubs[i].setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
            stageSubs[i].setForeground(Theme.TEXT_MUTED);
            stageSubs[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            c.add(Box.createVerticalGlue());
            c.add(stageTitles[i]);
            c.add(Box.createVerticalStrut(6));
            c.add(stageSubs[i]);
            c.add(Box.createVerticalGlue());
            stageCards[i] = c;
            grid.add(c);
        }

        statusMsg.setFont(Theme.FONT_BODY_BOLD);
        statusMsg.setForeground(Theme.PRIMARY_DARK);
        statusMsg.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(statusMsg);
        center.add(Box.createVerticalStrut(12));
        center.add(progressBar);
        center.add(Box.createVerticalStrut(16));
        center.add(grid);
        add(center, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        footer.setOpaque(false);
        RoundedButton nextBtn = RoundedButton.primary(ar ? "تقديم المرحلة (عرض)" : "Advance Stage (Demo)");
        nextBtn.addActionListener(e -> advanceStage());
        RoundedButton closeBtn = RoundedButton.outline(ar ? "إغلاق" : "Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(nextBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        autoTimer = new Timer(4500, e -> advanceStage());
        autoTimer.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) { autoTimer.stop(); }
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) { autoTimer.stop(); }
        });

        updateUIState();
        applyComponentOrientation(I18n.getOrientation());
    }

    private void advanceStage() {
        if (currentStage < 3) {
            currentStage++;
            updateUIState();
        } else {
            autoTimer.stop();
        }
    }

    private void updateUIState() {
        boolean ar = I18n.isArabic();
        int[] pcts = { 25, 50, 80, 100 };
        progressBar.setValue(pcts[currentStage]);

        String[] msgsEn = {
                "Your order has been received by Tasty Corner.",
                "Our chefs are freshly preparing your meal now.",
                "Your order is on the way / almost ready!",
                "Order completed — enjoy your meal!"
        };
        String[] msgsAr = {
                "تم استلام طلبك بنجاح لدى تيستي كورنر.",
                "يقوم الطهاة الآن بتحضير وجبتك طازجة.",
                "طلبك في الطريق أو جاهز للاستلام قريباً!",
                "تم إكمال الطلب بنجاح — بالعافية!"
        };
        statusMsg.setText(ar ? msgsAr[currentStage] : msgsEn[currentStage]);

        for (int i = 0; i < 4; i++) {
            if (i < currentStage) {
                stageCards[i].setFillColor(Theme.SUCCESS_SOFT);
                stageCards[i].setBorderStyle(Theme.SUCCESS, 2);
                stageTitles[i].setForeground(new Color(0x06, 0x5F, 0x46));
            } else if (i == currentStage) {
                stageCards[i].setFillColor(Theme.ACCENT_SOFT);
                stageCards[i].setBorderStyle(Theme.ACCENT, 2);
                stageTitles[i].setForeground(Theme.ACCENT_DARK);
            } else {
                stageCards[i].setFillColor(Color.WHITE);
                stageCards[i].setBorderStyle(Theme.BORDER, 1);
                stageTitles[i].setForeground(Theme.TEXT_MUTED);
            }
        }
        repaint();
    }
}
