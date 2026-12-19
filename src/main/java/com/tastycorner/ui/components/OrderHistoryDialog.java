package com.tastycorner.ui.components;

import com.tastycorner.data.AppState;
import com.tastycorner.model.Order;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Displays all orders placed during the current session with one-click Reorder for each.
 */
public class OrderHistoryDialog extends JDialog {
    public OrderHistoryDialog(Window owner, AppState state, Consumer<Order> onReorder) {
        super(owner,
                I18n.t("Order History", "سجل الطلبات"),
                ModalityType.APPLICATION_MODAL);
        boolean ar = I18n.isArabic();
        setSize(680, 480);
        setResizable(false);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(Theme.BG_LIGHT);
        setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        JLabel title = new JLabel(ar ? "سجل طلباتك في هذه الجلسة" : "Your Order History");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.LINE_START);
        add(header, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        List<Order> history = state.getOrderHistory();
        if (history.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(16, Color.WHITE, Theme.BORDER, 1);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(BorderFactory.createEmptyBorder(44, 24, 44, 24));
            JLabel msg = new JLabel(ar ? "لا توجد طلبات مسجلة بعد." : "No orders placed yet.");
            msg.setFont(Theme.FONT_SUBTITLE);
            msg.setForeground(Theme.TEXT_PRIMARY);
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel sub = new JLabel(ar
                    ? "بعد تأكيد أول طلب سيظهر هنا مع خيار إعادة الطلب السريع."
                    : "Once you confirm an order, it will appear here for quick reorder.");
            sub.setFont(Theme.FONT_SMALL);
            sub.setForeground(Theme.TEXT_MUTED);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.add(msg);
            empty.add(Box.createVerticalStrut(6));
            empty.add(sub);
            listPanel.add(empty);
        } else {
            for (Order o : history) {
                RoundedPanel row = new RoundedPanel(14, Color.WHITE, Theme.BORDER, 1);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

                JPanel info = new JPanel();
                info.setOpaque(false);
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                JLabel h = new JLabel("#" + o.getOrderNumber() + "  •  " + Theme.formatPrice(o.getTotal())
                        + "  •  " + I18n.orderTypeLabel(o.getOrderType()));
                h.setFont(Theme.FONT_BODY_BOLD);
                h.setForeground(Theme.PRIMARY_DARK);
                JLabel meta = new JLabel(o.getFormattedTime() + "  •  " + o.getItems().size()
                        + (ar ? " أصناف  •  " : " item(s)  •  ") + o.getPaymentSummary());
                meta.setFont(Theme.FONT_SMALL);
                meta.setForeground(Theme.TEXT_MUTED);
                info.add(h);
                info.add(Box.createVerticalStrut(4));
                info.add(meta);

                RoundedButton reorder = RoundedButton.accent(ar ? "إعادة الطلب" : "Reorder");
                reorder.setFont(Theme.FONT_TINY);
                reorder.addActionListener(e -> {
                    dispose();
                    onReorder.accept(o);
                });

                row.add(info, BorderLayout.CENTER);
                row.add(reorder, BorderLayout.LINE_END);
                listPanel.add(row);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane sp = new JScrollPane(listPanel);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        footer.setOpaque(false);
        RoundedButton closeBtn = RoundedButton.outline(ar ? "إغلاق" : "Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        applyComponentOrientation(I18n.getOrientation());
    }
}
