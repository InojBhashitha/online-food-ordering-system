package com.foodorder.delivery.service;

import com.foodorder.delivery.model.*;
import com.foodorder.order.model.Order;
import com.foodorder.order.service.OrderService;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pure Business Logic & Persistence Service for Member 4: Delivery & Dispatch.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Method Overloading: assignRider(orderId) vs assignRider(orderId, zone)
 * - Cross-Module Coordination: Links OrderService (Order) + UserService (DeliveryRider)
 * - Encapsulated Status Locks & Full Delivery CRUD persisted to data/deliveries.csv
 */
public class DeliveryService {
    private static final String DATA_FILE = "data/deliveries.csv";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final OrderService orderService;
    private final UserService userService;
    private final List<DeliveryAssignment> deliveries = new ArrayList<>();
    private final Random random = new Random();

    public DeliveryService(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
        loadDeliveries();
        if (deliveries.isEmpty()) {
            seedDefaultDeliveries();
        }
    }

    private void seedDefaultDeliveries() {
        Order sampleOrder = orderService.findById("ORD-1002");
        List<DeliveryRider> riders = getAvailableRiders();
        if (sampleOrder != null && !riders.isEmpty()) {
            DeliveryAssignment d1 = new DeliveryAssignment(
                    "DEL-101",
                    sampleOrder,
                    riders.get(0),
                    "Colombo Central",
                    new ExpressDelivery(),
                    3.5,
                    "2026-12-10 15:50"
            );
            deliveries.add(d1);
            saveDeliveries();
        }
    }

    // --- Method Overloading (Compile-time Polymorphism) ---

    /**
     * Overloaded Dispatch 1: Auto-assign first available rider in default zone with StandardDelivery.
     */
    public DeliveryAssignment assignRider(String orderId) {
        return assignRider(orderId, "Colombo Central");
    }

    /**
     * Overloaded Dispatch 2: Auto-assign an available rider for a specific delivery zone.
     */
    public DeliveryAssignment assignRider(String orderId, String zone) {
        DeliveryRider rider = pickNextAvailableRider();
        return createAssignment(orderId, zone, rider, new StandardDelivery(), 4.5);
    }

    /**
     * Configurable Dispatch (Overload 3): Explicit rider, zone, delivery method (Standard/Express), and distance.
     */
    public DeliveryAssignment assignRider(String orderId, String zone, String riderId,
                                          DeliveryMethod method, double distanceKm) {
        DeliveryRider rider;
        if (riderId == null || riderId.isBlank() || "AUTO".equalsIgnoreCase(riderId)) {
            rider = pickNextAvailableRider();
        } else {
            User found = userService.findById(riderId);
            if (!(found instanceof DeliveryRider r)) {
                throw new IllegalArgumentException("Selected user is not a valid DeliveryRider.");
            }
            if (!r.isAvailable()) {
                throw new IllegalArgumentException("Rider " + r.getName() + " is currently offline.");
            }
            rider = r;
        }
        return createAssignment(orderId, zone, rider, method, distanceKm);
    }

    private DeliveryAssignment createAssignment(String orderId, String zone, DeliveryRider rider,
                                                DeliveryMethod method, double distanceKm) {
        Order order = orderService.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        if (Order.STATUS_CANCELLED.equals(order.getStatus()) || Order.STATUS_COMPLETED.equals(order.getStatus())) {
            throw new IllegalArgumentException("Cannot dispatch a " + order.getStatus() + " order.");
        }
        if (hasActiveDelivery(orderId)) {
            throw new IllegalArgumentException("Order " + orderId + " already has an active delivery assignment.");
        }

        String delId = nextDeliveryId();
        String now = LocalDateTime.now().format(TIME_FMT);
        DeliveryAssignment assignment = new DeliveryAssignment(delId, order, rider, zone, method, distanceKm, now);

        if (Order.STATUS_CONFIRMED.equals(order.getStatus())) {
            orderService.updateOrderStatus(orderId, Order.STATUS_PREPARING);
        }

        deliveries.add(0, assignment);
        saveDeliveries();
        return assignment;
    }

    // --- READ Helpers ---

    public List<DeliveryAssignment> getAllDeliveries() {
        return Collections.unmodifiableList(deliveries);
    }

    public List<DeliveryAssignment> getDeliveriesByRider(String riderId) {
        return deliveries.stream()
                .filter(d -> d.getRiderId().equals(riderId))
                .collect(Collectors.toList());
    }

