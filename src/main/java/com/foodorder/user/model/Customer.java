package com.foodorder.user.model;

import java.util.Arrays;
import java.util.List;

/**
 * Pure Domain Model: Customer role extending User.
 * Demonstrates Inheritance & Method Overriding without coupling to UI code.
 */
public class Customer extends User {
    private String deliveryAddress;

    public Customer(String id, String name, String email, String phone, String password, String deliveryAddress, boolean isAlreadyHashed) {
        super(id, name, email, phone, password, isAlreadyHashed);
        setDeliveryAddress(deliveryAddress);
    }

    public Customer(String id, String name, String email, String phone, String rawPassword, String deliveryAddress) {
        this(id, name, email, phone, rawPassword, deliveryAddress, false);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = (deliveryAddress == null || deliveryAddress.isBlank())
                ? "Not Specified"
                : deliveryAddress.trim();
    }

    @Override
    public String getRoleName() {
        return "CUSTOMER";
    }

    @Override
    public String getDashboardView() {
        return "CUSTOMER_DASHBOARD";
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
    public String getExtraDetail() {
        return deliveryAddress;
    }
}
