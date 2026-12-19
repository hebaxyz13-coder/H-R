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

/**
 * Step 7: Order Summary displaying items, quantities, prices, promo discount, tax, delivery fee,
 * confirmed delivery location, masked payment info, Edit jumps, and a final confirmation dialog.
 */
public class OrderReviewPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel title = new JLabel();
    private final JLabel ih = new JLabel();
    private final RoundedButton editCart = RoundedButton.outline("");
    private final JLabel cl = new JLabel();
    private final RoundedButton editCust = RoundedButton.outline("");
    private final JLabel pl = new JLabel();
    private final JLabel subtotalLbl = new JLabel();
    private final JLabel discountLbl = new JLabel();
    private final JLabel taxLbl = new JLabel();
    private final JLabel deliveryLbl = new JLabel();
    private final JLabel totalLbl = new JLabel();
    private final JPanel itemsPanel = new JPanel();
    private final JLabel customerSummary = new JLabel();
    private final JLabel subtotalVal = new JLabel();
    private final JLabel discountVal = new JLabel();
    private final JLabel taxVal = new JLabel();
    private final JLabel deliveryVal = new JLabel();
    private final JLabel totalVal = new JLabel();
    private JPanel discountRow;
    private final RoundedButton backBtn = RoundedButton.outline("");
    private final RoundedButton confirmBtn = RoundedButton.accent("");

    public OrderReviewPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 30, 16, 30));

        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);

        RoundedPanel itemsCard = new RoundedPanel(18, Color.WHITE, Theme.BORDER, 1);
        itemsCard.setLayout(new BorderLayout(0, 10));
        itemsCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel itemsHeader = new JPanel(new BorderLayout());
        itemsHeader.setOpaque(false);
        ih.setFont(Theme.FONT_SUBTITLE);
        ih.setForeground(Theme.PRIMARY_DARK);
        editCart.setFont(Theme.FONT_SMALL_BOLD);
        editCart.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        editCart.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_CART));
        itemsHeader.add(ih, BorderLayout.LINE_START);
        itemsHeader.add(editCart, BorderLayout.LINE_END);

        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        itemsCard.add(itemsHeader, BorderLayout.NORTH);
        itemsCard.add(scroll, BorderLayout.CENTER);

        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setPreferredSize(new Dimension(375, 440));

        RoundedPanel custCard = new RoundedPanel(18, Color.WHITE, Theme.BORDER, 1);
        custCard.setLayout(new BorderLayout(0, 10));
        custCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel ch = new JPanel(new BorderLayout());
        ch.setOpaque(false);
        cl.setFont(Theme.FONT_SUBTITLE);
        cl.setForeground(Theme.PRIMARY_DARK);
        editCust.setFont(Theme.FONT_SMALL_BOLD);
        editCust.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        editCust.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_CUSTOMER));
        ch.add(cl, BorderLayout.LINE_START);
        ch.add(editCust, BorderLayout.LINE_END);
        customerSummary.setFont(Theme.FONT_BODY);
        customerSummary.setForeground(Theme.TEXT_PRIMARY);
        custCard.add(ch, BorderLayout.NORTH);
        custCard.add(customerSummary, BorderLayout.CENTER);

        RoundedPanel costCard = new RoundedPanel(18, Color.WHITE, Theme.BORDER, 1);
        costCard.setLayout(new BoxLayout(costCard, BoxLayout.Y_AXIS));
        costCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pl.setFont(Theme.FONT_SUBTITLE);
        pl.setForeground(Theme.PRIMARY_DARK);
        pl.setAlignmentX(Component.LEFT_ALIGNMENT);

        discountRow = row(discountLbl, discountVal, false);
        discountLbl.setForeground(Theme.HEALTHY);
        discountVal.setForeground(Theme.HEALTHY);

        costCard.add(pl);
        costCard.add(Box.createVerticalStrut(10));
        costCard.add(row(subtotalLbl, subtotalVal, false));
        costCard.add(Box.createVerticalStrut(6));
        costCard.add(discountRow);
        costCard.add(Box.createVerticalStrut(6));
        costCard.add(row(taxLbl, taxVal, false));
        costCard.add(Box.createVerticalStrut(6));
        costCard.add(row(deliveryLbl, deliveryVal, false));
        costCard.add(Box.createVerticalStrut(10));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        costCard.add(sep);
        costCard.add(Box.createVerticalStrut(10));
        costCard.add(row(totalLbl, totalVal, true));

        rightCol.add(custCard);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(costCard);

        body.add(itemsCard, BorderLayout.CENTER);
        body.add(rightCol, BorderLayout.LINE_END);
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_CUSTOMER));
        confirmBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 15));
        confirmBtn.setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 24));
        confirmBtn.addActionListener(e -> handleFinalConfirmation());
        footer.add(backBtn, BorderLayout.LINE_START);
        footer.add(confirmBtn, BorderLayout.LINE_END);
        add(footer, BorderLayout.SOUTH);
    }

    private void handleFinalConfirmation() {
        boolean ar = I18n.isArabic();
        String promoLine = state.getAppliedPromoCode().isEmpty() ? ""
                : (ar ? "\nكود الخصم: " : "\nPromo Code: ") + state.getAppliedPromoCode();
        String msg = ar
                ? "هل أنت متأكد من إرسال الطلب؟\n"
                  + "نوع الطلب: " + I18n.orderTypeLabel(state.getOrderType()) + "\n"
                  + "وسيلة الدفع: " + state.getActivePaymentSummary()
                  + promoLine + "\n"
                  + "الإجمالي النهائي: " + Theme.formatPrice(state.getGrandTotal())
                : "Are you sure you want to place this order?\n"
                  + "Order Type: " + I18n.orderTypeLabel(state.getOrderType()) + "\n"
                  + "Payment: " + state.getActivePaymentSummary()
                  + promoLine + "\n"
                  + "Total Due: " + Theme.formatPrice(state.getGrandTotal());

        int choice = JOptionPane.showConfirmDialog(
                this,
                msg,
                ar ? "تأكيد إرسال الطلب" : "Final Order Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            state.placeOrder();
            mainFrame.navigateTo(MainFrame.STEP_CONFIRMATION);
        }
    }

    private JPanel row(JLabel l, JLabel val, boolean bold) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        l.setFont(bold ? Theme.FONT_SUBTITLE : Theme.FONT_BODY);
        l.setForeground(bold ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
        val.setFont(bold ? new Font(Theme.FONT_FAMILY, Font.BOLD, 19) : Theme.FONT_BODY_BOLD);
        val.setForeground(bold ? Theme.ACCENT_DARK : Theme.TEXT_PRIMARY);
        p.add(l, BorderLayout.LINE_START);
        p.add(val, BorderLayout.LINE_END);
        return p;
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        title.setText(ar ? "ملخص الطلب قبل التأكيد النهائي" : "Order Summary & Final Review");
        ih.setText(ar ? "الوجبات المختارة" : "Selected Items");
        editCart.setText(ar ? "تعديل السلة" : "Edit Cart");
        cl.setText(ar ? "الموقع وبيانات الدفع" : "Location & Payment");
        editCust.setText(ar ? "تعديل" : "Edit");
        pl.setText(ar ? "تفاصيل الحساب" : "Payment Breakdown");
        subtotalLbl.setText(ar ? "المجموع الفرعي" : "Subtotal");
        taxLbl.setText(ar ? "الضريبة (5%)" : "Tax (5%)");
        deliveryLbl.setText(ar ? "رسوم التوصيل" : "Delivery Fee");
        totalLbl.setText(ar ? "الإجمالي النهائي" : "Grand Total");
        backBtn.setText(ar ? "→ العودة للبيانات" : "← Back to Details");
        confirmBtn.setText(ar ? "تأكيد وإرسال الطلب  ✓" : "Confirm & Place Order  ✓");

        itemsPanel.removeAll();
        for (CartItem ci : state.getCart()) {
            JPanel r = new JPanel(new BorderLayout(12, 0));
            r.setOpaque(false);
            r.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BG_LIGHT),
                    BorderFactory.createEmptyBorder(8, 0, 8, 0)
            ));
            r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            JLabel pic = new JLabel(ImageLoader.loadRoundedIcon(ci.getMenuItem().getImageFileName(), 72, 54, 8));
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            JLabel nm = new JLabel(ci.getQuantity() + "×  " + I18n.itemName(ci.getMenuItem()));
            nm.setFont(Theme.FONT_BODY_BOLD);
            nm.setForeground(Theme.TEXT_PRIMARY);
            JLabel cz = new JLabel(ci.getCustomizationSummary());
            cz.setFont(Theme.FONT_SMALL);
            cz.setForeground(Theme.TEXT_MUTED);
            txt.add(nm);
            txt.add(cz);
            JLabel pr = new JLabel(Theme.formatPrice(ci.getLineTotal()));
            pr.setFont(Theme.FONT_BODY_BOLD);
            pr.setForeground(Theme.PRIMARY_DARK);
            r.add(pic, BorderLayout.LINE_START);
            r.add(txt, BorderLayout.CENTER);
            r.add(pr, BorderLayout.LINE_END);
            itemsPanel.add(r);
        }

        String loc = state.getOrderType() == OrderType.DELIVERY ? state.getCustomerAddress()
                : state.getOrderType() == OrderType.DINE_IN ? (ar ? "طاولة " : "Table ") + state.getTableNumber()
                : (ar ? "الفرع الرئيسي" : "Main Branch Counter");
        String coordsLine = (state.getOrderType() == OrderType.DELIVERY && state.isLocationConfirmed())
                ? "<br/>" + (ar ? "<b>الإحداثيات المؤكدة:</b> " : "<b>Map Pin:</b> ") + escapeHtml(state.getLocationCoords())
                : "";
        String notes = state.getOrderNotes().isEmpty() ? (ar ? "لا يوجد" : "None") : state.getOrderNotes();

        customerSummary.setText(I18n.htmlDir("width:320px;line-height:1.55",
                (ar ? "<b>الاسم:</b> " : "<b>Name:</b> ") + escapeHtml(state.getCustomerName()) + "<br/>"
                + (ar ? "<b>الهاتف:</b> " : "<b>Phone:</b> ") + escapeHtml(state.getCustomerPhone()) + "<br/>"
                + (ar ? "<b>نوع الطلب:</b> " : "<b>Order Type:</b> ") + I18n.orderTypeLabel(state.getOrderType()) + " (" + I18n.orderTypeTime(state.getOrderType()) + ")<br/>"
                + (ar ? "<b>الموقع:</b> " : "<b>Location:</b> ") + escapeHtml(loc) + coordsLine + "<br/>"
                + (ar ? "<b>الدفع:</b> " : "<b>Payment:</b> ") + escapeHtml(state.getActivePaymentSummary()) + "<br/>"
                + (ar ? "<b>ملاحظات:</b> " : "<b>Notes:</b> ") + escapeHtml(notes)));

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

        itemsPanel.applyComponentOrientation(I18n.getOrientation());
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
