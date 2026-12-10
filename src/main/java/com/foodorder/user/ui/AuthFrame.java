package com.foodorder.user.ui;

import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern Split-Screen Authentication & Registration Window.
 * Demonstrates:
 * - Overloaded login(String email, String password)
 * - Overloaded login(String phone, int otp)
 * - User Registration CRUD (Create)
 */
public class AuthFrame extends JFrame {
    private final UserService userService;
    private final CardLayout formCards = new CardLayout();
    private final JPanel formContainer = new JPanel(formCards);

    private UITheme.ModernButton tabEmailBtn;
    private UITheme.ModernButton tabOtpBtn;
    private UITheme.ModernButton tabRegisterBtn;

    private UITheme.ModernTextField loginEmailField;
    private UITheme.ModernPasswordField loginPassField;
    private String selectedRegisterRole = "CUSTOMER";

    public AuthFrame(UserService userService) {
        this.userService = userService;
        setTitle("QuickBite — Online Food Ordering & Delivery");
        setSize(950, 640);
        setMinimumSize(new Dimension(880, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainSplit = new JPanel(new BorderLayout());
        mainSplit.setBackground(UITheme.CARD_BG);
        mainSplit.add(createHeroBrandPanel(), BorderLayout.WEST);
        mainSplit.add(createRightFormArea(), BorderLayout.CENTER);

        setContentPane(mainSplit);
    }

    // --- Left Split: Dark Food-Delivery Brand Hero + 1-Click Demo Logins ---
    private JPanel createHeroBrandPanel() {
        JPanel hero = new JPanel(new BorderLayout(0, 24)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableSmoothRendering(g2);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, UITheme.DARK_BG, w, h, new Color(30, 27, 75));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Warm coral ambient glow circles
                g2.setColor(new Color(249, 115, 22, 38));
                g2.fillOval(-60, -50, 240, 240);
                g2.setColor(new Color(99, 102, 241, 35));
                g2.fillOval(w - 150, h / 2 - 60, 220, 220);
                g2.dispose();
            }
        };
        hero.setPreferredSize(new Dimension(360, 0));
        hero.setBorder(new EmptyBorder(38, 32, 32, 32));

        // Brand Logo + Headline
        JPanel topBrand = new JPanel();
        topBrand.setOpaque(false);
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        JLabel logoBadge = new JLabel("QB", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableSmoothRendering(g2);
                g2.setColor(UITheme.PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoBadge.setPreferredSize(new Dimension(42, 42));
        logoBadge.setFont(UITheme.fontBold(17));
        logoBadge.setForeground(Color.WHITE);

        JLabel brandName = new JLabel("  QuickBite");
        brandName.setFont(UITheme.fontBold(24));
        brandName.setForeground(Color.WHITE);
        logoRow.add(logoBadge);
        logoRow.add(brandName);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headline = new JLabel("<html>Hot meals, fast riders,<br>seamless ordering.</html>");
        headline.setFont(UITheme.fontBold(22));
        headline.setForeground(UITheme.TEXT_ON_DARK);
        headline.setBorder(new EmptyBorder(24, 0, 10, 0));
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtext = new JLabel("<html>Standalone Java OOP Food Platform<br>with role dashboards, OTP login,<br>and SHA-256 password security.</html>");
        subtext.setFont(UITheme.fontRegular(13));
        subtext.setForeground(new Color(148, 163, 184));
        subtext.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pillRow.setOpaque(false);
        pillRow.setBorder(new EmptyBorder(16, -6, 0, 0));
        pillRow.add(new UITheme.PillBadge("Polymorphism", new Color(255, 255, 255, 22), new Color(253, 186, 116)));
        pillRow.add(new UITheme.PillBadge("Overloading", new Color(255, 255, 255, 22), new Color(165, 180, 252)));
        pillRow.add(new UITheme.PillBadge("SHA-256", new Color(255, 255, 255, 22), new Color(110, 231, 183)));
        pillRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBrand.add(logoRow);
        topBrand.add(headline);
        topBrand.add(subtext);
        topBrand.add(pillRow);

        // Bottom 1-Click Quick Demo Sign-In Panel
        UITheme.CardPanel demoBox = new UITheme.CardPanel(16, new Color(30, 41, 59, 210), new Color(51, 65, 85));
        demoBox.setLayout(new BorderLayout(0, 10));
        demoBox.setBorder(new EmptyBorder(14, 16, 16, 16));

        JLabel demoTitle = new JLabel("1-CLICK DEMO LOGIN (VIVA QUICK TEST)");
        demoTitle.setFont(UITheme.fontBold(10));
        demoTitle.setForeground(new Color(148, 163, 184));

        JPanel demoBtns = new JPanel(new GridLayout(3, 1, 0, 7));
        demoBtns.setOpaque(false);
        demoBtns.add(createDemoButton("Customer  •  inoj@food.com", "inoj@food.com", "pass123", UITheme.PRIMARY));
        demoBtns.add(createDemoButton("Admin  •  admin@food.com", "admin@food.com", "admin123", UITheme.INDIGO));
        demoBtns.add(createDemoButton("Rider  •  rider@food.com", "rider@food.com", "rider123", UITheme.SUCCESS));

        demoBox.add(demoTitle, BorderLayout.NORTH);
        demoBox.add(demoBtns, BorderLayout.CENTER);

        hero.add(topBrand, BorderLayout.NORTH);
        hero.add(demoBox, BorderLayout.SOUTH);
        return hero;
    }

    private UITheme.ModernButton createDemoButton(String label, String email, String pass, Color dotColor) {
        UITheme.ModernButton btn = new UITheme.ModernButton(
                "   " + label, UITheme.DARK_BG, UITheme.DARK_HOVER, Color.WHITE, 10
        ) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableSmoothRendering(g2);
                g2.setColor(dotColor);
                g2.fillOval(12, (getHeight() - 8) / 2, 8, 8);
                g2.dispose();
            }
        };
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(UITheme.fontRegular(12));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBorder(new EmptyBorder(8, 22, 8, 12));
        btn.addActionListener(e -> {
            User user = userService.login(email, pass);
            if (user != null) {
                openDashboard(user);
            } else {
                switchTab("EMAIL");
                loginEmailField.setText(email);
                loginPassField.setText(pass);
            }
        });
        return btn;
    }

