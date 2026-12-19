package com.tastycorner.data;

import com.tastycorner.model.CartItem;
import com.tastycorner.model.MenuItem;
import com.tastycorner.model.Order;
import com.tastycorner.model.OrderType;
import com.tastycorner.model.PaymentMethod;
import com.tastycorner.model.SavedCard;
import com.tastycorner.util.I18n;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shared state preserved across all 8 steps so users can navigate back and edit without losing data.
 * Includes Favorites, Promo Codes, and in-memory Order History.
 * Only masked card metadata (last 4 digits) is kept in memory — never full card numbers or CVV.
 */
public class AppState {
    public static final double TAX_RATE = 0.05; // 5% VAT / service tax

    private final List<CartItem> cart = new ArrayList<>();
    private final List<Order> orderHistory = new ArrayList<>();
    private final Set<String> favorites = new HashSet<>();
    private final AtomicInteger orderSeq = new AtomicInteger(1041);

    private OrderType orderType = OrderType.DELIVERY;
    private PaymentMethod paymentMethod = PaymentMethod.CASH;
    private SavedCard savedCard = null;
    private String appliedPromoCode = "";

    private String customerName = "";
    private String customerPhone = "";
    private String customerAddress = "";
    private String tableNumber = "";
    private String orderNotes = "";

    // Interactive delivery map state
    private boolean locationConfirmed = false;
    private String locationCoords = "";
    private double pinNormX = 0.52;
    private double pinNormY = 0.48;

    private MenuItem selectedItem = MenuRepository.getAllItems().get(0);
    private int editingCartIndex = -1;
    private Order lastOrder = null;

    // Filter state preserved when returning to Menu
    private String selectedCategory = "All";
    private String searchQuery = "";
    private boolean healthyFilterOnly = false;
    private boolean favoritesOnly = false;

    public List<CartItem> getCart() { return cart; }
    public List<Order> getOrderHistory() { return orderHistory; }

    public int getTotalCartQuantity() {
        int total = 0;
        for (CartItem item : cart) {
            total += item.getQuantity();
        }
        return total;
    }

    public double getSubtotal() {
        double sum = 0.0;
        for (CartItem item : cart) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    /**
     * Supported demo promo codes:
     * - TASTY10   : 10% off subtotal
     * - WELCOME5 : $2.00 flat discount (when subtotal >= $5)
     * - FREEDEL  : waives the Delivery fee
     */
    public String applyPromoCode(String rawCode) {
        String code = rawCode == null ? "" : rawCode.trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) {
            appliedPromoCode = "";
            return "";
        }
        if (code.equals("TASTY10") || code.equals("WELCOME5") || code.equals("FREEDEL")) {
            appliedPromoCode = code;
            return code;
        }
        return null;
    }

    public void clearPromoCode() {
        appliedPromoCode = "";
    }

    public String getAppliedPromoCode() {
        return appliedPromoCode;
    }

    public double getDiscount() {
        if (cart.isEmpty()) return 0.0;
        double sub = getSubtotal();
        return switch (appliedPromoCode) {
            case "TASTY10" -> Math.round(sub * 0.10 * 100.0) / 100.0;
            case "WELCOME5" -> sub >= 5.0 ? 2.00 : 0.0;
            default -> 0.0;
        };
    }

    public double getTax() {
        double taxable = Math.max(0.0, getSubtotal() - getDiscount());
        return taxable * TAX_RATE;
    }

    public double getDeliveryFee() {
        if (cart.isEmpty()) return 0.0;
        if ("FREEDEL".equals(appliedPromoCode)) return 0.0;
        return orderType.getDeliveryFee();
    }

    public double getGrandTotal() {
        return Math.max(0.0, getSubtotal() - getDiscount()) + getTax() + getDeliveryFee();
    }

    // Favorites
    public boolean isFavorite(String itemId) {
        return favorites.contains(itemId);
    }

    public void toggleFavorite(String itemId) {
        if (favorites.contains(itemId)) {
            favorites.remove(itemId);
        } else {
            favorites.add(itemId);
        }
    }

