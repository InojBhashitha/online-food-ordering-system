package com.foodorder.menu.ui;

import atlantafx.base.controls.Card;
import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.Message;
import atlantafx.base.controls.Spacer;
import atlantafx.base.controls.Tile;
import atlantafx.base.theme.Styles;
import com.foodorder.menu.model.MenuItem;
import com.foodorder.menu.service.MenuService;
import com.foodorder.user.model.User;
import com.foodorder.user.ui.ImageAssets;
import com.foodorder.user.ui.RoleDashboardFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Locale;

/**
 * Separated AtlantaFX UI View for Member 2: Menu & Food Catalog.
 * Supports:
 * - Overloaded searchMenu(name) & searchMenu(category, maxPrice)
 * - Category quick-filter pills
 * - Visual display of overridden calculateFinalPrice() across Food, Beverage, and Combo items
 * - Full Admin Menu CRUD (Create, Read, Update, Delete) gated by MANAGE_MENU_CATALOG permission
 */
public class MenuCatalogView extends VBox {
    private final MenuService menuService;
    private final boolean canManageMenu;

    private final GridPane cardsGrid = new GridPane();
    private final Label resultCountLabel = new Label();
    private final HBox categoryPillsBox = new HBox(8);
    private ComboBox<String> filterCategoryBox;
    private final ObservableList<MenuItem> adminTableData = FXCollections.observableArrayList();

    public MenuCatalogView(MenuService menuService, User currentUser) {
        this.menuService = menuService;
        this.canManageMenu = currentUser.getPermissions().contains("MANAGE_MENU_CATALOG");

        setSpacing(18);

        Node browserView = buildCatalogBrowser();

        if (canManageMenu) {
            Node crudView = buildAdminCrudSection();
            StackPane viewStack = new StackPane(browserView);

            ToggleGroup modeGroup = new ToggleGroup();
            ToggleButton browseTab = new ToggleButton("Catalog Preview (Customer View)");
            browseTab.setToggleGroup(modeGroup);
            browseTab.setSelected(true);
            browseTab.getStyleClass().add(Styles.LEFT_PILL);

            ToggleButton manageTab = new ToggleButton("Manage Menu Items (Admin CRUD)");
            manageTab.setToggleGroup(modeGroup);
            manageTab.getStyleClass().add(Styles.RIGHT_PILL);

            HBox switcher = new HBox(browseTab, manageTab);
            switcher.setAlignment(Pos.CENTER_LEFT);

            modeGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
                if (newT == null) {
                    oldT.setSelected(true);
                    return;
                }
                if (newT == browseTab) {
                    refreshCategoryControls();
                    renderCatalogCards(menuService.getAllItems());
                    viewStack.getChildren().setAll(browserView);
                } else {
                    refreshAdminTable();
                    viewStack.getChildren().setAll(crudView);
                }
            });

