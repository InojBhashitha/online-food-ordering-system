package com.foodorder.user.ui;

import com.foodorder.user.model.Admin;
import com.foodorder.user.model.Customer;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Main Authenticated Dashboard Window.
 * Demonstrates Runtime Polymorphism:
 * - Calls currentUser.getDashboardView() and currentUser.getPermissions() dynamically based on role.
 * Demonstrates CRUD:
 * - Read Role & Permissions
 * - Update Own Profile & Password
 * - Delete Own Account (or Admin managing/deleting any user)
 */
public class DashboardFrame extends JFrame {
    private final UserService userService;
    private final User currentUser;
    private DefaultTableModel userTableModel;

    public DashboardFrame(UserService userService, User currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;

        setTitle("Food Ordering System - " + currentUser.getRoleName() + " Portal (" + currentUser.getName() + ")");
        setSize(680, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel userBadge = new JLabel("Logged in as: " + currentUser.getName() + "  [" + currentUser.getRoleName() + "]");
        userBadge.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        topBar.add(userBadge, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        // Polymorphic call: renders Customer, Admin, or Rider dashboard automatically!
        tabs.addTab("Dashboard", currentUser.getDashboardView());
        tabs.addTab("Role & Permissions", createRolePermissionsPanel());
        tabs.addTab("My Profile (Update / Delete)", createProfilePanel());

        if (currentUser instanceof Admin) {
            tabs.addTab("All Users (Admin CRUD)", createAdminUsersPanel());
        }

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createRolePermissionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel roleHeader = new JLabel("Assigned Role: " + currentUser.getRoleName());
        roleHeader.setFont(new Font("SansSerif", Font.BOLD, 14));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        // Polymorphic call: fetches permissions specific to Customer, Admin, or DeliveryRider
        for (String perm : currentUser.getPermissions()) {
            listModel.addElement("✔  " + perm);
        }

        JList<String> permList = new JList<>(listModel);
        permList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        permList.setBorder(BorderFactory.createTitledBorder("Active Permissions (Overridden getPermissions())"));

        panel.add(roleHeader, BorderLayout.NORTH);
        panel.add(new JScrollPane(permList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(currentUser.getId(), 18);
        idField.setEditable(false);
        JTextField nameField = new JTextField(currentUser.getName(), 18);
        JTextField emailField = new JTextField(currentUser.getEmail(), 18);
        JTextField phoneField = new JTextField(currentUser.getPhone(), 18);
        JPasswordField newPassField = new JPasswordField(18);
        JTextField extraField = new JTextField(currentUser.getExtraDetail(), 18);

        String extraLabelText = "Extra Detail:";
        if (currentUser instanceof Customer) {
            extraLabelText = "Delivery Address:";
        } else if (currentUser instanceof DeliveryRider) {
            extraLabelText = "Vehicle Number:";
        } else {
            extraField.setEnabled(false);
        }

        addRow(panel, gbc, 0, "User ID:", idField);
        addRow(panel, gbc, 1, "Full Name:", nameField);
        addRow(panel, gbc, 2, "Email:", emailField);
        addRow(panel, gbc, 3, "Phone:", phoneField);
        addRow(panel, gbc, 4, "New Password (optional):", newPassField);
        addRow(panel, gbc, 5, extraLabelText, extraField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton updateBtn = new JButton("Save Profile Updates");
        JButton deleteBtn = new JButton("Delete My Account");
        deleteBtn.setForeground(new Color(180, 0, 0));
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(btnPanel, gbc);

        updateBtn.addActionListener(e -> {
            try {
                userService.updateProfile(
                        currentUser.getId(),
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        new String(newPassField.getPassword()),
                        extraField.getText()
                );
                newPassField.setText("");
                if (userTableModel != null) {
                    refreshUserTable();
                }
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Updated", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete your account?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                userService.deleteUser(currentUser.getId());
                JOptionPane.showMessageDialog(this, "Your account has been deleted.");
                logout();
            }
        });

        return panel;
    }

    private JPanel createAdminUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"ID", "Role", "Name", "Email", "Phone", "Address / Vehicle"};
        userTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        refreshUserTable();

        JTable table = new JTable(userTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton deleteSelectedBtn = new JButton("Delete Selected User");
        JButton refreshBtn = new JButton("Refresh List");

        deleteSelectedBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a user from the table first.");
                return;
            }
            String targetId = (String) userTableModel.getValueAt(row, 0);
            if (targetId.equals(currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "Use 'My Profile' tab if you want to delete your own account.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete user " + targetId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                userService.deleteUser(targetId);
                refreshUserTable();
            }
        });

        refreshBtn.addActionListener(e -> refreshUserTable());

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.add(refreshBtn);
        bottomBar.add(deleteSelectedBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshUserTable() {
        userTableModel.setRowCount(0);
        for (User u : userService.getAllUsers()) {
            userTableModel.addRow(new Object[]{
                    u.getId(), u.getRoleName(), u.getName(), u.getEmail(), u.getPhone(), u.getExtraDetail()
            });
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void logout() {
        new AuthFrame(userService).setVisible(true);
        this.dispose();
    }
}