    // --- Right Split: Segmented Pill Switcher + Active Form Card ---
    private JPanel createRightFormArea() {
        JPanel right = new JPanel(new BorderLayout(0, 18));
        right.setBackground(UITheme.BG_CANVAS);
        right.setBorder(new EmptyBorder(28, 42, 28, 42));

        // Segmented Pill Switcher Bar
        UITheme.CardPanel pillBar = new UITheme.CardPanel(14, new Color(226, 232, 240), null);
        pillBar.setLayout(new GridLayout(1, 3, 6, 0));
        pillBar.setBorder(new EmptyBorder(5, 5, 5, 5));

        tabEmailBtn = new UITheme.ModernButton("Email Login", UITheme.PRIMARY, UITheme.PRIMARY_HOVER, Color.WHITE, 10);
        tabOtpBtn = new UITheme.ModernButton("Phone + OTP", new Color(226, 232, 240), new Color(203, 213, 225), UITheme.TEXT_SECONDARY, 10);
        tabRegisterBtn = new UITheme.ModernButton("Create Account", new Color(226, 232, 240), new Color(203, 213, 225), UITheme.TEXT_SECONDARY, 10);

        tabEmailBtn.addActionListener(e -> switchTab("EMAIL"));
        tabOtpBtn.addActionListener(e -> switchTab("OTP"));
        tabRegisterBtn.addActionListener(e -> switchTab("REGISTER"));

        pillBar.add(tabEmailBtn);
        pillBar.add(tabOtpBtn);
        pillBar.add(tabRegisterBtn);

        // Card Views
        formContainer.setOpaque(false);
        formContainer.add(createEmailLoginCard(), "EMAIL");
        formContainer.add(createOtpLoginCard(), "OTP");
        formContainer.add(createRegisterCard(), "REGISTER");

        right.add(pillBar, BorderLayout.NORTH);
        right.add(formContainer, BorderLayout.CENTER);
        return right;
    }

