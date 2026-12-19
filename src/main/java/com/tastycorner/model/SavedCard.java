package com.tastycorner.model;

/**
 * Stores ONLY non-sensitive masked display metadata for a demo payment card.
 * Full card numbers and CVV codes are NEVER stored in memory or on disk.
 */
public class SavedCard {
    private final PaymentMethod brand; // VISA or MASTERCARD
    private final String cardholderName;
    private final String last4Digits;
    private final String expiry; // MM/YY

    public SavedCard(PaymentMethod brand, String cardholderName, String last4Digits, String expiry) {
        this.brand = brand;
        this.cardholderName = cardholderName;
        this.last4Digits = last4Digits;
        this.expiry = expiry;
    }

    public PaymentMethod getBrand() { return brand; }
    public String getCardholderName() { return cardholderName; }
    public String getLast4Digits() { return last4Digits; }
    public String getExpiry() { return expiry; }

    public String getMaskedDisplay() {
        String brandName = (brand == PaymentMethod.VISA) ? "Visa" : "Mastercard";
        return brandName + " •••• •••• •••• " + last4Digits + "  (" + expiry + ")";
    }
}
