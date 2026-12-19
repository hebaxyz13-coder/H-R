package com.tastycorner.model;

/**
 * Supported payment options (Demo mode only — no real transactions).
 */
public enum PaymentMethod {
    CASH("Cash on Delivery / Counter", "Pay when your order arrives or is picked up"),
    VISA("Visa", "Demo card entry (masked after saving)"),
    MASTERCARD("Mastercard", "Demo card entry (masked after saving)"),
    E_WALLET("Digital E-Wallet", "Fast wallet confirmation upon checkout");

    private final String label;
    private final String subtitle;

    PaymentMethod(String label, String subtitle) {
        this.label = label;
        this.subtitle = subtitle;
    }

    public boolean isCard() {
        return this == VISA || this == MASTERCARD;
    }

    public String getLabel() { return label; }
    public String getSubtitle() { return subtitle; }

    @Override
    public String toString() { return label; }
}
