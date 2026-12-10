package com.foodorder.order.model;

/**
 * Pure Domain Interface: Contract for all payment processors.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Abstraction via Java Interface
 * - Runtime Polymorphism when implemented by CardPayment and CashOnDelivery
 */
public interface Payable {

    String getPaymentMethodName();

    /**
     * Validates and processes the payment for the given order total.
     * Returns the final payable amount (including any payment-method service fees).
     */
    double processPayment(double amount);

    /**
     * Short human-readable payment receipt note (e.g., masked card or COD fee info).
     */
    String getPaymentSummary();
}
