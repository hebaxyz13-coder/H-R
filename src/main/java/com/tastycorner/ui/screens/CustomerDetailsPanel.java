package com.tastycorner.ui.screens;

import com.tastycorner.data.AppState;
import com.tastycorner.model.OrderType;
import com.tastycorner.model.PaymentMethod;
import com.tastycorner.model.SavedCard;
import com.tastycorner.ui.MainFrame;
import com.tastycorner.ui.components.DeliveryMapDialog;
import com.tastycorner.ui.components.RoundedButton;
import com.tastycorner.ui.components.RoundedPanel;
import com.tastycorner.util.I18n;
import com.tastycorner.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.Map;

/**
 * Step 6: Bilingual Customer Details, Interactive Delivery Location Map,
 * and Demo Payment Method selector with Visa / Mastercard masked card entry.
 * Full card numbers and CVV are cleared immediately after validation and NEVER stored.
 */
public class CustomerDetailsPanel extends JPanel implements ScreenPanel {
    private final AppState state;
    private final MainFrame mainFrame;

    private final JLabel title = new JLabel();
    private final JLabel orderTypeBadge = new JLabel();
    private final JLabel sec1 = new JLabel();
    private final JLabel nameLbl = new JLabel();
    private final JLabel phoneLbl = new JLabel();
    private final JLabel locationLabel = new JLabel();
    private final JLabel notesLbl = new JLabel();
    private final JLabel sec2 = new JLabel();
    private final JLabel payNote = new JLabel();

    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField locationField = new JTextField();
    private final RoundedButton mapBtn = RoundedButton.primary("");
    private final JLabel mapStatusBadge = new JLabel();
    private final JTextArea notesField = new JTextArea(2, 24);
    private final JLabel errorBanner = new JLabel();

    private final Map<PaymentMethod, JRadioButton> payRadios = new EnumMap<>(PaymentMethod.class);
    private final Map<PaymentMethod, JLabel> paySubs = new EnumMap<>(PaymentMethod.class);

    // Inline Card Entry Panel (shown only when Visa or Mastercard is selected & not yet saved/editing)
    private final RoundedPanel cardFormPanel = new RoundedPanel(14, new Color(0xF0, 0xF9, 0xFF), Theme.PRIMARY, 1);
    private final JLabel cardFormTitle = new JLabel();
    private final JLabel cardHolderLbl = new JLabel();
    private final JLabel cardNumLbl = new JLabel();
    private final JLabel expiryLbl = new JLabel();
    private final JLabel cvvLbl = new JLabel();
    private final JTextField cardHolderField = new JTextField();
    private final JTextField cardNumberField = new JTextField();
    private final JTextField expiryField = new JTextField();
    private final JPasswordField cvvField = new JPasswordField();
    private final JLabel cardErrorLabel = new JLabel();
    private final RoundedButton saveCardBtn = RoundedButton.accent("");
    private final RoundedButton cancelCardBtn = RoundedButton.outline("");

    // Saved Masked Card Display
    private final RoundedPanel savedCardPanel = new RoundedPanel(12, Theme.SUCCESS_SOFT, Theme.SUCCESS, 1);
    private final JLabel savedCardLabel = new JLabel();
    private final RoundedButton changeCardBtn = RoundedButton.outline("");
    private final RoundedButton removeCardBtn = new RoundedButton("", Theme.DANGER_SOFT, new Color(0xFE, 0xCA, 0xCA), Theme.DANGER, null, 8);

    private boolean editingCard = false;

    private final RoundedButton backBtn = RoundedButton.outline("");
    private final RoundedButton nextBtn = RoundedButton.accent("");

