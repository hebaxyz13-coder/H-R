package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.data.MenuRepository;
import com.tastycorner.model.MenuItem;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 3: Bilingual searchable, filterable Menu with category chips, Diet/Healthy filter,
 * Favorites toggle & filter, full nutritional info (calories, protein, carbs),
 * and fixed-height non-stretching cards.
 */
public class MenuPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel title = new JLabel();
    private final JLabel countLabel = new JLabel();
    private final JLabel sLabel = new JLabel();
    private final JTextField searchField = new JTextField();
    private final RoundedButton clearBtn = new RoundedButton("", Theme.BG_LIGHT, Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK, null, 8);
    private final JCheckBox healthyCheck = new JCheckBox();
    private final JCheckBox favCheck = new JCheckBox();
    private final RoundedButton backBtn = RoundedButton.outline("");
    private final RoundedButton cartBtn = RoundedButton.accent("");

    private final Map<String, RoundedButton> categoryButtons = new HashMap<>();
    private final JPanel gridPanel = new JPanel();
    private final JPanel gridWrapper = new JPanel(new BorderLayout());
    private boolean updatingSearch = false;

    public MenuPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 24, 14, 24));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel headerRow = new JPanel(new BorderLayout(14, 0));
        headerRow.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        countLabel.setFont(Theme.FONT_SMALL);
        countLabel.setForeground(Theme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(countLabel);

        RoundedPanel searchBox = new RoundedPanel(14, Color.WHITE, Theme.BORDER, 1);
        searchBox.setLayout(new BorderLayout(6, 0));
        searchBox.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 6));
        searchBox.setPreferredSize(new Dimension(295, 38));
        sLabel.setFont(Theme.FONT_SMALL_BOLD);
        sLabel.setForeground(Theme.PRIMARY_DARK);
        searchField.setBorder(null);
        searchField.setFont(Theme.FONT_BODY);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applySearch(); }
            @Override public void removeUpdate(DocumentEvent e) { applySearch(); }
            @Override public void changedUpdate(DocumentEvent e) { applySearch(); }
        });
        clearBtn.setFont(Theme.FONT_TINY);
        clearBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        clearBtn.addActionListener(e -> {
            updatingSearch = true;
            searchField.setText("");
            updatingSearch = false;
            state.setSearchQuery("");
            state.setSelectedCategory("All");
            state.setHealthyFilterOnly(false);
            state.setFavoritesOnly(false);
            healthyCheck.setSelected(false);
            favCheck.setSelected(false);
            highlightCategoryButtons();
            renderGrid();
        });
        searchBox.add(sLabel, BorderLayout.LINE_START);
        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(clearBtn, BorderLayout.LINE_END);

        headerRow.add(titleBox, BorderLayout.LINE_START);
        headerRow.add(searchBox, BorderLayout.LINE_END);

        JPanel filtersRow = new JPanel(new BorderLayout(8, 0));
        filtersRow.setOpaque(false);
        JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 4));
        chipPanel.setOpaque(false);
        for (String cat : MenuRepository.CATEGORIES) {
            RoundedButton chip = RoundedButton.outline(cat);
            chip.setFont(Theme.FONT_SMALL_BOLD);
            chip.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
            chip.addActionListener(e -> {
                state.setSelectedCategory(cat);
                if (cat.equals("Healthy Bowls")) {
                    state.setHealthyFilterOnly(true);
                    healthyCheck.setSelected(true);
                } else {
                    state.setHealthyFilterOnly(false);
                    healthyCheck.setSelected(false);
                }
                highlightCategoryButtons();
                renderGrid();
            });
            categoryButtons.put(cat, chip);
            chipPanel.add(chip);
        }

        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.TRAILING, 10, 4));
        rightFilters.setOpaque(false);

        healthyCheck.setOpaque(false);
        healthyCheck.setFont(Theme.FONT_SMALL_BOLD);
        healthyCheck.setForeground(Theme.HEALTHY);
        healthyCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        healthyCheck.addActionListener(e -> {
            state.setHealthyFilterOnly(healthyCheck.isSelected());
            if (healthyCheck.isSelected()) {
                state.setSelectedCategory("All");
            }
            highlightCategoryButtons();
            renderGrid();
        });

        favCheck.setOpaque(false);
        favCheck.setFont(Theme.FONT_SMALL_BOLD);
        favCheck.setForeground(Theme.ACCENT_DARK);
        favCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        favCheck.addActionListener(e -> {
            state.setFavoritesOnly(favCheck.isSelected());
            renderGrid();
        });

        rightFilters.add(healthyCheck);
        rightFilters.add(favCheck);

        filtersRow.add(chipPanel, BorderLayout.CENTER);
        filtersRow.add(rightFilters, BorderLayout.LINE_END);

        top.add(headerRow);
        top.add(Box.createVerticalStrut(8));
        top.add(filtersRow);
        add(top, BorderLayout.NORTH);

        gridPanel.setOpaque(false);
        gridWrapper.setOpaque(false);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_HOME));
        cartBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_CART));
        footer.add(backBtn, BorderLayout.LINE_START);
        footer.add(cartBtn, BorderLayout.LINE_END);
        add(footer, BorderLayout.SOUTH);
    }

    private void applySearch() {
        if (updatingSearch) return;
        state.setSearchQuery(searchField.getText());
        renderGrid();
    }

    private void highlightCategoryButtons() {
        for (Map.Entry<String, RoundedButton> entry : categoryButtons.entrySet()) {
            entry.getValue().setText(I18n.category(entry.getKey()));
            boolean active = entry.getKey().equals(state.getSelectedCategory());
            if (active) {
                entry.getValue().setStyle(Theme.PRIMARY, Theme.PRIMARY_DARK, Color.WHITE, Theme.PRIMARY);
            } else {
                entry.getValue().setStyle(Color.WHITE, Theme.BG_LIGHT, Theme.PRIMARY_DARK, Theme.BORDER);
            }
        }
    }

    private void renderGrid() {
        boolean ar = I18n.isArabic();
        gridPanel.removeAll();
        List<MenuItem> items = MenuRepository.filter(
                state.getSelectedCategory(),
                state.getSearchQuery(),
                state.isHealthyFilterOnly()
        );
        if (state.isFavoritesOnly()) {
            items = items.stream()
                    .filter(it -> state.isFavorite(it.getId()))
                    .toList();
        }

        countLabel.setText(ar
                ? "عرض " + items.size() + " أصناف  •  نوع الطلب: " + I18n.orderTypeLabel(state.getOrderType())
                : "Showing " + items.size() + " dish" + (items.size() == 1 ? "" : "es")
                  + "  •  Order Type: " + I18n.orderTypeLabel(state.getOrderType()));

        if (items.isEmpty()) {
            gridPanel.setLayout(new GridBagLayout());
            RoundedPanel empty = new RoundedPanel(18, Color.WHITE, Theme.BORDER, 1);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));
            String emptyMsg = state.isFavoritesOnly()
                    ? (ar ? "لا توجد أطباق في المفضلة بعد." : "No favorite dishes saved yet.")
                    : (ar ? "لا توجد أطباق تطابق البحث أو الفلتر." : "No dishes match your search or filter.");
            String emptyHint = state.isFavoritesOnly()
                    ? (ar ? "اضغط على أيقونة القلب ♡ بجانب أي طبق لإضافته إلى مفضلتك." : "Tap the heart ♡ icon on any dish card to save it as a favorite.")
                    : (ar ? "جرّب مسح البحث أو اختيار تصنيف 'الكل'." : "Try clearing the search box or switching to 'All' categories.");
            JLabel msg = new JLabel(emptyMsg);
            msg.setFont(Theme.FONT_SUBTITLE);
            msg.setForeground(Theme.TEXT_PRIMARY);
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel hint = new JLabel(emptyHint);
            hint.setFont(Theme.FONT_BODY);
            hint.setForeground(Theme.TEXT_MUTED);
            hint.setAlignmentX(Component.CENTER_ALIGNMENT);
            RoundedButton reset = RoundedButton.primary(ar ? "عرض جميع الأطباق" : "Show All Dishes");
            reset.setAlignmentX(Component.CENTER_ALIGNMENT);
            reset.addActionListener(e -> {
                state.setSelectedCategory("All");
                state.setSearchQuery("");
                state.setHealthyFilterOnly(false);
                state.setFavoritesOnly(false);
                updatingSearch = true;
                searchField.setText("");
                updatingSearch = false;
                healthyCheck.setSelected(false);
                favCheck.setSelected(false);
                highlightCategoryButtons();
                renderGrid();
            });
            empty.add(msg);
            empty.add(Box.createVerticalStrut(8));
            empty.add(hint);
            empty.add(Box.createVerticalStrut(16));
            empty.add(reset);
            gridPanel.add(empty);
        } else if (items.size() == 1) {
            gridPanel.setLayout(new GridLayout(1, 1, 0, 12));
            gridPanel.add(createProductCard(items.get(0), true));
        } else {
            gridPanel.setLayout(new GridLayout(0, 2, 14, 14));
            for (MenuItem item : items) {
                gridPanel.add(createProductCard(item, false));
            }
        }
        gridPanel.applyComponentOrientation(I18n.getOrientation());
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createProductCard(MenuItem item, boolean wideSingleCard) {
        boolean ar = I18n.isArabic();
        boolean fav = state.isFavorite(item.getId());
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER, 1);
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 14));
        int cardH = wideSingleCard ? 202 : 186;
        card.setPreferredSize(new Dimension(wideSingleCard ? 920 : 480, cardH));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardH));

        int imgW = wideSingleCard ? 228 : 172;
        int imgH = wideSingleCard ? 168 : 144;
        JLabel img = new JLabel(ImageLoader.loadRoundedIcon(item.getImageFileName(), imgW, imgH, 14));
        img.setPreferredSize(new Dimension(imgW, imgH));
        img.setVerticalAlignment(SwingConstants.CENTER);

        JPanel info = new JPanel(new BorderLayout(0, 6));
        info.setOpaque(false);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        JPanel topTagBar = new JPanel(new BorderLayout(4, 0));
        topTagBar.setOpaque(false);
        topTagBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tagRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        tagRow.setOpaque(false);
        JLabel catTag = new JLabel(" " + I18n.category(item.getCategory()) + " ");
        catTag.setOpaque(true);
        catTag.setFont(Theme.FONT_TINY);
        catTag.setBackground(item.isHealthyBowl() ? Theme.HEALTHY_SOFT : Theme.BG_LIGHT);
        catTag.setForeground(item.isHealthyBowl() ? Theme.HEALTHY : Theme.PRIMARY_DARK);
        catTag.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));
        tagRow.add(catTag);

        if (item.isHealthyBowl() || item.getCalories() <= 200) {
            JLabel dietBadge = new JLabel(" " + I18n.dietTag(item.getDietTag()) + " ");
            dietBadge.setOpaque(true);
            dietBadge.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 10));
            dietBadge.setBackground(Theme.HEALTHY_SOFT);
            dietBadge.setForeground(new Color(0x06, 0x5F, 0x46));
            dietBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            tagRow.add(dietBadge);
        }

        RoundedButton favBtn = new RoundedButton(
                fav ? "♥" : "♡",
                fav ? Theme.ACCENT_SOFT : Color.WHITE,
                Theme.ACCENT_SOFT,
                fav ? Theme.ACCENT_DARK : Theme.TEXT_MUTED,
                fav ? Theme.ACCENT : Theme.BORDER,
                10
        );
        favBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        favBtn.setPreferredSize(new Dimension(32, 26));
        favBtn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        favBtn.setToolTipText(ar
                ? (fav ? "إزالة من المفضلة" : "إضافة للمفضلة")
                : (fav ? "Remove from Favorites" : "Add to Favorites"));
        favBtn.addActionListener(e -> {
            state.toggleFavorite(item.getId());
            renderGrid();
        });

        topTagBar.add(tagRow, BorderLayout.CENTER);
        topTagBar.add(favBtn, BorderLayout.LINE_END);

        JLabel name = new JLabel(I18n.itemName(item));
        name.setFont(wideSingleCard ? Theme.FONT_TITLE : Theme.FONT_SUBTITLE);
        name.setForeground(Theme.TEXT_PRIMARY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        int descWidth = wideSingleCard ? 460 : 210;
        JLabel desc = new JLabel(I18n.htmlDir("width:" + descWidth + "px", I18n.itemDesc(item)));
        desc.setFont(Theme.FONT_SMALL);
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        String nutTxt = ar
                ? item.getCalories() + " سعرة • " + item.getProteinGrams() + "غ بروتين • " + item.getCarbsGrams() + "غ كارب • " + item.getPrepMinutes() + " د"
                : item.getCalories() + " kcal • " + item.getProteinGrams() + "g P • " + item.getCarbsGrams() + "g C • " + item.getPrepMinutes() + " min";
        JLabel stats = new JLabel(nutTxt);
        stats.setFont(Theme.FONT_TINY);
        stats.setForeground(Theme.TEXT_MUTED);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        textStack.add(topTagBar);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(name);
        textStack.add(Box.createVerticalStrut(3));
        textStack.add(desc);
        textStack.add(Box.createVerticalStrut(5));
        textStack.add(stats);

        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setOpaque(false);
        bottomRow.setPreferredSize(new Dimension(200, 38));
        JLabel price = new JLabel(Theme.formatPrice(item.getPrice()));
        price.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 18));
        price.setForeground(Theme.PRIMARY_DARK);

        RoundedButton viewBtn = RoundedButton.accent(ar ? "تخصيص وإضافة" : "Customize & Add");
        viewBtn.setFont(Theme.FONT_SMALL_BOLD);
        viewBtn.setPreferredSize(new Dimension(144, 34));
        viewBtn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        viewBtn.addActionListener(e -> mainFrame.openProductDetails(item));

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 2));
        btnWrap.setOpaque(false);
        btnWrap.add(viewBtn);

        bottomRow.add(price, BorderLayout.LINE_START);
        bottomRow.add(btnWrap, BorderLayout.LINE_END);

        info.add(textStack, BorderLayout.CENTER);
        info.add(bottomRow, BorderLayout.SOUTH);

        card.add(img, BorderLayout.LINE_START);
        card.add(info, BorderLayout.CENTER);
        card.applyComponentOrientation(I18n.getOrientation());
        return card;
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        title.setText(ar ? "استكشف قائمة الطعام" : "Explore Our Menu");
        sLabel.setText(ar ? "بحث:" : "Search:");
        clearBtn.setText(ar ? "مسح" : "Clear");
        healthyCheck.setText(ar ? "دايت / قليل السعرات فقط" : "Diet / Low-Cal Only");
        favCheck.setText(ar ? "المفضلة فقط ♥" : "Favorites Only ♥");
        backBtn.setText(ar ? "→ العودة للرئيسية" : "← Back to Home");
        cartBtn.setText(ar ? "عرض السلة  ←" : "View Cart  →");

        updatingSearch = true;
        searchField.setText(state.getSearchQuery());
        updatingSearch = false;
        healthyCheck.setSelected(state.isHealthyFilterOnly());
        favCheck.setSelected(state.isFavoritesOnly());
        highlightCategoryButtons();
        renderGrid();
    }
}
