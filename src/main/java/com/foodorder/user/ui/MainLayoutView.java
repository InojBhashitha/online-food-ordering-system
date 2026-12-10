package com.foodorder.user.ui;

import atlantafx.base.controls.*;
import atlantafx.base.theme.Styles;
import com.foodorder.delivery.service.DeliveryService;
import com.foodorder.delivery.ui.DeliveryView;
import com.foodorder.menu.service.MenuService;
import com.foodorder.menu.ui.MenuCatalogView;
import com.foodorder.order.service.OrderService;
import com.foodorder.order.ui.OrderView;
import com.foodorder.user.model.Admin;
import com.foodorder.user.model.Customer;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Clean AtlantaFX Application Shell for Authenticated Users.
 * Strictly separated from domain model classes.
 */
public class MainLayoutView extends BorderPane {
    private final UserService userService;
    private final MenuService menuService;
    private final OrderService orderService;
    private final DeliveryService deliveryService;
    private final User currentUser;
    private final Runnable onLogout;

    private final StackPane contentArea = new StackPane();
    private final List<Button> navButtons = new ArrayList<>();
    private final ObservableList<User> userTableData = FXCollections.observableArrayList();

    private Label pageTitleLabel;
    private Label sidebarNameLabel;
    private Label sidebarInitialsLabel;
    private String searchQuery = "";

    public MainLayoutView(UserService userService, MenuService menuService,
                          OrderService orderService, DeliveryService deliveryService,
                          User currentUser, Runnable onLogout) {
        this.userService = userService;
        this.menuService = menuService;
        this.orderService = orderService;
        this.deliveryService = deliveryService;
        this.currentUser = currentUser;
        this.onLogout = onLogout;

        getStyleClass().add(Styles.BG_SUBTLE);
        setLeft(createSidebar());
        setCenter(createWorkspace());

        showOverviewPage();
    }

