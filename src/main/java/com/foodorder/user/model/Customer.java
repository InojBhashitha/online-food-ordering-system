package com.foodorder.user.model;

import javax.swing.*;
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
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Customer Dashboard"));

        JTextArea info = new JTextArea(
                "Welcome, " + getName() + "!\n\n" +
                "Role: Customer\n" +
                "Default Delivery Address: " + deliveryAddress + "\n\n" +
                "Available Actions:\n" +
                " - Browse Food & Beverage Catalog (Member 2 Module)\n" +
                " - Place Orders & Make Payments (Member 3 Module)\n" +
                " - Track Active Deliveries (Member 4 Module)"
        );
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 13));
        info.setBackground(new Color(245, 250, 255));
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public String getExtraDetail() {
        return deliveryAddress;
    }
}
