package com.foodorder.user.ui;

import atlantafx.base.controls.Card;
import atlantafx.base.controls.Spacer;
import atlantafx.base.controls.Tile;
import atlantafx.base.controls.ToggleSwitch;
import atlantafx.base.theme.Styles;
import com.foodorder.user.model.Customer;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;

/**
 * Separated UI Factory that renders the clean AtlantaFX dashboard
 * corresponding to the polymorphic user.getDashboardView() identifier.
 */
public final class RoleDashboardFactory {

    private RoleDashboardFactory() {
    }

    public static Node createView(User user, int totalUsersCount, int totalMenuItemsCount,
                                  int orderCount, int deliveryCount) {
        // Polymorphic dispatch using overridden getDashboardView() from pure domain model
        return switch (user.getDashboardView()) {
            case "ADMIN_DASHBOARD" -> buildAdminDashboard(user, totalUsersCount, totalMenuItemsCount, orderCount, deliveryCount);
            case "RIDER_DASHBOARD" -> buildRiderDashboard(user, deliveryCount);
            case "CUSTOMER_DASHBOARD" -> buildCustomerDashboard(user, totalMenuItemsCount, orderCount, deliveryCount);
            default -> buildCustomerDashboard(user, totalMenuItemsCount, orderCount, deliveryCount);
        };
    }

    // --- Customer Dashboard View ---
    private static Node buildCustomerDashboard(User user, int totalMenuItemsCount, int customerOrderCount, int customerDeliveryCount) {
        String address = (user instanceof Customer c) ? c.getDeliveryAddress() : "Not Specified";

        VBox root = new VBox(20);

        // Hero Welcome Card
        Card heroCard = new Card();
        heroCard.getStyleClass().add(Styles.ELEVATED_1);
        Tile heroTile = new Tile(
                "Welcome back, " + user.getName(),
                "Delivering to: " + address + "  •  Standard & 25-min Express delivery available"
        );
        heroTile.setAction(createBadge("CUSTOMER", Styles.BG_ACCENT_SUBTLE, Styles.ACCENT));
        heroCard.setBody(heroTile);

        // 3 Module Overview Cards
        HBox kpiRow = new HBox(16,
                createMetricCard("Menu & Catalog", totalMenuItemsCount + " Items Live", "Open 'Menu & Food Catalog' in sidebar"),
                createMetricCard("Orders & Checkout", customerOrderCount + " Orders", "Place orders with Card, COD & Promos"),
                createMetricCard("Live Tracking", customerDeliveryCount + " Deliveries", "Track rider & ETA in 'Delivery Tracking'")
        );

        // Featured Cuisines Card
        Card cuisinesCard = new Card();
        cuisinesCard.getStyleClass().add(Styles.ELEVATED_1);
        cuisinesCard.setHeader(new Tile("Featured Categories", "Popular food & beverage picks available today"));

        VBox list = new VBox(8,
                createItemRow("Gourmet Burgers & Combos", "Starting from LKR 950", "15% Combo Discount"),
                new Separator(),
                createItemRow("Woodfired Artisan Pizza", "Starting from LKR 1,850", "Hot & Fresh"),
                new Separator(),
                createItemRow("Asian Rice & Noodle Bowls", "Starting from LKR 1,100", "Chef Special"),
                new Separator(),
                createItemRow("Chilled Beverages & Shakes", "Starting from LKR 450", "Refreshing")
        );
        cuisinesCard.setBody(list);

        root.getChildren().addAll(heroCard, kpiRow, cuisinesCard);
        return root;
    }

    // --- Admin Dashboard View ---
    private static Node buildAdminDashboard(User user, int totalUsersCount, int totalMenuItemsCount,
                                            int totalOrdersCount, int totalDeliveriesCount) {
        VBox root = new VBox(20);

        Card heroCard = new Card();
        heroCard.getStyleClass().add(Styles.ELEVATED_1);
        Tile heroTile = new Tile(
                "Administrator Overview — " + user.getName(),
                "Full system privileges enabled across Users, Menu Catalog, Orders, and Rider Dispatch"
        );
        heroTile.setAction(createBadge("ADMIN ACCESS", Styles.BG_ACCENT_SUBTLE, Styles.ACCENT));
        heroCard.setBody(heroTile);

        HBox kpiRow = new HBox(16,
                createMetricCard("Users & Catalog", totalUsersCount + " Users / " + totalMenuItemsCount + " Items", "Full User & Menu CRUD active"),
                createMetricCard("Order Engine", totalOrdersCount + " Total Orders", "Track payments & status in 'Orders & Payments'"),
                createMetricCard("Delivery & Dispatch", totalDeliveriesCount + " Dispatched", "Assign riders & zones in 'Delivery & Dispatch'")
        );

        Card statusCard = new Card();
        statusCard.getStyleClass().add(Styles.ELEVATED_1);
        statusCard.setHeader(new Tile("System Architecture & OOP Modules", "Active security and polymorphism verification"));

        VBox rows = new VBox(8,
                createStatusTile("Overloaded Authentication", "login(email, password) & login(phone, otp) active", "ONLINE", Styles.SUCCESS),
                new Separator(),
                createStatusTile("Encapsulated Security", "Private SHA-256 password hashing & field validation", "PROTECTED", Styles.ACCENT),
                new Separator(),
                createStatusTile("Separated UI & Models", "Pure Java domain models decoupled from AtlantaFX UI", "CLEAN MVC", Styles.SUCCESS)
        );
        statusCard.setBody(rows);

        root.getChildren().addAll(heroCard, kpiRow, statusCard);
        return root;
    }

