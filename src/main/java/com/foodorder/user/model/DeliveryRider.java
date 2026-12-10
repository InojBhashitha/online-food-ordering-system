package com.foodorder.user.model;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * DeliveryRider role extending User (Inheritance & Method Overriding).
 */
public class DeliveryRider extends User {
    private String vehicleNumber;

    public DeliveryRider(String id, String name, String email, String phone, String password, String vehicleNumber, boolean isAlreadyHashed) {
        super(id, name, email, phone, password, isAlreadyHashed);
        this.vehicleNumber = (vehicleNumber == null || vehicleNumber.isBlank()) ? "Unassigned" : vehicleNumber.trim();
    }

    public DeliveryRider(String id, String name, String email, String phone, String rawPassword, String vehicleNumber) {
        this(id, name, email, phone, rawPassword, vehicleNumber, false);
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = (vehicleNumber == null || vehicleNumber.isBlank()) ? "Unassigned" : vehicleNumber.trim();
    }

    @Override
    public String getRoleName() {
        return "RIDER";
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
    public JPanel getDashboardView() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Delivery Rider Dashboard"));

        JTextArea info = new JTextArea(
                "Rider: " + getName() + "\n\n" +
                "Role: Delivery Rider\n" +
                "Registered Vehicle: " + vehicleNumber + "\n\n" +
                "Rider Tasks:\n" +
                " - View Assigned Orders\n" +
                " - Mark Orders as Picked Up / Delivered (Member 4 Module)"
        );
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 13));
        info.setBackground(new Color(242, 255, 245));
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public String getExtraDetail() {
        return vehicleNumber;
    }
}
