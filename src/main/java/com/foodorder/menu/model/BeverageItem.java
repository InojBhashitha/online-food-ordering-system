package com.foodorder.menu.model;

/**
 * Pure Domain Model: Beverage item extending MenuItem.
 * Demonstrates Inheritance & Method Overriding (applies 8% beverage sugar/service tax).
 */
public class BeverageItem extends MenuItem {
    public static final double BEVERAGE_TAX_RATE = 0.08;
    private int volumeMl;

    public BeverageItem(String id, String name, String category, double basePrice, int stock, int volumeMl) {
        super(id, name, category, basePrice, stock);
        setVolumeMl(volumeMl);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Beverage volume (ml) must be greater than 0.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public String getItemType() {
        return "BEVERAGE";
    }

    @Override
    public double calculateFinalPrice() {
        double withTax = getBasePrice() * (1.0 + BEVERAGE_TAX_RATE);
        return Math.round(withTax * 100.0) / 100.0;
    }

    @Override
    public String getPricingRuleSummary() {
        return "+8% Beverage Tax (" + volumeMl + "ml)";
    }

    @Override
    public String getExtraDetail() {
        return String.valueOf(volumeMl);
    }
}
