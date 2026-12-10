package com.foodorder.order.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Pure Domain Model: Customer Food Order.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Composition: Order has-a private List<OrderItem>
 * - Method Overloading: calculateTotal() vs calculateTotal(String promoCode)
 * - Encapsulation: Private order status transitions with validation rules
 */
public class Order {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_PREPARING = "PREPARING";
    public static final String STATUS_OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private final String orderId;
    private final String customerId;
    private final String customerName;
    private final List<OrderItem> items;
    private String promoCode;
    private String paymentMethod;
    private String paymentSummary;
    private double finalPaidAmount;
    private String status;
    private final String createdAt;

    public Order(String orderId, String customerId, String customerName, List<OrderItem> items, String createdAt) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one OrderItem.");
        }
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        // Composition: Order owns its own internal copy of OrderItems
        this.items = new ArrayList<>(items);
        this.promoCode = "";
        this.paymentMethod = "UNPAID";
        this.paymentSummary = "";
        this.finalPaidAmount = calculateTotal();
        this.status = STATUS_PENDING;
        this.createdAt = createdAt;
    }

    // Constructor used when hydrating persisted orders from CSV
    public Order(String orderId, String customerId, String customerName, List<OrderItem> items,
                 String promoCode, String paymentMethod, String paymentSummary,
                 double finalPaidAmount, String status, String createdAt) {
        this(orderId, customerId, customerName, items, createdAt);
        this.promoCode = promoCode == null ? "" : promoCode;
        this.paymentMethod = paymentMethod;
        this.paymentSummary = paymentSummary;
        this.finalPaidAmount = finalPaidAmount;
        this.status = status;
    }

    // --- Method Overloading (Compile-time Polymorphism) ---

    /**
     * Overloaded Method 1: Calculate raw order subtotal without any promo code.
     */
    public double calculateTotal() {
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    /**
     * Overloaded Method 2: Calculate discounted order total using a promo code.
     * Supported promos:
     * - SAVE10    -> 10% off subtotal
     * - WELCOME20 -> 20% off subtotal
     * - FLAT200   -> LKR 200 off (minimum subtotal LKR 800)
     */
    public double calculateTotal(String promoCode) {
        double subtotal = calculateTotal();
        if (promoCode == null || promoCode.isBlank()) {
            return subtotal;
        }

        String code = promoCode.trim().toUpperCase();
        double discounted = switch (code) {
            case "SAVE10" -> subtotal * 0.90;
            case "WELCOME20" -> subtotal * 0.80;
            case "FLAT200" -> {
                if (subtotal < 800.0) {
                    throw new IllegalArgumentException("Promo FLAT200 requires a minimum order of LKR 800.00.");
                }
                yield subtotal - 200.0;
            }
            default -> throw new IllegalArgumentException("Invalid promo code: " + code + " (Try SAVE10, WELCOME20, or FLAT200)");
        };

        return Math.round(Math.max(0.01, discounted) * 100.0) / 100.0;
    }

    // --- Payment Processing Hook ---

    public void confirmPayment(Payable payable, String appliedPromoCode) {
        if (payable == null) {
            throw new IllegalArgumentException("Payment method is required.");
        }
        String cleanPromo = (appliedPromoCode == null) ? "" : appliedPromoCode.trim().toUpperCase();
        double amountAfterPromo = cleanPromo.isEmpty() ? calculateTotal() : calculateTotal(cleanPromo);
        double charged = payable.processPayment(amountAfterPromo);

        this.promoCode = cleanPromo;
        this.paymentMethod = payable.getPaymentMethodName();
        this.paymentSummary = payable.getPaymentSummary();
        this.finalPaidAmount = charged;
        transitionTo(STATUS_CONFIRMED);
    }

    // --- Encapsulation: Private Order Status Transitions ---

    private void transitionTo(String targetStatus) {
        if (STATUS_CANCELLED.equals(this.status) || STATUS_COMPLETED.equals(this.status)) {
            throw new IllegalStateException("Cannot change status of a " + this.status + " order.");
        }
        if (STATUS_CANCELLED.equals(targetStatus)) {
            if (STATUS_OUT_FOR_DELIVERY.equals(this.status)) {
                throw new IllegalStateException("Cannot cancel an order that is already OUT_FOR_DELIVERY.");
            }
            this.status = STATUS_CANCELLED;
            return;
        }

        int currentRank = statusRank(this.status);
        int nextRank = statusRank(targetStatus);
        if (nextRank < currentRank) {
            throw new IllegalStateException("Invalid backward status transition from " + this.status + " to " + targetStatus + ".");
        }
        this.status = targetStatus;
    }

    private int statusRank(String s) {
        return switch (s) {
            case STATUS_PENDING -> 0;
            case STATUS_CONFIRMED -> 1;
            case STATUS_PREPARING -> 2;
            case STATUS_OUT_FOR_DELIVERY -> 3;
            case STATUS_COMPLETED -> 4;
            default -> throw new IllegalArgumentException("Unknown order status: " + s);
        };
    }

    public void updateStatus(String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Target status cannot be empty.");
        }
        transitionTo(newStatus.trim().toUpperCase());
    }

    public void cancelOrder() {
        transitionTo(STATUS_CANCELLED);
    }

    public boolean canCancel() {
        return !STATUS_CANCELLED.equals(status)
                && !STATUS_COMPLETED.equals(status)
                && !STATUS_OUT_FOR_DELIVERY.equals(status);
    }

    // --- Getters ---

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public String getItemsSummary() {
        return items.stream()
                .map(i -> i.getQuantity() + "x " + i.getItemName())
                .collect(Collectors.joining(", "));
    }

    public String getPromoCode() {
        return promoCode;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentSummary() {
        return paymentSummary;
    }

    public double getFinalPaidAmount() {
        return finalPaidAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
