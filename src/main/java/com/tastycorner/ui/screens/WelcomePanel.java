package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Step 1: Bilingual Welcome screen introducing Tasty Corner with clear primary action and Quick Reorder.
 */
public class WelcomePanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel pill = new JLabel();
    private final JLabel title = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final RoundedButton startBtn = RoundedButton.accent("");
    private final RoundedButton reorderBtn = RoundedButton.outline("");
    private final JLabel footerNote = new JLabel();

    private final JLabel[] featTitles = new JLabel[4];
    private final JLabel[] featDescs = new JLabel[4];
    private final JLabel[] photoCaps = new JLabel[4];

    public WelcomePanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 34, 24, 34));

        RoundedPanel heroCard = new RoundedPanel(24, Color.WHITE, Theme.BORDER, 1);
        heroCard.setLayout(new BorderLayout(26, 0));
        heroCard.setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        heroCard.setPreferredSize(new Dimension(990, 520));

        // Content column
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(new JLabel(ImageLoader.loadContainedIcon("logo.png", 60, 60)));
        pill.setOpaque(true);
        pill.setBackground(Theme.ACCENT_SOFT);
        pill.setForeground(Theme.ACCENT_DARK);
        pill.setFont(Theme.FONT_TINY);
        pill.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        brandRow.add(pill);

        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 34));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        subtitle.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 14));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel features = new JPanel(new GridLayout(2, 2, 10, 10));
        features.setOpaque(false);
        features.setAlignmentX(Component.LEFT_ALIGNMENT);
        features.setMaximumSize(new Dimension(460, 104));
        for (int i = 0; i < 4; i++) {
            RoundedPanel p = new RoundedPanel(12, Theme.BG_LIGHT, Theme.BORDER, 1);
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            featTitles[i] = new JLabel();
            featTitles[i].setFont(Theme.FONT_SMALL_BOLD);
            featTitles[i].setForeground(Theme.PRIMARY_DARK);
            featDescs[i] = new JLabel();
            featDescs[i].setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
            featDescs[i].setForeground(Theme.TEXT_MUTED);
            p.add(featTitles[i]);
            p.add(featDescs[i]);
            features.add(p);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 15));
        startBtn.setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 24));
        startBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.STEP_HOME));

        reorderBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        reorderBtn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        reorderBtn.addActionListener(e -> mainFrame.performQuickReorder());

        btnRow.add(startBtn);
        btnRow.add(reorderBtn);

        footerNote.setFont(Theme.FONT_SMALL);
        footerNote.setForeground(Theme.TEXT_MUTED);
        footerNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(brandRow);
        left.add(Box.createVerticalStrut(18));
        left.add(title);
        left.add(Box.createVerticalStrut(12));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(18));
        left.add(features);
        left.add(Box.createVerticalStrut(24));
        left.add(btnRow);
        left.add(Box.createVerticalGlue());
        left.add(footerNote);

        // Visual showcase collage (2x2 real photos)
        JPanel right = new JPanel(new GridLayout(2, 2, 12, 12));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(420, 440));
        String[] imgs = { "burger_classic.png", "bowl_green.png", "pizza_margherita.png", "drink_berry.png" };
        for (int i = 0; i < 4; i++) {
            RoundedPanel tile = new RoundedPanel(16, Theme.BG_LIGHT, Theme.BORDER, 1);
            tile.setLayout(new BorderLayout(0, 4));
            tile.setBorder(BorderFactory.createEmptyBorder(6, 6, 8, 6));
            JLabel pic = new JLabel(ImageLoader.loadRoundedIcon(imgs[i], 188, 146, 12));
            pic.setHorizontalAlignment(SwingConstants.CENTER);
            photoCaps[i] = new JLabel("", SwingConstants.CENTER);
            photoCaps[i].setFont(Theme.FONT_SMALL_BOLD);
            photoCaps[i].setForeground(Theme.TEXT_PRIMARY);
            tile.add(pic, BorderLayout.CENTER);
            tile.add(photoCaps[i], BorderLayout.SOUTH);
            right.add(tile);
        }

        heroCard.add(left, BorderLayout.CENTER);
        heroCard.add(right, BorderLayout.LINE_END);
        add(heroCard);
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        pill.setText(ar ? "  طازج • سريع • أسعار واضحة  " : "  FRESH • FAST • CLEAR PRICING  ");
        title.setText(I18n.htmlDir("",
                ar ? "أهلاً بك في<br/><span style='color:#0284C7'>تيستي كورنر</span>"
                   : "Welcome to<br/><span style='color:#0284C7'>Tasty Corner</span>"));
        subtitle.setText(I18n.htmlDir("width:390px",
                ar ? "اطلب البرغر الطازج والبيتزا والأطباق الصحية والباستا والمشروبات والحلويات عبر 8 خطوات سهلة تدعم اللغتين العربية والإنجليزية."
                   : "Order freshly prepared burgers, artisan pizza, diet-friendly healthy bowls, pasta, drinks, and desserts in a simple 8-step bilingual experience."));

        String[][] feats = {
            { "Real Photos", "Offline HD dish photos", "صور حقيقية", "صور أطباق عالية الجودة دون إنترنت" },
            { "Diet & Nutrition", "Calories, protein & carbs", "الدايت والتغذية", "سعرات وبروتين وكربوهيدرات واضحة" },
            { "Customize Easy", "Remove items + free notes", "تخصيص مرن", "إزالة مكونات + ملاحظات حرة" },
            { "Full Cost Clarity", "Tax & delivery shown upfront", "شفافية الأسعار", "عرض الضريبة والتوصيل مسبقاً" }
        };
        for (int i = 0; i < 4; i++) {
            featTitles[i].setText(ar ? feats[i][2] : feats[i][0]);
            featDescs[i].setText(ar ? feats[i][3] : feats[i][1]);
        }

        String[][] caps = {
            { "Classic Beef Burger", "برغر لحم كلاسيك" },
            { "Healthy Green Bowl", "طبق صحي أخضر" },
            { "Margherita Pizza", "بيتزا مارغريتا" },
            { "Berry Fizz", "توت فوار منعش" }
        };
        for (int i = 0; i < 4; i++) {
            photoCaps[i].setText(ar ? caps[i][1] : caps[i][0]);
        }

        startBtn.setText(ar ? "ابدأ الطلب  ←" : "Start Ordering  →");
        boolean hasLast = state.getLastOrder() != null;
        reorderBtn.setEnabled(hasLast);
        reorderBtn.setText(hasLast
                ? (ar ? "إعادة طلب (" + state.getLastOrder().getOrderNumber() + ")"
                      : "Quick Reorder (" + state.getLastOrder().getOrderNumber() + ")")
                : I18n.t("Quick Reorder", "إعادة الطلب السريعة"));

        footerNote.setText(ar
                ? "نظام تيستي كورنر لطلب الطعام • يعمل 100% دون إنترنت"
                : "Tasty Corner Restaurant Ordering System • 100% Offline Ready");
    }
}
