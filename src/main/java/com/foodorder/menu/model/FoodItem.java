package com.foodorder.menu.model;

/**
 * Pure Domain Model: Standard food item extending MenuItem.
 * Demonstrates Inheritance & Method Overriding (regular base price).
 */
public class FoodItem extends MenuItem {
    private String dietaryTag;

    public FoodItem(String id, String name, String category, double basePrice, int stock, String dietaryTag) {
        super(id, name, category, basePrice, stock);
        setDietaryTag(dietaryTag);
    }

    public String getDietaryTag() {
        return dietaryTag;
    }

    public void setDietaryTag(String dietaryTag) {
        this.dietaryTag = (dietaryTag == null || dietaryTag.isBlank()) ? "Regular" : dietaryTag.trim();
    }

    @Override
    public String getItemType() {
        return "FOOD";
    }

    @Override
    public double calculateFinalPrice() {
        return getBasePrice();
    }

    @Override
    public String getPricingRuleSummary() {
        return "Regular Price (" + dietaryTag + ")";
    }

    @Override
    public String getExtraDetail() {
        return dietaryTag;
    }
}
