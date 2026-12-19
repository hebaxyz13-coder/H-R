package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.model.CartItem;
import com.tastycorner.model.OrderType;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Step 5: Bilingual Shopping Cart with empty-cart handling, edit/quantity/delete actions,
 * promo/coupon codes (TASTY10, WELCOME5, FREEDEL), order-type switcher,
 * and live Subtotal / Discount / Tax / Delivery Fee / Total breakdown.
 */
public class CartPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel title = new JLabel();
    private final JLabel sumTitle = new JLabel();
    private final JLabel otLabel = new JLabel();
    private final JLabel promoLabel = new JLabel();
    private final JTextField promoField = new JTextField();
    private final RoundedButton applyPromoBtn = RoundedButton.primary("");
    private final RoundedButton clearPromoBtn = new RoundedButton("×", Theme.BG_LIGHT, Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK, Theme.BORDER, 8);
    private final JLabel promoFeedback = new JLabel();

    private final JLabel subtotalLbl = new JLabel();
    private final JLabel discountLbl = new JLabel();
    private final JLabel taxLbl = new JLabel();
    private final JLabel deliveryLbl = new JLabel();
    private final JLabel totalLbl = new JLabel();
    private final JPanel itemsListPanel = new JPanel();
    private final JComboBox<OrderType> orderTypeCombo = new JComboBox<>(OrderType.values());
    private final JLabel subtotalVal = new JLabel();
    private final JLabel discountVal = new JLabel();
    private final JLabel taxVal = new JLabel();
    private final JLabel deliveryVal = new JLabel();
    private final JLabel totalVal = new JLabel();
    private JPanel discountRow;
    private final RoundedButton checkoutBtn = RoundedButton.accent("");
    private final RoundedButton backBtn = RoundedButton.outline("");

    public CartPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 16, 24));

        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        itemsListPanel.setOpaque(false);
        itemsListPanel.setLayout(new BoxLayout(itemsListPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(itemsListPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        RoundedPanel summary = new RoundedPanel(20, Color.WHITE, Theme.BORDER, 1);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        summary.setPreferredSize(new Dimension(350, 460));

        sumTitle.setFont(Theme.FONT_SUBTITLE);
        sumTitle.setForeground(Theme.TEXT_PRIMARY);
        sumTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        otLabel.setFont(Theme.FONT_SMALL_BOLD);
        otLabel.setForeground(Theme.TEXT_MUTED);
        otLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        orderTypeCombo.setFont(Theme.FONT_BODY);
        orderTypeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        orderTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        orderTypeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof OrderType ot) {
                    setText(I18n.orderTypeLabel(ot));
                }
                return this;
            }
        });
        orderTypeCombo.addActionListener(e -> {
            OrderType selected = (OrderType) orderTypeCombo.getSelectedItem();
            if (selected != null) {
                state.setOrderType(selected);
                updateSummary();
            }
        });

        // Promo Code box
        promoLabel.setFont(Theme.FONT_SMALL_BOLD);
        promoLabel.setForeground(Theme.TEXT_MUTED);
        promoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel promoRow = new JPanel(new BorderLayout(6, 0));
        promoRow.setOpaque(false);
        promoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        promoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        promoField.setFont(Theme.FONT_SMALL);
        promoField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        applyPromoBtn.setFont(Theme.FONT_TINY);
        applyPromoBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        applyPromoBtn.addActionListener(e -> handleApplyPromo());
        clearPromoBtn.setFont(Theme.FONT_SMALL_BOLD);
        clearPromoBtn.setPreferredSize(new Dimension(30, 32));
        clearPromoBtn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        clearPromoBtn.addActionListener(e -> {
            state.clearPromoCode();
            promoField.setText("");
            promoFeedback.setText("");
            updateSummary();
        });
        JPanel promoBtns = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 0));
        promoBtns.setOpaque(false);
        promoBtns.add(applyPromoBtn);
        promoBtns.add(clearPromoBtn);
        promoRow.add(promoField, BorderLayout.CENTER);
        promoRow.add(promoBtns, BorderLayout.LINE_END);

        promoFeedback.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        promoFeedback.setForeground(Theme.TEXT_MUTED);
        promoFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);

        discountRow = createCostRow(discountLbl, discountVal, false);
        discountVal.setForeground(Theme.HEALTHY);
        discountLbl.setForeground(Theme.HEALTHY);

        summary.add(sumTitle);
        summary.add(Box.createVerticalStrut(10));
        summary.add(otLabel);
        summary.add(Box.createVerticalStrut(4));
        summary.add(orderTypeCombo);
        summary.add(Box.createVerticalStrut(12));
        summary.add(promoLabel);
        summary.add(Box.createVerticalStrut(4));
        summary.add(promoRow);
        summary.add(Box.createVerticalStrut(4));
        summary.add(promoFeedback);
        summary.add(Box.createVerticalStrut(12));
        summary.add(createCostRow(subtotalLbl, subtotalVal, false));
        summary.add(Box.createVerticalStrut(6));
        summary.add(discountRow);
        summary.add(Box.createVerticalStrut(6));
        summary.add(createCostRow(taxLbl, taxVal, false));
        summary.add(Box.createVerticalStrut(6));
        summary.add(createCostRow(deliveryLbl, deliveryVal, false));
        summary.add(Box.createVerticalStrut(10));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        summary.add(sep);
        summary.add(Box.createVerticalStrut(10));
        summary.add(createCostRow(totalLbl, totalVal, true));
        summary.add(Box.createVerticalGlue());

        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.addActionListener(e -> {
            if (state.getCart().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        I18n.t("Your cart is empty. Please add at least one dish before checkout.",
                               "السلة فارغة. يرجى إضافة طبق واحد على الأقل قبل إتمام الطلب."),
                        I18n.t("Empty Cart", "السلة فارغة"),
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            mainFrame.navigateTo(MainFrame.STEP_CUSTOMER);
        });
        summary.add(checkoutBtn);

        body.add(scroll, BorderLayout.CENTER);
        body.add(summary, BorderLayout.LINE_END);
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_MENU));
        footer.add(backBtn, BorderLayout.LINE_START);
        add(footer, BorderLayout.SOUTH);
    }

    private void handleApplyPromo() {
        boolean ar = I18n.isArabic();
        String result = state.applyPromoCode(promoField.getText());
        if (result == null) {
            promoFeedback.setForeground(Theme.DANGER);
            promoFeedback.setText(ar
                    ? "كود غير صالح. جرّب: TASTY10 أو WELCOME5 أو FREEDEL"
                    : "Invalid code. Try: TASTY10, WELCOME5, or FREEDEL");
        } else if (result.isEmpty()) {
            promoFeedback.setForeground(Theme.TEXT_MUTED);
            promoFeedback.setText("");
        } else {
            promoFeedback.setForeground(Theme.HEALTHY);
            promoFeedback.setText(promoDesc(result, ar));
        }
        updateSummary();
    }

    private String promoDesc(String code, boolean ar) {
        return switch (code) {
            case "TASTY10" -> ar ? "تم تطبيق TASTY10 (خصم 10%)" : "Applied TASTY10 (10% off)";
            case "WELCOME5" -> state.getSubtotal() >= 5.0
                    ? (ar ? "تم تطبيق WELCOME5 (خصم $2.00)" : "Applied WELCOME5 ($2.00 off)")
                    : (ar ? "WELCOME5 يتطلب مجموعاً ≥ $5.00" : "WELCOME5 requires subtotal ≥ $5.00");
            case "FREEDEL" -> ar ? "تم تطبيق FREEDEL (توصيل مجاني)" : "Applied FREEDEL (Free delivery)";
            default -> "";
        };
    }

    private JPanel createCostRow(JLabel label, JLabel valueLabel, boolean isTotal) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        label.setFont(isTotal ? Theme.FONT_SUBTITLE : Theme.FONT_BODY);
        label.setForeground(isTotal ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
        valueLabel.setFont(isTotal ? new Font(Theme.FONT_FAMILY, Font.BOLD, 18) : Theme.FONT_BODY_BOLD);
        valueLabel.setForeground(isTotal ? Theme.PRIMARY_DARK : Theme.TEXT_PRIMARY);
        row.add(label, BorderLayout.LINE_START);
        row.add(valueLabel, BorderLayout.LINE_END);
        return row;
    }

    private void updateSummary() {
        boolean ar = I18n.isArabic();
        double discount = state.getDiscount();
        subtotalVal.setText(Theme.formatPrice(state.getSubtotal()));
        discountRow.setVisible(discount > 0);
        if (discount > 0) {
            discountLbl.setText(ar
                    ? "الخصم (" + state.getAppliedPromoCode() + ")"
                    : "Discount (" + state.getAppliedPromoCode() + ")");
            discountVal.setText("−" + Theme.formatPrice(discount));
        }
        taxVal.setText(Theme.formatPrice(state.getTax()));
        double fee = state.getDeliveryFee();
        if (fee == 0.0 && "FREEDEL".equals(state.getAppliedPromoCode()) && state.getOrderType() == OrderType.DELIVERY) {
            deliveryVal.setForeground(Theme.HEALTHY);
            deliveryVal.setText(ar ? "مجاني (FREEDEL)" : "$0.00 (FREEDEL)");
        } else {
            deliveryVal.setForeground(Theme.TEXT_PRIMARY);
            deliveryVal.setText(fee == 0.0 ? (ar ? "مجاني ($0.00)" : "$0.00 (Free)") : Theme.formatPrice(fee));
        }
        totalVal.setText(Theme.formatPrice(state.getGrandTotal()));
        checkoutBtn.setEnabled(!state.getCart().isEmpty());
        mainFrame.updateHeaderBadgeOnly(MainFrame.STEP_CART);
    }

    private JPanel createCartRow(int index, CartItem ci) {
        boolean ar = I18n.isArabic();
        RoundedPanel row = new RoundedPanel(16, Color.WHITE, Theme.BORDER, 1);
        row.setLayout(new BorderLayout(14, 0));
        row.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JLabel pic = new JLabel(ImageLoader.loadRoundedIcon(ci.getMenuItem().getImageFileName(), 106, 82, 10));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(I18n.itemName(ci.getMenuItem()));
        name.setFont(Theme.FONT_SUBTITLE);
        name.setForeground(Theme.TEXT_PRIMARY);
        JLabel custom = new JLabel(ci.getCustomizationSummary());
        custom.setFont(Theme.FONT_SMALL);
        custom.setForeground(Theme.TEXT_MUTED);
        JLabel unit = new JLabel(Theme.formatPrice(ci.getMenuItem().getPrice()) + (ar ? " للطبق" : " each"));
        unit.setFont(Theme.FONT_TINY);
        unit.setForeground(Theme.PRIMARY_DARK);
        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(custom);
        info.add(Box.createVerticalStrut(4));
        info.add(unit);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.TRAILING, 6, 0));
        qtyRow.setOpaque(false);
        RoundedButton minus = RoundedButton.outline("−");
        minus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        minus.addActionListener(e -> {
            if (ci.getQuantity() > 1) {
                ci.setQuantity(ci.getQuantity() - 1);
                refresh();
            }
        });
        JLabel q = new JLabel(String.valueOf(ci.getQuantity()), SwingConstants.CENTER);
        q.setFont(Theme.FONT_BODY_BOLD);
        q.setPreferredSize(new Dimension(24, 24));
        RoundedButton plus = RoundedButton.outline("+");
        plus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        plus.addActionListener(e -> {
            ci.setQuantity(ci.getQuantity() + 1);
            refresh();
        });
        JLabel linePrice = new JLabel(Theme.formatPrice(ci.getLineTotal()));
        linePrice.setFont(Theme.FONT_SUBTITLE);
        linePrice.setForeground(Theme.PRIMARY_DARK);
        linePrice.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        qtyRow.add(minus);
        qtyRow.add(q);
        qtyRow.add(plus);
        qtyRow.add(linePrice);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        actionRow.setOpaque(false);
        RoundedButton editBtn = new RoundedButton(ar ? "تعديل" : "Edit", Theme.BG_LIGHT, Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK, null, 8);
        editBtn.setFont(Theme.FONT_TINY);
        editBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        editBtn.addActionListener(e -> mainFrame.openCartItemForEdit(index));

        RoundedButton delBtn = new RoundedButton(ar ? "حذف" : "Remove", Theme.DANGER_SOFT, new Color(0xFE, 0xCA, 0xCA), Theme.DANGER, null, 8);
        delBtn.setFont(Theme.FONT_TINY);
        delBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        delBtn.addActionListener(e -> {
            state.removeCartItem(index);
            refresh();
        });
        actionRow.add(editBtn);
        actionRow.add(delBtn);

        controls.add(qtyRow);
        controls.add(Box.createVerticalStrut(8));
        controls.add(actionRow);

        row.add(pic, BorderLayout.LINE_START);
        row.add(info, BorderLayout.CENTER);
        row.add(controls, BorderLayout.LINE_END);
        row.applyComponentOrientation(I18n.getOrientation());
        return row;
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        title.setText(ar ? "سلة الطلبات" : "Your Order Cart");
        sumTitle.setText(ar ? "ملخص الطلب" : "Order Summary");
        otLabel.setText(ar ? "نوع الطلب:" : "Order Type:");
        promoLabel.setText(ar ? "كود الخصم (TASTY10 / WELCOME5 / FREEDEL):" : "Promo Code (TASTY10 / WELCOME5 / FREEDEL):");
        applyPromoBtn.setText(ar ? "تطبيق" : "Apply");
        clearPromoBtn.setToolTipText(ar ? "إزالة الكود" : "Clear promo code");
        subtotalLbl.setText(ar ? "المجموع الفرعي" : "Subtotal");
        taxLbl.setText(ar ? "الضريبة (5%)" : "Tax (5%)");
        deliveryLbl.setText(ar ? "رسوم التوصيل" : "Delivery Fee");
        totalLbl.setText(ar ? "الإجمالي النهائي" : "Grand Total");
        checkoutBtn.setText(ar ? "متابعة لبيانات الزبون  ←" : "Proceed to Details  →");
        backBtn.setText(ar ? "→ إضافة أطباق أخرى" : "← Add More Dishes");

        promoField.setText(state.getAppliedPromoCode());
        if (!state.getAppliedPromoCode().isEmpty()) {
            promoFeedback.setForeground(Theme.HEALTHY);
            promoFeedback.setText(promoDesc(state.getAppliedPromoCode(), ar));
        } else {
            promoFeedback.setText("");
        }

        orderTypeCombo.setSelectedItem(state.getOrderType());
        orderTypeCombo.repaint();

        itemsListPanel.removeAll();
        List<CartItem> cart = state.getCart();
        if (cart.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(20, Color.WHITE, Theme.BORDER, 1);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(BorderFactory.createEmptyBorder(50, 40, 50, 40));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
            JLabel h = new JLabel(ar ? "سلة الطلبات فارغة حالياً" : "Your cart is currently empty");
            h.setFont(Theme.FONT_TITLE);
            h.setForeground(Theme.TEXT_PRIMARY);
            h.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel sub = new JLabel(ar
                    ? "تصفح قائمة تيستي كورنر لإضافة البرغر والبيتزا والأطباق الصحية والباستا والمشروبات."
                    : "Browse Tasty Corner's menu to add burgers, pizza, healthy bowls, pasta, or drinks.");
            sub.setFont(Theme.FONT_BODY);
            sub.setForeground(Theme.TEXT_MUTED);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);
            RoundedButton goMenu = RoundedButton.primary(ar ? "تصفح القائمة" : "Browse Menu");
            goMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
            goMenu.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_MENU));
            empty.add(h);
            empty.add(Box.createVerticalStrut(8));
            empty.add(sub);
            empty.add(Box.createVerticalStrut(18));
            empty.add(goMenu);
            itemsListPanel.add(empty);
        } else {
            for (int i = 0; i < cart.size(); i++) {
                itemsListPanel.add(createCartRow(i, cart.get(i)));
                itemsListPanel.add(Box.createVerticalStrut(10));
            }
        }
        updateSummary();
        itemsListPanel.applyComponentOrientation(I18n.getOrientation());
        itemsListPanel.revalidate();
        itemsListPanel.repaint();
    }
}