    public CustomerDetailsPanel(AppState state, MainFrame mainFrame) {
        this.state = state;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 30, 14, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        orderTypeBadge.setOpaque(true);
        orderTypeBadge.setBackground(Theme.PRIMARY_SOFT);
        orderTypeBadge.setForeground(Theme.PRIMARY_DARK);
        orderTypeBadge.setFont(Theme.FONT_SMALL_BOLD);
        orderTypeBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        header.add(title, BorderLayout.LINE_START);
        header.add(orderTypeBadge, BorderLayout.LINE_END);
        add(header, BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(20, Color.WHITE, Theme.BORDER, 1);
        formCard.setLayout(new BorderLayout(24, 0));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Left column: Contact Info + Interactive Delivery Location
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        sec1.setFont(Theme.FONT_SUBTITLE);
        sec1.setForeground(Theme.PRIMARY_DARK);
        sec1.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleLabel(nameLbl);
        styleLabel(phoneLbl);
        styleLabel(locationLabel);
        styleLabel(notesLbl);
        styleInput(nameField);
        styleInput(phoneField);
        styleInput(locationField);

        JPanel locHeaderRow = new JPanel(new BorderLayout(8, 0));
        locHeaderRow.setOpaque(false);
        locHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        locHeaderRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mapBtn.setFont(Theme.FONT_TINY);
        mapBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        mapBtn.addActionListener(e -> openMapDialog());
        locHeaderRow.add(locationLabel, BorderLayout.LINE_START);
        locHeaderRow.add(mapBtn, BorderLayout.LINE_END);

        mapStatusBadge.setOpaque(true);
        mapStatusBadge.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
        mapStatusBadge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        mapStatusBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        mapStatusBadge.setVisible(false);

        notesField.setFont(Theme.FONT_BODY);
        notesField.setLineWrap(true);
        notesField.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notesField);
        notesScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        errorBanner.setOpaque(true);
        errorBanner.setBackground(Theme.DANGER_SOFT);
        errorBanner.setForeground(Theme.DANGER);
        errorBanner.setFont(Theme.FONT_SMALL_BOLD);
        errorBanner.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        errorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorBanner.setVisible(false);

        left.add(sec1);
        left.add(Box.createVerticalStrut(10));
        left.add(nameLbl);
        left.add(nameField);
        left.add(Box.createVerticalStrut(10));
        left.add(phoneLbl);
        left.add(phoneField);
        left.add(Box.createVerticalStrut(10));
        left.add(locHeaderRow);
        left.add(Box.createVerticalStrut(4));
        left.add(locationField);
        left.add(Box.createVerticalStrut(5));
        left.add(mapStatusBadge);
        left.add(Box.createVerticalStrut(10));
        left.add(notesLbl);
        left.add(notesScroll);
        left.add(Box.createVerticalStrut(10));
        left.add(errorBanner);

        // Right column: Payment Method + Visa/Mastercard Form + Masked Saved Card
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(415, 420));

        sec2.setFont(Theme.FONT_SUBTITLE);
        sec2.setForeground(Theme.PRIMARY_DARK);
        sec2.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(sec2);
        right.add(Box.createVerticalStrut(8));

