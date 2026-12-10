package com.foodorder.order.ui;

import atlantafx.base.controls.Card;
import atlantafx.base.controls.Message;
import atlantafx.base.controls.Spacer;
import atlantafx.base.controls.Tile;
import atlantafx.base.theme.Styles;
import com.foodorder.menu.model.MenuItem;
import com.foodorder.menu.service.MenuService;
import com.foodorder.order.model.*;
import com.foodorder.order.service.OrderService;
import com.foodorder.user.model.User;
import com.foodorder.user.ui.RoleDashboardFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Separated AtlantaFX UI View for Member 3: Order & Payment Engine.
 * Demonstrates:
 * - Composition: Building an Order from multiple OrderItems
 * - Overloading: Live preview of calculateTotal() vs calculateTotal(promoCode)
 * - Interface Polymorphism: Switching Payable between CardPayment and CashOnDelivery
 * - Encapsulation & CRUD: Order placement, history, status transitions, and cancellation locks
 */
public class OrderView extends VBox {
    private final OrderService orderService;
    private final MenuService menuService;
    private final User currentUser;
    private final boolean isAdminView;

    private final ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();
    private final ObservableList<Order> adminOrdersData = FXCollections.observableArrayList();
    private final VBox customerHistoryBox = new VBox(14);

    private ComboBox<MenuItem> menuPickerBox;
    private String activePromoCode = "";
    private Runnable refreshTotalsCallback = () -> {};

    public OrderView(OrderService orderService, MenuService menuService, User currentUser) {
        this.orderService = orderService;
        this.menuService = menuService;
        this.currentUser = currentUser;
        this.isAdminView = currentUser.getPermissions().contains("VIEW_ALL_ORDERS");

        setSpacing(18);

        Node checkoutNode = buildCartAndCheckoutSection();
        StackPane bodyStack = new StackPane();

        ToggleGroup topTabs = new ToggleGroup();
        if (isAdminView) {
            Node adminOrdersNode = buildAdminOrdersSection();
            ToggleButton manageTab = createPill("Manage All Orders (Admin CRUD)", topTabs, Styles.LEFT_PILL, true);
            ToggleButton simTab = createPill("Place New Order (Checkout)", topTabs, Styles.RIGHT_PILL, false);

            bodyStack.getChildren().setAll(adminOrdersNode);
            topTabs.selectedToggleProperty().addListener((obs, oldT, newT) -> {
                if (newT == null) { oldT.setSelected(true); return; }
                if (newT == manageTab) {
                    refreshAdminOrdersTable();
                    bodyStack.getChildren().setAll(adminOrdersNode);
                } else {
                    refreshMenuPicker();
                    bodyStack.getChildren().setAll(checkoutNode);
                }
            });
            getChildren().addAll(new HBox(manageTab, simTab), bodyStack);
        } else {
            Node historyNode = buildCustomerHistorySection();
            ToggleButton placeTab = createPill("Place New Order (Cart & Checkout)", topTabs, Styles.LEFT_PILL, true);
            ToggleButton histTab = createPill("My Order History", topTabs, Styles.RIGHT_PILL, false);

            bodyStack.getChildren().setAll(checkoutNode);
            topTabs.selectedToggleProperty().addListener((obs, oldT, newT) -> {
                if (newT == null) { oldT.setSelected(true); return; }
                if (newT == placeTab) {
                    refreshMenuPicker();
                    bodyStack.getChildren().setAll(checkoutNode);
                } else {
                    refreshCustomerHistory();
                    bodyStack.getChildren().setAll(historyNode);
                }
            });
            getChildren().addAll(new HBox(placeTab, histTab), bodyStack);
        }
    }

