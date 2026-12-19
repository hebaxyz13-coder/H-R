package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.model.CartItem;
import com.tastycorner.model.MenuItem;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Step 4: Bilingual Product Details & Customization screen with clear nutritional card,
 * ingredient removal checkboxes, free kitchen notes, quantity selector, and live subtotal.
 */
public class ProductDetailsPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel photoLabel = new JLabel();
    private final JLabel nameLabel = new JLabel();
    private final JLabel categoryLabel = new JLabel();
    private final JLabel descLabel = new JLabel();
    private final JLabel nutritionLabel = new JLabel();
    private final JLabel priceLabel = new JLabel();
    private final JLabel ingHeader = new JLabel();
    private final JPanel ingredientsPanel = new JPanel();
    private final List<JCheckBox> removeCheckBoxes = new ArrayList<>();
    private final JLabel notesHeader = new JLabel();
    private final JTextArea notesArea = new JTextArea(3, 28);
    private final JLabel ql = new JLabel();
    private final JLabel qtyLabel = new JLabel("1", SwingConstants.CENTER);
    private final JLabel lineTotalLabel = new JLabel();
    private final RoundedButton addBtn = RoundedButton.accent("");
    private final RoundedButton backBtn = RoundedButton.outline("");

    private int quantity = 1;

    public ProductDetailsPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 28, 16, 28));

        RoundedPanel card = new RoundedPanel(22, Color.WHITE, Theme.BORDER, 1);
        card.setLayout(new BorderLayout(26, 0));
        card.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(390, 440));
        photoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel nutBox = new RoundedPanel(12, Theme.BG_LIGHT, Theme.BORDER, 1);
        nutBox.setLayout(new BorderLayout());
        nutBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        nutBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        nutBox.setMaximumSize(new Dimension(390, 58));
        nutritionLabel.setFont(Theme.FONT_SMALL_BOLD);
        nutritionLabel.setForeground(Theme.PRIMARY_DARK);
        nutBox.add(nutritionLabel, BorderLayout.CENTER);

        descLabel.setFont(Theme.FONT_BODY);
        descLabel.setForeground(Theme.TEXT_MUTED);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(photoLabel);
        left.add(Box.createVerticalStrut(12));
        left.add(nutBox);
        left.add(Box.createVerticalStrut(10));
        left.add(descLabel);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        categoryLabel.setFont(Theme.FONT_TINY);
        categoryLabel.setForeground(Theme.ACCENT_DARK);
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameLabel.setFont(Theme.FONT_HERO);
        nameLabel.setForeground(Theme.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        priceLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        priceLabel.setForeground(Theme.PRIMARY_DARK);
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ingHeader.setFont(Theme.FONT_BODY_BOLD);
        ingHeader.setForeground(Theme.TEXT_PRIMARY);
        ingHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        ingredientsPanel.setOpaque(false);
        ingredientsPanel.setLayout(new GridLayout(0, 2, 8, 6));
        ingredientsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        notesHeader.setFont(Theme.FONT_BODY_BOLD);
        notesHeader.setForeground(Theme.TEXT_PRIMARY);
        notesHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        notesArea.setFont(Theme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        JPanel qtyAndAdd = new JPanel(new BorderLayout(12, 0));
        qtyAndAdd.setOpaque(false);
        qtyAndAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        qtyAndAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel qtyBox = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        qtyBox.setOpaque(false);
        ql.setFont(Theme.FONT_BODY_BOLD);
        RoundedButton minus = RoundedButton.outline(" − ");
        minus.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        minus.addActionListener(e -> {
            if (quantity > 1) {
                quantity--;
                updateTotals();
            }
        });
        qtyLabel.setFont(Theme.FONT_SUBTITLE);
        qtyLabel.setPreferredSize(new Dimension(32, 30));
        RoundedButton plus = RoundedButton.outline(" + ");
        plus.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        plus.addActionListener(e -> {
            if (quantity < 20) {
                quantity++;
                updateTotals();
            }
        });
        qtyBox.add(ql);
        qtyBox.add(minus);
        qtyBox.add(qtyLabel);
        qtyBox.add(plus);

        lineTotalLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 17));
        lineTotalLabel.setForeground(Theme.PRIMARY_DARK);

        addBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        addBtn.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        addBtn.addActionListener(e -> saveToCart());

        JPanel rightAction = new JPanel(new FlowLayout(FlowLayout.TRAILING, 12, 0));
        rightAction.setOpaque(false);
        rightAction.add(lineTotalLabel);
        rightAction.add(addBtn);

        qtyAndAdd.add(qtyBox, BorderLayout.LINE_START);
        qtyAndAdd.add(rightAction, BorderLayout.LINE_END);

        right.add(categoryLabel);
        right.add(Box.createVerticalStrut(4));
        right.add(nameLabel);
        right.add(Box.createVerticalStrut(4));
        right.add(priceLabel);
        right.add(Box.createVerticalStrut(14));
        right.add(ingHeader);
        right.add(Box.createVerticalStrut(8));
        right.add(ingredientsPanel);
        right.add(Box.createVerticalStrut(14));
        right.add(notesHeader);
        right.add(Box.createVerticalStrut(6));
        right.add(notesScroll);
        right.add(Box.createVerticalGlue());
        right.add(qtyAndAdd);

        card.add(left, BorderLayout.LINE_START);
        card.add(right, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> {
            state.setEditingCartIndex(-1);
            mainFrame.navigateTo(MainFrame.STEP_MENU);
        });
        footer.add(backBtn, BorderLayout.LINE_START);
        add(footer, BorderLayout.SOUTH);
    }

    private void saveToCart() {
        MenuItem item = state.getSelectedItem();
        if (item == null) return;
        List<String> removed = new ArrayList<>();
        for (JCheckBox cb : removeCheckBoxes) {
            if (cb.isSelected()) {
                removed.add(cb.getActionCommand()); // Always store canonical English key
            }
        }
        CartItem cartItem = new CartItem(item, quantity, removed, notesArea.getText());
        state.addOrUpdateCartItem(cartItem);
        mainFrame.navigateTo(MainFrame.STEP_CART);
    }

    private void updateTotals() {
        qtyLabel.setText(String.valueOf(quantity));
        MenuItem item = state.getSelectedItem();
        if (item != null) {
            lineTotalLabel.setText(I18n.t("Total: ", "المجموع: ") + Theme.formatPrice(item.getPrice() * quantity));
        }
    }

    @Override
    public void refresh() {
        MenuItem item = state.getSelectedItem();
        if (item == null) return;
        boolean ar = I18n.isArabic();

        photoLabel.setIcon(ImageLoader.loadRoundedIcon(item.getImageFileName(), 386, 286, 18));
        categoryLabel.setText(I18n.category(item.getCategory()) + "  •  " + I18n.dietTag(item.getDietTag()));
        nameLabel.setText(I18n.itemName(item));
        priceLabel.setText(Theme.formatPrice(item.getPrice()));
        nutritionLabel.setText(I18n.htmlDir("",
                ar ? "القيمة الغذائية: " + item.getCalories() + " سعرة &nbsp;|&nbsp; " + item.getProteinGrams() + "غ بروتين &nbsp;|&nbsp; " + item.getCarbsGrams() + "غ كارب<br/>مدة التحضير التقريبية: " + item.getPrepMinutes() + " دقيقة"
                   : "Nutrition: " + item.getCalories() + " kcal &nbsp;|&nbsp; " + item.getProteinGrams() + "g Protein &nbsp;|&nbsp; " + item.getCarbsGrams() + "g Carbs<br/>Estimated Prep Time: " + item.getPrepMinutes() + " min"));
        descLabel.setText(I18n.htmlDir("width:365px", I18n.itemDesc(item)));

        ingHeader.setText(ar ? "تعديل المكونات (حدد أي مكون لإزالته):" : "Customize Ingredients (check any item to REMOVE):");
        notesHeader.setText(ar ? "ملاحظات حرة للمطبخ (اختياري):" : "Free Kitchen Notes (optional):");
        ql.setText(ar ? "الكمية:" : "Quantity:");
        backBtn.setText(ar ? "→ العودة للقائمة" : "← Back to Menu");

        CartItem editing = null;
        if (state.getEditingCartIndex() >= 0 && state.getEditingCartIndex() < state.getCart().size()) {
            editing = state.getCart().get(state.getEditingCartIndex());
        }

        ingredientsPanel.removeAll();
        removeCheckBoxes.clear();
        for (String ing : item.getDefaultIngredients()) {
            JCheckBox cb = new JCheckBox(ar ? "بدون " + I18n.ingredient(ing) : "No " + ing);
            cb.setActionCommand(ing);
            cb.setOpaque(false);
            cb.setFont(Theme.FONT_BODY);
            cb.setForeground(Theme.TEXT_PRIMARY);
            if (editing != null && editing.getRemovedIngredients().contains(ing)) {
                cb.setSelected(true);
            }
            removeCheckBoxes.add(cb);
            ingredientsPanel.add(cb);
        }

        if (editing != null) {
            quantity = editing.getQuantity();
            notesArea.setText(editing.getNotes());
            addBtn.setText(ar ? "تحديث العنصر  ←" : "Update Cart Item  →");
        } else {
            quantity = 1;
            notesArea.setText("");
            addBtn.setText(ar ? "إضافة إلى السلة  ←" : "Add to Cart  →");
        }

        updateTotals();
        ingredientsPanel.applyComponentOrientation(I18n.getOrientation());
        ingredientsPanel.revalidate();
        ingredientsPanel.repaint();
    }
}
