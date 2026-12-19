package com.tastycorner.model;

import com.tastycorner.util.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a customized menu item added to the customer's cart.
 */
public class CartItem {
    private final MenuItem menuItem;
    private int quantity;
    private List<String> removedIngredients;
    private String notes;

    public CartItem(MenuItem menuItem, int quantity, List<String> removedIngredients, String notes) {
        this.menuItem = menuItem;
        this.quantity = Math.max(1, quantity);
        this.removedIngredients = new ArrayList<>(removedIngredients);
        this.notes = notes == null ? "" : notes.trim();
    }

    public CartItem copy() {
        return new CartItem(menuItem, quantity, removedIngredients, notes);
    }

    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    public List<String> getRemovedIngredients() { return removedIngredients; }
    public void setRemovedIngredients(List<String> removedIngredients) {
        this.removedIngredients = new ArrayList<>(removedIngredients);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes.trim(); }

    public double getLineTotal() {
        return menuItem.getPrice() * quantity;
    }

    public String getCustomizationSummary() {
        StringBuilder sb = new StringBuilder();
        if (!removedIngredients.isEmpty()) {
            String list = removedIngredients.stream()
                    .map(I18n::ingredient)
                    .collect(Collectors.joining(I18n.isArabic() ? "، " : ", "));
            sb.append(I18n.t("No: ", "بدون: ")).append(list);
        }
        if (!notes.isEmpty()) {
            if (sb.length() > 0) sb.append("  |  ");
            sb.append(I18n.t("Note: ", "ملاحظة: ")).append(notes);
        }
        return sb.length() == 0 ? I18n.t("Standard recipe", "الوصفة القياسية") : sb.toString();
    }
}
