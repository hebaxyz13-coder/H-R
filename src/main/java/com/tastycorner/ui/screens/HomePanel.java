package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.data.MenuRepository;
import com.tastycorner.model.MenuItem;
import com.tastycorner.model.OrderType;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.OrderHistoryDialog;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Step 2: Home dashboard for selecting order type, exploring categories,
 * diet-friendly Healthy Bowls spotlight, Order History, and jumping to popular dishes.
 */
public class HomePanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel h1 = new JLabel();
    private final JLabel sub = new JLabel();
    private final RoundedButton historyBtn = RoundedButton.outline("");
    private final RoundedButton browseAll = RoundedButton.primary("");
    private final JLabel hbTitle = new JLabel();
    private final JLabel hbDesc = new JLabel();
    private final RoundedButton hbBtn = new RoundedButton("", Theme.HEALTHY, new Color(0x04, 0x78, 0x57), Color.WHITE);
    private final JLabel rbTitle = new JLabel();
    private final JLabel lastOrderLabel = new JLabel();
    private final RoundedButton quickReorderBtn = RoundedButton.accent("");
    private final JLabel catHeading = new JLabel();
    private final JLabel popHeading = new JLabel();
    private final RoundedButton backBtn = RoundedButton.outline("");

    private final Map<OrderType, RoundedPanel> typeCards = new EnumMap<>(OrderType.class);
    private final Map<OrderType, JLabel[]> typeLabels = new EnumMap<>(OrderType.class);
    private final String[] cats = { "Burgers", "Pizza", "Healthy Bowls", "Pasta", "Drinks", "Desserts" };
    private final RoundedButton[] catBtns = new RoundedButton[cats.length];

    private final List<MenuItem> popularItems = MenuRepository.getPopularItems();
    private final JLabel[] popNames = new JLabel[popularItems.size()];
    private final JLabel[] popMeta = new JLabel[popularItems.size()];
    private final RoundedButton[] popBtns = new RoundedButton[popularItems.size()];

    public HomePanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 16, 24));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Top row
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        h1.setFont(Theme.FONT_TITLE);
        h1.setForeground(Theme.TEXT_PRIMARY);
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);
        titleBox.add(h1);
        titleBox.add(sub);

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 6));
        topActions.setOpaque(false);
        historyBtn.addActionListener(e -> openHistoryDialog());
        browseAll.addActionListener(e -> {
            state.setSelectedCategory("All");
            state.setHealthyFilterOnly(false);
            mainFrame.navigateTo(MainFrame.STEP_MENU);
        });
        topActions.add(historyBtn);
        topActions.add(browseAll);

        topRow.add(titleBox, BorderLayout.LINE_START);
        topRow.add(topActions, BorderLayout.LINE_END);

        // Order Type Cards
        JPanel orderTypeRow = new JPanel(new GridLayout(1, 3, 14, 0));
        orderTypeRow.setOpaque(false);
        orderTypeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        for (OrderType ot : OrderType.values()) {
            RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.BORDER, 1);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel lTitle = new JLabel();
            lTitle.setFont(Theme.FONT_SUBTITLE);
            lTitle.setForeground(Theme.TEXT_PRIMARY);
            JLabel lDesc = new JLabel();
            lDesc.setFont(Theme.FONT_SMALL);
            lDesc.setForeground(Theme.TEXT_MUTED);
            JLabel lFee = new JLabel();
            lFee.setFont(Theme.FONT_TINY);
            lFee.setForeground(Theme.PRIMARY_DARK);

            card.add(lTitle);
            card.add(Box.createVerticalStrut(4));
            card.add(lDesc);
            card.add(Box.createVerticalStrut(6));
            card.add(lFee);

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    state.setOrderType(ot);
                    highlightOrderType();
                }
            });
            typeCards.put(ot, card);
            typeLabels.put(ot, new JLabel[]{ lTitle, lDesc, lFee });
            orderTypeRow.add(card);
        }

        // Banners row
        JPanel bannersRow = new JPanel(new GridLayout(1, 2, 14, 0));
        bannersRow.setOpaque(false);
        bannersRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        RoundedPanel healthyBanner = new RoundedPanel(16, Theme.HEALTHY_SOFT, Theme.HEALTHY, 1);
        healthyBanner.setLayout(new BorderLayout(10, 0));
        healthyBanner.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel hbText = new JPanel();
        hbText.setOpaque(false);
        hbText.setLayout(new BoxLayout(hbText, BoxLayout.Y_AXIS));
        hbTitle.setFont(Theme.FONT_SUBTITLE);
        hbTitle.setForeground(new Color(0x06, 0x5F, 0x46));
        hbDesc.setFont(Theme.FONT_SMALL);
        hbDesc.setForeground(new Color(0x04, 0x78, 0x57));
        hbText.add(hbTitle);
        hbText.add(hbDesc);
        hbBtn.addActionListener(e -> {
            state.setSelectedCategory("Healthy Bowls");
            state.setHealthyFilterOnly(true);
            mainFrame.navigateTo(MainFrame.STEP_MENU);
        });
        healthyBanner.add(hbText, BorderLayout.CENTER);
        healthyBanner.add(hbBtn, BorderLayout.LINE_END);

        RoundedPanel reorderBanner = new RoundedPanel(16, Theme.ACCENT_SOFT, Theme.ACCENT, 1);
        reorderBanner.setLayout(new BorderLayout(10, 0));
        reorderBanner.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel rbText = new JPanel();
        rbText.setOpaque(false);
        rbText.setLayout(new BoxLayout(rbText, BoxLayout.Y_AXIS));
        rbTitle.setFont(Theme.FONT_SUBTITLE);
        rbTitle.setForeground(Theme.ACCENT_DARK);
        lastOrderLabel.setFont(Theme.FONT_SMALL);
        lastOrderLabel.setForeground(new Color(0x9A, 0x34, 0x12));
        rbText.add(rbTitle);
        rbText.add(lastOrderLabel);
        quickReorderBtn.addActionListener(e -> mainFrame.performQuickReorder());
        reorderBanner.add(rbText, BorderLayout.CENTER);
        reorderBanner.add(quickReorderBtn, BorderLayout.LINE_END);

        bannersRow.add(healthyBanner);
        bannersRow.add(reorderBanner);

        // Categories
        catHeading.setFont(Theme.FONT_SUBTITLE);
        catHeading.setForeground(Theme.TEXT_PRIMARY);
        catHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel catGrid = new JPanel(new GridLayout(1, 6, 10, 0));
        catGrid.setOpaque(false);
        catGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        for (int i = 0; i < cats.length; i++) {
            final String cat = cats[i];
            catBtns[i] = RoundedButton.outline(cat);
            catBtns[i].addActionListener(e -> {
                state.setSelectedCategory(cat);
                state.setHealthyFilterOnly(cat.equals("Healthy Bowls"));
                mainFrame.navigateTo(MainFrame.STEP_MENU);
            });
            catGrid.add(catBtns[i]);
        }

        // Popular dishes
        popHeading.setFont(Theme.FONT_SUBTITLE);
        popHeading.setForeground(Theme.TEXT_PRIMARY);
        popHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel popGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        popGrid.setOpaque(false);
        popGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 248));
        for (int i = 0; i < popularItems.size(); i++) {
            MenuItem item = popularItems.get(i);
            RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.BORDER, 1);
            card.setLayout(new BorderLayout(0, 6));
            card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel pic = new JLabel(ImageLoader.loadRoundedIcon(item.getImageFileName(), 220, 134, 12));
            pic.setHorizontalAlignment(SwingConstants.CENTER);

            JPanel meta = new JPanel();
            meta.setOpaque(false);
            meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
            popNames[i] = new JLabel();
            popNames[i].setFont(Theme.FONT_BODY_BOLD);
            popNames[i].setForeground(Theme.TEXT_PRIMARY);
            popMeta[i] = new JLabel();
            popMeta[i].setFont(Theme.FONT_SMALL);
            popMeta[i].setForeground(Theme.TEXT_MUTED);
            meta.add(popNames[i]);
            meta.add(Box.createVerticalStrut(3));
            meta.add(popMeta[i]);

            popBtns[i] = RoundedButton.primary("");
            popBtns[i].setFont(Theme.FONT_SMALL_BOLD);
            popBtns[i].setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            popBtns[i].addActionListener(e -> mainFrame.openProductDetails(item));

            JPanel south = new JPanel(new BorderLayout(0, 6));
            south.setOpaque(false);
            south.add(meta, BorderLayout.CENTER);
            south.add(popBtns[i], BorderLayout.SOUTH);

            card.add(pic, BorderLayout.CENTER);
            card.add(south, BorderLayout.SOUTH);
            popGrid.add(card);
        }

        content.add(topRow);
        content.add(Box.createVerticalStrut(12));
        content.add(orderTypeRow);
        content.add(Box.createVerticalStrut(12));
        content.add(bannersRow);
        content.add(Box.createVerticalStrut(14));
        content.add(catHeading);
        content.add(Box.createVerticalStrut(8));
        content.add(catGrid);
        content.add(Box.createVerticalStrut(14));
        content.add(popHeading);
        content.add(Box.createVerticalStrut(8));
        content.add(popGrid);

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_WELCOME));
        footer.add(backBtn, BorderLayout.LINE_START);
        add(footer, BorderLayout.SOUTH);
    }

    private void openHistoryDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        new OrderHistoryDialog(owner, state, order -> {
            if (state.loadOrderIntoCart(order)) {
                mainFrame.navigateTo(MainFrame.STEP_CART);
            }
        }).setVisible(true);
    }

    private void highlightOrderType() {
        for (Map.Entry<OrderType, RoundedPanel> entry : typeCards.entrySet()) {
            boolean selected = entry.getKey() == state.getOrderType();
            RoundedPanel card = entry.getValue();
            if (selected) {
                card.setFillColor(new Color(0xF0, 0xF9, 0xFF));
                card.setBorderStyle(Theme.PRIMARY, 2);
            } else {
                card.setFillColor(Color.WHITE);
                card.setBorderStyle(Theme.BORDER, 1);
            }
        }
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        h1.setText(ar ? "كيف تفضّل استلام طلبك اليوم؟" : "How would you like to order today?");
        sub.setText(ar
                ? "اختر نوع الخدمة أو التصنيف أو انتقل مباشرةً إلى القائمة الكاملة."
                : "Choose a service type, browse a category, or jump straight to the full menu.");
        int count = state.getOrderHistory().size();
        historyBtn.setText(ar
                ? "سجل الطلبات" + (count > 0 ? " (" + count + ")" : "")
                : "Order History" + (count > 0 ? " (" + count + ")" : ""));
        browseAll.setText(ar ? "تصفح القائمة الكاملة  ←" : "Browse Full Menu  →");

        for (OrderType ot : OrderType.values()) {
            JLabel[] ls = typeLabels.get(ot);
            ls[0].setText(I18n.orderTypeLabel(ot));
            ls[1].setText(I18n.orderTypeDesc(ot));
            String feeTxt = ot.getDeliveryFee() > 0
                    ? (ar ? "رسوم التوصيل: " : "Delivery fee: ") + Theme.formatPrice(ot.getDeliveryFee()) + "  •  " + I18n.orderTypeTime(ot)
                    : (ar ? "بدون رسوم توصيل  •  " : "No delivery fee  •  ") + I18n.orderTypeTime(ot);
            ls[2].setText(feeTxt);
        }
        highlightOrderType();

        hbTitle.setText(ar ? "ركن الوجبات الصحية والدايت" : "Healthy & Diet Bowls");
        hbDesc.setText(ar ? "خيارات قليلة السعرات وغنية بالبروتين" : "Low-calorie, high-protein balanced meals");
        hbBtn.setText(ar ? "عرض الصحي" : "View Healthy");

        rbTitle.setText(ar ? "إعادة الطلب السريعة" : "Quick Reorder");
        quickReorderBtn.setText(ar ? "إعادة الطلب" : "Reorder Last");
        if (state.getLastOrder() != null) {
            lastOrderLabel.setText(ar
                    ? "آخر طلب " + state.getLastOrder().getOrderNumber() + " (" + Theme.formatPrice(state.getLastOrder().getTotal()) + ")"
                    : "Last order " + state.getLastOrder().getOrderNumber() + " (" + Theme.formatPrice(state.getLastOrder().getTotal()) + ")");
            quickReorderBtn.setEnabled(true);
        } else {
            lastOrderLabel.setText(ar ? "يتوفر بعد تأكيد أول طلب" : "Available after your first confirmed order");
            quickReorderBtn.setEnabled(false);
        }

        catHeading.setText(ar ? "تصفح حسب التصنيف" : "Browse by Category");
        for (int i = 0; i < cats.length; i++) {
            catBtns[i].setText(I18n.category(cats[i]));
        }

        popHeading.setText(ar ? "الأكثر طلباً" : "Popular Favorites");
        for (int i = 0; i < popularItems.size(); i++) {
            MenuItem item = popularItems.get(i);
            popNames[i].setText(I18n.itemName(item));
            popMeta[i].setText(Theme.formatPrice(item.getPrice()) + " • "
                    + item.getCalories() + (ar ? " سعرة • " : " kcal • ")
                    + item.getProteinGrams() + (ar ? "غ بروتين" : "g P"));
            popBtns[i].setText(ar ? "تخصيص وطلب" : "Customize & Order");
        }

        backBtn.setText(ar ? "→ العودة للترحيب" : "← Back to Welcome");
    }
}
