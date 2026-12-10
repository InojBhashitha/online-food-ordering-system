package com.foodorder.delivery.model;

/**
 * Pure Domain Model: Abstract base class for delivery shipping methods.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Abstraction (abstract calculateDeliveryFee(distance) & estimateTime())
 * - Polymorphism when overridden by StandardDelivery and ExpressDelivery
 */
public abstract class DeliveryMethod {

    public abstract String getMethodName();

    /**
     * Calculates the delivery fee for a given distance in kilometers.
     */
    public abstract double calculateDeliveryFee(double distance);

    /**
     * Returns the estimated delivery duration window.
     */
    public abstract String estimateTime();

    protected void validateDistance(double distance) {
        if (distance <= 0 || distance > 100) {
            throw new IllegalArgumentException("Delivery distance must be between 0.1 km and 100 km.");
        }
    }
}
