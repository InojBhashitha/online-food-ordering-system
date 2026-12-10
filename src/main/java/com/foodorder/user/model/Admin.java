package com.foodorder.user.model;

import com.foodorder.user.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * Admin role extending User (Inheritance & Method Overriding).
 */
public class Admin extends User {

    public Admin(String id, String name, String email, String phone, String password, boolean isAlreadyHashed) {
        super(id, name, email, phone, password, isAlreadyHashed);
    }

    public Admin(String id, String name, String email, String phone, String rawPassword) {
        super(id, name, email, phone, rawPassword, false);
    }

    @Override
    public String getRoleName() {
        return "ADMIN";
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
                "MANAGE_ALL_USERS",
                "VIEW_ROLES_AND_PERMISSIONS",
                "MANAGE_MENU_CATALOG",
                "VIEW_ALL_ORDERS",
                "ASSIGN_DELIVERY_RIDERS"
        );
    }

    @Override
    public JPanel getDashboardView() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);

        // 1. Executive Indigo Gradient Hero Banner
        UITheme.GradientBanner hero = new UITheme.GradientBanner(
                new Color(67, 56, 202), new Color(124, 58, 237), 20
        );
        hero.setLayout(new BorderLayout(12, 6));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Admin Command Center — " + getName());
        title.setFont(UITheme.fontBold(22));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Full platform privileges active   •   Manage Users, Menu Catalog, Orders & Rider Fleet");
        sub.setFont(UITheme.fontRegular(13));
        sub.setForeground(new Color(224, 231, 255));

        JPanel heroText = new JPanel(new GridLayout(2, 1, 0, 4));
        heroText.setOpaque(false);
        heroText.add(title);
        heroText.add(sub);
        hero.add(heroText, BorderLayout.CENTER);

        // 2. Platform Module Cards
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(UITheme.createStatCard(
                "USER DIRECTORY", "Full CRUD Active", "Open 'Manage Users' in sidebar",
                UITheme.INDIGO, UITheme.INDIGO_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "FOOD CATALOG", "Menu Oversight", "Pricing, Discounts & Inventory",
                UITheme.PRIMARY, UITheme.PRIMARY_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "DISPATCH & ORDERS", "Fleet Control", "Payments & Zone Assignments",
                UITheme.SUCCESS, UITheme.SUCCESS_SOFT
        ));

        // 3. Architecture & Security Card
        UITheme.CardPanel statusCard = new UITheme.CardPanel();
        statusCard.setLayout(new BorderLayout(0, 12));
        statusCard.setBorder(new EmptyBorder(18, 22, 20, 22));

        JLabel secTitle = new JLabel("System Architecture & Security Overview");
        secTitle.setFont(UITheme.fontBold(15));
        secTitle.setForeground(UITheme.TEXT_PRIMARY);

        JPanel rows = new JPanel(new GridLayout(3, 1, 0, 8));
        rows.setOpaque(false);
        rows.add(createStatusRow("Authentication Engine", "Overloaded Email+Password & Phone+OTP active", "ONLINE", UITheme.SUCCESS, UITheme.SUCCESS_SOFT));
        rows.add(createStatusRow("Password Security", "Private SHA-256 encapsulated hashing enabled", "PROTECTED", UITheme.INDIGO, UITheme.INDIGO_SOFT));
        rows.add(createStatusRow("Role Polymorphism", "Dynamic views & permissions per user subclass", "ACTIVE", UITheme.PRIMARY, UITheme.PRIMARY_SOFT));

        statusCard.add(secTitle, BorderLayout.NORTH);
        statusCard.add(rows, BorderLayout.CENTER);

        JPanel centerBody = new JPanel(new BorderLayout(0, 18));
        centerBody.setOpaque(false);
        centerBody.add(statsGrid, BorderLayout.NORTH);
        centerBody.add(statusCard, BorderLayout.CENTER);

        root.add(hero, BorderLayout.NORTH);
        root.add(centerBody, BorderLayout.CENTER);
        return root;
    }

    private JPanel createStatusRow(String module, String desc, String badgeText, Color accent, Color softBg) {
        UITheme.CardPanel row = new UITheme.CardPanel(12, new Color(248, 250, 252), UITheme.BORDER_COLOR);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel left = new JPanel(new GridLayout(1, 2, 12, 0));
        left.setOpaque(false);
        JLabel modLbl = new JLabel(module);
        modLbl.setFont(UITheme.fontBold(13));
        modLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(UITheme.fontRegular(12));
        descLbl.setForeground(UITheme.TEXT_SECONDARY);

        left.add(modLbl);
        left.add(descLbl);

        UITheme.PillBadge badge = new UITheme.PillBadge(badgeText, softBg, accent);
        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);

        row.add(left, BorderLayout.CENTER);
        row.add(badgeWrap, BorderLayout.EAST);
        return row;
    }
}