    public void addOrUpdateCartItem(CartItem item) {
        if (editingCartIndex >= 0 && editingCartIndex < cart.size()) {
            cart.set(editingCartIndex, item);
            editingCartIndex = -1;
        } else {
            cart.add(item);
        }
    }

    public void removeCartItem(int index) {
        if (index >= 0 && index < cart.size()) {
            cart.remove(index);
            if (editingCartIndex == index) {
                editingCartIndex = -1;
            }
        }
    }

    public String getActivePaymentSummary() {
        if (paymentMethod.isCard() && savedCard != null && savedCard.getBrand() == paymentMethod) {
            return savedCard.getMaskedDisplay();
        }
        return I18n.paymentLabel(paymentMethod);
    }

    public Order placeOrder() {
        String orderNum = "TC-" + orderSeq.incrementAndGet();
        String locationInfo = switch (orderType) {
            case DELIVERY -> customerAddress.trim();
            case DINE_IN -> I18n.t("Table ", "طاولة ") + tableNumber.trim();
            case PICKUP -> I18n.t("Main Branch Counter", "الفرع الرئيسي");
        };
        String coords = (orderType == OrderType.DELIVERY && locationConfirmed) ? locationCoords : "";
        Order order = new Order(
                orderNum,
                orderType,
                paymentMethod,
                getActivePaymentSummary(),
                customerName.trim(),
                customerPhone.trim(),
                locationInfo,
                coords,
                orderNotes.trim(),
                cart,
                getSubtotal(),
                getDiscount(),
                appliedPromoCode,
                getTax(),
                getDeliveryFee(),
                getGrandTotal()
        );
        lastOrder = order;
        orderHistory.add(0, order); // newest first
        cart.clear();
        appliedPromoCode = "";
        editingCartIndex = -1;
        return order;
    }

    public boolean loadOrderIntoCart(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return false;
        }
        cart.clear();
        for (CartItem item : order.getItems()) {
            cart.add(item.copy());
        }
        orderType = order.getOrderType();
        paymentMethod = order.getPaymentMethod();
        editingCartIndex = -1;
        return true;
    }

    public boolean loadLastOrderIntoCart() {
        return loadOrderIntoCart(lastOrder);
    }

    public OrderType getOrderType() { return orderType; }
    public void setOrderType(OrderType orderType) { this.orderType = orderType; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public SavedCard getSavedCard() { return savedCard; }
    public void setSavedCard(SavedCard savedCard) { this.savedCard = savedCard; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }

    public boolean isLocationConfirmed() { return locationConfirmed; }
    public void setLocationConfirmed(boolean locationConfirmed) { this.locationConfirmed = locationConfirmed; }

    public String getLocationCoords() { return locationCoords; }
    public void setLocationCoords(String locationCoords) { this.locationCoords = locationCoords; }

    public double getPinNormX() { return pinNormX; }
    public void setPinNormX(double pinNormX) { this.pinNormX = pinNormX; }

    public double getPinNormY() { return pinNormY; }
    public void setPinNormY(double pinNormY) { this.pinNormY = pinNormY; }

    public MenuItem getSelectedItem() { return selectedItem; }
    public void setSelectedItem(MenuItem selectedItem) { this.selectedItem = selectedItem; }

    public int getEditingCartIndex() { return editingCartIndex; }
    public void setEditingCartIndex(int editingCartIndex) { this.editingCartIndex = editingCartIndex; }

    public Order getLastOrder() { return lastOrder; }

    public String getSelectedCategory() { return selectedCategory; }
    public void setSelectedCategory(String selectedCategory) { this.selectedCategory = selectedCategory; }

    public String getSearchQuery() { return searchQuery; }
    public void setSearchQuery(String searchQuery) { this.searchQuery = searchQuery; }

    public boolean isHealthyFilterOnly() { return healthyFilterOnly; }
    public void setHealthyFilterOnly(boolean healthyFilterOnly) { this.healthyFilterOnly = healthyFilterOnly; }

    public boolean isFavoritesOnly() { return favoritesOnly; }
    public void setFavoritesOnly(boolean favoritesOnly) { this.favoritesOnly = favoritesOnly; }
}
