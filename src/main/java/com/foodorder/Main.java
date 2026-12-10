package com.foodorder;

import com.foodorder.user.service.UserService;
import com.foodorder.user.ui.AuthFrame;

import javax.swing.*;

/**
 * Main Entry Point for the Online Food Ordering and Delivery System.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            UserService userService = new UserService();
            AuthFrame authFrame = new AuthFrame(userService);
            authFrame.setVisible(true);
        });
    }
}
