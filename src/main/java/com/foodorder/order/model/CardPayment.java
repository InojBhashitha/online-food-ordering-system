package com.foodorder.order.model;

/**
 * Pure Domain Model: Credit/Debit Card payment implementation of Payable.
 * Demonstrates Interface Implementation, Encapsulation & Method Overriding.
 */
public class CardPayment implements Payable {
    private final String cardHolderName;
    private final String cardNumberDigits;
    private final String cvv;

    public CardPayment(String cardHolderName, String cardNumber, String cvv) {
        this.cardHolderName = cardHolderName == null ? "" : cardHolderName.trim();
        this.cardNumberDigits = cardNumber == null ? "" : cardNumber.replaceAll("[\\s-]", "");
        this.cvv = cvv == null ? "" : cvv.trim();
    }

    @Override
    public String getPaymentMethodName() {
        return "CARD";
    }

    @Override
    public double processPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0.");
        }
        if (cardHolderName.isEmpty()) {
            throw new IllegalArgumentException("Cardholder name is required.");
        }
        if (!cardNumberDigits.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (!cvv.matches("\\d{3,4}")) {
            throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
        }
        return Math.round(amount * 100.0) / 100.0;
    }

    @Override
    public String getPaymentSummary() {
        String last4 = cardNumberDigits.length() >= 4
                ? cardNumberDigits.substring(cardNumberDigits.length() - 4)
                : "XXXX";
        return "Card ending in " + last4 + " (No extra fee)";
    }
}
