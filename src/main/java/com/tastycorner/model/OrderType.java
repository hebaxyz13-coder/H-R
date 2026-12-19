package com.tastycorner.model;

/**
 * Supported fulfillment methods based on HCI questionnaire feedback.
 */
public enum OrderType {
    DELIVERY("Delivery", 2.50, "25-35 min", "Delivered straight to your address"),
    PICKUP("Pickup", 0.00, "15-20 min", "Collect fresh from our counter"),
    DINE_IN("Dine-In", 0.00, "12-18 min", "Served directly at your table");

    private final String label;
    private final double deliveryFee;
    private final String estimatedTime;
    private final String description;

    OrderType(String label, double deliveryFee, String estimatedTime, String description) {
        this.label = label;
        this.deliveryFee = deliveryFee;
        this.estimatedTime = estimatedTime;
        this.description = description;
    }

    public String getLabel() { return label; }
    public double getDeliveryFee() { return deliveryFee; }
    public String getEstimatedTime() { return estimatedTime; }
    public String getDescription() { return description; }

    @Override
    public String toString() { return label; }
}
