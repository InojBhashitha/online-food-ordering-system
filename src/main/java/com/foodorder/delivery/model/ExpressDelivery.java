package com.foodorder.delivery.model;

/**
 * Pure Domain Model: Priority express delivery method extending DeliveryMethod.
 * Demonstrates Inheritance & Method Overriding.
 */
public class ExpressDelivery extends DeliveryMethod {
    private static final double PRIORITY_BASE_FEE = 300.00;
    private static final double PRIORITY_PER_KM_RATE = 65.00;

    @Override
    public String getMethodName() {
        return "EXPRESS";
    }

    @Override
    public double calculateDeliveryFee(double distance) {
        validateDistance(distance);
        return Math.round((PRIORITY_BASE_FEE + (distance * PRIORITY_PER_KM_RATE)) * 100.0) / 100.0;
    }

    @Override
    public String estimateTime() {
        return "20 - 25 mins (Express)";
    }
}
