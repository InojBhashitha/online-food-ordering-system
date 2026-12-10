package com.foodorder;

import com.foodorder.user.service.UserService;
import com.foodorder.user.ui.AuthFrame;

import javax.swing.*;

/**
 * Main Entry Point for QuickBite — Online Food Ordering and Delivery System.
 */
public class Main {
    public static void main(String[] args) {
        // Enable crisp LCD font anti-aliasing across Linux, Windows, and macOS
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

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