        ButtonGroup group = new ButtonGroup();
        JPanel radioGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        radioGrid.setOpaque(false);
        radioGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        radioGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        for (PaymentMethod pm : PaymentMethod.values()) {
            RoundedPanel opt = new RoundedPanel(12, Theme.BG_LIGHT, Theme.BORDER, 1);
            opt.setLayout(new BorderLayout(4, 2));
            opt.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

            JRadioButton rb = new JRadioButton();
            rb.setOpaque(false);
            rb.setFont(Theme.FONT_SMALL_BOLD);
            rb.setForeground(Theme.TEXT_PRIMARY);
            rb.addActionListener(e -> {
                state.setPaymentMethod(pm);
                editingCard = pm.isCard() && (state.getSavedCard() == null || state.getSavedCard().getBrand() != pm);
                cardErrorLabel.setVisible(false);
                updateCardPanelVisibility();
            });
            group.add(rb);
            payRadios.put(pm, rb);

            JLabel sub = new JLabel();
            sub.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 10));
            sub.setForeground(Theme.TEXT_MUTED);
            paySubs.put(pm, sub);

            opt.add(rb, BorderLayout.NORTH);
            opt.add(sub, BorderLayout.CENTER);
            radioGrid.add(opt);
        }
        right.add(radioGrid);
        right.add(Box.createVerticalStrut(10));

        // Build inline card form panel
        buildCardFormPanel();
        right.add(cardFormPanel);

        // Build masked saved card display
        savedCardPanel.setLayout(new BorderLayout(8, 6));
        savedCardPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        savedCardPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        savedCardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        savedCardLabel.setFont(Theme.FONT_SMALL_BOLD);
        savedCardLabel.setForeground(new Color(0x06, 0x5F, 0x46));
        JPanel savedBtns = new JPanel(new FlowLayout(FlowLayout.TRAILING, 6, 0));
        savedBtns.setOpaque(false);
        changeCardBtn.setFont(Theme.FONT_TINY);
        changeCardBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        changeCardBtn.addActionListener(e -> {
            editingCard = true;
            clearSensitiveCardInputs();
            cardErrorLabel.setVisible(false);
            updateCardPanelVisibility();
        });
        removeCardBtn.setFont(Theme.FONT_TINY);
        removeCardBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        removeCardBtn.addActionListener(e -> {
            state.setSavedCard(null);
            editingCard = true;
            clearSensitiveCardInputs();
            updateCardPanelVisibility();
        });
        savedBtns.add(changeCardBtn);
        savedBtns.add(removeCardBtn);
        savedCardPanel.add(savedCardLabel, BorderLayout.CENTER);
        savedCardPanel.add(savedBtns, BorderLayout.SOUTH);
        right.add(savedCardPanel);

        right.add(Box.createVerticalStrut(8));
        payNote.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        payNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(payNote);

        JScrollPane rightScroll = new JScrollPane(right);
        rightScroll.setBorder(null);
        rightScroll.setOpaque(false);
        rightScroll.getViewport().setOpaque(false);

        formCard.add(left, BorderLayout.CENTER);
        formCard.add(rightScroll, BorderLayout.LINE_END);
        add(formCard, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        backBtn.addActionListener(e -> {
            persistFields();
            mainFrame.navigateTo(MainFrame.STEP_CART);
        });
        nextBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        nextBtn.addActionListener(e -> validateAndProceed());
        footer.add(backBtn, BorderLayout.LINE_START);
        footer.add(nextBtn, BorderLayout.LINE_END);
        add(footer, BorderLayout.SOUTH);
    }

    private void buildCardFormPanel() {
        cardFormPanel.setLayout(new BoxLayout(cardFormPanel, BoxLayout.Y_AXIS));
        cardFormPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardFormPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardFormPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 255));

        cardFormTitle.setFont(Theme.FONT_SMALL_BOLD);
        cardFormTitle.setForeground(Theme.PRIMARY_DARK);
        cardFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleCardInput(cardHolderField);
        styleCardInput(cardNumberField);
        styleCardInput(expiryField);
        styleCardInput(cvvField);

        JPanel rowExpCvv = new JPanel(new GridLayout(1, 2, 10, 0));
        rowExpCvv.setOpaque(false);
        rowExpCvv.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowExpCvv.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel expCol = new JPanel();
        expCol.setOpaque(false);
        expCol.setLayout(new BoxLayout(expCol, BoxLayout.Y_AXIS));
        expiryLbl.setFont(Theme.FONT_TINY);
        expiryLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        expCol.add(expiryLbl);
        expCol.add(expiryField);

        JPanel cvvCol = new JPanel();
        cvvCol.setOpaque(false);
        cvvCol.setLayout(new BoxLayout(cvvCol, BoxLayout.Y_AXIS));
        cvvLbl.setFont(Theme.FONT_TINY);
        cvvLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        cvvCol.add(cvvLbl);
        cvvCol.add(cvvField);

        rowExpCvv.add(expCol);
        rowExpCvv.add(cvvCol);

        cardErrorLabel.setOpaque(true);
        cardErrorLabel.setBackground(Theme.DANGER_SOFT);
        cardErrorLabel.setForeground(Theme.DANGER);
        cardErrorLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
        cardErrorLabel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        cardErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardErrorLabel.setVisible(false);

        JPanel cardBtns = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        cardBtns.setOpaque(false);
        cardBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveCardBtn.setFont(Theme.FONT_TINY);
        saveCardBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        saveCardBtn.addActionListener(e -> handleSaveCard());

        cancelCardBtn.setFont(Theme.FONT_TINY);
        cancelCardBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        cancelCardBtn.addActionListener(e -> {
            clearSensitiveCardInputs();
            cardErrorLabel.setVisible(false);
            editingCard = false;
            if (state.getSavedCard() == null || state.getSavedCard().getBrand() != state.getPaymentMethod()) {
                state.setPaymentMethod(PaymentMethod.CASH);
                payRadios.get(PaymentMethod.CASH).setSelected(true);
            }
            updateCardPanelVisibility();
        });
        cardBtns.add(cancelCardBtn);
        cardBtns.add(saveCardBtn);

        cardHolderLbl.setFont(Theme.FONT_TINY);
        cardHolderLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardNumLbl.setFont(Theme.FONT_TINY);
        cardNumLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardFormPanel.add(cardFormTitle);
        cardFormPanel.add(Box.createVerticalStrut(6));
        cardFormPanel.add(cardHolderLbl);
        cardFormPanel.add(cardHolderField);
        cardFormPanel.add(Box.createVerticalStrut(6));
        cardFormPanel.add(cardNumLbl);
        cardFormPanel.add(cardNumberField);
        cardFormPanel.add(Box.createVerticalStrut(6));
        cardFormPanel.add(rowExpCvv);
        cardFormPanel.add(Box.createVerticalStrut(6));
        cardFormPanel.add(cardErrorLabel);
        cardFormPanel.add(Box.createVerticalStrut(8));
        cardFormPanel.add(cardBtns);
    }

    private void handleSaveCard() {
        PaymentMethod brand = state.getPaymentMethod();
        String holder = cardHolderField.getText().trim();
        String rawNum = cardNumberField.getText().replaceAll("[\\s-]", "");
        String exp = expiryField.getText().trim();
        String cvv = new String(cvvField.getPassword()).trim();

        if (holder.length() < 3) {
            showCardError(I18n.t(
                    "Enter cardholder name (at least 3 letters).",
                    "أدخل اسم حامل البطاقة (3 أحرف على الأقل)."
            ));
            return;
        }
        if (!rawNum.matches("\\d{16}")) {
            showCardError(I18n.t(
                    "Card number must contain exactly 16 digits.",
                    "يجب أن يتكون رقم البطاقة من 16 رقماً فقط."
            ));
            return;
        }
        if (brand == PaymentMethod.VISA && !rawNum.startsWith("4")) {
            showCardError(I18n.t(
                    "Visa card numbers usually start with 4 (e.g. 4111 ...).",
                    "بطاقة Visa تبدأ عادةً بالرقم 4 (مثال: 4111 ...)."
            ));
            return;
        }
        if (brand == PaymentMethod.MASTERCARD && !(rawNum.startsWith("5") || rawNum.startsWith("2"))) {
            showCardError(I18n.t(
                    "Mastercard numbers usually start with 5 or 2.",
                    "بطاقة Mastercard تبدأ عادةً بالرقم 5 أو 2."
            ));
            return;
        }
        if (!exp.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            showCardError(I18n.t(
                    "Expiry date must use MM/YY format (e.g. 08/28).",
                    "تاريخ الانتهاء يجب أن يكون بصيغة MM/YY (مثال: 08/28)."
            ));
            return;
        }
        int mm = Integer.parseInt(exp.substring(0, 2));
        int yy = 2000 + Integer.parseInt(exp.substring(3, 5));
        if (YearMonth.of(yy, mm).isBefore(YearMonth.now())) {
            showCardError(I18n.t(
                    "This card expiry date is in the past. Enter a future date.",
                    "تاريخ انتهاء البطاقة منتهي. يرجى إدخال تاريخ مستقبلي."
            ));
            return;
        }
        if (!cvv.matches("\\d{3}")) {
            showCardError(I18n.t(
                    "CVV must be exactly 3 digits on the back of the card.",
                    "رمز CVV يجب أن يتكون من 3 أرقام فقط."
            ));
            return;
        }

        // Save ONLY masked metadata (last 4 digits) — immediately clear raw card number & CVV!
        String last4 = rawNum.substring(12);
        state.setSavedCard(new SavedCard(brand, holder, last4, exp));
        clearSensitiveCardInputs();
        cardErrorLabel.setVisible(false);
        editingCard = false;
        updateCardPanelVisibility();
    }

    private void clearSensitiveCardInputs() {
        cardNumberField.setText("");
        cvvField.setText("");
        cardHolderField.setText("");
        expiryField.setText("");
    }

    private void showCardError(String msg) {
        cardErrorLabel.setText(I18n.htmlDir("width:340px", msg));
        cardErrorLabel.setVisible(true);
    }

    private void openMapDialog() {
        persistFields();
        Window win = SwingUtilities.getWindowAncestor(this);
        DeliveryMapDialog dlg = new DeliveryMapDialog(win, state);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            locationField.setText(state.getCustomerAddress());
            updateMapStatusBadge();
        }
    }

    private void updateMapStatusBadge() {
        boolean ar = I18n.isArabic();
        if (state.getOrderType() == OrderType.DELIVERY) {
            mapStatusBadge.setVisible(true);
            if (state.isLocationConfirmed()) {
                mapStatusBadge.setBackground(Theme.SUCCESS_SOFT);
                mapStatusBadge.setForeground(new Color(0x06, 0x5F, 0x46));
                mapStatusBadge.setText(ar
                        ? "تم تأكيد الموقع على الخريطة ✓  (" + state.getLocationCoords() + ")"
                        : "Map location confirmed ✓  (" + state.getLocationCoords() + ")");
            } else {
                mapStatusBadge.setBackground(Theme.ACCENT_SOFT);
                mapStatusBadge.setForeground(Theme.ACCENT_DARK);
                mapStatusBadge.setText(ar
                        ? "يمكنك تحديد الموقع على الخريطة أو كتابة العنوان يدوياً"
                        : "Pick a pin on the map or type your address manually");
            }
        } else {
            mapStatusBadge.setVisible(false);
        }
    }

    private void updateCardPanelVisibility() {
        boolean ar = I18n.isArabic();
        PaymentMethod pm = state.getPaymentMethod();
        boolean isCard = pm.isCard();
        boolean hasMatchingSaved = isCard && state.getSavedCard() != null && state.getSavedCard().getBrand() == pm;

        cardFormPanel.setVisible(isCard && (editingCard || !hasMatchingSaved));
        savedCardPanel.setVisible(hasMatchingSaved && !editingCard);

        if (isCard) {
            String brandName = (pm == PaymentMethod.VISA) ? "Visa" : "Mastercard";
            cardFormTitle.setText(ar ? "إدخال بيانات " + brandName + " (تجريبي فقط)" : brandName + " Demo Card Details");
        }
        if (hasMatchingSaved) {
            savedCardLabel.setText((ar ? "البطاقة المحفوظة: " : "Saved Card: ") + state.getSavedCard().getMaskedDisplay());
        }
        revalidate();
        repaint();
    }

    private void styleLabel(JLabel l) {
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
    }

    private void styleInput(JTextField field) {
        field.setFont(Theme.FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private void styleCardInput(JTextField field) {
        field.setFont(Theme.FONT_SMALL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    }

    private void persistFields() {
        state.setCustomerName(nameField.getText().trim());
        state.setCustomerPhone(phoneField.getText().trim());
        state.setOrderNotes(notesField.getText().trim());
        if (state.getOrderType() == OrderType.DELIVERY) {
            state.setCustomerAddress(locationField.getText().trim());
        } else if (state.getOrderType() == OrderType.DINE_IN) {
            state.setTableNumber(locationField.getText().trim());
        }
    }

    private void validateAndProceed() {
        persistFields();
        String name = state.getCustomerName();
        String phone = state.getCustomerPhone();
        String digitsOnly = phone.replaceAll("[^0-9]", "");

        if (state.getCart().isEmpty()) {
            showError(I18n.t(
                    "Your cart is empty. Return to Menu and add at least one dish.",
                    "السلة فارغة. عد إلى القائمة وأضف طبقاً واحداً على الأقل."
            ));
            return;
        }
        if (name.length() < 2) {
            showError(I18n.t(
                    "Please enter your full name (at least 2 characters).",
                    "يرجى إدخال الاسم الكامل (حرفين على الأقل)."
            ));
            return;
        }
        if (digitsOnly.length() < 7) {
            showError(I18n.t(
                    "Please enter a valid phone number containing at least 7 digits.",
                    "يرجى إدخال رقم هاتف صحيح يحتوي على 7 أرقام على الأقل."
            ));
            return;
        }
        if (state.getOrderType() == OrderType.DELIVERY && state.getCustomerAddress().length() < 5) {
            showError(I18n.t(
                    "Select a delivery location on the map or enter your full address manually.",
                    "حدد موقع التوصيل على الخريطة أو اكتب عنوانك الكامل يدوياً."
            ));
            return;
        }
        if (state.getOrderType() == OrderType.DINE_IN && state.getTableNumber().isEmpty()) {
            showError(I18n.t(
                    "Please enter your table number for Dine-In service.",
                    "يرجى إدخال رقم الطاولة لخدمة داخل المطعم."
            ));
            return;
        }
        if (state.getPaymentMethod().isCard()) {
            SavedCard sc = state.getSavedCard();
            if (sc == null || sc.getBrand() != state.getPaymentMethod()) {
                showError(I18n.t(
                        "Please fill in your card details and click Save Card before continuing (or choose Cash).",
                        "يرجى إدخال بيانات البطاقة والضغط على حفظ البطاقة قبل المتابعة (أو اختر الدفع نقداً)."
                ));
                return;
            }
        }
        errorBanner.setVisible(false);
        mainFrame.navigateTo(MainFrame.STEP_REVIEW);
    }

    private void showError(String msg) {
        errorBanner.setText(I18n.htmlDir("width:460px", msg));
        errorBanner.setVisible(true);
    }

    @Override
    public void refresh() {
        boolean ar = I18n.isArabic();
        errorBanner.setVisible(false);
        cardErrorLabel.setVisible(false);

        title.setText(ar ? "بيانات الزبون والموقع والدفع" : "Customer Details, Location & Payment");
        sec1.setText(ar ? "معلومات التواصل والتوصيل" : "Contact & Delivery Info");
        nameLbl.setText(ar ? "الاسم الكامل *" : "Full Name *");
        phoneLbl.setText(ar ? "رقم الهاتف * (7 أرقام على الأقل)" : "Phone Number * (at least 7 digits)");
        notesLbl.setText(ar ? "ملاحظات حرة للطلب أو التوصيل (اختياري)" : "Free Order / Delivery Notes (optional)");
        sec2.setText(ar ? "وسيلة الدفع *" : "Payment Method *");
        orderTypeBadge.setText((ar ? "نوع الطلب: " : "Order Type: ") + I18n.orderTypeLabel(state.getOrderType()));
        mapBtn.setText(ar ? "تحديد على الخريطة" : "Select on Map");

        cardHolderLbl.setText(ar ? "اسم حامل البطاقة *" : "Cardholder Name *");
        cardNumLbl.setText(ar ? "رقم البطاقة (16 رقماً) *" : "Card Number (16 digits) *");
        expiryLbl.setText(ar ? "تاريخ الانتهاء (MM/YY) *" : "Expiry Date (MM/YY) *");
        cvvLbl.setText(ar ? "رمز الأمان (CVV) *" : "CVV (3 digits) *");
        saveCardBtn.setText(ar ? "حفظ البطاقة" : "Save Card");
        cancelCardBtn.setText(ar ? "إلغاء" : "Cancel");
        changeCardBtn.setText(ar ? "تغيير" : "Change");
        removeCardBtn.setText(ar ? "حذف" : "Remove");

        payNote.setText(I18n.htmlDir("width:380px;color:#475569",
                ar ? "الدفع تجريبي فقط: لا تُنفَّذ أي معاملة مالية حقيقية ولا تُحفظ أرقام البطاقات الكاملة أو رمز CVV."
                   : "Demo mode only: no real financial transactions occur and full card numbers or CVV are never stored."));
        backBtn.setText(ar ? "→ العودة للسلة" : "← Back to Cart");
        nextBtn.setText(ar ? "ملخص الطلب  ←" : "Order Summary  →");

        nameField.setText(state.getCustomerName());
        phoneField.setText(state.getCustomerPhone());
        notesField.setText(state.getOrderNotes());

        if (state.getOrderType() == OrderType.DELIVERY) {
            locationLabel.setText(ar ? "عنوان التوصيل *" : "Delivery Address *");
            locationField.setEnabled(true);
            locationField.setText(state.getCustomerAddress());
            mapBtn.setVisible(true);
        } else if (state.getOrderType() == OrderType.DINE_IN) {
            locationLabel.setText(ar ? "رقم الطاولة *" : "Table Number *");
            locationField.setEnabled(true);
            locationField.setText(state.getTableNumber());
            mapBtn.setVisible(false);
        } else {
            locationLabel.setText(ar ? "فرع الاستلام" : "Pickup Branch");
            locationField.setText(ar ? "تيستي كورنر – الفرع الرئيسي" : "Tasty Corner – Main Branch Counter");
            locationField.setEnabled(false);
            mapBtn.setVisible(false);
        }
        updateMapStatusBadge();

        for (PaymentMethod pm : PaymentMethod.values()) {
            payRadios.get(pm).setText(I18n.paymentLabel(pm));
            paySubs.get(pm).setText(I18n.paymentSubtitle(pm));
        }
        JRadioButton activeRadio = payRadios.get(state.getPaymentMethod());
        if (activeRadio != null) activeRadio.setSelected(true);
        updateCardPanelVisibility();
    }
}
