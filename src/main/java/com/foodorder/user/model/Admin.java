package com.foodorder.user.model;

import java.util.Arrays;
import java.util.List;

/**
 * Pure Domain Model: Admin role extending User.
 * Demonstrates Inheritance & Method Overriding without coupling to UI code.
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
    public String getDashboardView() {
        return "ADMIN_DASHBOARD";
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
}
