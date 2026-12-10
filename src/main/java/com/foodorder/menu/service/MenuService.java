package com.foodorder.menu.service;

import com.foodorder.menu.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pure Business Logic & Persistence Service for Menu & Food Catalog.
 * Contains ZERO UI code.
 *
 * Demonstrates:
 * - Polymorphism via Method Overloading: searchMenu(name) vs searchMenu(category, maxPrice)
 * - Encapsulation of catalog collection & CSV persistence
 * - Full Menu CRUD (Create, Read, Update, Delete) + Category Filtering
 */
public class MenuService {
    private static final String DATA_FILE = "data/menu.csv";
    private final List<MenuItem> menuItems = new ArrayList<>();
    private final Random random = new Random();

    public MenuService() {
        loadMenu();
        if (menuItems.isEmpty()) {
            seedDefaultMenu();
        }
    }

    private void seedDefaultMenu() {
        menuItems.add(new FoodItem("M101", "Crispy Chicken Burger", "Burgers", 950.00, 25, "Spicy"));
        menuItems.add(new FoodItem("M102", "Double Cheese Smash Burger", "Burgers", 1350.00, 18, "Regular"));
        menuItems.add(new FoodItem("M103", "Margherita Woodfired Pizza", "Pizza", 1850.00, 12, "Vegetarian"));
        menuItems.add(new FoodItem("M104", "Tandoori Chicken Pizza", "Pizza", 2250.00, 10, "Spicy"));
        menuItems.add(new FoodItem("M105", "Chicken Kottu Bowl", "Asian", 1100.00, 30, "Chef Special"));
        menuItems.add(new BeverageItem("M106", "Iced Caramel Latte", "Beverages", 650.00, 40, 350));
        menuItems.add(new BeverageItem("M107", "Fresh Lime & Mint Mojito", "Beverages", 480.00, 35, 400));
        menuItems.add(new ComboMeal("M108", "Burger + Fries + Cola Feast", "Combos", 1800.00, 15, 15.0));
        menuItems.add(new ComboMeal("M109", "Family Pizza & Drinks Bundle", "Combos", 4200.00, 8, 20.0));
        saveMenu();
    }

    // --- Method Overloading (Compile-time Polymorphism) ---

    /**
     * Overloaded Search 1: Search menu items by name keyword.
     */
    public List<MenuItem> searchMenu(String name) {
        if (name == null || name.isBlank()) {
            return getAllItems();
        }
        String keyword = name.trim().toLowerCase();
        return menuItems.stream()
                .filter(item -> item.getName().toLowerCase().contains(keyword))
                .collect(Collectors.toList());
    }

    /**
     * Overloaded Search 2: Search menu items by category AND maximum final price.
     */
    public List<MenuItem> searchMenu(String category, double maxPrice) {
        if (maxPrice <= 0) {
            throw new IllegalArgumentException("Maximum price filter must be greater than 0.");
        }
        boolean allCategories = (category == null || category.isBlank() || "ALL".equalsIgnoreCase(category.trim()));
        return menuItems.stream()
                .filter(item -> allCategories || item.getCategory().equalsIgnoreCase(category.trim()))
                .filter(item -> item.calculateFinalPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    // --- Category Filtering Helpers ---

    public List<String> getCategories() {
        Set<String> set = new LinkedHashSet<>();
        set.add("ALL");
        for (MenuItem item : menuItems) {
            set.add(item.getCategory());
        }
        return new ArrayList<>(set);
    }

    public List<MenuItem> filterByCategory(String category) {
        if (category == null || category.isBlank() || "ALL".equalsIgnoreCase(category.trim())) {
            return getAllItems();
        }
        return menuItems.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category.trim()))
                .collect(Collectors.toList());
    }

    // --- Full CRUD Operations ---

    /**
     * CREATE: Add a new FoodItem, BeverageItem, or ComboMeal.
     */
    public MenuItem addMenuItem(String type, String name, String category, double basePrice, int stock, String extraDetail) {
        String id = nextUniqueId();
        MenuItem newItem = instantiateItem(id, type, name, category, basePrice, stock, extraDetail);
        menuItems.add(newItem);
        saveMenu();
        return newItem;
    }

    /**
     * READ: Return an unmodifiable list of all catalog items.
     */
    public List<MenuItem> getAllItems() {
        return Collections.unmodifiableList(menuItems);
    }

