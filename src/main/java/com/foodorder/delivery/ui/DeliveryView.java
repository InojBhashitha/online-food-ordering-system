package com.foodorder.delivery.ui;

import atlantafx.base.controls.Card;
import atlantafx.base.controls.Message;
import atlantafx.base.controls.Spacer;
import atlantafx.base.controls.Tile;
import atlantafx.base.theme.Styles;
import com.foodorder.delivery.model.*;
import com.foodorder.delivery.service.DeliveryService;
import com.foodorder.order.model.Order;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import com.foodorder.user.ui.ImageAssets;
import com.foodorder.user.ui.RoleDashboardFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Separated AtlantaFX UI View for Member 4: Delivery & Dispatch.
 * Adapts dynamically to role permissions:
 * - Admin (ASSIGN_DELIVERY_RIDERS): Dispatch center + Overloaded assignRider() + Full Delivery CRUD table
 * - Rider (UPDATE_DELIVERY_STATUS): Assigned pickup/drop-off queue + Status Lock enforcement
 * - Customer (TRACK_DELIVERY): Live rider assignment, ETA, fee, and 3-stage tracking cards
 */
public class DeliveryView extends VBox {
    private final DeliveryService deliveryService;
    private final User currentUser;

    private final ObservableList<DeliveryAssignment> adminTableData = FXCollections.observableArrayList();
    private ComboBox<Order> orderPickerBox;
    private ComboBox<String> riderPickerBox;

    public DeliveryView(DeliveryService deliveryService, User currentUser) {
        this.deliveryService = deliveryService;
        this.currentUser = currentUser;
        setSpacing(18);

        List<String> perms = currentUser.getPermissions();
        if (perms.contains("ASSIGN_DELIVERY_RIDERS")) {
            getChildren().add(buildAdminDispatchWorkspace());
        } else if (perms.contains("UPDATE_DELIVERY_STATUS") || perms.contains("VIEW_ASSIGNED_DELIVERIES")) {
            getChildren().add(buildRiderQueueWorkspace());
        } else {
            getChildren().add(buildCustomerTrackingWorkspace());
        }
    }

