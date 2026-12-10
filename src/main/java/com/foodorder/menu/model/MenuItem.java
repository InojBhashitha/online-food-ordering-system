package com.foodorder.menu.model;

/**
 * Pure Domain Model: Abstract base class for all menu catalog items.
 * Contains ZERO UI code (strict separation of concerns).
 *
 * Demonstrates:
 * - Abstraction (abstract class + abstract calculateFinalPrice())
 * - Encapsulation (private fields with price > 0 and stock >= 0 validation)
 */
public abstract class MenuItem {
    private final String id;
    private String name;
    private String category;
    private double basePrice;
    private int stock;

    public MenuItem(String id, String name, String category, double basePrice, int stock) {
        this.id = id;
        setName(name);
        setCategory(category);
        setBasePrice(basePrice);
        setStock(stock);
    }

    // --- Polymorphic Methods (Overridden by FoodItem, BeverageItem, ComboMeal) ---

    public abstract String getItemType();

    /**
     * Calculates the final customer-facing price after applying role/type-specific
     * taxes or discounts (Runtime Polymorphism via Method Overriding).
     */
    public abstract double calculateFinalPrice();

    /**
     * Human-readable summary of how the final price is computed.
     */
    public abstract String getPricingRuleSummary();

    /**
     * Extra subclass-specific attribute stored in CSV.
     */
    public abstract String getExtraDetail();

    // --- Encapsulated Getters & Setters with Validation ---

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base price must be greater than 0.");
        }
        this.basePrice = Math.round(basePrice * 100.0) / 100.0;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        this.stock = stock;
    }

    public boolean isInStock() {
        return stock > 0;
    }
}
