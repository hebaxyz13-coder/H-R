package com.tastycorner.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of a confirmed order used on the Confirmation screen, Order History, and Quick Reorder.
 * Stores only masked card summary text — never raw card numbers or CVV.
 */
public class Order {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String orderNumber;
    private final LocalDateTime createdAt;
    private final OrderType orderType;
    private final PaymentMethod paymentMethod;
    private final String paymentSummary;
    private final String customerName;
    private final String phone;
    private final String addressOrTable;
    private final String locationCoords;
    private final String extraNotes;
    private final List<CartItem> items;
    private final double subtotal;
    private final double discount;
    private final String promoCode;
    private final double tax;
    private final double deliveryFee;
    private final double total;

    public Order(String orderNumber,
                 OrderType orderType,
                 PaymentMethod paymentMethod,
                 String paymentSummary,
                 String customerName,
                 String phone,
                 String addressOrTable,
                 String locationCoords,
                 String extraNotes,
                 List<CartItem> items,
                 double subtotal,
                 double discount,
                 String promoCode,
                 double tax,
                 double deliveryFee,
                 double total) {
        this.orderNumber = orderNumber;
        this.createdAt = LocalDateTime.now();
        this.orderType = orderType;
        this.paymentMethod = paymentMethod;
        this.paymentSummary = paymentSummary;
        this.customerName = customerName;
        this.phone = phone;
        this.addressOrTable = addressOrTable;
        this.locationCoords = locationCoords == null ? "" : locationCoords;
        this.extraNotes = extraNotes;
        this.items = new ArrayList<>();
        for (CartItem item : items) {
            this.items.add(item.copy());
        }
        this.subtotal = subtotal;
        this.discount = discount;
        this.promoCode = promoCode == null ? "" : promoCode;
        this.tax = tax;
        this.deliveryFee = deliveryFee;
        this.total = total;
    }

    public String getOrderNumber() { return orderNumber; }
    public String getFormattedTime() { return createdAt.format(FMT); }
    public OrderType getOrderType() { return orderType; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public String getPaymentSummary() { return paymentSummary; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getAddressOrTable() { return addressOrTable; }
    public String getLocationCoords() { return locationCoords; }
    public String getExtraNotes() { return extraNotes; }
    public List<CartItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public String getPromoCode() { return promoCode; }
    public double getTax() { return tax; }
    public double getDeliveryFee() { return deliveryFee; }
    public double getTotal() { return total; }
}