    // --- Delivery Rider Dashboard View ---
    private static Node buildRiderDashboard(User user, int assignedDeliveriesCount) {
        DeliveryRider rider = (user instanceof DeliveryRider r) ? r : null;
        String vehicle = rider != null ? rider.getVehicleNumber() : "Unassigned";

        VBox root = new VBox(20);

        Card heroCard = new Card();
        heroCard.getStyleClass().add(Styles.ELEVATED_1);

        Label statusDesc = new Label();
        statusDesc.getStyleClass().add(Styles.TEXT_MUTED);
        Runnable refreshDesc = () -> {
            boolean online = rider == null || rider.isAvailable();
            statusDesc.setText("Vehicle Plate: " + vehicle + "  •  Status: " + (online ? "Online & Ready for Orders" : "Offline / Off-Duty"));
        };
        refreshDesc.run();

        Label heading = new Label("Rider Dispatch Hub — " + user.getName());
        heading.getStyleClass().add(Styles.TITLE_4);
        VBox leftText = new VBox(4, heading, statusDesc);

        ToggleSwitch shiftToggle = new ToggleSwitch("Shift Online");
        shiftToggle.setSelected(rider == null || rider.isAvailable());
        shiftToggle.selectedProperty().addListener((obs, oldVal, isOnline) -> {
            if (rider != null) {
                rider.setAvailable(isOnline);
            }
            shiftToggle.setText(isOnline ? "Shift Online" : "Shift Offline");
            refreshDesc.run();
        });

        HBox heroBody = new HBox(16, leftText, new Spacer(), shiftToggle);
        heroBody.setAlignment(Pos.CENTER_LEFT);
        heroCard.setBody(heroBody);

        HBox kpiRow = new HBox(16,
                createMetricCard("Registered Vehicle", vehicle, "Verified Fleet Registration"),
                createMetricCard("Assigned Deliveries", assignedDeliveriesCount + " Tasks", "Open 'Assigned Deliveries' in sidebar"),
                createMetricCard("Status Locks", "Pick Up -> Deliver", "Protected delivery state transitions")
        );

        Card workflowCard = new Card();
        workflowCard.getStyleClass().add(Styles.ELEVATED_1);
        workflowCard.setHeader(new Tile("Rider Delivery Workflow", "Standard operating steps for assigned orders"));
        VBox steps = new VBox(8,
                createItemRow("1. Order Assigned", "Receive restaurant pickup details and delivery zone", "STEP 1"),
                new Separator(),
                createItemRow("2. Confirm Pickup", "Collect packaged order from restaurant counter", "STEP 2"),
                new Separator(),
                createItemRow("3. Complete Delivery", "Deliver to customer address and mark completed", "STEP 3")
        );
        workflowCard.setBody(steps);

        root.getChildren().addAll(heroCard, kpiRow, workflowCard);
        return root;
    }

    // --- Shared Clean AtlantaFX Building Blocks ---

    private static Card createMetricCard(String caption, String value, String subtitle) {
        Card card = new Card();
        card.getStyleClass().add(Styles.ELEVATED_1);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        Label capLbl = new Label(caption.toUpperCase());
        capLbl.getStyleClass().addAll(Styles.TEXT_CAPTION, Styles.TEXT_BOLD, Styles.TEXT_MUTED);

        Label valLbl = new Label(value);
        valLbl.getStyleClass().add(Styles.TITLE_3);

        Label subLbl = new Label(subtitle);
        subLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        subLbl.setWrapText(true);

        VBox box = new VBox(6, capLbl, valLbl, subLbl);
        card.setBody(box);
        return card;
    }

    private static HBox createItemRow(String title, String subtitle, String tag) {
        Label t = new Label(title);
        t.getStyleClass().add(Styles.TEXT_BOLD);
        Label s = new Label(subtitle);
        s.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        VBox left = new VBox(2, t, s);
        Label badge = createBadge(tag, Styles.BG_SUBTLE, Styles.TEXT_MUTED);

        HBox row = new HBox(12, left, new Spacer(), badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4, 0, 4, 0));
        return row;
    }

    private static HBox createStatusTile(String title, String description, String badgeText, String textStyle) {
        Label t = new Label(title);
        t.getStyleClass().add(Styles.TEXT_BOLD);
        Label d = new Label(description);
        d.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        VBox left = new VBox(2, t, d);
        String bgStyle = Styles.SUCCESS.equals(textStyle) ? Styles.BG_SUCCESS_SUBTLE : Styles.BG_ACCENT_SUBTLE;
        Label badge = createBadge(badgeText, bgStyle, textStyle);

        HBox row = new HBox(12, left, new Spacer(), badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4, 0, 4, 0));
        return row;
    }

    public static Label createBadge(String text, String bgStyleClass, String fgStyleClass) {
        Label badge = new Label(text);
        badge.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD, Styles.ROUNDED, bgStyleClass, fgStyleClass);
        badge.setPadding(new Insets(3, 10, 3, 10));
        return badge;
    }
}
