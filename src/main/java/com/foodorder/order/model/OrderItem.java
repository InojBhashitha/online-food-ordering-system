package com.foodorder.order.model;

/**
 * Pure Domain Model: Line item belonging to an Order (Composition part).
 * Contains ZERO UI code.
 */
public class OrderItem {
    private final String menuItemId;
    private final String itemName;
    private final double unitPrice;
    private int quantity;

    public OrderItem(String menuItemId, String itemName, double unitPrice, int quantity) {
        if (menuItemId == null || menuItemId.isBlank()) {
            throw new IllegalArgumentException("Menu item ID cannot be empty.");
        }
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than 0.");
        }
        setQuantity(quantity);
        this.menuItemId = menuItemId.trim();
        this.itemName = itemName.trim();
        this.unitPrice = Math.round(unitPrice * 100.0) / 100.0;
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order item quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return Math.round((unitPrice * quantity) * 100.0) / 100.0;
    }
}
