package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.model.CartItem;
import com.tastycorner.model.Order;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.OrderHistoryDialog;
import com.tastycorner.ui.components.OrderTrackerDialog;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Step 8: Bilingual Order Confirmation showing success badge, generated Order ID,
 * confirmed delivery location, masked payment info, discount/receipt, Live Order Tracker,
 * Save Receipt (.txt), Order History, and Quick Reorder.
 */
public class ConfirmationPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel badgeText = new JLabel();
    private final JLabel thankYou = new JLabel();
    private final JLabel orderIdLabel = new JLabel();
    private final JLabel metaLabel = new JLabel();
    private final JTextArea receiptArea = new JTextArea();
    private final RoundedButton trackBtn = RoundedButton.primary("");
    private final RoundedButton saveBtn = RoundedButton.outline("");
    private final RoundedButton historyBtn = RoundedButton.outline("");
    private final RoundedButton reorderBtn = RoundedButton.accent("");
    private final RoundedButton newOrderBtn = RoundedButton.primary("");
    private final RoundedButton homeBtn = RoundedButton.outline("");

    public ConfirmationPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        RoundedPanel card = new RoundedPanel(24, Color.WHITE, Theme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 34, 24, 34));
        card.setPreferredSize(new Dimension(780, 560));

        RoundedPanel badge = new RoundedPanel(20, Theme.SUCCESS_SOFT, Theme.SUCCESS, 1);
        badge.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));
        badge.setMaximumSize(new Dimension(290, 40));
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        badgeText.setFont(Theme.FONT_SMALL_BOLD);
        badgeText.setForeground(Theme.SUCCESS);
        badge.add(badgeText);

        thankYou.setFont(Theme.FONT_TITLE);
        thankYou.setForeground(Theme.TEXT_PRIMARY);
        thankYou.setAlignmentX(Component.CENTER_ALIGNMENT);

        orderIdLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 28));
        orderIdLabel.setForeground(Theme.PRIMARY_DARK);
        orderIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        metaLabel.setFont(Theme.FONT_BODY);
        metaLabel.setForeground(Theme.TEXT_MUTED);
        metaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        receiptArea.setBackground(Theme.BG_LIGHT);
        receiptArea.setForeground(Theme.TEXT_PRIMARY);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JScrollPane sp = new JScrollPane(receiptArea);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        sp.setAlignmentX(Component.CENTER_ALIGNMENT);
        sp.setMaximumSize(new Dimension(700, 235));

        // Two neat action rows so buttons never wrap awkwardly
        JPanel actionsBox = new JPanel();
        actionsBox.setOpaque(false);
        actionsBox.setLayout(new BoxLayout(actionsBox, BoxLayout.Y_AXIS));
        actionsBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row1.setOpaque(false);
        trackBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 13));
        trackBtn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        trackBtn.addActionListener(e -> {
            Order order = state.getLastOrder();
            if (order != null) {
                new OrderTrackerDialog(SwingUtilities.getWindowAncestor(this), order).setVisible(true);
            }
        });
        saveBtn.setFont(Theme.FONT_SMALL_BOLD);
        saveBtn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        saveBtn.addActionListener(e -> saveReceiptToFile());
        historyBtn.setFont(Theme.FONT_SMALL_BOLD);
        historyBtn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        historyBtn.addActionListener(e -> {
            new OrderHistoryDialog(SwingUtilities.getWindowAncestor(this), state, order -> {
                if (state.loadOrderIntoCart(order)) {
                    mainFrame.navigateTo(MainFrame.STEP_CART);
                }
            }).setVisible(true);
        });
        row1.add(trackBtn);
        row1.add(saveBtn);
        row1.add(historyBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row2.setOpaque(false);
        reorderBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 13));
        reorderBtn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        reorderBtn.addActionListener(e -> mainFrame.performQuickReorder());

        newOrderBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 13));
        newOrderBtn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        newOrderBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_HOME));

        homeBtn.setFont(Theme.FONT_SMALL_BOLD);
        homeBtn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        homeBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_WELCOME));

        row2.add(reorderBtn);
        row2.add(newOrderBtn);
        row2.add(homeBtn);

        actionsBox.add(row1);
        actionsBox.add(Box.createVerticalStrut(10));
        actionsBox.add(row2);

        card.add(badge);
        card.add(Box.createVerticalStrut(10));
        card.add(thankYou);
        card.add(Box.createVerticalStrut(5));
        card.add(orderIdLabel);
        card.add(Box.createVerticalStrut(3));
        card.add(metaLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(sp);
        card.add(Box.createVerticalStrut(16));
        card.add(actionsBox);

        add(card);
    }

    private void saveReceiptToFile() {
        boolean ar = I18n.isArabic();
        Order order = state.getLastOrder();
        if (order == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(ar ? "حفظ الإيصال كملف نصي" : "Save Receipt as Text File");
        chooser.setSelectedFile(new File("TastyCorner_Receipt_" + order.getOrderNumber() + ".txt"));
        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        String content = (ar ? "تيستي كورنر - إيصال الطلب\n" : "Tasty Corner - Order Receipt\n")
                + (ar ? "رقم الطلب: #" : "Order #: ") + order.getOrderNumber() + "\n"
                + order.getFormattedTime() + " | " + I18n.orderTypeLabel(order.getOrderType()) + "\n"
                + "==============================================================\n"
                + receiptArea.getText() + "\n";
        try {
            Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this,
                    (ar ? "تم حفظ الإيصال بنجاح في:\n" : "Receipt saved successfully to:\n") + file.getAbsolutePath(),
                    ar ? "تم الحفظ" : "Receipt Saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    (ar ? "تعذر حفظ الملف: " : "Could not save receipt file: ") + ex.getMessage(),
                    ar ? "خطأ في الحفظ" : "Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        badgeText.setText(ar ? "تم إرسال الطلب بنجاح ✓" : "ORDER CONFIRMED ✓");
        thankYou.setText(ar ? "شكراً لطلبك من تيستي كورنر!" : "Thank you for ordering from Tasty Corner!");
        trackBtn.setText(ar ? "تتبع حالة الطلب" : "Track Order Live");
        saveBtn.setText(ar ? "حفظ الإيصال (.txt)" : "Save Receipt (.txt)");
        historyBtn.setText(ar ? "سجل الطلبات" : "Order History");
        reorderBtn.setText(ar ? "إعادة طلب نفس الوجبة" : "Quick Reorder This Meal");
        newOrderBtn.setText(ar ? "بدء طلب جديد" : "Start New Order");
        homeBtn.setText(ar ? "العودة للترحيب" : "Back to Welcome");
        receiptArea.setComponentOrientation(I18n.getOrientation());

        Order order = state.getLastOrder();
        boolean hasOrder = order != null;
        trackBtn.setEnabled(hasOrder);
        saveBtn.setEnabled(hasOrder);
        reorderBtn.setEnabled(hasOrder);

        if (!hasOrder) {
            orderIdLabel.setText(ar ? "لا يوجد طلب" : "No Order Placed");
            metaLabel.setText(ar ? "أتمم طلباً لعرض الإيصال." : "Complete an order to see your confirmation receipt.");
            receiptArea.setText("");
            return;
        }
        orderIdLabel.setText((ar ? "رقم الطلب #" : "Order #") + order.getOrderNumber());
        metaLabel.setText(order.getFormattedTime()
                + "  •  " + I18n.orderTypeLabel(order.getOrderType())
                + "  •  " + (ar ? "الوقت المتوقع: " : "Est. time: ") + I18n.orderTypeTime(order.getOrderType()));

        StringBuilder sb = new StringBuilder();
        sb.append(ar ? "الزبون: " : "CUSTOMER: ").append(order.getCustomerName())
          .append(ar ? "  |  الهاتف: " : "  |  PHONE: ").append(order.getPhone()).append("\n");
        sb.append(ar ? "الموقع: " : "LOCATION: ").append(order.getAddressOrTable()).append("\n");
        if (!order.getLocationCoords().isEmpty()) {
            sb.append(ar ? "إحداثيات الخريطة: " : "MAP PIN : ").append(order.getLocationCoords()).append("\n");
        }
        sb.append(ar ? "الدفع: " : "PAYMENT : ").append(order.getPaymentSummary()).append("\n");
        sb.append("--------------------------------------------------------------\n");
        for (CartItem ci : order.getItems()) {
            sb.append(ci.getQuantity()).append("×  ").append(I18n.itemName(ci.getMenuItem()))
              .append("  —  ").append(Theme.formatPrice(ci.getLineTotal())).append("\n");
            if (!ci.getRemovedIngredients().isEmpty() || !ci.getNotes().isEmpty()) {
                sb.append("    ").append(ci.getCustomizationSummary()).append("\n");
            }
        }
        sb.append("--------------------------------------------------------------\n");
        sb.append(ar ? "المجموع الفرعي: " : "Subtotal: ").append(Theme.formatPrice(order.getSubtotal())).append("\n");
        if (order.getDiscount() > 0) {
            sb.append(ar ? "الخصم (" : "Discount (").append(order.getPromoCode()).append("): −")
              .append(Theme.formatPrice(order.getDiscount())).append("\n");
        }
        sb.append(ar ? "الضريبة (5%): " : "Tax (5%): ").append(Theme.formatPrice(order.getTax())).append("\n");
        sb.append(ar ? "رسوم التوصيل: " : "Delivery Fee: ").append(Theme.formatPrice(order.getDeliveryFee()));
        if ("FREEDEL".equals(order.getPromoCode()) && order.getDeliveryFee() == 0.0) {
            sb.append(" (FREEDEL)");
        }
        sb.append("\n");
        sb.append(ar ? "الإجمالي النهائي: " : "TOTAL: ").append(Theme.formatPrice(order.getTotal())).append("\n");
        if (!order.getExtraNotes().isEmpty()) {
            sb.append("\n").append(ar ? "ملاحظات: " : "NOTES: ").append(order.getExtraNotes());
        }
        receiptArea.setText(sb.toString());
        receiptArea.setCaretPosition(0);
    }
}