    // --- Left Sidebar Navigation ---
    private Node createSidebar() {
        VBox sidebar = new VBox(18);
        sidebar.setPrefWidth(250);
        sidebar.setPadding(new Insets(20, 16, 20, 16));
        sidebar.getStyleClass().add(Styles.BG_DEFAULT);
        sidebar.setStyle("-fx-border-color: -color-border-subtle; -fx-border-width: 0 1 0 0;");

        // Brand Header
        Label logo = new Label("QB");
        logo.getStyleClass().addAll(Styles.TITLE_4, Styles.BG_ACCENT_EMPHASIS, Styles.TEXT_ON_EMPHASIS, Styles.ROUNDED);
        logo.setPadding(new Insets(6, 10, 6, 10));

        Label brand = new Label("QuickBite");
        brand.getStyleClass().add(Styles.TITLE_3);
        HBox brandBox = new HBox(10, logo, brand);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        // User Profile Summary Card
        Card profileCard = new Card();
        profileCard.getStyleClass().addAll(Styles.FLAT, Styles.BG_SUBTLE);

        sidebarInitialsLabel = new Label(extractInitials(currentUser.getName()));
        sidebarInitialsLabel.getStyleClass().addAll(Styles.TEXT_BOLD, Styles.BG_ACCENT_EMPHASIS, Styles.TEXT_ON_EMPHASIS);
        sidebarInitialsLabel.setMinSize(38, 38);
        sidebarInitialsLabel.setMaxSize(38, 38);
        sidebarInitialsLabel.setAlignment(Pos.CENTER);
        sidebarInitialsLabel.setStyle("-fx-background-radius: 999;");

        sidebarNameLabel = new Label(currentUser.getName());
        sidebarNameLabel.getStyleClass().add(Styles.TEXT_BOLD);

        Label roleLbl = new Label(currentUser.getRoleName() + " • " + currentUser.getId());
        roleLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        HBox userRow = new HBox(10, sidebarInitialsLabel, new VBox(2, sidebarNameLabel, roleLbl));
        userRow.setAlignment(Pos.CENTER_LEFT);
        profileCard.setBody(userRow);

        // Navigation Items
        Label navSection = new Label("WORKSPACE");
        navSection.getStyleClass().addAll(Styles.TEXT_CAPTION, Styles.TEXT_BOLD, Styles.TEXT_MUTED);

        VBox navMenu = new VBox(6);
        Button overviewBtn = createNavBtn("Overview Dashboard", this::showOverviewPage);
        navMenu.getChildren().add(overviewBtn);

        List<String> perms = currentUser.getPermissions();
        if (perms.contains("BROWSE_MENU") || perms.contains("MANAGE_MENU_CATALOG")) {
            Button menuCatalogBtn = createNavBtn("Menu & Food Catalog", this::showMenuCatalogPage);
            navMenu.getChildren().add(menuCatalogBtn);
        }
        if (perms.contains("PLACE_ORDER") || perms.contains("VIEW_ALL_ORDERS")) {
            Button ordersBtn = createNavBtn("Orders & Payments", this::showOrdersPage);
            navMenu.getChildren().add(ordersBtn);
        }
        if (perms.contains("TRACK_DELIVERY")
                || perms.contains("ASSIGN_DELIVERY_RIDERS")
                || perms.contains("VIEW_ASSIGNED_DELIVERIES")) {
            String navLabel = perms.contains("ASSIGN_DELIVERY_RIDERS") ? "Delivery & Dispatch"
                    : perms.contains("VIEW_ASSIGNED_DELIVERIES") ? "Assigned Deliveries"
                    : "Delivery Tracking";
            Button deliveryBtn = createNavBtn(navLabel, this::showDeliveryPage);
            navMenu.getChildren().add(deliveryBtn);
        }

        Button permsBtn = createNavBtn("Role & Permissions", this::showPermissionsPage);
        Button profileBtn = createNavBtn("Account Settings", this::showProfilePage);
        navMenu.getChildren().addAll(permsBtn, profileBtn);

        if (currentUser instanceof Admin) {
            Button adminUsersBtn = createNavBtn("Manage Users (CRUD)", this::showAdminUsersPage);
            navMenu.getChildren().add(adminUsersBtn);
        }
        setActiveNav(overviewBtn);

        // Logout Button
        Button logoutBtn = new Button("Sign Out");
        logoutBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> onLogout.run());

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(brandBox, profileCard, navSection, navMenu, spacer, logoutBtn);
        return sidebar;
    }

    private Button createNavBtn(String title, Runnable action) {
        Button btn = new Button(title);
        btn.getStyleClass().add(Styles.FLAT);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setMaxWidth(Double.MAX_VALUE);
        navButtons.add(btn);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            action.run();
        });
        return btn;
    }

    private void setActiveNav(Button active) {
        for (Button b : navButtons) {
            b.getStyleClass().removeAll(Styles.ACCENT);
            if (!b.getStyleClass().contains(Styles.FLAT)) {
                b.getStyleClass().add(Styles.FLAT);
            }
        }
        active.getStyleClass().remove(Styles.FLAT);
        active.getStyleClass().add(Styles.ACCENT);
    }

    // --- Main Workspace Shell ---
    private Node createWorkspace() {
        BorderPane workspace = new BorderPane();

        pageTitleLabel = new Label("Overview Dashboard");
        pageTitleLabel.getStyleClass().add(Styles.TITLE_3);

        Label roleBadge = RoleDashboardFactory.createBadge(
                currentUser.getRoleName() + " PORTAL", Styles.BG_ACCENT_SUBTLE, Styles.ACCENT
        );

        Label themeLbl = new Label("Theme:");
        themeLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        ComboBox<String> themeSelector = ThemeManager.createThemeSelector();

        HBox topBar = new HBox(12, pageTitleLabel, new Spacer(), roleBadge, new Separator(javafx.geometry.Orientation.VERTICAL), themeLbl, themeSelector);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 28, 14, 28));
        topBar.getStyleClass().add(Styles.BG_DEFAULT);
        topBar.setStyle("-fx-border-color: -color-border-subtle; -fx-border-width: 0 0 1 0;");

        contentArea.setPadding(new Insets(24, 28, 28, 28));

        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        workspace.setTop(topBar);
        workspace.setCenter(scroll);
        return workspace;
    }

    // --- Page 1: Polymorphic Role Dashboard ---
    private void showOverviewPage() {
        pageTitleLabel.setText("Overview Dashboard");
        int orderMetric = currentUser instanceof Admin
                ? orderService.getAllOrders().size()
                : orderService.getOrdersByCustomer(currentUser.getId()).size();
        int deliveryMetric = currentUser instanceof Admin
                ? deliveryService.getAllDeliveries().size()
                : currentUser instanceof DeliveryRider
                ? deliveryService.getDeliveriesByRider(currentUser.getId()).size()
                : deliveryService.getDeliveriesByCustomer(currentUser.getId()).size();
        Node dashboardNode = RoleDashboardFactory.createView(
                currentUser,
                userService.getAllUsers().size(),
                menuService.getAllItems().size(),
                orderMetric,
                deliveryMetric
        );
        contentArea.getChildren().setAll(dashboardNode);
    }

    // --- Page 1B: Member 2 Menu & Food Catalog ---
    private void showMenuCatalogPage() {
        pageTitleLabel.setText("Menu & Food Catalog");
        contentArea.getChildren().setAll(new MenuCatalogView(menuService, currentUser));
    }

    // --- Page 1C: Member 3 Orders & Payments ---
    private void showOrdersPage() {
        pageTitleLabel.setText("Orders & Payments");
        contentArea.getChildren().setAll(new OrderView(orderService, menuService, currentUser));
    }

    // --- Page 1D: Member 4 Delivery & Dispatch ---
    private void showDeliveryPage() {
        pageTitleLabel.setText("Delivery & Dispatch");
        contentArea.getChildren().setAll(new DeliveryView(deliveryService, currentUser));
    }

    // --- Page 2: Polymorphic Role & Permissions ---
    private void showPermissionsPage() {
        pageTitleLabel.setText("Role & Permissions");

        VBox page = new VBox(18);

        Card summaryCard = new Card();
        summaryCard.getStyleClass().add(Styles.ELEVATED_1);
        Tile headerTile = new Tile(
                "Assigned Role: " + currentUser.getRoleName(),
                "Permissions resolved dynamically via overridden User.getPermissions()"
        );
        headerTile.setAction(RoleDashboardFactory.createBadge(
                currentUser.getPermissions().size() + " PERMISSIONS", Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS
        ));
        summaryCard.setBody(headerTile);

        Card listCard = new Card();
        listCard.getStyleClass().add(Styles.ELEVATED_1);
        VBox permRows = new VBox(8);

        List<String> perms = currentUser.getPermissions();
        for (int i = 0; i < perms.size(); i++) {
            String perm = perms.get(i);
            Tile tile = new Tile(perm, describePermission(perm));
            tile.setAction(RoleDashboardFactory.createBadge("GRANTED", Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS));
            permRows.getChildren().add(tile);
            if (i < perms.size() - 1) {
                permRows.getChildren().add(new Separator());
            }
        }
        listCard.setBody(permRows);

        page.getChildren().addAll(summaryCard, listCard);
        contentArea.getChildren().setAll(page);
    }

    private String describePermission(String perm) {
        return switch (perm) {
            case "BROWSE_MENU" -> "View food items, beverages, combo deals, and filter catalog";
            case "PLACE_ORDER" -> "Add items to cart and checkout using Card or Cash on Delivery";
            case "TRACK_DELIVERY" -> "Monitor delivery status and assigned rider details";
            case "MANAGE_OWN_PROFILE" -> "Edit personal profile details, change password, or delete account";
            case "MANAGE_ALL_USERS" -> "Create, search, inspect, and remove accounts across all roles";
            case "VIEW_ROLES_AND_PERMISSIONS" -> "Audit role hierarchy and system access permissions";
            case "MANAGE_MENU_CATALOG" -> "Create, update, and remove items in Menu & Food Catalog";
            case "VIEW_ALL_ORDERS" -> "View and manage customer orders and payment records";
            case "ASSIGN_DELIVERY_RIDERS" -> "Dispatch riders by zone for Standard and Express deliveries";
            case "VIEW_ASSIGNED_DELIVERIES" -> "View assigned restaurant pickups and customer drop-offs";
            case "UPDATE_DELIVERY_STATUS" -> "Advance delivery state from Picked Up to Delivered";
            default -> "Authorized platform capability";
        };
    }

    // --- Page 3: Account Settings (Update & Delete CRUD) ---
    private void showProfilePage() {
        pageTitleLabel.setText("Account Settings");

        VBox page = new VBox(20);

        Card formCard = new Card();
        formCard.getStyleClass().add(Styles.ELEVATED_1);
        formCard.setHeader(new Tile("Personal Information & Security", "Update your profile or rotate your SHA-256 hashed password"));

        TextField idField = new TextField(currentUser.getId());
        idField.setEditable(false);
        idField.setDisable(true);

        TextField roleField = new TextField(currentUser.getRoleName());
        roleField.setEditable(false);
        roleField.setDisable(true);

        TextField nameField = new TextField(currentUser.getName());
        TextField emailField = new TextField(currentUser.getEmail());
        TextField phoneField = new TextField(currentUser.getPhone());

        PasswordTextField newPassField = new PasswordTextField();
        newPassField.setPromptText("Leave blank to keep current password");

        TextField extraField = new TextField(currentUser.getExtraDetail());
        String extraLabel = "Additional Detail";
        if (currentUser instanceof Customer) {
            extraLabel = "Default Delivery Address";
        } else if (currentUser instanceof DeliveryRider) {
            extraLabel = "Registered Vehicle Plate";
        } else {
            extraField.setDisable(true);
            extraField.setPromptText("Not applicable for Admin");
        }

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col, col);

        grid.add(fieldGroup("User ID", idField), 0, 0);
        grid.add(fieldGroup("Role", roleField), 1, 0);
        grid.add(fieldGroup("Full Name", nameField), 0, 1);
        grid.add(fieldGroup("Email Address", emailField), 1, 1);
        grid.add(fieldGroup("Phone Number", phoneField), 0, 2);
        grid.add(fieldGroup("New Password (Optional)", newPassField), 1, 2);
        grid.add(fieldGroup(extraLabel, extraField), 0, 3, 2, 1);

        VBox feedbackBox = new VBox();

        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add(Styles.ACCENT);

        saveBtn.setOnAction(e -> {
            try {
                userService.updateProfile(
                        currentUser.getId(),
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        newPassField.getPassword(),
                        extraField.getText()
                );
                newPassField.clear();
                sidebarNameLabel.setText(currentUser.getName());
                sidebarInitialsLabel.setText(extractInitials(currentUser.getName()));

                Message ok = new Message("Profile Updated", "Your changes have been saved to data/users.csv.");
                ok.getStyleClass().add(Styles.SUCCESS);
                feedbackBox.getChildren().setAll(ok);
            } catch (IllegalArgumentException ex) {
                Message err = new Message("Validation Error", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                feedbackBox.getChildren().setAll(err);
            }
        });

        HBox footer = new HBox(new Spacer(), saveBtn);
        formCard.setBody(new VBox(16, grid, feedbackBox));
        formCard.setFooter(footer);

        // Danger Zone Card
        Card dangerCard = new Card();
        dangerCard.getStyleClass().add(Styles.ELEVATED_1);
        Tile dangerTile = new Tile(
                "Delete Account",
                "Permanently delete your account record from data/users.csv and end your session."
        );
        Button deleteSelfBtn = new Button("Delete My Account");
        deleteSelfBtn.getStyleClass().add(Styles.DANGER);
        deleteSelfBtn.setOnAction(e -> confirmSelfDelete());
        dangerTile.setAction(deleteSelfBtn);
        dangerCard.setBody(dangerTile);

        page.getChildren().addAll(formCard, dangerCard);
        contentArea.getChildren().setAll(page);
    }

    private void confirmSelfDelete() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Account Deletion");
        confirm.setHeaderText("Delete your QuickBite account?");
        confirm.setContentText("Account " + currentUser.getEmail() + " will be permanently removed.");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                userService.deleteUser(currentUser.getId());
                onLogout.run();
            }
        });
    }

    // --- Page 4: Admin User Directory (Full CRUD TableView) ---
    private void showAdminUsersPage() {
        pageTitleLabel.setText("Manage Users (Admin CRUD)");

        VBox page = new VBox(16);

        CustomTextField searchField = new CustomTextField();
        searchField.setPromptText("Search by ID, name, email, phone, or role...");
        searchField.setPrefWidth(340);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button addBtn = new Button("+ Add User");
        addBtn.getStyleClass().add(Styles.ACCENT);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);

        HBox toolbar = new HBox(12, searchField, addBtn, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableView<User> table = new TableView<>(userTableData);
        table.getStyleClass().addAll(Styles.BORDERED, Styles.STRIPED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(440);

        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        idCol.setMaxWidth(90);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoleName()));
        roleCol.setMaxWidth(120);

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));

        TableColumn<User, String> extraCol = new TableColumn<>("Address / Vehicle");
        extraCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getExtraDetail()));

        table.getColumns().setAll(List.of(idCol, roleCol, nameCol, emailCol, phoneCol, extraCol));
        refreshUserTable();

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            searchQuery = newV == null ? "" : newV.trim().toLowerCase();
            refreshUserTable();
        });

        addBtn.setOnAction(e -> openCreateUserDialog());

        deleteBtn.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.INFORMATION, "Please select a user row first.").showAndWait();
                return;
            }
            if (selected.getId().equals(currentUser.getId())) {
                new Alert(Alert.AlertType.WARNING, "Use 'Account Settings' to delete your own account.").showAndWait();
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove user " + selected.getName() + " (" + selected.getEmail() + ")?",
                    ButtonType.OK, ButtonType.CANCEL);
            confirm.setHeaderText("Confirm Delete");
            confirm.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    userService.deleteUser(selected.getId());
                    refreshUserTable();
                }
            });
        });

        Card tableCard = new Card();
        tableCard.getStyleClass().add(Styles.ELEVATED_1);
        tableCard.setBody(new VBox(14, toolbar, table));

        page.getChildren().add(tableCard);
        contentArea.getChildren().setAll(page);
    }

    private void openCreateUserDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New User");
        dialog.setHeaderText("Register a new Customer, Delivery Rider, or Admin");

        ButtonType createType = new ButtonType("Create User", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createType, ButtonType.CANCEL);

        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList("CUSTOMER", "RIDER", "ADMIN"));
        roleBox.setValue("CUSTOMER");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        TextField nameF = new TextField();
        nameF.setPromptText("Full Name");
        TextField emailF = new TextField();
        emailF.setPromptText("email@food.com");
        TextField phoneF = new TextField();
        phoneF.setPromptText("077XXXXXXX");
        PasswordField passF = new PasswordField();
        passF.setPromptText("Min. 4 characters");
        TextField extraF = new TextField();
        extraF.setPromptText("Delivery Address or Vehicle Plate");

        Label errorLbl = new Label();
        errorLbl.getStyleClass().addAll(Styles.DANGER, Styles.TEXT_SMALL);

        VBox content = new VBox(10,
                fieldGroup("Role", roleBox),
                fieldGroup("Full Name", nameF),
                fieldGroup("Email", emailF),
                fieldGroup("Phone", phoneF),
                fieldGroup("Password", passF),
                fieldGroup("Address / Vehicle Plate", extraF),
                errorLbl
        );
        content.setPrefWidth(380);
        dialog.getDialogPane().setContent(content);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(createType);
        okBtn.getStyleClass().add(Styles.ACCENT);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            try {
                userService.registerUser(
                        roleBox.getValue(),
                        nameF.getText(),
                        emailF.getText(),
                        phoneF.getText(),
                        passF.getText(),
                        extraF.getText()
                );
                refreshUserTable();
            } catch (IllegalArgumentException ex) {
                errorLbl.setText(ex.getMessage());
                ev.consume();
            }
        });

        dialog.showAndWait();
    }

    private void refreshUserTable() {
        userTableData.clear();
        for (User u : userService.getAllUsers()) {
            if (!searchQuery.isEmpty()) {
                String combined = (u.getId() + " " + u.getRoleName() + " " + u.getName() + " "
                        + u.getEmail() + " " + u.getPhone() + " " + u.getExtraDetail()).toLowerCase();
                if (!combined.contains(searchQuery)) {
                    continue;
                }
            }
            userTableData.add(u);
        }
    }

    private static VBox fieldGroup(String label, Node input) {
        Label lbl = new Label(label);
        lbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        return new VBox(5, lbl, input);
    }

    private static String extractInitials(String name) {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
