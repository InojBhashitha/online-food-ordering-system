package com.foodorder.user.ui;

import com.foodorder.menu.model.MenuItem;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Separated UI Helper for loading, caching, and clipping bundled food & brand imagery.
 * Keeps domain models (User, MenuItem, Order, DeliveryAssignment) 100% free of UI/image code.
 */
public final class ImageAssets {
    public static final String HERO_BANNER = "/images/hero_banner.png";
    public static final String BURGER = "/images/burger.png";
    public static final String BURGER_ALT = "/images/burger_alt.png";
    public static final String PIZZA = "/images/pizza.png";
    public static final String ASIAN_BOWL = "/images/asian_bowl.png";
    public static final String ASIAN_ALT = "/images/asian_alt.png";
    public static final String BEVERAGE = "/images/beverage.png";
    public static final String DRINK_ALT = "/images/drink_alt.png";
    public static final String COMBO_MEAL = "/images/combo_meal.png";
    public static final String DELIVERY_RIDER = "/images/delivery_rider.png";

    private static final Map<String, Image> CACHE = new HashMap<>();

    private ImageAssets() {
    }

    public static Image load(String resourcePath) {
        return CACHE.computeIfAbsent(resourcePath, path -> {
            InputStream stream = ImageAssets.class.getResourceAsStream(path);
            if (stream == null) {
                return null;
            }
            return new Image(stream);
        });
    }

    /**
     * Creates a crisp rounded-corner JavaFX image node of exact dimensions.
     */
    public static Node createRoundedBanner(String resourcePath, double width, double height, double radius) {
        Image img = load(resourcePath);
        StackPane container = new StackPane();
        container.setPrefSize(width, height);
        container.setMinSize(width, height);
        container.setMaxSize(width, height);
        container.setAlignment(Pos.CENTER);

        if (img != null && !img.isError()) {
            ImageView view = new ImageView(img);
            view.setFitWidth(width);
            view.setFitHeight(height);
            view.setPreserveRatio(false);
            view.setSmooth(true);
            container.getChildren().add(view);
        } else {
            container.setStyle("-fx-background-color: -color-bg-subtle;");
        }

        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        container.setClip(clip);
        return container;
    }

    /**
     * Resolves the best matching photography asset for a MenuItem without polluting domain models.
     */
    public static String pathForMenuItem(MenuItem item) {
        if (item == null) {
            return BURGER;
        }
        String haystack = (item.getCategory() + " " + item.getName()).toLowerCase();
        String type = item.getItemType() == null ? "" : item.getItemType().toUpperCase();

        if ("COMBO".equals(type)) {
            return haystack.contains("family") || haystack.contains("pizza") ? HERO_BANNER : COMBO_MEAL;
        }
        if ("BEVERAGE".equals(type)) {
            return haystack.contains("latte") || haystack.contains("cola") || haystack.contains("coffee")
                    ? DRINK_ALT : BEVERAGE;
        }
        if (haystack.contains("pizza")) {
            return PIZZA;
        }
        if (haystack.contains("noodle") || haystack.contains("ramen")) {
            return ASIAN_ALT;
        }
        if (haystack.contains("asian") || haystack.contains("kottu")
                || haystack.contains("bowl") || haystack.contains("rice")) {
            return ASIAN_BOWL;
        }
        if (haystack.contains("combo") || haystack.contains("bundle") || haystack.contains("feast")) {
            return COMBO_MEAL;
        }
        if (haystack.contains("drink") || haystack.contains("beverage")
                || haystack.contains("mojito") || haystack.contains("juice")) {
            return BEVERAGE;
        }
        if (haystack.contains("smash") || haystack.contains("double")) {
            return BURGER_ALT;
        }
        return BURGER;
    }
}