    /**
     * READ: Find a menu item by ID.
     */
    public MenuItem findById(String id) {
        for (MenuItem item : menuItems) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    /**
     * UPDATE: Update an existing menu item's attributes (and subclass-specific rule).
     */
    public void updateMenuItem(String id, String name, String category, double basePrice, int stock, String extraDetail) {
        MenuItem item = findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + id);
        }

        item.setName(name);
        item.setCategory(category);
        item.setBasePrice(basePrice);
        item.setStock(stock);

        if (item instanceof FoodItem food) {
            food.setDietaryTag(extraDetail);
        } else if (item instanceof BeverageItem beverage) {
            beverage.setVolumeMl(parsePositiveInt(extraDetail, "Volume (ml) must be a valid positive integer."));
        } else if (item instanceof ComboMeal combo) {
            combo.setDiscountPercent(parsePositiveDouble(extraDetail, "Discount % must be a valid number (1-60)."));
        }

        saveMenu();
    }

    /**
     * Adjusts stock when an order is placed (negative delta) or cancelled (positive delta).
     */
    public void adjustStock(String id, int delta) {
        MenuItem item = findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Menu item not found: " + id);
        }
        int updatedStock = item.getStock() + delta;
        if (updatedStock < 0) {
            throw new IllegalArgumentException("Insufficient stock for '" + item.getName()
                    + "' (Available: " + item.getStock() + ").");
        }
        item.setStock(updatedStock);
        saveMenu();
    }

    /**
     * DELETE: Remove a menu item by ID.
     */
    public boolean deleteMenuItem(String id) {
        boolean removed = menuItems.removeIf(item -> item.getId().equals(id));
        if (removed) {
            saveMenu();
        }
        return removed;
    }

    // --- Internal Factory & Parsing Helpers ---

    private String nextUniqueId() {
        String id;
        do {
            id = "M" + (100 + menuItems.size() + random.nextInt(900));
        } while (findById(id) != null);
        return id;
    }

    private MenuItem instantiateItem(String id, String type, String name, String category,
                                     double basePrice, int stock, String extraDetail) {
        String normalizedType = (type == null) ? "FOOD" : type.trim().toUpperCase();
        return switch (normalizedType) {
            case "BEVERAGE" -> new BeverageItem(
                    id, name, category, basePrice, stock,
                    parsePositiveInt(extraDetail, "Volume (ml) must be a valid positive integer (e.g. 350).")
            );
            case "COMBO" -> new ComboMeal(
                    id, name, category, basePrice, stock,
                    parsePositiveDouble(extraDetail, "Combo discount % must be a valid number (e.g. 15).")
            );
            case "FOOD" -> new FoodItem(id, name, category, basePrice, stock, extraDetail);
            default -> new FoodItem(id, name, category, basePrice, stock, extraDetail);
        };
    }

    private int parsePositiveInt(String val, String errMsg) {
        try {
            int parsed = Integer.parseInt(val == null ? "" : val.trim());
            if (parsed <= 0) throw new IllegalArgumentException(errMsg);
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private double parsePositiveDouble(String val, String errMsg) {
        try {
            double parsed = Double.parseDouble(val == null ? "" : val.trim());
            if (parsed <= 0) throw new IllegalArgumentException(errMsg);
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    // --- CSV File Persistence ---

    private void loadMenu() {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue;

                String id = parts[0];
                String type = parts[1];
                String name = parts[2];
                String category = parts[3];
                double basePrice = Double.parseDouble(parts[4]);
                int stock = Integer.parseInt(parts[5]);
                String extra = parts[6];

                menuItems.add(instantiateItem(id, type, name, category, basePrice, stock, extra));
            }
        } catch (Exception e) {
            System.err.println("Failed to load menu catalog: " + e.getMessage());
        }
    }

    private void saveMenu() {
        Path path = Paths.get(DATA_FILE);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                writer.write("# id|type|name|category|basePrice|stock|extraDetail");
                writer.newLine();
                for (MenuItem item : menuItems) {
                    String safeName = item.getName().replace("|", " ");
                    String safeCat = item.getCategory().replace("|", " ");
                    String safeExtra = item.getExtraDetail().replace("|", " ");
                    writer.write(String.join("|",
                            item.getId(),
                            item.getItemType(),
                            safeName,
                            safeCat,
                            String.format(Locale.US, "%.2f", item.getBasePrice()),
                            String.valueOf(item.getStock()),
                            safeExtra
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save menu catalog: " + e.getMessage());
        }
    }
}
