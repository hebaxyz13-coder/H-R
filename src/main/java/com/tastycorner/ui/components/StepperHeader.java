package com.tastycorner.ui.components;

import com.tastycorner.util.I18n;
import com.tastycorner.util.ImageLoader;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

/**
 * Fixed top navigation bar displaying the Tasty Corner logo, 8-step order progress,
 * live Cart badge, and instant EN / العربية language switcher.
 */
public class StepperHeader extends JPanel {
    private static final String[] STEP_EN = {
            "Welcome", "Home", "Menu", "Details", "Cart", "Customer", "Summary", "Done"
    };
    private static final String[] STEP_AR = {
            "ترحيب", "الرئيسية", "القائمة", "التفاصيل", "السلة", "الزبون", "الملخص", "تم"
    };

    private final IntConsumer onStepSelected;
    private final Runnable onCartClicked;
    private final Runnable onLanguageToggle;
    private int currentStep = 0;

    private final JLabel titleLabel = new JLabel("Tasty Corner");
    private final JLabel cartBadgeLabel = new JLabel("Cart (0)");
    private final JLabel langLabel = new JLabel("العربية");
    private final StepBadge[] stepBadges = new StepBadge[STEP_EN.length];
    private final JLabel[] arrows = new JLabel[STEP_EN.length - 1];

    public StepperHeader(IntConsumer onStepSelected, Runnable onCartClicked, Runnable onLanguageToggle) {
        this.onStepSelected = onStepSelected;
        this.onCartClicked = onCartClicked;
        this.onLanguageToggle = onLanguageToggle;

        setLayout(new BorderLayout(8, 0));
        setBackground(Theme.PRIMARY);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        // Brand logo + name
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        brandPanel.setOpaque(false);
        JLabel logoLabel = new JLabel(ImageLoader.loadContainedIcon("logo.png", 32, 32));
        titleLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        brandPanel.add(logoLabel);
        brandPanel.add(titleLabel);
        brandPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        brandPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onStepSelected.accept(0);
            }
        });

        // 8-step stepper
        JPanel stepsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        stepsContainer.setOpaque(false);
        for (int i = 0; i < STEP_EN.length; i++) {
            final int idx = i;
            StepBadge badge = new StepBadge(i + 1, STEP_EN[i]);
            badge.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (idx <= 4 || idx <= currentStep) {
                        onStepSelected.accept(idx);
                    }
                }
            });
            stepBadges[i] = badge;
            stepsContainer.add(badge);
            if (i < STEP_EN.length - 1) {
                JLabel arrow = new JLabel("›");
                arrow.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 13));
                arrow.setForeground(Theme.PRIMARY_SOFT);
                arrows[i] = arrow;
                stepsContainer.add(arrow);
            }
        }

        // Right/Trailing controls: Language Switcher + Cart Pill
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        rightControls.setOpaque(false);

        RoundedPanel langPill = new RoundedPanel(16, Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT, 1);
        langPill.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        langLabel.setFont(Theme.FONT_TINY);
        langLabel.setForeground(Color.WHITE);
        langPill.add(langLabel);
        langPill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        langPill.setToolTipText("Switch Language / تبديل اللغة");
        langPill.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onLanguageToggle.run();
            }
        });

        RoundedPanel cartPill = new RoundedPanel(16, Theme.ACCENT, Theme.ACCENT, 0);
        cartPill.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        cartBadgeLabel.setFont(Theme.FONT_TINY);
        cartBadgeLabel.setForeground(Color.WHITE);
        cartPill.add(cartBadgeLabel);
        cartPill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cartPill.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onCartClicked.run();
            }
        });

        rightControls.add(langPill);
        rightControls.add(cartPill);

        add(brandPanel, BorderLayout.LINE_START);
        add(stepsContainer, BorderLayout.CENTER);
        add(rightControls, BorderLayout.LINE_END);

        updateState(0, 0);
    }

    public void updateState(int activeStep, int cartCount) {
        this.currentStep = activeStep;
        boolean ar = I18n.isArabic();
        titleLabel.setText(ar ? "تيستي كورنر" : "Tasty Corner");
        langLabel.setText(ar ? "EN" : "العربية");
        cartBadgeLabel.setText(ar ? "السلة (" + cartCount + ")" : "Cart (" + cartCount + ")");

        for (JLabel arrow : arrows) {
            arrow.setText(ar ? "‹" : "›");
        }

        for (int i = 0; i < stepBadges.length; i++) {
            stepBadges[i].setLabelText(ar ? STEP_AR[i] : STEP_EN[i]);
            if (i == activeStep) {
                stepBadges[i].setState(StepState.ACTIVE);
            } else if (i < activeStep) {
                stepBadges[i].setState(StepState.COMPLETED);
            } else {
                stepBadges[i].setState(StepState.UPCOMING);
            }
        }
        applyComponentOrientation(I18n.getOrientation());
        revalidate();
        repaint();
    }

    private enum StepState { ACTIVE, COMPLETED, UPCOMING }

    private static class StepBadge extends JPanel {
        private final JLabel numLabel;
        private final JLabel textLabel;
        private Color circleBg = Theme.PRIMARY_DARK;
        private Color textColor = Color.WHITE;

        StepBadge(int num, String label) {
            setLayout(new FlowLayout(FlowLayout.LEADING, 3, 2));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            numLabel = new JLabel(String.valueOf(num), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(circleBg);
                    g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            numLabel.setPreferredSize(new Dimension(18, 18));
            numLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 10));
            numLabel.setForeground(Color.WHITE);

            textLabel = new JLabel(label);
            textLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
            add(numLabel);
            add(textLabel);
        }

        void setLabelText(String text) {
            textLabel.setText(text);
        }

        void setState(StepState state) {
            switch (state) {
                case ACTIVE -> {
                    circleBg = Theme.ACCENT;
                    numLabel.setForeground(Color.WHITE);
                    textColor = Color.WHITE;
                    textLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
                }
                case COMPLETED -> {
                    circleBg = Theme.SUCCESS;
                    numLabel.setForeground(Color.WHITE);
                    textColor = new Color(0xE0, 0xF2, 0xFE);
                    textLabel.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
                }
                case UPCOMING -> {
                    circleBg = Theme.PRIMARY_DARK;
                    numLabel.setForeground(Theme.PRIMARY_SOFT);
                    textColor = Theme.PRIMARY_SOFT;
                    textLabel.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
                }
            }
            textLabel.setForeground(textColor);
            repaint();
        }
    }
}
