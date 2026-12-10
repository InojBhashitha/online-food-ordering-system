package com.foodorder.user.model;

import com.foodorder.user.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * Customer role extending User (Inheritance & Method Overriding).
 */
public class Customer extends User {
    private String deliveryAddress;

    public Customer(String id, String name, String email, String phone, String password, String deliveryAddress, boolean isAlreadyHashed) {
        super(id, name, email, phone, password, isAlreadyHashed);
        this.deliveryAddress = (deliveryAddress == null || deliveryAddress.isBlank()) ? "Not Specified" : deliveryAddress.trim();
    }

    public Customer(String id, String name, String email, String phone, String rawPassword, String deliveryAddress) {
        this(id, name, email, phone, rawPassword, deliveryAddress, false);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = (deliveryAddress == null || deliveryAddress.isBlank()) ? "Not Specified" : deliveryAddress.trim();
    }

    @Override
    public String getRoleName() {
        return "CUSTOMER";
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
                "BROWSE_MENU",
                "PLACE_ORDER",
                "TRACK_DELIVERY",
                "MANAGE_OWN_PROFILE"
        );
    }

    @Override
    public JPanel getDashboardView() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);

        // 1. Warm Food-App Hero Banner
        UITheme.GradientBanner hero = new UITheme.GradientBanner(
                new Color(249, 115, 22), new Color(225, 29, 72), 20
        );
        hero.setLayout(new BorderLayout(12, 6));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel greeting = new JLabel("Craving something delicious, " + getName() + "?");
        greeting.setFont(UITheme.fontBold(22));
        greeting.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Delivering to: " + deliveryAddress + "   •   Fast 25-min Express Available");
        sub.setFont(UITheme.fontRegular(13));
        sub.setForeground(new Color(255, 237, 213));

        JPanel heroText = new JPanel(new GridLayout(2, 1, 0, 4));
        heroText.setOpaque(false);
        heroText.add(greeting);
        heroText.add(sub);
        hero.add(heroText, BorderLayout.CENTER);

        // 2. Module Integration Cards (3 Columns)
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(UITheme.createStatCard(
                "MENU CATALOG", "Explore Meals", "Meals, Drinks & Combo Deals",
                UITheme.PRIMARY, UITheme.PRIMARY_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "CART & ORDERS", "Quick Checkout", "Card & Cash on Delivery",
                UITheme.INDIGO, UITheme.INDIGO_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "LIVE TRACKING", "Real-Time Rider", "Standard & Express Dispatch",
                UITheme.SUCCESS, UITheme.SUCCESS_SOFT
        ));

        // 3. Popular Food Categories Preview Card
        UITheme.CardPanel categoriesCard = new UITheme.CardPanel();
        categoriesCard.setLayout(new BorderLayout(0, 14));
        categoriesCard.setBorder(new EmptyBorder(18, 22, 20, 22));

        JLabel catTitle = new JLabel("Featured Cuisines & Quick Picks");
        catTitle.setFont(UITheme.fontBold(15));
        catTitle.setForeground(UITheme.TEXT_PRIMARY);

        JPanel chipsGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        chipsGrid.setOpaque(false);
        chipsGrid.add(createCuisineTile("Gourmet Burgers", "From LKR 950", "15% Combo Off", new Color(255, 247, 237), UITheme.PRIMARY));
        chipsGrid.add(createCuisineTile("Woodfired Pizza", "From LKR 1,850", "Hot & Fresh", new Color(254, 242, 242), UITheme.DANGER));
        chipsGrid.add(createCuisineTile("Asian Bowls", "From LKR 1,100", "Chef Special", new Color(236, 253, 245), UITheme.SUCCESS));
        chipsGrid.add(createCuisineTile("Iced Beverages", "From LKR 450", "Chilled Drinks", new Color(238, 242, 255), UITheme.INDIGO));

        categoriesCard.add(catTitle, BorderLayout.NORTH);
        categoriesCard.add(chipsGrid, BorderLayout.CENTER);

        JPanel centerBody = new JPanel(new BorderLayout(0, 18));
        centerBody.setOpaque(false);
        centerBody.add(statsGrid, BorderLayout.NORTH);
        centerBody.add(categoriesCard, BorderLayout.CENTER);

        root.add(hero, BorderLayout.NORTH);
        root.add(centerBody, BorderLayout.CENTER);
        return root;
    }

    private JPanel createCuisineTile(String title, String price, String tag, Color bg, Color accent) {
        UITheme.CardPanel tile = new UITheme.CardPanel(14, bg, UITheme.BORDER_COLOR);
        tile.setLayout(new GridLayout(3, 1, 0, 4));
        tile.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel tagLbl = new JLabel(tag.toUpperCase());
        tagLbl.setFont(UITheme.fontBold(10));
        tagLbl.setForeground(accent);

        JLabel nameLbl = new JLabel(title);
        nameLbl.setFont(UITheme.fontBold(14));
        nameLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel priceLbl = new JLabel(price);
        priceLbl.setFont(UITheme.fontRegular(12));
        priceLbl.setForeground(UITheme.TEXT_SECONDARY);

        tile.add(tagLbl);
        tile.add(nameLbl);
        tile.add(priceLbl);
        return tile;
    }

    @Override
    public String getExtraDetail() {
        return deliveryAddress;
    }
}