    private void switchTab(String cardName) {
        formCards.show(formContainer, cardName);
        styleTabButton(tabEmailBtn, "EMAIL".equals(cardName));
        styleTabButton(tabOtpBtn, "OTP".equals(cardName));
        styleTabButton(tabRegisterBtn, "REGISTER".equals(cardName));
    }

    private void styleTabButton(UITheme.ModernButton btn, boolean active) {
        if (active) {
            btn.setPalette(UITheme.PRIMARY, UITheme.PRIMARY_HOVER, Color.WHITE);
        } else {
            btn.setPalette(new Color(226, 232, 240), new Color(203, 213, 225), UITheme.TEXT_SECONDARY);
        }
    }

    // --- Tab 1: Email & Password Login (Overload 1) ---
    private JPanel createEmailLoginCard() {
        UITheme.CardPanel card = new UITheme.CardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(28, 34, 28, 34));

        GridBagConstraints gbc = fullWidthGbc();

        JLabel title = new JLabel("Welcome back");
        title.setFont(UITheme.fontBold(22));
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Sign in with your registered email and password");
        subtitle.setFont(UITheme.fontRegular(13));
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        loginEmailField = new UITheme.ModernTextField("inoj@food.com", 20).withPlaceholder("you@example.com");
        loginPassField = new UITheme.ModernPasswordField("pass123", 20).withPlaceholder("Enter your password");

        JLabel feedbackLbl = new JLabel(" ");
        feedbackLbl.setFont(UITheme.fontBold(12));
        feedbackLbl.setForeground(UITheme.DANGER);

        UITheme.ModernButton signInBtn = UITheme.ModernButton.primary("Sign In with Email");
        signInBtn.setBorder(new EmptyBorder(12, 20, 12, 20));