            getChildren().addAll(switcher, viewStack);
        } else {
            getChildren().add(browserView);
        }

        renderCatalogCards(menuService.getAllItems());
    }

    // --- Section 1: Interactive Food & Beverage Catalog Browser ---
    private Node buildCatalogBrowser() {
        VBox box = new VBox(18);

        // Search & Filter Card (Demonstrates Overloaded searchMenu methods)
        Card searchCard = new Card();
        searchCard.getStyleClass().add(Styles.ELEVATED_1);

        ToggleGroup searchModeGroup = new ToggleGroup();
        ToggleButton byNameToggle = new ToggleButton("Search by Name");
        byNameToggle.setToggleGroup(searchModeGroup);
        byNameToggle.setSelected(true);
        byNameToggle.getStyleClass().addAll(Styles.LEFT_PILL, Styles.SMALL);

        ToggleButton byCatPriceToggle = new ToggleButton("Category + Max Price");
        byCatPriceToggle.setToggleGroup(searchModeGroup);
        byCatPriceToggle.getStyleClass().addAll(Styles.RIGHT_PILL, Styles.SMALL);

        HBox modeHeader = new HBox(10,
                new Label("Filter Mode:"),
                new HBox(byNameToggle, byCatPriceToggle),
                new Spacer(),
                resultCountLabel
        );
        modeHeader.setAlignment(Pos.CENTER_LEFT);
        resultCountLabel.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        // Overload 1 Bar: searchMenu(String name)
        CustomTextField nameSearchField = new CustomTextField();
        nameSearchField.setPromptText("Search menu by item name (calls overloaded searchMenu(name))...");
        HBox.setHgrow(nameSearchField, Priority.ALWAYS);

        Button resetNameBtn = new Button("Reset");
        resetNameBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        HBox overload1Bar = new HBox(10, nameSearchField, resetNameBtn);
        overload1Bar.setAlignment(Pos.CENTER_LEFT);

        nameSearchField.textProperty().addListener((obs, oldV, newV) ->
                renderCatalogCards(menuService.searchMenu(newV))
        );
        resetNameBtn.setOnAction(e -> {
            nameSearchField.clear();
            renderCatalogCards(menuService.getAllItems());
        });

        // Overload 2 Bar: searchMenu(String category, double maxPrice)
        filterCategoryBox = new ComboBox<>();
        filterCategoryBox.setPrefWidth(170);

        TextField maxPriceField = new TextField("2000");
        maxPriceField.setPromptText("Max Price (LKR)");
        maxPriceField.setPrefWidth(150);

        Button applyFilterBtn = new Button("Apply Filter");
        applyFilterBtn.getStyleClass().add(Styles.ACCENT);

        Button clearFilterBtn = new Button("Show All");
        clearFilterBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        Label filterErrorLbl = new Label();
        filterErrorLbl.getStyleClass().addAll(Styles.DANGER, Styles.TEXT_SMALL);

        HBox overload2Bar = new HBox(10,
                new Label("Category:"), filterCategoryBox,
                new Label("Max Price (LKR):"), maxPriceField,
                applyFilterBtn, clearFilterBtn, filterErrorLbl
        );
        overload2Bar.setAlignment(Pos.CENTER_LEFT);

        applyFilterBtn.setOnAction(e -> {
            filterErrorLbl.setText("");
            try {
                double maxPrice = Double.parseDouble(maxPriceField.getText().trim());
                List<MenuItem> results = menuService.searchMenu(filterCategoryBox.getValue(), maxPrice);
                renderCatalogCards(results);
            } catch (NumberFormatException ex) {
                filterErrorLbl.setText("Enter a valid numeric max price.");
            } catch (IllegalArgumentException ex) {
                filterErrorLbl.setText(ex.getMessage());
            }
        });
        clearFilterBtn.setOnAction(e -> {
            filterErrorLbl.setText("");
            filterCategoryBox.setValue("ALL");
            maxPriceField.setText("5000");
            renderCatalogCards(menuService.getAllItems());
        });

        StackPane activeSearchBar = new StackPane(overload1Bar);
        searchModeGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);
                return;
            }
            if (newT == byNameToggle) {
                activeSearchBar.getChildren().setAll(overload1Bar);
            } else {
                activeSearchBar.getChildren().setAll(overload2Bar);
            }
        });

        // Quick Category Filter Pills
        categoryPillsBox.setAlignment(Pos.CENTER_LEFT);
        refreshCategoryControls();

        searchCard.setBody(new VBox(14, modeHeader, activeSearchBar, new Separator(), categoryPillsBox));

        // 2-Column Responsive Menu Cards Grid
        cardsGrid.setHgap(16);
        cardsGrid.setVgap(16);
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        col.setHgrow(Priority.ALWAYS);
        cardsGrid.getColumnConstraints().setAll(col, col);

        box.getChildren().addAll(searchCard, cardsGrid);
        return box;
    }

    private void refreshCategoryControls() {
        List<String> categories = menuService.getCategories();
        if (filterCategoryBox != null) {
            filterCategoryBox.setItems(FXCollections.observableArrayList(categories));
            filterCategoryBox.setValue("ALL");
        }

        categoryPillsBox.getChildren().clear();
        Label quickLbl = new Label("Categories:");
        quickLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD, Styles.TEXT_MUTED);
        categoryPillsBox.getChildren().add(quickLbl);

        ToggleGroup catGroup = new ToggleGroup();
        for (String cat : categories) {
            ToggleButton chip = new ToggleButton(cat);
            chip.setToggleGroup(catGroup);
            chip.getStyleClass().add(Styles.SMALL);
            if ("ALL".equals(cat)) {
                chip.setSelected(true);
            }
            chip.setOnAction(e -> {
                chip.setSelected(true);
                renderCatalogCards(menuService.filterByCategory(cat));
            });
            categoryPillsBox.getChildren().add(chip);
        }
    }

    private void renderCatalogCards(List<MenuItem> items) {
        cardsGrid.getChildren().clear();
        resultCountLabel.setText("Showing " + items.size() + " item" + (items.size() == 1 ? "" : "s"));

        if (items.isEmpty()) {
            Message empty = new Message("No Matching Menu Items", "Try broadening your search keyword or increasing the maximum price.");
            empty.getStyleClass().add(Styles.ACCENT);
            cardsGrid.add(empty, 0, 0, 2, 1);
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            cardsGrid.add(createMenuItemCard(item), i % 2, i / 2);
        }
    }

    private Card createMenuItemCard(MenuItem item) {
        Card card = new Card();
        card.getStyleClass().add(Styles.ELEVATED_1);
        card.setMaxWidth(Double.MAX_VALUE);

        // Top badges: Type + Category + Stock
        Label typeBadge = createItemTypeBadge(item.getItemType());
        Label catBadge = RoleDashboardFactory.createBadge(item.getCategory(), Styles.BG_SUBTLE, Styles.TEXT_MUTED);

        Label stockBadge = item.isInStock()
                ? RoleDashboardFactory.createBadge(item.getStock() + " in stock", Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS)
                : RoleDashboardFactory.createBadge("Out of stock", Styles.BG_DANGER_SUBTLE, Styles.DANGER);

        HBox topRow = new HBox(8, typeBadge, catBadge, new Spacer(), stockBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Item Name & Pricing Rule
        Label nameLbl = new Label(item.getName());
        nameLbl.getStyleClass().add(Styles.TITLE_4);

        Label ruleLbl = new Label(item.getPricingRuleSummary());
        ruleLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        // Polymorphic Final Price vs Base Price
        double base = item.getBasePrice();
        double finalPrice = item.calculateFinalPrice();

        Label finalPriceLbl = new Label(formatLkr(finalPrice));
        finalPriceLbl.getStyleClass().addAll(Styles.TITLE_3, Styles.ACCENT);

        HBox priceRow = new HBox(10, finalPriceLbl);
        priceRow.setAlignment(Pos.BASELINE_LEFT);

        if (Math.abs(finalPrice - base) > 0.009) {
            Label baseLbl = new Label("(Base: " + formatLkr(base) + ")");
            baseLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
            priceRow.getChildren().add(baseLbl);
        }

        priceRow.getChildren().addAll(new Spacer(), createIdCaption(item.getId()));

        VBox detailsCol = new VBox(8, topRow, new VBox(3, nameLbl, ruleLbl), new Separator(), priceRow);
        HBox.setHgrow(detailsCol, Priority.ALWAYS);

        Node foodPhoto = ImageAssets.createRoundedBanner(ImageAssets.pathForMenuItem(item), 126, 104, 10);

        HBox mediaCardLayout = new HBox(14, foodPhoto, detailsCol);
        mediaCardLayout.setAlignment(Pos.CENTER_LEFT);
        card.setBody(mediaCardLayout);
        return card;
    }

    private Label createItemTypeBadge(String type) {
        return switch (type) {
            case "COMBO" -> RoleDashboardFactory.createBadge("COMBO DEAL", Styles.BG_SUCCESS_SUBTLE, Styles.SUCCESS);
            case "BEVERAGE" -> RoleDashboardFactory.createBadge("BEVERAGE", Styles.BG_ACCENT_SUBTLE, Styles.ACCENT);
            default -> RoleDashboardFactory.createBadge("FOOD", Styles.BG_WARNING_SUBTLE, Styles.WARNING);
        };
    }

    private Label createIdCaption(String id) {
        Label lbl = new Label("#" + id);
        lbl.getStyleClass().addAll(Styles.TEXT_CAPTION, Styles.TEXT_MUTED);
        return lbl;
    }

    // --- Section 2: Admin Menu Catalog CRUD Table ---
    private Node buildAdminCrudSection() {
        Card tableCard = new Card();
        tableCard.getStyleClass().add(Styles.ELEVATED_1);
        tableCard.setHeader(new Tile(
                "Menu Catalog Administration",
                "Create, update, or remove FoodItem, BeverageItem, and ComboMeal records (saved to data/menu.csv)"
        ));

        Button addBtn = new Button("+ Add Menu Item");
        addBtn.getStyleClass().add(Styles.ACCENT);

        Button editBtn = new Button("Edit Selected");
        editBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);

        HBox toolbar = new HBox(10, addBtn, editBtn, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableView<MenuItem> table = new TableView<>(adminTableData);
        table.getStyleClass().addAll(Styles.BORDERED, Styles.STRIPED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(430);

        TableColumn<MenuItem, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<MenuItem, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getItemType()));
        typeCol.setMaxWidth(105);

        TableColumn<MenuItem, String> nameCol = new TableColumn<>("Item Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<MenuItem, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));
        catCol.setMaxWidth(130);

        TableColumn<MenuItem, String> baseCol = new TableColumn<>("Base Price");
        baseCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().getBasePrice())));
        baseCol.setMaxWidth(130);

        TableColumn<MenuItem, String> finalCol = new TableColumn<>("Final Price");
        finalCol.setCellValueFactory(d -> new SimpleStringProperty(formatLkr(d.getValue().calculateFinalPrice())));
        finalCol.setMaxWidth(130);

        TableColumn<MenuItem, String> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStock())));
        stockCol.setMaxWidth(80);

        TableColumn<MenuItem, String> ruleCol = new TableColumn<>("Pricing Rule / Detail");
        ruleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPricingRuleSummary()));

        table.getColumns().setAll(List.of(idCol, typeCol, nameCol, catCol, baseCol, finalCol, stockCol, ruleCol));
        refreshAdminTable();

        addBtn.setOnAction(e -> openMenuItemDialog(null));

        editBtn.setOnAction(e -> {
            MenuItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.INFORMATION, "Select a menu item from the table to edit.").showAndWait();
                return;
            }
            openMenuItemDialog(selected);
        });

        deleteBtn.setOnAction(e -> {
            MenuItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.INFORMATION, "Select a menu item from the table to delete.").showAndWait();
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete '" + selected.getName() + "' (" + selected.getId() + ") from the menu?",
                    ButtonType.OK, ButtonType.CANCEL);
            confirm.setHeaderText("Confirm Menu Item Deletion");
            confirm.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    menuService.deleteMenuItem(selected.getId());
                    refreshAdminTable();
                    refreshCategoryControls();
                }
            });
        });

        tableCard.setBody(new VBox(14, toolbar, table));
        return tableCard;
    }

    private void openMenuItemDialog(MenuItem existing) {
        boolean isEdit = (existing != null);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Edit Menu Item — " + existing.getId() : "Add New Menu Item");
        dialog.setHeaderText(isEdit ? "Update menu item pricing, stock, or rule" : "Create a FoodItem, BeverageItem, or ComboMeal");

        ButtonType saveType = new ButtonType(isEdit ? "Save Changes" : "Create Item", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("FOOD", "BEVERAGE", "COMBO"));
        typeBox.setValue(isEdit ? existing.getItemType() : "FOOD");
        typeBox.setDisable(isEdit);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        TextField nameF = new TextField(isEdit ? existing.getName() : "");
        nameF.setPromptText("e.g. Spicy Chicken Burger");

        TextField catF = new TextField(isEdit ? existing.getCategory() : "Burgers");
        catF.setPromptText("e.g. Burgers, Pizza, Beverages, Combos");

        TextField priceF = new TextField(isEdit ? String.valueOf(existing.getBasePrice()) : "");
        priceF.setPromptText("Base price > 0 (e.g. 1250)");

        TextField stockF = new TextField(isEdit ? String.valueOf(existing.getStock()) : "20");
        stockF.setPromptText("Stock >= 0");

        Label extraLbl = new Label();
        extraLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        TextField extraF = new TextField(isEdit ? existing.getExtraDetail() : "Regular");

        Runnable updateExtraPrompt = () -> {
            String t = typeBox.getValue();
            if ("BEVERAGE".equals(t)) {
                extraLbl.setText("Volume in ml (+8% Beverage Tax applied automatically)");
                if (!isEdit) extraF.setText("350");
                extraF.setPromptText("e.g. 350");
            } else if ("COMBO".equals(t)) {
                extraLbl.setText("Combo Discount % (1 - 60)");
                if (!isEdit) extraF.setText("15");
                extraF.setPromptText("e.g. 15");
            } else {
                extraLbl.setText("Dietary / Spice Tag");
                if (!isEdit && (extraF.getText().equals("350") || extraF.getText().equals("15"))) {
                    extraF.setText("Regular");
                }
                extraF.setPromptText("e.g. Regular, Spicy, Vegetarian");
            }
        };
        updateExtraPrompt.run();
        typeBox.setOnAction(e -> updateExtraPrompt.run());

        Label errLbl = new Label();
        errLbl.getStyleClass().addAll(Styles.DANGER, Styles.TEXT_SMALL);
        errLbl.setWrapText(true);

        VBox content = new VBox(10,
                labeled("Item Subclass Type", typeBox),
                labeled("Item Name", nameF),
                labeled("Category", catF),
                new HBox(10, labeled("Base Price (LKR)", priceF), labeled("Stock Quantity", stockF)),
                new VBox(5, extraLbl, extraF),
                errLbl
        );
        content.setPrefWidth(420);
        dialog.getDialogPane().setContent(content);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(saveType);
        okBtn.getStyleClass().add(Styles.ACCENT);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            try {
                double price = parsePrice(priceF.getText());
                int stock = parseStock(stockF.getText());

                if (isEdit) {
                    menuService.updateMenuItem(existing.getId(), nameF.getText(), catF.getText(), price, stock, extraF.getText());
                } else {
                    menuService.addMenuItem(typeBox.getValue(), nameF.getText(), catF.getText(), price, stock, extraF.getText());
                }
                refreshAdminTable();
                refreshCategoryControls();
            } catch (IllegalArgumentException ex) {
                errLbl.setText(ex.getMessage());
                ev.consume();
            }
        });

        dialog.showAndWait();
    }

    private double parsePrice(String raw) {
        try {
            return Double.parseDouble(raw == null ? "" : raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Base price must be a valid number greater than 0.");
        }
    }

    private int parseStock(String raw) {
        try {
            return Integer.parseInt(raw == null ? "" : raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stock must be a valid whole number (0 or higher).");
        }
    }

    private void refreshAdminTable() {
        adminTableData.setAll(menuService.getAllItems());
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
