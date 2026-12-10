package com.foodorder.user.ui;

import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;

import javax.swing.*;
import java.awt.*;

/**
 * Login & Registration Frame (Java Swing + Event Handling).
 * Supports:
 * 1. Email + Password Login -> calls userService.login(String, String)
 * 2. Phone + OTP Login      -> calls userService.login(String, int) (Overloaded!)
 * 3. User Registration      -> calls userService.registerUser(...) (Create)
 */
public class AuthFrame extends JFrame {
    private final UserService userService;

    public AuthFrame(UserService userService) {
        this.userService = userService;
        setTitle("Online Food Ordering System - User Authentication");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Email Login", createEmailLoginPanel());
        tabbedPane.addTab("Phone + OTP Login", createPhoneOtpLoginPanel());
        tabbedPane.addTab("Register Account", createRegisterPanel());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 15, 8, 15));
        JLabel title = new JLabel("Online Food Ordering & Delivery System");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel subtitle = new JLabel("Demo Accounts: admin@food.com / admin123 | inoj@food.com / pass123 | rider@food.com / rider123");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(Color.DARK_GRAY);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createEmailLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = baseGbc();

        JTextField emailField = new JTextField("inoj@food.com", 20);
        JPasswordField passField = new JPasswordField("pass123", 20);
        JButton loginBtn = new JButton("Login with Email & Password");

        addFormRow(panel, gbc, 0, "Email:", emailField);
        addFormRow(panel, gbc, 1, "Password:", passField);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());
            // Calls overloaded login(String, String)
            User user = userService.login(email, pass);
            if (user != null) {
                openDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createPhoneOtpLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = baseGbc();

        JTextField phoneField = new JTextField("0772222222", 15);
        JButton sendOtpBtn = new JButton("Generate OTP");
        JTextField otpField = new JTextField(10);
        JButton verifyOtpBtn = new JButton("Login with Phone & OTP");

        addFormRow(panel, gbc, 0, "Phone Number:", phoneField);

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(sendOtpBtn, gbc);

        addFormRow(panel, gbc, 2, "4-Digit OTP:", otpField);

        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(verifyOtpBtn, gbc);

        sendOtpBtn.addActionListener(e -> {
            try {
                int otp = userService.generateOtp(phoneField.getText());
                JOptionPane.showMessageDialog(this,
                        "Simulated SMS -> Your OTP code is: " + otp,
                        "OTP Sent", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        verifyOtpBtn.addActionListener(e -> {
            try {
                int otp = Integer.parseInt(otpField.getText().trim());
                // Calls overloaded login(String, int)
                User user = userService.login(phoneField.getText(), otp);
                if (user != null) {
                    openDashboard(user);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid or expired OTP!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric OTP.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        GridBagConstraints gbc = baseGbc();

        String[] roles = {"CUSTOMER", "RIDER", "ADMIN"};
        JComboBox<String> roleBox = new JComboBox<>(roles);
        JTextField nameField = new JTextField(18);
        JTextField emailField = new JTextField(18);
        JTextField phoneField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);
        JLabel extraLabel = new JLabel("Delivery Address:");
        JTextField extraField = new JTextField(18);
        JButton registerBtn = new JButton("Create Account");

        roleBox.addActionListener(e -> {
            String selected = (String) roleBox.getSelectedItem();
            if ("CUSTOMER".equals(selected)) {
                extraLabel.setText("Delivery Address:");
                extraField.setEnabled(true);
            } else if ("RIDER".equals(selected)) {
                extraLabel.setText("Vehicle Number:");
                extraField.setEnabled(true);
            } else {
                extraLabel.setText("Extra Info (N/A):");
                extraField.setText("");
                extraField.setEnabled(false);
            }
        });

        addFormRow(panel, gbc, 0, "Select Role:", roleBox);
        addFormRow(panel, gbc, 1, "Full Name:", nameField);
        addFormRow(panel, gbc, 2, "Email:", emailField);
        addFormRow(panel, gbc, 3, "Phone:", phoneField);
        addFormRow(panel, gbc, 4, "Password:", passField);

        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(extraLabel, gbc);
        gbc.gridx = 1;
        panel.add(extraField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(registerBtn, gbc);

        registerBtn.addActionListener(e -> {
            try {
                String role = (String) roleBox.getSelectedItem();
                User created = userService.registerUser(
                        role,
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        new String(passField.getPassword()),
                        extraField.getText()
                );
                JOptionPane.showMessageDialog(this,
                        "Account registered! Welcome, " + created.getName() + " (" + created.getRoleName() + ")",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                openDashboard(created);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void openDashboard(User user) {
        DashboardFrame dashboard = new DashboardFrame(userService, user);
        dashboard.setVisible(true);
        this.dispose();
    }

    private GridBagConstraints baseGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }
}
