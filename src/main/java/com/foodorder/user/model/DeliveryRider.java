package com.foodorder.user.model;

import com.foodorder.user.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/**
 * DeliveryRider role extending User (Inheritance & Method Overriding).
 */
public class DeliveryRider extends User {
    private String vehicleNumber;
    private boolean availableForShift = true;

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
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);

        // 1. Emerald Rider Dispatch Hero Banner with Interactive Shift Toggle
        UITheme.GradientBanner hero = new UITheme.GradientBanner(
                new Color(5, 150, 105), new Color(13, 148, 136), 20
        );
        hero.setLayout(new BorderLayout(16, 6));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Rider Dispatch Hub — " + getName());
        title.setFont(UITheme.fontBold(22));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Registered Vehicle: " + vehicleNumber + "   •   Status: Ready for Pickups");
        sub.setFont(UITheme.fontRegular(13));
        sub.setForeground(new Color(209, 250, 229));

        JPanel heroText = new JPanel(new GridLayout(2, 1, 0, 4));
        heroText.setOpaque(false);
        heroText.add(title);
        heroText.add(sub);

        UITheme.ModernButton shiftToggleBtn = new UITheme.ModernButton(
                "SHIFT: ONLINE", Color.WHITE, new Color(241, 245, 249), new Color(5, 150, 105), 14
        );
        shiftToggleBtn.addActionListener(e -> {
            availableForShift = !availableForShift;
            if (availableForShift) {
                shiftToggleBtn.setText("SHIFT: ONLINE");
                shiftToggleBtn.setPalette(Color.WHITE, new Color(241, 245, 249), new Color(5, 150, 105));
                sub.setText("Registered Vehicle: " + vehicleNumber + "   •   Status: Ready for Pickups");
            } else {
                shiftToggleBtn.setText("SHIFT: OFFLINE");
                shiftToggleBtn.setPalette(new Color(30, 41, 59), new Color(51, 65, 85), Color.WHITE);
                sub.setText("Registered Vehicle: " + vehicleNumber + "   •   Status: Currently Off-Duty");
            }
        });

        JPanel btnWrap = new JPanel(new GridBagLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(shiftToggleBtn);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(btnWrap, BorderLayout.EAST);

        // 2. Rider Stats Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(UITheme.createStatCard(
                "VEHICLE PLATE", vehicleNumber, "Verified Delivery Fleet",
                UITheme.SUCCESS, UITheme.SUCCESS_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "ACTIVE QUEUE", "Awaiting Dispatch", "Real-time Delivery Dispatch Queue",
                UITheme.PRIMARY, UITheme.PRIMARY_SOFT
        ));
        statsGrid.add(UITheme.createStatCard(
                "STATUS WORKFLOW", "Pick Up -> Deliver", "Protected transition locks active",
                UITheme.INDIGO, UITheme.INDIGO_SOFT
        ));

        // 3. Delivery Workflow Steps Card
        UITheme.CardPanel workflowCard = new UITheme.CardPanel();
        workflowCard.setLayout(new BorderLayout(0, 12));
        workflowCard.setBorder(new EmptyBorder(18, 22, 20, 22));

        JLabel wfTitle = new JLabel("Standard Rider Delivery Workflow");
        wfTitle.setFont(UITheme.fontBold(15));
        wfTitle.setForeground(UITheme.TEXT_PRIMARY);

        JPanel steps = new JPanel(new GridLayout(1, 3, 14, 0));
        steps.setOpaque(false);
        steps.add(createStepTile("STEP 01", "Order Assigned", "Receive pickup & zone details"));
        steps.add(createStepTile("STEP 02", "Mark Picked Up", "Collect meal package at kitchen"));
        steps.add(createStepTile("STEP 03", "Complete Delivery", "Hand over meal & confirm drop-off"));

        workflowCard.add(wfTitle, BorderLayout.NORTH);
        workflowCard.add(steps, BorderLayout.CENTER);

        JPanel centerBody = new JPanel(new BorderLayout(0, 18));
        centerBody.setOpaque(false);
        centerBody.add(statsGrid, BorderLayout.NORTH);
        centerBody.add(workflowCard, BorderLayout.CENTER);

        root.add(hero, BorderLayout.NORTH);
        root.add(centerBody, BorderLayout.CENTER);
        return root;
    }

    private JPanel createStepTile(String stepNo, String heading, String detail) {
        UITheme.CardPanel card = new UITheme.CardPanel(14, new Color(248, 250, 252), UITheme.BORDER_COLOR);
        card.setLayout(new GridLayout(3, 1, 0, 4));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel num = new JLabel(stepNo);
        num.setFont(UITheme.fontBold(11));
        num.setForeground(UITheme.SUCCESS);

        JLabel head = new JLabel(heading);
        head.setFont(UITheme.fontBold(14));
        head.setForeground(UITheme.TEXT_PRIMARY);

        JLabel det = new JLabel(detail);
        det.setFont(UITheme.fontRegular(12));
        det.setForeground(UITheme.TEXT_SECONDARY);

        card.add(num);
        card.add(head);
        card.add(det);
        return card;
    }

    @Override
    public String getExtraDetail() {
        return vehicleNumber;
    }
}
