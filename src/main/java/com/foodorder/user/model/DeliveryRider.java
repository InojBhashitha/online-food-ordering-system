package com.foodorder.user.model;

import java.util.Arrays;
import java.util.List;

/**
 * Pure Domain Model: DeliveryRider role extending User.
 * Demonstrates Inheritance & Method Overriding without coupling to UI code.
 */
public class DeliveryRider extends User {
    private String vehicleNumber;
    private boolean available = true;

    public DeliveryRider(String id, String name, String email, String phone, String password, String vehicleNumber, boolean isAlreadyHashed) {
        super(id, name, email, phone, password, isAlreadyHashed);
        setVehicleNumber(vehicleNumber);
    }

    public DeliveryRider(String id, String name, String email, String phone, String rawPassword, String vehicleNumber) {
        this(id, name, email, phone, rawPassword, vehicleNumber, false);
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = (vehicleNumber == null || vehicleNumber.isBlank())
                ? "Unassigned"
                : vehicleNumber.trim();
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String getRoleName() {
        return "RIDER";
    }

    @Override
    public String getDashboardView() {
        return "RIDER_DASHBOARD";
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
                "VIEW_ASSIGNED_DELIVERIES",
                "UPDATE_DELIVERY_STATUS",
                "MANAGE_OWN_PROFILE"
        );
    }

    @Override
    public String getExtraDetail() {
        return vehicleNumber;
    }
}
