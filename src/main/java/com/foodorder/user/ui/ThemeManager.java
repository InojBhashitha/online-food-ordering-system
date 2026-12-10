package com.foodorder.user.ui;

import atlantafx.base.theme.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages AtlantaFX themes across the application.
 */
public final class ThemeManager {
    private static final Map<String, Theme> THEMES = new LinkedHashMap<>();
    private static String currentThemeName = "Primer Light";

    static {
        THEMES.put("Primer Light", new PrimerLight());
        THEMES.put("Primer Dark", new PrimerDark());
        THEMES.put("Cupertino Light", new CupertinoLight());
        THEMES.put("Cupertino Dark", new CupertinoDark());
        THEMES.put("Nord Light", new NordLight());
        THEMES.put("Nord Dark", new NordDark());
        THEMES.put("Dracula", new Dracula());
    }

    private ThemeManager() {
    }

    public static void applyDefaultTheme() {
        applyTheme(currentThemeName);
    }

    public static void applyTheme(String name) {
        Theme theme = THEMES.get(name);
        if (theme != null) {
            currentThemeName = name;
            Application.setUserAgentStylesheet(theme.getUserAgentStylesheet());
        }
    }

    public static ComboBox<String> createThemeSelector() {
        ComboBox<String> box = new ComboBox<>(FXCollections.observableArrayList(THEMES.keySet()));
        box.setValue(currentThemeName);
        box.setOnAction(e -> applyTheme(box.getValue()));
        return box;
    }
}