        gbc.gridy = 0;
        card.add(title, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(2, 0, 20, 0);
        card.add(subtitle, gbc);

        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridy = 2;
        card.add(UITheme.fieldLabel("EMAIL ADDRESS"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(loginEmailField, gbc);

        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridy = 4;
        card.add(UITheme.fieldLabel("PASSWORD"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(loginPassField, gbc);

        gbc.gridy = 6;
        card.add(feedbackLbl, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(signInBtn, gbc);

        Runnable doLogin = () -> {
            User user = userService.login(loginEmailField.getText(), new String(loginPassField.getPassword()));
            if (user != null) {
                openDashboard(user);
            } else {
                feedbackLbl.setText("Invalid email or password. Please try again.");
            }
        };
        signInBtn.addActionListener(e -> doLogin.run());
        loginPassField.addActionListener(e -> doLogin.run());

        return card;
    }

    // --- Tab 2: Phone + OTP Login (Overload 2) ---
    private JPanel createOtpLoginCard() {
        UITheme.CardPanel card = new UITheme.CardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(24, 34, 24, 34));
        GridBagConstraints gbc = fullWidthGbc();

        JLabel title = new JLabel("Passwordless OTP Login");
        title.setFont(UITheme.fontBold(22));
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Uses overloaded login(String phone, int otp) method");
        subtitle.setFont(UITheme.fontRegular(13));
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        UITheme.ModernTextField phoneField = new UITheme.ModernTextField("0772222222", 18).withPlaceholder("e.g. 0772222222");
        UITheme.ModernButton sendOtpBtn = new UITheme.ModernButton(
                "Generate 4-Digit SMS OTP", UITheme.INDIGO, new Color(79, 70, 229), Color.WHITE, 12
        );

        // Simulated SMS Notification Banner inside UI
        UITheme.CardPanel smsToast = new UITheme.CardPanel(12, UITheme.SUCCESS_SOFT, UITheme.SUCCESS);
        smsToast.setLayout(new BorderLayout(8, 0));
        smsToast.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel smsLabel = new JLabel("Click 'Generate 4-Digit SMS OTP' to receive a code.");
        smsLabel.setFont(UITheme.fontBold(12));
        smsLabel.setForeground(new Color(6, 95, 70));
        smsToast.add(smsLabel, BorderLayout.CENTER);
        smsToast.setVisible(false);

        UITheme.ModernTextField otpField = new UITheme.ModernTextField(10).withPlaceholder("Enter 4-digit OTP code");
        UITheme.ModernButton verifyBtn = UITheme.ModernButton.primary("Verify OTP & Sign In");
        verifyBtn.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel errorLbl = new JLabel(" ");
        errorLbl.setFont(UITheme.fontBold(12));
        errorLbl.setForeground(UITheme.DANGER);

        gbc.gridy = 0;
        card.add(title, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(2, 0, 16, 0);
        card.add(subtitle, gbc);

        gbc.insets = new Insets(2, 0, 4, 0);
        gbc.gridy = 2;
        card.add(UITheme.fieldLabel("REGISTERED PHONE NUMBER"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(phoneField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(sendOtpBtn, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(smsToast, gbc);

        gbc.insets = new Insets(2, 0, 4, 0);
        gbc.gridy = 6;
        card.add(UITheme.fieldLabel("ONE-TIME PASSCODE (OTP)"), gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(otpField, gbc);

        gbc.gridy = 8;
        card.add(errorLbl, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(6, 0, 0, 0);
        card.add(verifyBtn, gbc);

        sendOtpBtn.addActionListener(e -> {
            try {
                int otp = userService.generateOtp(phoneField.getText());
                errorLbl.setText(" ");
                smsLabel.setText("SMS Delivered: Your OTP is " + otp + " (Auto-filled below)");
                otpField.setText(String.valueOf(otp));
                smsToast.setVisible(true);
                card.revalidate();
            } catch (IllegalArgumentException ex) {
                smsToast.setVisible(false);
                errorLbl.setText(ex.getMessage());
            }
        });

        verifyBtn.addActionListener(e -> {
            try {
                int code = Integer.parseInt(otpField.getText().trim());
                User user = userService.login(phoneField.getText(), code);
                if (user != null) {
                    openDashboard(user);
                } else {
                    errorLbl.setText("Invalid or expired OTP code.");
                }
            } catch (NumberFormatException ex) {
                errorLbl.setText("OTP must be a 4-digit number.");
            }
        });

        return card;
    }

    // --- Tab 3: Create Account (Interactive Role Pills + Validation) ---
    private JPanel createRegisterCard() {
        UITheme.CardPanel card = new UITheme.CardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 30, 18, 30));
        GridBagConstraints gbc = fullWidthGbc();

        JLabel title = new JLabel("Create your QuickBite account");
        title.setFont(UITheme.fontBold(20));
        title.setForeground(UITheme.TEXT_PRIMARY);

        // Role Selector Pills
        JPanel roleRow = new JPanel(new GridLayout(1, 3, 8, 0));
        roleRow.setOpaque(false);
        UITheme.ModernButton custPill = new UITheme.ModernButton("Customer", UITheme.PRIMARY, UITheme.PRIMARY_HOVER, Color.WHITE, 10);
        UITheme.ModernButton riderPill = UITheme.ModernButton.secondary("Delivery Rider");
        UITheme.ModernButton adminPill = UITheme.ModernButton.secondary("Admin");
        roleRow.add(custPill);
        roleRow.add(riderPill);
        roleRow.add(adminPill);

        UITheme.ModernTextField nameField = new UITheme.ModernTextField(16).withPlaceholder("Full Name");
        UITheme.ModernTextField emailField = new UITheme.ModernTextField(16).withPlaceholder("email@domain.com");
        UITheme.ModernTextField phoneField = new UITheme.ModernTextField(16).withPlaceholder("077XXXXXXX");
        UITheme.ModernPasswordField passField = new UITheme.ModernPasswordField(16).withPlaceholder("Min. 4 characters");
        JLabel extraLabel = UITheme.fieldLabel("DELIVERY ADDRESS");
        UITheme.ModernTextField extraField = new UITheme.ModernTextField(16).withPlaceholder("Street, City (e.g. Colombo 07)");

        Runnable updateRoleUI = () -> {
            custPill.setPalette("CUSTOMER".equals(selectedRegisterRole) ? UITheme.PRIMARY : new Color(241, 245, 249),
                    UITheme.PRIMARY_HOVER, "CUSTOMER".equals(selectedRegisterRole) ? Color.WHITE : UITheme.TEXT_PRIMARY);
            riderPill.setPalette("RIDER".equals(selectedRegisterRole) ? UITheme.SUCCESS : new Color(241, 245, 249),
                    new Color(5, 150, 105), "RIDER".equals(selectedRegisterRole) ? Color.WHITE : UITheme.TEXT_PRIMARY);
            adminPill.setPalette("ADMIN".equals(selectedRegisterRole) ? UITheme.INDIGO : new Color(241, 245, 249),
                    new Color(79, 70, 229), "ADMIN".equals(selectedRegisterRole) ? Color.WHITE : UITheme.TEXT_PRIMARY);

            if ("CUSTOMER".equals(selectedRegisterRole)) {
                extraLabel.setText("DELIVERY ADDRESS");
                extraField.setEnabled(true);
                extraField.withPlaceholder("Street, City (e.g. Colombo 07)");
            } else if ("RIDER".equals(selectedRegisterRole)) {
                extraLabel.setText("VEHICLE PLATE NUMBER");
                extraField.setEnabled(true);
                extraField.withPlaceholder("e.g. WP-BC-4521");
            } else {
                extraLabel.setText("ADDITIONAL DETAIL (NOT REQUIRED FOR ADMIN)");
                extraField.setText("");
                extraField.setEnabled(false);
                extraField.withPlaceholder("N/A for Admin role");
            }
            extraField.repaint();
        };

        custPill.addActionListener(e -> { selectedRegisterRole = "CUSTOMER"; updateRoleUI.run(); });
        riderPill.addActionListener(e -> { selectedRegisterRole = "RIDER"; updateRoleUI.run(); });
        adminPill.addActionListener(e -> { selectedRegisterRole = "ADMIN"; updateRoleUI.run(); });

        // 2-Column Compact Grid for Fields
        JPanel twoCol = new JPanel(new GridLayout(2, 2, 12, 8));
        twoCol.setOpaque(false);
        twoCol.add(labeledField("FULL NAME", nameField));
        twoCol.add(labeledField("PHONE NUMBER", phoneField));
        twoCol.add(labeledField("EMAIL ADDRESS", emailField));
        twoCol.add(labeledField("PASSWORD", passField));

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(UITheme.fontBold(12));
        errLbl.setForeground(UITheme.DANGER);

        UITheme.ModernButton createBtn = UITheme.ModernButton.primary("Create Account & Continue");
        createBtn.setBorder(new EmptyBorder(11, 18, 11, 18));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(title, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UITheme.fieldLabel("CHOOSE ACCOUNT ROLE"), gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(roleRow, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(twoCol, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(extraLabel, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(extraField, gbc);

        gbc.gridy = 6;
        card.add(errLbl, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(createBtn, gbc);

        createBtn.addActionListener(e -> {
            try {
                User created = userService.registerUser(
                        selectedRegisterRole,
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        new String(passField.getPassword()),
                        extraField.getText()
                );
                openDashboard(created);
            } catch (IllegalArgumentException ex) {
                errLbl.setText(ex.getMessage());
            }
        });

        return card;
    }

    private JPanel labeledField(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UITheme.fieldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private GridBagConstraints fullWidthGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void openDashboard(User user) {
        DashboardFrame dashboard = new DashboardFrame(userService, user);
        dashboard.setVisible(true);
        this.dispose();
    }
}
