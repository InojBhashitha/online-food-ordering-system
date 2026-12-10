package com.foodorder.delivery.model;

/**
 * Pure Domain Model: Standard delivery method extending DeliveryMethod.
 * Demonstrates Inheritance & Method Overriding.
 */
public class StandardDelivery extends DeliveryMethod {
    private static final double BASE_FEE = 150.00;
    private static final double PER_KM_RATE = 40.00;

    @Override
    public String getMethodName() {
        return "STANDARD";
    }

    @Override
    public double calculateDeliveryFee(double distance) {
        validateDistance(distance);
        return Math.round((BASE_FEE + (distance * PER_KM_RATE)) * 100.0) / 100.0;
    }

    @Override
    public String estimateTime() {
        return "40 - 50 mins";
    }
}