    public List<DeliveryAssignment> getDeliveriesByCustomer(String customerId) {
        return deliveries.stream()
                .filter(d -> d.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public DeliveryAssignment findById(String deliveryId) {
        for (DeliveryAssignment d : deliveries) {
            if (d.getDeliveryId().equals(deliveryId)) {
                return d;
            }
        }
        return null;
    }

    public boolean hasActiveDelivery(String orderId) {
        return deliveries.stream().anyMatch(d ->
                d.getOrderId().equals(orderId) && !DeliveryAssignment.STATUS_CANCELLED.equals(d.getStatus())
        );
    }

    public List<Order> getDispatchableOrders() {
        return orderService.getAllOrders().stream()
                .filter(o -> !Order.STATUS_CANCELLED.equals(o.getStatus())
                        && !Order.STATUS_COMPLETED.equals(o.getStatus())
                        && !hasActiveDelivery(o.getOrderId()))
                .collect(Collectors.toList());
    }

    public List<DeliveryRider> getAvailableRiders() {
        List<DeliveryRider> list = new ArrayList<>();
        for (User u : userService.getAllUsers()) {
            if (u instanceof DeliveryRider rider && rider.isAvailable()) {
                list.add(rider);
            }
        }
        return list;
    }

    private DeliveryRider pickNextAvailableRider() {
        List<DeliveryRider> riders = getAvailableRiders();
        if (riders.isEmpty()) {
            throw new IllegalStateException("No online Delivery Riders are currently available for dispatch.");
        }
        return riders.get(0);
    }

    // --- UPDATE & CANCEL Operations (Enforcing Private Status Locks) ---

    public void markPickedUp(String deliveryId) {
        DeliveryAssignment d = requireDelivery(deliveryId);
        d.markPickedUp(); // Enforces ASSIGNED -> PICKED_UP lock

        Order linkedOrder = orderService.findById(d.getOrderId());
        if (linkedOrder != null
                && !Order.STATUS_CANCELLED.equals(linkedOrder.getStatus())
                && !Order.STATUS_COMPLETED.equals(linkedOrder.getStatus())) {
            orderService.updateOrderStatus(linkedOrder.getOrderId(), Order.STATUS_OUT_FOR_DELIVERY);
        }
        saveDeliveries();
    }

    public void completeDelivery(String deliveryId) {
        DeliveryAssignment d = requireDelivery(deliveryId);
        d.completeDelivery(); // Enforces private status lock: CANNOT complete before PICKED_UP!

        Order linkedOrder = orderService.findById(d.getOrderId());
        if (linkedOrder != null && !Order.STATUS_CANCELLED.equals(linkedOrder.getStatus())) {
            orderService.updateOrderStatus(linkedOrder.getOrderId(), Order.STATUS_COMPLETED);
        }
        saveDeliveries();
    }

    public void cancelDelivery(String deliveryId) {
        DeliveryAssignment d = requireDelivery(deliveryId);
        d.cancelDelivery();
        saveDeliveries();
    }

    private DeliveryAssignment requireDelivery(String deliveryId) {
        DeliveryAssignment d = findById(deliveryId);
        if (d == null) {
            throw new IllegalArgumentException("Delivery assignment not found: " + deliveryId);
        }
        return d;
    }

    private String nextDeliveryId() {
        String id;
        do {
            id = "DEL-" + (100 + deliveries.size() + random.nextInt(900));
        } while (findById(id) != null);
        return id;
    }

    // --- CSV Persistence ---

    private void loadDeliveries() {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 13) continue;

                String delId = parts[0];
                String orderId = parts[1];
                String custId = parts[2];
                String custName = parts[3];
                String riderId = parts[4];
                String riderName = parts[5];
                String vehicle = parts[6];
                String zone = parts[7];
                DeliveryMethod method = "EXPRESS".equalsIgnoreCase(parts[8])
                        ? new ExpressDelivery()
                        : new StandardDelivery();
                double distance = Double.parseDouble(parts[9]);
                double fee = Double.parseDouble(parts[10]);
                String status = parts[11];
                String assignedAt = parts[12];

                deliveries.add(new DeliveryAssignment(
                        delId, orderId, custId, custName, riderId, riderName, vehicle,
                        zone, method, distance, fee, status, assignedAt
                ));
            }
        } catch (Exception e) {
            System.err.println("Failed to load deliveries: " + e.getMessage());
        }
    }

    private void saveDeliveries() {
        Path path = Paths.get(DATA_FILE);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                writer.write("# deliveryId|orderId|customerId|customerName|riderId|riderName|vehicle|zone|method|distanceKm|fee|status|assignedAt");
                writer.newLine();
                for (DeliveryAssignment d : deliveries) {
                    writer.write(String.join("|",
                            d.getDeliveryId(),
                            d.getOrderId(),
                            d.getCustomerId(),
                            sanitize(d.getCustomerName()),
                            d.getRiderId(),
                            sanitize(d.getRiderName()),
                            sanitize(d.getVehicleNumber()),
                            sanitize(d.getZone()),
                            d.getMethodName(),
                            String.format(Locale.US, "%.1f", d.getDistanceKm()),
                            String.format(Locale.US, "%.2f", d.getDeliveryFee()),
                            d.getStatus(),
                            d.getAssignedAt()
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save deliveries: " + e.getMessage());
        }
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("|", " ");
    }
}
