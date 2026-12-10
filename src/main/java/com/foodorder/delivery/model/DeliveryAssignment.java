package com.foodorder.delivery.model;

import com.foodorder.order.model.Order;
import com.foodorder.user.model.DeliveryRider;

/**
 * Pure Domain Model: Links an Order with a DeliveryRider and a DeliveryMethod.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Object Association (links Order + DeliveryRider + DeliveryMethod)
 * - Encapsulation: Private status locks (cannot mark DELIVERED before PICKED_UP)
 */
public class DeliveryAssignment {
    public static final String STATUS_ASSIGNED = "ASSIGNED";
    public static final String STATUS_PICKED_UP = "PICKED_UP";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private final String deliveryId;
    private final String orderId;
    private final String customerId;
    private final String customerName;
    private final String riderId;
    private final String riderName;
    private final String vehicleNumber;
    private final String zone;
    private final DeliveryMethod deliveryMethod;
    private final double distanceKm;
    private final double deliveryFee;
    private String status;
    private final String assignedAt;

    public DeliveryAssignment(String deliveryId, Order order, DeliveryRider rider,
                              String zone, DeliveryMethod deliveryMethod, double distanceKm, String assignedAt) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required for delivery assignment.");
        }
        if (rider == null) {
            throw new IllegalArgumentException("DeliveryRider is required for delivery assignment.");
        }
        if (deliveryMethod == null) {
            throw new IllegalArgumentException("DeliveryMethod is required.");
        }

        this.deliveryId = deliveryId;
        this.orderId = order.getOrderId();
        this.customerId = order.getCustomerId();
        this.customerName = order.getCustomerName();
        this.riderId = rider.getId();
        this.riderName = rider.getName();
        this.vehicleNumber = rider.getVehicleNumber();
        this.zone = (zone == null || zone.isBlank()) ? "Colombo Central" : zone.trim();
        this.deliveryMethod = deliveryMethod;
        this.distanceKm = Math.round(distanceKm * 10.0) / 10.0;
        this.deliveryFee = deliveryMethod.calculateDeliveryFee(distanceKm);
        this.status = STATUS_ASSIGNED;
        this.assignedAt = assignedAt;
    }

    // Constructor for CSV hydration
    public DeliveryAssignment(String deliveryId, String orderId, String customerId, String customerName,
                              String riderId, String riderName, String vehicleNumber, String zone,
                              DeliveryMethod deliveryMethod, double distanceKm, double deliveryFee,
                              String status, String assignedAt) {
        this.deliveryId = deliveryId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.riderId = riderId;
        this.riderName = riderName;
        this.vehicleNumber = vehicleNumber;
        this.zone = zone;
        this.deliveryMethod = deliveryMethod;
        this.distanceKm = distanceKm;
        this.deliveryFee = deliveryFee;
        this.status = status;
        this.assignedAt = assignedAt;
    }

    // --- Encapsulation: Private Status Locks ---

    private void lockTransition(String targetStatus) {
        if (STATUS_DELIVERED.equals(this.status) || STATUS_CANCELLED.equals(this.status)) {
            throw new IllegalStateException("Status Lock: Delivery " + deliveryId + " is already " + this.status + " and cannot be modified.");
        }

        if (STATUS_PICKED_UP.equals(targetStatus)) {
            if (!STATUS_ASSIGNED.equals(this.status)) {
                throw new IllegalStateException("Status Lock: Order can only be marked PICKED_UP from ASSIGNED state.");
            }
            this.status = STATUS_PICKED_UP;
            return;
        }

        if (STATUS_DELIVERED.equals(targetStatus)) {
            if (!STATUS_PICKED_UP.equals(this.status)) {
                throw new IllegalStateException("Status Lock: Cannot mark DELIVERED before order is PICKED_UP!");
            }
            this.status = STATUS_DELIVERED;
            return;
        }

        if (STATUS_CANCELLED.equals(targetStatus)) {
            this.status = STATUS_CANCELLED;
            return;
        }

        throw new IllegalArgumentException("Unknown delivery status: " + targetStatus);
    }

    public void markPickedUp() {
        lockTransition(STATUS_PICKED_UP);
    }

    public void completeDelivery() {
        lockTransition(STATUS_DELIVERED);
    }

    public void cancelDelivery() {
        lockTransition(STATUS_CANCELLED);
    }

    // --- Getters ---

    public String getDeliveryId() {
        return deliveryId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getRiderId() {
        return riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getZone() {
        return zone;
    }

    public DeliveryMethod getDeliveryMethod() {
        return deliveryMethod;
    }

    public String getMethodName() {
        return deliveryMethod.getMethodName();
    }

    public String getEstimatedTime() {
        return deliveryMethod.estimateTime();
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public String getStatus() {
        return status;
    }

    public String getAssignedAt() {
        return assignedAt;
    }
}
