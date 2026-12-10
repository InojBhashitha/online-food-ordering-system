package com.foodorder.order.service;

import com.foodorder.menu.model.MenuItem;
import com.foodorder.menu.service.MenuService;
import com.foodorder.order.model.*;
import com.foodorder.user.model.User;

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
 * Pure Business Logic & Persistence Service for Member 3: Order & Payment Engine.
 * Contains ZERO UI code.
 *
 * Supports:
 * - Create Order (validates & deducts MenuItem stock, processes polymorphic Payable)
 * - Read Order History (all orders for Admin, personal orders for Customer)
 * - Update Order Status (enforces encapsulated Order status transitions)
 * - Cancel Order (enforces status lock & restores MenuItem stock)
 */
public class OrderService {
    private static final String DATA_FILE = "data/orders.csv";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MenuService menuService;
    private final List<Order> orders = new ArrayList<>();
    private final Random random = new Random();

    public OrderService(MenuService menuService) {
        this.menuService = menuService;
        loadOrders();
        if (orders.isEmpty()) {
            seedDefaultOrders();
        }
    }

    private void seedDefaultOrders() {
        List<OrderItem> sampleItems1 = List.of(
                new OrderItem("M101", "Crispy Chicken Burger", 950.00, 2),
                new OrderItem("M107", "Fresh Lime & Mint Mojito", 518.40, 2)
        );
        Order o1 = new Order("ORD-1001", "U101", "Inoj Bhashitha", sampleItems1, "2026-12-10 14:30");
        o1.confirmPayment(new CardPayment("Inoj Bhashitha", "4532015112834242", "742"), "SAVE10");

        List<OrderItem> sampleItems2 = List.of(
                new OrderItem("M108", "Burger + Fries + Cola Feast", 1530.00, 1)
        );
        Order o2 = new Order("ORD-1002", "U101", "Inoj Bhashitha", sampleItems2, "2026-12-10 15:45");
        o2.confirmPayment(new CashOnDelivery(), "");
        o2.updateStatus(Order.STATUS_PREPARING);

        orders.add(o1);
        orders.add(o2);
        saveOrders();
    }

    // --- Full CRUD Operations ---

    /**
     * CREATE: Validate stock, run Payable payment processor, deduct stock, and save order.
     */
    public Order placeOrder(User customer, List<OrderItem> items, String promoCode, Payable payable) {
        if (customer == null) {
            throw new IllegalArgumentException("Authenticated customer is required to place an order.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty. Add at least one menu item.");
        }

        // 1. Check stock availability up front before processing payment
        for (OrderItem line : items) {
            MenuItem catalogItem = menuService.findById(line.getMenuItemId());
            if (catalogItem == null) {
                throw new IllegalArgumentException("Menu item no longer exists: " + line.getItemName());
            }
            if (catalogItem.getStock() < line.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for '" + catalogItem.getName()
                        + "' (Requested: " + line.getQuantity() + ", In stock: " + catalogItem.getStock() + ").");
            }
        }

        // 2. Construct Order (Composition) & process polymorphic Payable payment
        String orderId = nextOrderId();
        String now = LocalDateTime.now().format(TIME_FMT);
        Order order = new Order(orderId, customer.getId(), customer.getName(), items, now);
        order.confirmPayment(payable, promoCode);

        // 3. Deduct stock in MenuService
        for (OrderItem line : items) {
            menuService.adjustStock(line.getMenuItemId(), -line.getQuantity());
        }

        orders.add(0, order); // Newest orders at top
        saveOrders();
        return order;
    }

    /**
     * READ: Get all orders across the system.
     */
    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    /**
     * READ: Get order history for a specific customer ID.
     */
    public List<Order> getOrdersByCustomer(String customerId) {
        return orders.stream()
                .filter(o -> o.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    /**
     * READ: Find a single order by ID.
     */
    public Order findById(String orderId) {
        for (Order order : orders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    /**
     * UPDATE: Transition order status (delegates to Order's encapsulated transition rules).
     */
    public void updateOrderStatus(String orderId, String newStatus) {
        Order order = findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        order.updateStatus(newStatus);
        saveOrders();
    }

    /**
     * CANCEL (Delete/Void): Cancel an eligible order and restore menu stock.
     */
    public void cancelOrder(String orderId) {
        Order order = findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        order.cancelOrder();

        // Restore stock for items that still exist in MenuService
        for (OrderItem line : order.getItems()) {
            if (menuService.findById(line.getMenuItemId()) != null) {
                menuService.adjustStock(line.getMenuItemId(), line.getQuantity());
            }
        }
        saveOrders();
    }

    private String nextOrderId() {
        String id;
        do {
            id = "ORD-" + (1000 + orders.size() + random.nextInt(900));
        } while (findById(id) != null);
        return id;
    }

    // --- CSV Persistence (Serializes Order + Composed OrderItems) ---

    private void loadOrders() {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 10) continue;

                String orderId = parts[0];
                String customerId = parts[1];
                String customerName = parts[2];
                String promoCode = parts[3];
                String paymentMethod = parts[4];
                String paymentSummary = parts[5];
                double finalPaid = Double.parseDouble(parts[6]);
                String status = parts[7];
                String createdAt = parts[8];
                List<OrderItem> parsedItems = deserializeItems(parts[9]);

                if (!parsedItems.isEmpty()) {
                    orders.add(new Order(orderId, customerId, customerName, parsedItems,
                            promoCode, paymentMethod, paymentSummary, finalPaid, status, createdAt));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load orders: " + e.getMessage());
        }
    }

    private void saveOrders() {
        Path path = Paths.get(DATA_FILE);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                writer.write("# orderId|customerId|customerName|promoCode|paymentMethod|paymentSummary|finalPaid|status|createdAt|items");
                writer.newLine();
                for (Order o : orders) {
                    writer.write(String.join("|",
                            o.getOrderId(),
                            o.getCustomerId(),
                            sanitize(o.getCustomerName()),
                            sanitize(o.getPromoCode()),
                            o.getPaymentMethod(),
                            sanitize(o.getPaymentSummary()),
                            String.format(Locale.US, "%.2f", o.getFinalPaidAmount()),
                            o.getStatus(),
                            o.getCreatedAt(),
                            serializeItems(o.getItems())
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save orders: " + e.getMessage());
        }
    }

    private String serializeItems(List<OrderItem> items) {
        return items.stream()
                .map(i -> i.getMenuItemId() + "~" + sanitize(i.getItemName()) + "~"
                        + String.format(Locale.US, "%.2f", i.getUnitPrice()) + "~" + i.getQuantity())
                .collect(Collectors.joining(";"));
    }

    private List<OrderItem> deserializeItems(String raw) {
        List<OrderItem> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) return list;
        for (String token : raw.split(";")) {
            String[] fields = token.split("~", -1);
            if (fields.length >= 4) {
                list.add(new OrderItem(
                        fields[0],
                        fields[1],
                        Double.parseDouble(fields[2]),
                        Integer.parseInt(fields[3])
                ));
            }
        }
        return list;
    }

    private String sanitize(String s) {
        if (s == null) return "";
        return s.replace("|", " ").replace(";", " ").replace("~", " ");
    }
}
