package com.foodorder.user.model;

import javax.swing.*;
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
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Admin Control Center"));

        JTextArea info = new JTextArea(
                "Administrator: " + getName() + "\n\n" +
                "Role: System Admin\n" +
                "Access Level: Full System Access\n\n" +
                "Admin Capabilities:\n" +
                " - Use the 'All Users (Admin CRUD)' tab to view, create, or delete users.\n" +
                " - Manage Food Menu Items (Member 2 Module)\n" +
                " - Oversee Orders & Payments (Member 3 Module)\n" +
                " - Dispatch Delivery Riders (Member 4 Module)"
        );
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 13));
        info.setBackground(new Color(255, 248, 240));
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        return panel;
    }
}
