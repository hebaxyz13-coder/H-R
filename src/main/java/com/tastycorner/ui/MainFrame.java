package com.tastycorner.ui;

import com.tastycorner.data.AppState;
import com.tastycorner.model.MenuItem;
import com.tastycorner.ui.components.StepperHeader;
import com.tastycorner.ui.screens.*;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window hosting the fixed StepperHeader and all 8 screens via CardLayout,
 * with live English/Arabic (LTR/RTL) switching without losing any user data.
 */
public class MainFrame extends JFrame {
    public static final int STEP_WELCOME = 0;
    public static final int STEP_HOME = 1;
    public static final int STEP_MENU = 2;
    public static final int STEP_DETAILS = 3;
    public static final int STEP_CART = 4;
    public static final int STEP_CUSTOMER = 5;
    public static final int STEP_REVIEW = 6;
    public static final int STEP_CONFIRMATION = 7;

    private static final String[] CARD_NAMES = {
            "welcome", "home", "menu", "details", "cart", "customer", "review", "confirmation"
    };

    private final AppState state = new AppState();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);
    private final StepperHeader stepperHeader;
    private final ScreenPanel[] screens = new ScreenPanel[CARD_NAMES.length];
    private int currentStep = STEP_WELCOME;

    public MainFrame() {
        super("Tasty Corner – Restaurant Ordering System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 740);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);

        getContentPane().setBackground(Theme.BG_LIGHT);
        setLayout(new BorderLayout());

        stepperHeader = new StepperHeader(
                this::navigateTo,
                () -> navigateTo(STEP_CART),
                this::toggleLanguage
        );
        add(stepperHeader, BorderLayout.NORTH);

        cardsPanel.setBackground(Theme.BG_LIGHT);

        WelcomePanel welcome = new WelcomePanel(state, this);
        HomePanel home = new HomePanel(state, this);
        MenuPanel menu = new MenuPanel(state, this);
        ProductDetailsPanel details = new ProductDetailsPanel(state, this);
        CartPanel cart = new CartPanel(state, this);
        CustomerDetailsPanel customer = new CustomerDetailsPanel(state, this);
        OrderReviewPanel review = new OrderReviewPanel(state, this);
        ConfirmationPanel confirmation = new ConfirmationPanel(state, this);

        JPanel[] panels = { welcome, home, menu, details, cart, customer, review, confirmation };
        for (int i = 0; i < panels.length; i++) {
            screens[i] = (ScreenPanel) panels[i];
            cardsPanel.add(panels[i], CARD_NAMES[i]);
        }

        add(cardsPanel, BorderLayout.CENTER);
        navigateTo(STEP_WELCOME);
    }

    public void toggleLanguage() {
        I18n.toggle();
        setTitle(I18n.t(
                "Tasty Corner – Restaurant Ordering System",
                "تيستي كورنر – نظام طلب الطعام"
        ));
        applyOrientationTree(getContentPane(), I18n.getOrientation());
        screens[currentStep].refresh();
        stepperHeader.updateState(currentStep, state.getTotalCartQuantity());
        revalidate();
        repaint();
    }

    private void applyOrientationTree(Component comp, ComponentOrientation orientation) {
        comp.setComponentOrientation(orientation);
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyOrientationTree(child, orientation);
            }
        }
    }

    public void navigateTo(int step) {
        if (step < 0 || step >= CARD_NAMES.length) return;
        this.currentStep = step;
        screens[step].refresh();
        applyOrientationTree(cardsPanel, I18n.getOrientation());
        cardLayout.show(cardsPanel, CARD_NAMES[step]);
        stepperHeader.updateState(step, state.getTotalCartQuantity());
    }

    public void updateHeaderBadgeOnly(int step) {
        stepperHeader.updateState(step, state.getTotalCartQuantity());
    }

    public void openProductDetails(MenuItem item) {
        state.setSelectedItem(item);
        state.setEditingCartIndex(-1);
        navigateTo(STEP_DETAILS);
    }

    public void openCartItemForEdit(int cartIndex) {
        if (cartIndex >= 0 && cartIndex < state.getCart().size()) {
            state.setSelectedItem(state.getCart().get(cartIndex).getMenuItem());
            state.setEditingCartIndex(cartIndex);
            navigateTo(STEP_DETAILS);
        }
    }

    public void performQuickReorder() {
        if (state.loadLastOrderIntoCart()) {
            navigateTo(STEP_CART);
        } else {
            JOptionPane.showMessageDialog(this,
                    I18n.t(
                            "No previous order found yet. Place your first order to enable Quick Reorder!",
                            "لا يوجد طلب سابق بعد. أتمم أول طلب لتفعيل إعادة الطلب السريعة!"
                    ),
                    I18n.t("Quick Reorder", "إعادة الطلب السريعة"),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