    // --- Section 1: Cart Builder + Promo Overloading + Payable Checkout ---
    private Node buildCartAndCheckoutSection() {
        HBox split = new HBox(18);
        split.setAlignment(Pos.TOP_LEFT);

        // LEFT CARD: Cart Builder (OrderItem Composition)
        Card cartCard = new Card();
        cartCard.getStyleClass().add(Styles.ELEVATED_1);
        cartCard.setHeader(new Tile("1. Build Order Cart", "Select items from Menu & Food Catalog (Order has-a List<OrderItem>)"));
        HBox.setHgrow(cartCard, Priority.ALWAYS);

        menuPickerBox = new ComboBox<>();
        menuPickerBox.setPrefWidth(240);
        menuPickerBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(menuPickerBox, Priority.ALWAYS);
        menuPickerBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(MenuItem item) {
                if (item == null) return "";
                return item.getName() + " — " + formatLkr(item.calculateFinalPrice()) + " (" + item.getStock() + " left)";
            }
            @Override
            public MenuItem fromString(String s) { return null; }
        });
        refreshMenuPicker();

        Spinner<Integer> qtySpinner = new Spinner<>(1, 25, 1);
        qtySpinner.setPrefWidth(80);
        qtySpinner.setMinWidth(Region.USE_PREF_SIZE);

        Button addCartBtn = new Button("+ Add");
        addCartBtn.getStyleClass().add(Styles.ACCENT);
        addCartBtn.setMinWidth(Region.USE_PREF_SIZE);

        HBox pickerRow = new HBox(10, menuPickerBox, qtySpinner, addCartBtn);
        pickerRow.setAlignment(Pos.CENTER_LEFT);

        TableView<OrderItem> cartTable = new TableView<>(cartItems);
        cartTable.getStyleClass().addAll(Styles.BORDERED, Styles.STRIPED);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        cartTable.setPrefHeight(270);
        cartTable.setPlaceholder(new Label("Cart is empty — select a menu item above."));

        TableColumn<OrderItem, String> nameCol = new TableColumn<>("Menu Item");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getItemName()));

        TableColumn<OrderItem, String> unitCol = new TableColumn<>("Unit Price");
        unitCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().getUnitPrice())));
        unitCol.setMaxWidth(120);

        TableColumn<OrderItem, String> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantity())));
        qtyCol.setMaxWidth(65);

        TableColumn<OrderItem, String> subCol = new TableColumn<>("Subtotal");
        subCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().getSubtotal())));
        subCol.setMaxWidth(130);

        cartTable.getColumns().setAll(List.of(nameCol, unitCol, qtyCol, subCol));

        Button removeLineBtn = new Button("Remove Selected");
        removeLineBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SMALL);
        Button clearCartBtn = new Button("Clear Cart");
        clearCartBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER, Styles.SMALL);

        HBox cartActions = new HBox(10, removeLineBtn, clearCartBtn);

        addCartBtn.setOnAction(e -> {
            MenuItem chosen = menuPickerBox.getValue();
            if (chosen == null) return;
            int addQty = qtySpinner.getValue();

            for (int i = 0; i < cartItems.size(); i++) {
                OrderItem existing = cartItems.get(i);
                if (existing.getMenuItemId().equals(chosen.getId())) {
                    int combined = existing.getQuantity() + addQty;
                    if (combined > chosen.getStock()) {
                        new Alert(Alert.AlertType.WARNING, "Only " + chosen.getStock() + " unit(s) available in stock.").showAndWait();
                        return;
                    }
                    cartItems.set(i, new OrderItem(chosen.getId(), chosen.getName(), chosen.calculateFinalPrice(), combined));
                    refreshTotalsCallback.run();
                    return;
                }
            }

            if (addQty > chosen.getStock()) {
                new Alert(Alert.AlertType.WARNING, "Only " + chosen.getStock() + " unit(s) available in stock.").showAndWait();
                return;
            }
            cartItems.add(new OrderItem(chosen.getId(), chosen.getName(), chosen.calculateFinalPrice(), addQty));
            refreshTotalsCallback.run();
        });

        removeLineBtn.setOnAction(e -> {
            OrderItem sel = cartTable.getSelectionModel().getSelectedItem();
            if (sel != null) {
                cartItems.remove(sel);
                refreshTotalsCallback.run();
            }
        });

        clearCartBtn.setOnAction(e -> {
            cartItems.clear();
            refreshTotalsCallback.run();
        });

        cartCard.setBody(new VBox(12, pickerRow, cartTable, cartActions));

        // RIGHT CARD: Promo Overloading + Polymorphic Payable Checkout
        Card payCard = new Card();
        payCard.getStyleClass().add(Styles.ELEVATED_1);
        payCard.setHeader(new Tile("2. Promo & Payment", "Overloaded calculateTotal() & polymorphic Payable"));
        payCard.setPrefWidth(400);
        payCard.setMinWidth(370);

        TextField promoField = new TextField();
        promoField.setPromptText("SAVE10, WELCOME20, or FLAT200");
        HBox.setHgrow(promoField, Priority.ALWAYS);

        Button applyPromoBtn = new Button("Apply");
        applyPromoBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);
        applyPromoBtn.setMinWidth(Region.USE_PREF_SIZE);

        Label promoFeedbackLbl = new Label("Codes: SAVE10 (10%), WELCOME20 (20%), FLAT200 (-200)");
        promoFeedbackLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        promoFeedbackLbl.setWrapText(true);

        // Payment Method Pills (CardPayment vs CashOnDelivery)
        ToggleGroup payGroup = new ToggleGroup();
        ToggleButton cardToggle = createPill("Card Payment", payGroup, Styles.LEFT_PILL, true);
        ToggleButton codToggle = createPill("Cash on Delivery", payGroup, Styles.RIGHT_PILL, false);
        HBox paySwitch = new HBox(cardToggle, codToggle);

        // CardPayment inputs
        TextField holderField = new TextField(currentUser.getName());
        holderField.setPromptText("Cardholder Name");
        TextField cardNumField = new TextField("4532 0151 1283 4242");
        cardNumField.setPromptText("16-digit Card Number");
        TextField cvvField = new TextField("742");
        cvvField.setPromptText("3-digit CVV");
        cvvField.setPrefWidth(100);

        VBox cardFieldsBox = new VBox(8,
                labeled("Cardholder Name", holderField),
                new HBox(10, labeled("16-Digit Card Number", cardNumField), labeled("CVV", cvvField))
        );

        // CashOnDelivery note
        Label codInfoLbl = new Label("Pay in cash when your rider arrives. CashOnDelivery.processPayment() adds a flat LKR 100.00 COD handling fee.");
        codInfoLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        codInfoLbl.setWrapText(true);
        VBox codFieldsBox = new VBox(codInfoLbl);
        codFieldsBox.setPadding(new Insets(6, 0, 6, 0));

        StackPane payMethodPane = new StackPane(cardFieldsBox);

        // Totals Summary Box
        Label rawSubtotalVal = new Label("LKR 0.00");
        Label afterPromoVal = new Label("LKR 0.00");
        Label feeVal = new Label("LKR 0.00");
        Label grandTotalVal = new Label("LKR 0.00");
        grandTotalVal.getStyleClass().addAll(Styles.TITLE_3, Styles.ACCENT);

        VBox breakdown = new VBox(6,
                summaryRow("Subtotal — calculateTotal():", rawSubtotalVal),
                summaryRow("After Promo — calculateTotal(code):", afterPromoVal),
                summaryRow("Payment Fee (COD / Card):", feeVal),
                new Separator(),
                summaryRow("Total Payable:", grandTotalVal)
        );

        VBox checkoutAlertBox = new VBox();

        Button confirmPayBtn = new Button("Confirm & Pay Now");
        confirmPayBtn.getStyleClass().add(Styles.ACCENT);
        confirmPayBtn.setMaxWidth(Double.MAX_VALUE);

        refreshTotalsCallback = () -> {
            if (cartItems.isEmpty()) {
                rawSubtotalVal.setText("LKR 0.00");
                afterPromoVal.setText("LKR 0.00");
                feeVal.setText("LKR 0.00");
                grandTotalVal.setText("LKR 0.00");
                return;
            }
            Order draft = new Order("DRAFT", currentUser.getId(), currentUser.getName(), new ArrayList<>(cartItems), "NOW");
            double raw = draft.calculateTotal();
            double discounted = raw;
            if (!activePromoCode.isEmpty()) {
                try {
                    discounted = draft.calculateTotal(activePromoCode);
                    promoFeedbackLbl.setText("Promo '" + activePromoCode + "' applied!");
                    promoFeedbackLbl.getStyleClass().removeAll(Styles.DANGER, Styles.TEXT_MUTED);
                    promoFeedbackLbl.getStyleClass().add(Styles.SUCCESS);
                } catch (IllegalArgumentException ex) {
                    activePromoCode = "";
                    promoFeedbackLbl.setText(ex.getMessage());
                    promoFeedbackLbl.getStyleClass().removeAll(Styles.SUCCESS, Styles.TEXT_MUTED);
                    promoFeedbackLbl.getStyleClass().add(Styles.DANGER);
                }
            }
            boolean isCod = payGroup.getSelectedToggle() == codToggle;
            double fee = isCod ? CashOnDelivery.COD_SERVICE_FEE : 0.0;

            rawSubtotalVal.setText(formatLkr(raw));
            afterPromoVal.setText(formatLkr(discounted));
            feeVal.setText(formatLkr(fee));
            grandTotalVal.setText(formatLkr(discounted + fee));
        };

        applyPromoBtn.setOnAction(e -> {
            activePromoCode = promoField.getText() == null ? "" : promoField.getText().trim().toUpperCase();
            if (activePromoCode.isEmpty()) {
                promoFeedbackLbl.setText("Promo cleared.");
                promoFeedbackLbl.getStyleClass().removeAll(Styles.DANGER, Styles.SUCCESS);
                promoFeedbackLbl.getStyleClass().add(Styles.TEXT_MUTED);
            }
            refreshTotalsCallback.run();
        });

        payGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) { oldT.setSelected(true); return; }
            payMethodPane.getChildren().setAll(newT == cardToggle ? cardFieldsBox : codFieldsBox);
            refreshTotalsCallback.run();
        });

        confirmPayBtn.setOnAction(e -> {
            checkoutAlertBox.getChildren().clear();
            try {
                Payable processor = (payGroup.getSelectedToggle() == cardToggle)
                        ? new CardPayment(holderField.getText(), cardNumField.getText(), cvvField.getText())
                        : new CashOnDelivery();

                Order placed = orderService.placeOrder(currentUser, new ArrayList<>(cartItems), activePromoCode, processor);

                cartItems.clear();
                activePromoCode = "";
                promoField.clear();
                refreshMenuPicker();
                refreshTotalsCallback.run();

                Message ok = new Message(
                        "Order Confirmed — " + placed.getOrderId(),
                        "Charged " + formatLkr(placed.getFinalPaidAmount()) + " via " + placed.getPaymentSummary()
                );
                ok.getStyleClass().add(Styles.SUCCESS);
                checkoutAlertBox.getChildren().setAll(ok);
            } catch (Exception ex) {
                Message err = new Message("Checkout Error", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                checkoutAlertBox.getChildren().setAll(err);
            }
        });

        payCard.setBody(new VBox(12,
                labeled("Promo Code", new HBox(8, promoField, applyPromoBtn)),
                promoFeedbackLbl,
                labeled("Payment Method (interface Payable)", paySwitch),
                payMethodPane,
                new Separator(),
                breakdown,
                checkoutAlertBox,
                confirmPayBtn
        ));

        split.getChildren().addAll(cartCard, payCard);
        return split;
    }

    // --- Section 2: Customer Personal Order History & Cancellation ---
    private Node buildCustomerHistorySection() {
        VBox wrapper = new VBox(14);
        refreshCustomerHistory();
        wrapper.getChildren().add(customerHistoryBox);
        return wrapper;
    }

    private void refreshCustomerHistory() {
        customerHistoryBox.getChildren().clear();
        List<Order> myOrders = orderService.getOrdersByCustomer(currentUser.getId());

        if (myOrders.isEmpty()) {
            Message empty = new Message("No Orders Yet", "Switch to 'Place New Order' to create your first food order.");
            empty.getStyleClass().add(Styles.ACCENT);
            customerHistoryBox.getChildren().add(empty);
            return;
        }

        for (Order order : myOrders) {
            Card card = new Card();
            card.getStyleClass().add(Styles.ELEVATED_1);

            Label idLbl = new Label(order.getOrderId() + "  •  " + order.getCreatedAt());
            idLbl.getStyleClass().add(Styles.TITLE_4);
            Label statusBadge = createStatusBadge(order.getStatus());

            HBox headerRow = new HBox(10, idLbl, new Spacer(), statusBadge);
            headerRow.setAlignment(Pos.CENTER_LEFT);

            VBox linesBox = new VBox(4);
            for (OrderItem line : order.getItems()) {
                Label l = new Label("•  " + line.getQuantity() + "x " + line.getItemName()
                        + "  (" + formatLkr(line.getUnitPrice()) + " each)  =  " + formatLkr(line.getSubtotal()));
                l.getStyleClass().add(Styles.TEXT_SMALL);
                linesBox.getChildren().add(l);
            }

            String promoInfo = order.getPromoCode().isEmpty() ? "No Promo" : "Promo: " + order.getPromoCode();
            Label payMeta = new Label(order.getPaymentSummary() + "   •   " + promoInfo);
            payMeta.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

            Label totalLbl = new Label("Total Paid: " + formatLkr(order.getFinalPaidAmount()));
            totalLbl.getStyleClass().addAll(Styles.TEXT_BOLD, Styles.ACCENT);

            HBox footerRow = new HBox(12, payMeta, new Spacer(), totalLbl);
            footerRow.setAlignment(Pos.CENTER_LEFT);

            if (order.canCancel()) {
                Button cancelBtn = new Button("Cancel Order");
                cancelBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER, Styles.SMALL);
                cancelBtn.setOnAction(e -> {
                    try {
                        orderService.cancelOrder(order.getOrderId());
                        refreshCustomerHistory();
                        refreshMenuPicker();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                    }
                });
                footerRow.getChildren().add(cancelBtn);
            }

            card.setBody(new VBox(10, headerRow, new Separator(), linesBox, new Separator(), footerRow));
            customerHistoryBox.getChildren().add(card);
        }
    }

    // --- Section 3: Admin All Orders Management Table (Status Transitions & Cancel) ---
    private Node buildAdminOrdersSection() {
        Card card = new Card();
        card.getStyleClass().add(Styles.ELEVATED_1);
        card.setHeader(new Tile(
                "Order & Payment Administration",
                "Inspect composed OrderItems, advance encapsulated order statuses, or cancel orders"
        ));

        ComboBox<String> nextStatusBox = new ComboBox<>(FXCollections.observableArrayList(
                Order.STATUS_CONFIRMED,
                Order.STATUS_PREPARING,
                Order.STATUS_OUT_FOR_DELIVERY,
                Order.STATUS_COMPLETED
        ));
        nextStatusBox.setValue(Order.STATUS_PREPARING);

        Button updateStatusBtn = new Button("Update Selected Status");
        updateStatusBtn.getStyleClass().add(Styles.ACCENT);

        Button cancelOrderBtn = new Button("Cancel Selected Order");
        cancelOrderBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);

        HBox toolbar = new HBox(10, new Label("Set Status:"), nextStatusBox, updateStatusBtn, new Spacer(), cancelOrderBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox alertBox = new VBox();

        TableView<Order> table = new TableView<>(adminOrdersData);
        table.getStyleClass().addAll(Styles.BORDERED, Styles.STRIPED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(420);

        TableColumn<Order, String> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrderId()));
        idCol.setMaxWidth(100);

        TableColumn<Order, String> custCol = new TableColumn<>("Customer");
        custCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomerName() + " (" + d.getValue().getCustomerId() + ")"));

        TableColumn<Order, String> itemsCol = new TableColumn<>("Composed OrderItems");
        itemsCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getItemsSummary()));

        TableColumn<Order, String> payCol = new TableColumn<>("Payment");
        payCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPaymentMethod() + (d.getValue().getPromoCode().isEmpty() ? "" : " [" + d.getValue().getPromoCode() + "]")
        ));
        payCol.setMaxWidth(135);

        TableColumn<Order, String> totalCol = new TableColumn<>("Total Paid");
        totalCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().getFinalPaidAmount())));
        totalCol.setMaxWidth(125);

        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setMaxWidth(150);

        table.getColumns().setAll(List.of(idCol, custCol, itemsCol, payCol, totalCol, statusCol));
        refreshAdminOrdersTable();

        updateStatusBtn.setOnAction(e -> {
            alertBox.getChildren().clear();
            Order selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.INFORMATION, "Select an order row first.").showAndWait();
                return;
            }
            try {
                orderService.updateOrderStatus(selected.getOrderId(), nextStatusBox.getValue());
                refreshAdminOrdersTable();
                Message ok = new Message("Status Updated",
                        "Order " + selected.getOrderId() + " transitioned to " + nextStatusBox.getValue() + ".");
                ok.getStyleClass().add(Styles.SUCCESS);
                alertBox.getChildren().setAll(ok);
            } catch (Exception ex) {
                Message err = new Message("Transition Blocked (Encapsulation Rule)", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                alertBox.getChildren().setAll(err);
            }
        });

        cancelOrderBtn.setOnAction(e -> {
            alertBox.getChildren().clear();
            Order selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.INFORMATION, "Select an order row first.").showAndWait();
                return;
            }
            try {
                orderService.cancelOrder(selected.getOrderId());
                refreshAdminOrdersTable();
                refreshMenuPicker();
                Message ok = new Message("Order Cancelled",
                        "Order " + selected.getOrderId() + " cancelled and item stock restored.");
                ok.getStyleClass().add(Styles.WARNING);
                alertBox.getChildren().setAll(ok);
            } catch (Exception ex) {
                Message err = new Message("Cancellation Blocked (Encapsulation Rule)", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                alertBox.getChildren().setAll(err);
            }
        });

        card.setBody(new VBox(12, toolbar, alertBox, table));
        return card;
    }

    private void refreshMenuPicker() {
        if (menuPickerBox == null) return;
        List<MenuItem> available = menuService.getAllItems().stream()
                .filter(MenuItem::isInStock)
                .toList();
        menuPickerBox.setItems(FXCollections.observableArrayList(available));
        if (!available.isEmpty()) {
            menuPickerBox.setValue(available.get(0));
        }
    }

    private void refreshAdminOrdersTable() {
        adminOrdersData.setAll(orderService.getAllOrders());
    }

    private static Label createStatusBadge(String status) {
        return switch (status) {
            case Order.STATUS_COMPLETED, Order.STATUS_CONFIRMED ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS);
            case Order.STATUS_CANCELLED ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_DANGER_SUBTLE, Styles.DANGER);
            case Order.STATUS_PREPARING, Order.STATUS_OUT_FOR_DELIVERY ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_ACCENT_SUBTLE, Styles.ACCENT);
            default ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_WARNING_SUBTLE, Styles.WARNING);
        };
    }

    private static ToggleButton createPill(String text, ToggleGroup group, String style, boolean selected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setSelected(selected);
        btn.getStyleClass().add(style);
        return btn;
    }

    private static HBox summaryRow(String label, Label val) {
        Label l = new Label(label);
        l.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        HBox row = new HBox(8, l, new Spacer(), val);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static VBox labeled(String text, Node field) {
        Label l = new Label(text);
        l.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        VBox box = new VBox(5, l, field);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private static String formatLkr(double amount) {
        return String.format(Locale.US, "LKR %,.2f", amount);
    }
}
