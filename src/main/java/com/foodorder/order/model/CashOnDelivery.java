package com.foodorder.order.model;

/**
 * Pure Domain Model: Cash on Delivery (COD) implementation of Payable.
 * Demonstrates Interface Implementation & Method Overriding (adds COD service fee).
 */
public class CashOnDelivery implements Payable {
    public static final double COD_SERVICE_FEE = 100.00;

    @Override
    public String getPaymentMethodName() {
        return "COD";
    }

    @Override
    public double processPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Order amount must be greater than 0.");
        }
        return Math.round((amount + COD_SERVICE_FEE) * 100.0) / 100.0;
    }

    @Override
    public String getPaymentSummary() {
        return "Cash on Delivery (+LKR 100.00 COD service fee)";
    }
}
