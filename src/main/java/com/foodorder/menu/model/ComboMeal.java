package com.foodorder.menu.model;

/**
 * Pure Domain Model: Combo meal item extending MenuItem.
 * Demonstrates Inheritance & Method Overriding (applies percentage combo discount).
 */
public class ComboMeal extends MenuItem {
    private double discountPercent;

    public ComboMeal(String id, String name, String category, double basePrice, int stock, double discountPercent) {
        super(id, name, category, basePrice, stock);
        setDiscountPercent(discountPercent);
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        if (discountPercent <= 0 || discountPercent > 60) {
            throw new IllegalArgumentException("Combo discount must be between 1% and 60%.");
        }
        this.discountPercent = Math.round(discountPercent * 10.0) / 10.0;
    }

    @Override
    public String getItemType() {
        return "COMBO";
    }

    @Override
    public double calculateFinalPrice() {
        double discounted = getBasePrice() * (1.0 - (discountPercent / 100.0));
        return Math.round(discounted * 100.0) / 100.0;
    }

    @Override
    public String getPricingRuleSummary() {
        return "-" + discountPercent + "% Combo Discount";
    }

    @Override
    public String getExtraDetail() {
        return String.valueOf(discountPercent);
    }
}