    // =========================================================================
    // 1. ADMIN DISPATCH WORKSPACE
    // =========================================================================
    private Node buildAdminDispatchWorkspace() {
        VBox root = new VBox(18);

        // Card A: Dispatch Form (Overloaded assignRider + Polymorphic DeliveryMethod)
        Card dispatchCard = new Card();
        dispatchCard.getStyleClass().add(Styles.ELEVATED_1);
        dispatchCard.setHeader(new Tile(
                "Dispatch Order & Assign Rider",
                "Demonstrates overloaded assignRider() and overridden calculateDeliveryFee(distance) / estimateTime()"
        ));

        orderPickerBox = new ComboBox<>();
        orderPickerBox.setMaxWidth(Double.MAX_VALUE);
        orderPickerBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Order o) {
                if (o == null) return "";
                return o.getOrderId() + " — " + o.getCustomerName() + " [" + o.getStatus() + "]";
            }
            @Override
            public Order fromString(String s) { return null; }
        });

        ComboBox<String> zoneBox = new ComboBox<>(FXCollections.observableArrayList(
                "Colombo Central", "Colombo North", "Colombo South", "Kandy Road", "Suburbs"
        ));
        zoneBox.setValue("Colombo Central");
        zoneBox.setMaxWidth(Double.MAX_VALUE);

        riderPickerBox = new ComboBox<>();
        riderPickerBox.setMaxWidth(Double.MAX_VALUE);

        refreshAdminPickers();

        // DeliveryMethod Toggle: StandardDelivery vs ExpressDelivery
        ToggleGroup methodGroup = new ToggleGroup();
        ToggleButton stdToggle = createPill("Standard Delivery", methodGroup, Styles.LEFT_PILL, true);
        ToggleButton expToggle = createPill("Express Delivery", methodGroup, Styles.RIGHT_PILL, false);
        HBox methodPills = new HBox(stdToggle, expToggle);

        TextField distField = new TextField("4.5");
        distField.setPromptText("Distance in km");

        Label feePreviewLbl = new Label();
        feePreviewLbl.getStyleClass().addAll(Styles.TEXT_BOLD, Styles.ACCENT);
        Label etaPreviewLbl = new Label();
        etaPreviewLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        Runnable updateMethodPreview = () -> {
            DeliveryMethod m = (methodGroup.getSelectedToggle() == expToggle)
                    ? new ExpressDelivery() : new StandardDelivery();
            try {
                double km = Double.parseDouble(distField.getText().trim());
                double fee = m.calculateDeliveryFee(km);
                feePreviewLbl.setText("Delivery Fee: " + formatLkr(fee));
                etaPreviewLbl.setText("Estimated Time: " + m.estimateTime());
            } catch (Exception ex) {
                feePreviewLbl.setText("Delivery Fee: Invalid distance");
                etaPreviewLbl.setText("Enter distance between 0.1 and 100 km");
            }
        };
        updateMethodPreview.run();
        methodGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null) { o.setSelected(true); return; }
            updateMethodPreview.run();
        });
        distField.textProperty().addListener((obs, o, n) -> updateMethodPreview.run());

        GridPane formGrid = new GridPane();
        formGrid.setHgap(14);
        formGrid.setVgap(12);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(33.33);
        formGrid.getColumnConstraints().addAll(c3, c3, c3);

        formGrid.add(labeled("Undispatched Order", orderPickerBox), 0, 0);
        formGrid.add(labeled("Delivery Zone", zoneBox), 1, 0);
        formGrid.add(labeled("Online Rider", riderPickerBox), 2, 0);
        formGrid.add(labeled("Shipping Method (DeliveryMethod)", methodPills), 0, 1);
        formGrid.add(labeled("Distance (km)", distField), 1, 1);
        formGrid.add(new VBox(4, feePreviewLbl, etaPreviewLbl), 2, 1);

        VBox dispatchAlertBox = new VBox();

        Button quickAssignBtn = new Button("Quick Assign — assignRider(orderId)");
        quickAssignBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        Button zoneAssignBtn = new Button("Zone Assign — assignRider(orderId, zone)");
        zoneAssignBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        Button customAssignBtn = new Button("Custom Dispatch");
        customAssignBtn.getStyleClass().add(Styles.ACCENT);

        HBox dispatchBtns = new HBox(10, quickAssignBtn, zoneAssignBtn, new Spacer(), customAssignBtn);
        dispatchBtns.setAlignment(Pos.CENTER_LEFT);

        quickAssignBtn.setOnAction(e -> runAdminDispatch(dispatchAlertBox, () -> {
            Order sel = requireSelectedOrder();
            return deliveryService.assignRider(sel.getOrderId());
        }));

        zoneAssignBtn.setOnAction(e -> runAdminDispatch(dispatchAlertBox, () -> {
            Order sel = requireSelectedOrder();
            return deliveryService.assignRider(sel.getOrderId(), zoneBox.getValue());
        }));

        customAssignBtn.setOnAction(e -> runAdminDispatch(dispatchAlertBox, () -> {
            Order sel = requireSelectedOrder();
            double km = Double.parseDouble(distField.getText().trim());
            DeliveryMethod method = (methodGroup.getSelectedToggle() == expToggle)
                    ? new ExpressDelivery() : new StandardDelivery();
            String riderChoice = riderPickerBox.getValue();
            String riderId = (riderChoice == null || riderChoice.startsWith("AUTO"))
                    ? "AUTO" : riderChoice.split(" ")[0];
            return deliveryService.assignRider(sel.getOrderId(), zoneBox.getValue(), riderId, method, km);
        }));

        dispatchCard.setBody(new VBox(14, formGrid, dispatchAlertBox, dispatchBtns));

        // Card B: All Deliveries Table & Status Lock Controls
        Card tableCard = new Card();
        tableCard.getStyleClass().add(Styles.ELEVATED_1);
        tableCard.setHeader(new Tile(
                "Active & Completed Deliveries",
                "Enforces private status lock: cannot mark DELIVERED before PICKED_UP"
        ));

        Button pickupBtn = new Button("1. Mark Picked Up");
        pickupBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        Button deliverBtn = new Button("2. Complete Delivery");
        deliverBtn.getStyleClass().add(Styles.SUCCESS);

        Button cancelBtn = new Button("Cancel Delivery");
        cancelBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);

        HBox tableToolbar = new HBox(10, pickupBtn, deliverBtn, new Spacer(), cancelBtn);
        tableToolbar.setAlignment(Pos.CENTER_LEFT);

        VBox tableAlertBox = new VBox();

        TableView<DeliveryAssignment> table = new TableView<>(adminTableData);
        table.getStyleClass().addAll(Styles.BORDERED, Styles.STRIPED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(310);

        TableColumn<DeliveryAssignment, String> idCol = new TableColumn<>("Delivery / Order");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDeliveryId() + " (" + d.getValue().getOrderId() + ")"
        ));
        idCol.setMinWidth(145);

        TableColumn<DeliveryAssignment, String> custCol = new TableColumn<>("Customer");
        custCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomerName()));

        TableColumn<DeliveryAssignment, String> riderCol = new TableColumn<>("Rider & Vehicle");
        riderCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getRiderName() + " • " + d.getValue().getVehicleNumber()
        ));
        riderCol.setMinWidth(170);

        TableColumn<DeliveryAssignment, String> zoneCol = new TableColumn<>("Zone");
        zoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getZone()));

        TableColumn<DeliveryAssignment, String> methodCol = new TableColumn<>("Tier");
        methodCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMethodName()));
        methodCol.setMaxWidth(95);

        TableColumn<DeliveryAssignment, String> feeCol = new TableColumn<>("Fee");
        feeCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().getDeliveryFee())));
        feeCol.setMinWidth(105);

        TableColumn<DeliveryAssignment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setMinWidth(105);

        table.getColumns().setAll(List.of(idCol, custCol, riderCol, zoneCol, methodCol, feeCol, statusCol));
        refreshAdminTable();

        pickupBtn.setOnAction(e -> handleTableStatusAction(table, tableAlertBox, "PICKUP"));
        deliverBtn.setOnAction(e -> handleTableStatusAction(table, tableAlertBox, "DELIVER"));
        cancelBtn.setOnAction(e -> handleTableStatusAction(table, tableAlertBox, "CANCEL"));

        tableCard.setBody(new VBox(12, tableToolbar, tableAlertBox, table));

        root.getChildren().addAll(dispatchCard, tableCard);
        return root;
    }

    @FunctionalInterface
    private interface DispatchAction {
        DeliveryAssignment execute();
    }

    private void runAdminDispatch(VBox alertBox, DispatchAction action) {
        alertBox.getChildren().clear();
        try {
            DeliveryAssignment created = action.execute();
            refreshAdminPickers();
            refreshAdminTable();
            Message ok = new Message(
                    "Rider Dispatched — " + created.getDeliveryId(),
                    "Assigned " + created.getRiderName() + " (" + created.getZone() + ") • Fee: "
                            + formatLkr(created.getDeliveryFee()) + " • ETA: " + created.getEstimatedTime()
            );
            ok.getStyleClass().add(Styles.SUCCESS);
            alertBox.getChildren().setAll(ok);
        } catch (NumberFormatException ex) {
            Message err = new Message("Invalid Distance", "Please enter a valid numeric distance in km.");
            err.getStyleClass().add(Styles.DANGER);
            alertBox.getChildren().setAll(err);
        } catch (Exception ex) {
            Message err = new Message("Dispatch Error", ex.getMessage());
            err.getStyleClass().add(Styles.DANGER);
            alertBox.getChildren().setAll(err);
        }
    }

    private Order requireSelectedOrder() {
        Order sel = orderPickerBox.getValue();
        if (sel == null) {
            throw new IllegalArgumentException("No undispatched orders available. Place a new order first.");
        }
        return sel;
    }

    private void handleTableStatusAction(TableView<DeliveryAssignment> table, VBox alertBox, String action) {
        alertBox.getChildren().clear();
        DeliveryAssignment sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a delivery row from the table first.").showAndWait();
            return;
        }
        try {
            switch (action) {
                case "PICKUP" -> {
                    deliveryService.markPickedUp(sel.getDeliveryId());
                    Message ok = new Message("Marked Picked Up",
                            sel.getDeliveryId() + " is now PICKED_UP (Order " + sel.getOrderId() + " -> OUT_FOR_DELIVERY).");
                    ok.getStyleClass().add(Styles.ACCENT);
                    alertBox.getChildren().setAll(ok);
                }
                case "DELIVER" -> {
                    deliveryService.completeDelivery(sel.getDeliveryId());
                    Message ok = new Message("Delivery Completed",
                            sel.getDeliveryId() + " marked DELIVERED (Order " + sel.getOrderId() + " -> COMPLETED).");
                    ok.getStyleClass().add(Styles.SUCCESS);
                    alertBox.getChildren().setAll(ok);
                }
                case "CANCEL" -> {
                    deliveryService.cancelDelivery(sel.getDeliveryId());
                    refreshAdminPickers();
                    Message ok = new Message("Delivery Cancelled", sel.getDeliveryId() + " has been cancelled.");
                    ok.getStyleClass().add(Styles.WARNING);
                    alertBox.getChildren().setAll(ok);
                }
            }
            refreshAdminTable();
        } catch (Exception ex) {
            Message lockErr = new Message("Encapsulated Status Lock Triggered", ex.getMessage());
            lockErr.getStyleClass().add(Styles.DANGER);
            alertBox.getChildren().setAll(lockErr);
        }
    }

    private void refreshAdminPickers() {
        if (orderPickerBox != null) {
            List<Order> pending = deliveryService.getDispatchableOrders();
            orderPickerBox.setItems(FXCollections.observableArrayList(pending));
            if (!pending.isEmpty()) {
                orderPickerBox.setValue(pending.get(0));
            } else {
                orderPickerBox.setValue(null);
            }
        }
        if (riderPickerBox != null) {
            List<String> items = new ArrayList<>();
            items.add("AUTO (Next Available Online Rider)");
            for (DeliveryRider r : deliveryService.getAvailableRiders()) {
                items.add(r.getId() + " — " + r.getName() + " (" + r.getVehicleNumber() + ")");
            }
            riderPickerBox.setItems(FXCollections.observableArrayList(items));
            riderPickerBox.setValue(items.get(0));
        }
    }

    private void refreshAdminTable() {
        adminTableData.setAll(deliveryService.getAllDeliveries());
    }

    // =========================================================================
    // 2. DELIVERY RIDER WORKSPACE
    // =========================================================================
    private Node buildRiderQueueWorkspace() {
        VBox box = new VBox(16);

        Card header = new Card();
        header.getStyleClass().add(Styles.ELEVATED_1);
        Tile riderTile = new Tile(
                "My Assigned Deliveries — " + currentUser.getName(),
                "Confirm kitchen pickup first, then mark delivered at drop-off (Status lock enforced)"
        );
        HBox.setHgrow(riderTile, Priority.ALWAYS);
        HBox riderHero = new HBox(16, riderTile, ImageAssets.createRoundedBanner(ImageAssets.DELIVERY_RIDER, 175, 92, 10));
        riderHero.setAlignment(Pos.CENTER_LEFT);
        header.setBody(riderHero);

        VBox feedbackHolder = new VBox();
        VBox cardsHolder = new VBox(14);

        Runnable renderRiderCards = new Runnable() {
            @Override
            public void run() {
                cardsHolder.getChildren().clear();
                List<DeliveryAssignment> myTasks = deliveryService.getDeliveriesByRider(currentUser.getId());
                if (myTasks.isEmpty()) {
                    Message empty = new Message("No Assigned Deliveries", "Wait for an Admin to dispatch an order to you.");
                    empty.getStyleClass().add(Styles.ACCENT);
                    cardsHolder.getChildren().add(empty);
                    return;
                }

                for (DeliveryAssignment d : myTasks) {
                    Card card = new Card();
                    card.getStyleClass().add(Styles.ELEVATED_1);

                    Label title = new Label(d.getDeliveryId() + "  •  Order " + d.getOrderId() + "  •  " + d.getCustomerName());
                    title.getStyleClass().add(Styles.TITLE_4);

                    HBox top = new HBox(10, title, new Spacer(),
                            RoleDashboardFactory.createBadge(d.getMethodName(), Styles.BG_ACCENT_SUBTLE, Styles.ACCENT),
                            createDeliveryStatusBadge(d.getStatus()));
                    top.setAlignment(Pos.CENTER_LEFT);

                    Label details = new Label("Zone: " + d.getZone()
                            + "   •   Distance: " + d.getDistanceKm() + " km"
                            + "   •   Delivery Fee: " + formatLkr(d.getDeliveryFee())
                            + "   •   ETA: " + d.getEstimatedTime());
                    details.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

                    HBox actions = new HBox(10);
                    actions.setAlignment(Pos.CENTER_RIGHT);

                    if (!DeliveryAssignment.STATUS_DELIVERED.equals(d.getStatus())
                            && !DeliveryAssignment.STATUS_CANCELLED.equals(d.getStatus())) {
                        Button pickBtn = new Button("1. Mark Picked Up");
                        pickBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);
                        pickBtn.setDisable(DeliveryAssignment.STATUS_PICKED_UP.equals(d.getStatus()));

                        Button compBtn = new Button("2. Complete Delivery");
                        compBtn.getStyleClass().add(Styles.SUCCESS);

                        pickBtn.setOnAction(e -> {
                            feedbackHolder.getChildren().clear();
                            try {
                                deliveryService.markPickedUp(d.getDeliveryId());
                                Message ok = new Message("Package Picked Up", d.getDeliveryId() + " is now in transit to " + d.getCustomerName() + ".");
                                ok.getStyleClass().add(Styles.ACCENT);
                                feedbackHolder.getChildren().setAll(ok);
                                this.run();
                            } catch (Exception ex) {
                                showLockError(feedbackHolder, ex.getMessage());
                            }
                        });

                        compBtn.setOnAction(e -> {
                            feedbackHolder.getChildren().clear();
                            try {
                                deliveryService.completeDelivery(d.getDeliveryId());
                                Message ok = new Message("Delivery Completed!", "Order " + d.getOrderId() + " successfully delivered.");
                                ok.getStyleClass().add(Styles.SUCCESS);
                                feedbackHolder.getChildren().setAll(ok);
                                this.run();
                            } catch (Exception ex) {
                                showLockError(feedbackHolder, ex.getMessage());
                            }
                        });

                        actions.getChildren().addAll(pickBtn, compBtn);
                    }

                    card.setBody(new VBox(10, top, details, actions));
                    cardsHolder.getChildren().add(card);
                }
            }
        };
        renderRiderCards.run();

        box.getChildren().addAll(header, feedbackHolder, cardsHolder);
        return box;
    }

    private void showLockError(VBox holder, String message) {
        Message err = new Message("Private Status Lock Enforced", message);
        err.getStyleClass().add(Styles.DANGER);
        holder.getChildren().setAll(err);
    }

    // =========================================================================
    // 3. CUSTOMER LIVE TRACKING WORKSPACE
    // =========================================================================
    private Node buildCustomerTrackingWorkspace() {
        VBox box = new VBox(16);

        Card header = new Card();
        header.getStyleClass().add(Styles.ELEVATED_1);
        Tile trackTile = new Tile(
                "Live Order Delivery Tracking",
                "Track your assigned rider, vehicle plate, shipping tier, and real-time delivery stage"
        );
        HBox.setHgrow(trackTile, Priority.ALWAYS);
        HBox trackHero = new HBox(16, trackTile, ImageAssets.createRoundedBanner(ImageAssets.DELIVERY_RIDER, 175, 92, 10));
        trackHero.setAlignment(Pos.CENTER_LEFT);
        header.setBody(trackHero);
        box.getChildren().add(header);

        List<DeliveryAssignment> myDeliveries = deliveryService.getDeliveriesByCustomer(currentUser.getId());
        if (myDeliveries.isEmpty()) {
            Message empty = new Message("No Active Deliveries Yet",
                    "Once an Admin dispatches a rider to your order, real-time tracking will appear here.");
            empty.getStyleClass().add(Styles.ACCENT);
            box.getChildren().add(empty);
            return box;
        }

        for (DeliveryAssignment d : myDeliveries) {
            Card card = new Card();
            card.getStyleClass().add(Styles.ELEVATED_1);

            Label heading = new Label("Order " + d.getOrderId() + "  •  Tracking #" + d.getDeliveryId());
            heading.getStyleClass().add(Styles.TITLE_4);

            HBox top = new HBox(10, heading, new Spacer(),
                    RoleDashboardFactory.createBadge(d.getMethodName(), Styles.BG_ACCENT_SUBTLE, Styles.ACCENT),
                    createDeliveryStatusBadge(d.getStatus()));
            top.setAlignment(Pos.CENTER_LEFT);

            Label riderInfo = new Label("Assigned Rider: " + d.getRiderName()
                    + "   •   Vehicle: " + d.getVehicleNumber()
                    + "   •   Zone: " + d.getZone());
            riderInfo.getStyleClass().add(Styles.TEXT_BOLD);

            Label etaInfo = new Label("Estimated Time: " + d.getEstimatedTime()
                    + "   •   Distance: " + d.getDistanceKm() + " km"
                    + "   •   Delivery Fee: " + formatLkr(d.getDeliveryFee()));
            etaInfo.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

            // 3-Stage Progress Pills
            HBox stepsRow = buildTrackingTimeline(d.getStatus());

            card.setBody(new VBox(10, top, new Separator(), riderInfo, etaInfo, stepsRow));
            box.getChildren().add(card);
        }

        return box;
    }

    private HBox buildTrackingTimeline(String status) {
        if (DeliveryAssignment.STATUS_CANCELLED.equals(status)) {
            return new HBox(RoleDashboardFactory.createBadge("DELIVERY CANCELLED", Styles.BG_DANGER_SUBTLE, Styles.DANGER));
        }
        boolean step1 = true;
        boolean step2 = DeliveryAssignment.STATUS_PICKED_UP.equals(status) || DeliveryAssignment.STATUS_DELIVERED.equals(status);
        boolean step3 = DeliveryAssignment.STATUS_DELIVERED.equals(status);

        Label s1 = stageBadge("1. Rider Assigned", step1);
        Label s2 = stageBadge("2. Picked Up from Kitchen", step2);
        Label s3 = stageBadge("3. Delivered to Doorstep", step3);

        HBox timeline = new HBox(10, s1, new Label("->"), s2, new Label("->"), s3);
        timeline.setAlignment(Pos.CENTER_LEFT);
        return timeline;
    }

    private Label stageBadge(String label, boolean reached) {
        return reached
                ? RoleDashboardFactory.createBadge(label, Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS)
                : RoleDashboardFactory.createBadge(label, Styles.BG_SUBTLE, Styles.TEXT_MUTED);
    }

    private static Label createDeliveryStatusBadge(String status) {
        return switch (status) {
            case DeliveryAssignment.STATUS_DELIVERED ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS);
            case DeliveryAssignment.STATUS_PICKED_UP ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_ACCENT_SUBTLE, Styles.ACCENT);
            case DeliveryAssignment.STATUS_CANCELLED ->
                    RoleDashboardFactory.createBadge(status, Styles.BG_DANGER_SUBTLE, Styles.DANGER);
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

    private static VBox labeled(String text, Node field) {
        Label l = new Label(text);
        l.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        return new VBox(5, l, field);
    }

    private static String formatLkr(double amount) {
        return String.format(Locale.US, "LKR %,.2f", amount);
    }
}
