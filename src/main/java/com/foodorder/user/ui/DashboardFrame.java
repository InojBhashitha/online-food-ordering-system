package com.foodorder.user.ui;

import com.foodorder.user.model.Admin;
import com.foodorder.user.model.Customer;
import com.foodorder.user.model.DeliveryRider;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Sidebar Application Shell for Authenticated Users.
 * Demonstrates:
 * - Runtime Polymorphism: currentUser.getDashboardView() & currentUser.getPermissions()
 * - Full CRUD: Profile Update, Self Delete, and Admin User Directory (Search, Create, Delete)
 */
public class DashboardFrame extends JFrame {
    private final UserService userService;
    private final User currentUser;

    private final CardLayout pageCards = new CardLayout();
    private final JPanel pageContainer = new JPanel(pageCards);
    private final List<UITheme.ModernButton> navButtons = new ArrayList<>();

    private JLabel sidebarNameLabel;
    private JLabel topTitleLabel;
    private JPanel overviewWrapper;
    private DefaultTableModel userTableModel;
    private String currentSearchQuery = "";

    public DashboardFrame(UserService userService, User currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;

        setTitle("QuickBite — " + currentUser.getRoleName() + " Workspace (" + currentUser.getName() + ")");
        setSize(1080, 680);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(UITheme.BG_CANVAS);
        shell.add(createSidebar(), BorderLayout.WEST);
        shell.add(createMainWorkspace(), BorderLayout.CENTER);

        setContentPane(shell);
    }

    // --- Left Dark Sidebar ---
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 20));
        sidebar.setBackground(UITheme.DARK_BG);
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(24, 18, 22, 18));

        // Top section: Brand + User Profile Card
        JPanel topBox = new JPanel();
        topBox.setOpaque(false);
        topBox.setLayout(new BoxLayout(topBox, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandRow.setOpaque(false);
        JLabel logo = new JLabel("QB", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableSmoothRendering(g2);
                g2.setColor(UITheme.PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setPreferredSize(new Dimension(36, 36));
        logo.setFont(UITheme.fontBold(14));
        logo.setForeground(Color.WHITE);

        JLabel brandText = new JLabel("  QuickBite");
        brandText.setFont(UITheme.fontBold(20));
        brandText.setForeground(Color.WHITE);
        brandRow.add(logo);
        brandRow.add(brandText);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // User Badge Card inside Sidebar
        Color roleColor = UITheme.roleAccent(currentUser.getRoleName());
        UITheme.CardPanel profileCard = new UITheme.CardPanel(14, UITheme.DARK_SURFACE, new Color(51, 65, 85));
        profileCard.setLayout(new BorderLayout(12, 0));
        profileCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileCard.setMaximumSize(new Dimension(240, 72));

        UITheme.AvatarCircle avatar = new UITheme.AvatarCircle(currentUser.getName(), roleColor, 42);

        JPanel meta = new JPanel(new GridLayout(2, 1, 0, 2));
        meta.setOpaque(false);
        sidebarNameLabel = new JLabel(currentUser.getName());
        sidebarNameLabel.setFont(UITheme.fontBold(13));
        sidebarNameLabel.setForeground(Color.WHITE);

        JLabel roleTag = new JLabel(currentUser.getRoleName() + "  •  " + currentUser.getId());
        roleTag.setFont(UITheme.fontBold(11));
        roleTag.setForeground(roleColor);

        meta.add(sidebarNameLabel);
        meta.add(roleTag);

        profileCard.add(avatar, BorderLayout.WEST);
        profileCard.add(meta, BorderLayout.CENTER);

        topBox.add(brandRow);
        topBox.add(Box.createVerticalStrut(22));
        topBox.add(profileCard);

        // Navigation Menu Buttons
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));

        JLabel navHeader = new JLabel("  NAVIGATION");
        navHeader.setFont(UITheme.fontBold(10));
        navHeader.setForeground(new Color(100, 116, 139));
        navHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        navList.add(navHeader);
        navList.add(Box.createVerticalStrut(8));

        navList.add(createNavButton("Overview Dashboard", "OVERVIEW", "Role Dashboard", true));
        navList.add(Box.createVerticalStrut(6));
        navList.add(createNavButton("Role & Permissions", "PERMISSIONS", "Role & Active Permissions", false));
        navList.add(Box.createVerticalStrut(6));
        navList.add(createNavButton("Account Settings", "PROFILE", "Account Settings & Security", false));

        if (currentUser instanceof Admin) {
            navList.add(Box.createVerticalStrut(6));
            navList.add(createNavButton("Manage Users (CRUD)", "ADMIN_USERS", "User Directory (Admin CRUD)", false));
        }

        // Bottom Logout Button
        UITheme.ModernButton logoutBtn = new UITheme.ModernButton(
                "Sign Out", UITheme.DARK_SURFACE, DANGER_DARK_HOVER, new Color(248, 113, 113), 12
        );
        logoutBtn.setHorizontalAlignment(SwingConstants.CENTER);
        logoutBtn.addActionListener(e -> logout());

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(navList, BorderLayout.NORTH);

        sidebar.add(topBox, BorderLayout.NORTH);
        sidebar.add(centerWrap, BorderLayout.CENTER);
        sidebar.add(logoutBtn, BorderLayout.SOUTH);
        return sidebar;
    }

    private static final Color DANGER_DARK_HOVER = new Color(69, 26, 26);

    private UITheme.ModernButton createNavButton(String text, String cardKey, String pageHeading, boolean initiallyActive) {
        Color activeBg = UITheme.PRIMARY;
        UITheme.ModernButton btn = new UITheme.ModernButton(
                text,
                initiallyActive ? activeBg : UITheme.DARK_BG,
                initiallyActive ? UITheme.PRIMARY_HOVER : UITheme.DARK_SURFACE,
                initiallyActive ? Color.WHITE : new Color(203, 213, 225),
                12
        );
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(240, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        navButtons.add(btn);
        btn.addActionListener(e -> {
            for (UITheme.ModernButton b : navButtons) {
                b.setPalette(UITheme.DARK_BG, UITheme.DARK_SURFACE, new Color(203, 213, 225));
            }
            btn.setPalette(UITheme.PRIMARY, UITheme.PRIMARY_HOVER, Color.WHITE);
            topTitleLabel.setText(pageHeading);
            pageCards.show(pageContainer, cardKey);
        });
        return btn;
    }

    // --- Right Workspace Area ---
    private JPanel createMainWorkspace() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CANVAS);

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(16, 28, 16, 28)
        ));

        topTitleLabel = new JLabel("Role Dashboard");
        topTitleLabel.setFont(UITheme.fontBold(18));
        topTitleLabel.setForeground(UITheme.TEXT_PRIMARY);

        UITheme.PillBadge rolePill = new UITheme.PillBadge(
                currentUser.getRoleName() + " PORTAL",
                UITheme.roleSoftBg(currentUser.getRoleName()),
                UITheme.roleAccent(currentUser.getRoleName())
        );

        topBar.add(topTitleLabel, BorderLayout.WEST);
        topBar.add(rolePill, BorderLayout.EAST);

        // Pages Container
        pageContainer.setOpaque(false);
        pageContainer.setBorder(new EmptyBorder(24, 28, 24, 28));

        overviewWrapper = new JPanel(new BorderLayout());
        overviewWrapper.setOpaque(false);
        // Runtime Polymorphism: calls Customer, Admin, or DeliveryRider getDashboardView()
        overviewWrapper.add(currentUser.getDashboardView(), BorderLayout.CENTER);

        pageContainer.add(overviewWrapper, "OVERVIEW");
        pageContainer.add(createPermissionsPage(), "PERMISSIONS");
        pageContainer.add(createProfilePage(), "PROFILE");
        if (currentUser instanceof Admin) {
            pageContainer.add(createAdminUsersPage(), "ADMIN_USERS");
        }

        main.add(topBar, BorderLayout.NORTH);
        main.add(pageContainer, BorderLayout.CENTER);
        return main;
    }

    // --- Page 2: Polymorphic Role & Permissions ---
    private JPanel createPermissionsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);

        UITheme.CardPanel headerCard = new UITheme.CardPanel();
        headerCard.setLayout(new BorderLayout(16, 6));
        headerCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("Active Role Capabilities — " + currentUser.getRoleName());
        heading.setFont(UITheme.fontBold(17));
        heading.setForeground(UITheme.TEXT_PRIMARY);

        JLabel desc = new JLabel("Resolved dynamically at runtime via overridden User.getPermissions()");
        desc.setFont(UITheme.fontRegular(13));
        desc.setForeground(UITheme.TEXT_SECONDARY);

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 4));
        textCol.setOpaque(false);
        textCol.add(heading);
        textCol.add(desc);
        headerCard.add(textCol, BorderLayout.CENTER);

        List<String> perms = currentUser.getPermissions();
        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);

        for (String perm : perms) {
            UITheme.CardPanel permCard = new UITheme.CardPanel(14, Color.WHITE, UITheme.BORDER_COLOR);
            permCard.setLayout(new BorderLayout(12, 6));
            permCard.setBorder(new EmptyBorder(16, 18, 16, 18));

            JLabel codeLbl = new JLabel(perm);
            codeLbl.setFont(UITheme.fontBold(14));
            codeLbl.setForeground(UITheme.TEXT_PRIMARY);

            JLabel detailLbl = new JLabel(describePermission(perm));
            detailLbl.setFont(UITheme.fontRegular(12));
            detailLbl.setForeground(UITheme.TEXT_SECONDARY);

            JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
            info.setOpaque(false);
            info.add(codeLbl);
            info.add(detailLbl);

            UITheme.PillBadge status = new UITheme.PillBadge("GRANTED", UITheme.SUCCESS_SOFT, UITheme.SUCCESS);
            JPanel eastWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            eastWrap.setOpaque(false);
            eastWrap.add(status);

            permCard.add(info, BorderLayout.CENTER);
            permCard.add(eastWrap, BorderLayout.EAST);
            grid.add(permCard);
        }

        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(grid, BorderLayout.NORTH);

        page.add(headerCard, BorderLayout.NORTH);
        page.add(gridHolder, BorderLayout.CENTER);
        return page;
    }

    private String describePermission(String perm) {
        return switch (perm) {
            case "BROWSE_MENU" -> "View food items, beverages, combo deals & search catalog";
            case "PLACE_ORDER" -> "Create food orders and pay via Card or Cash on Delivery";
            case "TRACK_DELIVERY" -> "View live delivery rider assignment and estimated arrival";
            case "MANAGE_OWN_PROFILE" -> "Update personal details, password hash, or delete account";
            case "MANAGE_ALL_USERS" -> "Create, inspect, search, and remove accounts across all roles";
            case "VIEW_ROLES_AND_PERMISSIONS" -> "Audit role hierarchies and access control matrix";
            case "MANAGE_MENU_CATALOG" -> "Add, edit, and price items in Menu & Food Catalog";
            case "VIEW_ALL_ORDERS" -> "Monitor customer orders, promos, and payment statuses";
            case "ASSIGN_DELIVERY_RIDERS" -> "Dispatch riders by zone for Standard & Express orders";
            case "VIEW_ASSIGNED_DELIVERIES" -> "Access assigned pickup & customer drop-off queue";
            case "UPDATE_DELIVERY_STATUS" -> "Transition deliveries from Picked Up to Delivered";
            default -> "Authorized role capability";
        };
    }

    // --- Page 3: Account Settings (Update & Delete CRUD) ---
    private JPanel createProfilePage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);

        UITheme.CardPanel formCard = new UITheme.CardPanel();
        formCard.setLayout(new BorderLayout(0, 16));
        formCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Personal Profile & Security");
        title.setFont(UITheme.fontBold(17));
        title.setForeground(UITheme.TEXT_PRIMARY);

        UITheme.ModernTextField idField = new UITheme.ModernTextField(currentUser.getId(), 15);
        idField.setEditable(false);
        UITheme.ModernTextField roleField = new UITheme.ModernTextField(currentUser.getRoleName(), 15);
        roleField.setEditable(false);

        UITheme.ModernTextField nameField = new UITheme.ModernTextField(currentUser.getName(), 18);
        UITheme.ModernTextField emailField = new UITheme.ModernTextField(currentUser.getEmail(), 18);
        UITheme.ModernTextField phoneField = new UITheme.ModernTextField(currentUser.getPhone(), 18);
        UITheme.ModernPasswordField newPassField = new UITheme.ModernPasswordField(18)
                .withPlaceholder("Leave blank to keep current password");
        UITheme.ModernTextField extraField = new UITheme.ModernTextField(currentUser.getExtraDetail(), 18);

        String extraTitle = "ADDITIONAL INFO";
        if (currentUser instanceof Customer) {
            extraTitle = "DEFAULT DELIVERY ADDRESS";
        } else if (currentUser instanceof DeliveryRider) {
            extraTitle = "REGISTERED VEHICLE PLATE";
        } else {
            extraField.setEnabled(false);
            extraField.withPlaceholder("Not applicable for Admin");
        }

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 16, 12));
        fieldsGrid.setOpaque(false);
        fieldsGrid.add(fieldBlock("USER ID (READ-ONLY)", idField));
        fieldsGrid.add(fieldBlock("ASSIGNED ROLE", roleField));
        fieldsGrid.add(fieldBlock("FULL NAME", nameField));
        fieldsGrid.add(fieldBlock("EMAIL ADDRESS", emailField));
        fieldsGrid.add(fieldBlock("PHONE NUMBER", phoneField));
        fieldsGrid.add(fieldBlock("NEW PASSWORD (SHA-256)", newPassField));
        fieldsGrid.add(fieldBlock(extraTitle, extraField));

        JLabel statusMsg = new JLabel(" ");
        statusMsg.setFont(UITheme.fontBold(12));

        UITheme.ModernButton saveBtn = UITheme.ModernButton.primary("Save Profile Changes");
        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setOpaque(false);
        actionRow.add(statusMsg, BorderLayout.WEST);
        actionRow.add(saveBtn, BorderLayout.EAST);

        formCard.add(title, BorderLayout.NORTH);
        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionRow, BorderLayout.SOUTH);

        // Danger Zone Card (Delete CRUD)
        UITheme.CardPanel dangerCard = new UITheme.CardPanel(16, UITheme.DANGER_SOFT, new Color(252, 165, 165));
        dangerCard.setLayout(new BorderLayout(16, 0));
        dangerCard.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel dangerText = new JPanel(new GridLayout(2, 1, 0, 3));
        dangerText.setOpaque(false);
        JLabel dTitle = new JLabel("Danger Zone — Delete Account");
        dTitle.setFont(UITheme.fontBold(14));
        dTitle.setForeground(new Color(153, 27, 27));
        JLabel dSub = new JLabel("Permanently removes your user record from data/users.csv and signs you out.");
        dSub.setFont(UITheme.fontRegular(12));
        dSub.setForeground(new Color(185, 28, 28));
        dangerText.add(dTitle);
        dangerText.add(dSub);

        UITheme.ModernButton deleteBtn = UITheme.ModernButton.danger("Delete My Account");
        dangerCard.add(dangerText, BorderLayout.CENTER);
        dangerCard.add(deleteBtn, BorderLayout.EAST);

        saveBtn.addActionListener(e -> {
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
                sidebarNameLabel.setText(currentUser.getName());

                // Refresh polymorphic dashboard banner so updated name/address/vehicle shows immediately
                overviewWrapper.removeAll();
                overviewWrapper.add(currentUser.getDashboardView(), BorderLayout.CENTER);
                overviewWrapper.revalidate();
                overviewWrapper.repaint();

                if (userTableModel != null) {
                    refreshUserTable();
                }

                statusMsg.setForeground(UITheme.SUCCESS);
                statusMsg.setText("Saved! Profile updated in data/users.csv");
            } catch (IllegalArgumentException ex) {
                statusMsg.setForeground(UITheme.DANGER);
                statusMsg.setText(ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Permanently delete your account (" + currentUser.getEmail() + ")?",
                    "Confirm Account Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                userService.deleteUser(currentUser.getId());
                logout();
            }
        });

        page.add(formCard, BorderLayout.CENTER);
        page.add(dangerCard, BorderLayout.SOUTH);
        return page;
    }

    private JPanel fieldBlock(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UITheme.fieldLabel(label), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    // --- Page 4: Admin User Management CRUD Table ---
    private JPanel createAdminUsersPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        // Toolbar: Live Search + Add User + Delete Selected
        UITheme.CardPanel toolbar = new UITheme.CardPanel();
        toolbar.setLayout(new BorderLayout(14, 0));
        toolbar.setBorder(new EmptyBorder(14, 18, 14, 18));

        UITheme.ModernTextField searchField = new UITheme.ModernTextField(22)
                .withPlaceholder("Search users by name, email, phone, or role...");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        UITheme.ModernButton addBtn = UITheme.ModernButton.primary("+ Add New User");
        UITheme.ModernButton deleteBtn = UITheme.ModernButton.danger("Delete Selected");
        actions.add(addBtn);
        actions.add(deleteBtn);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);

        // Styled Table inside Rounded Card
        String[] cols = {"USER ID", "ROLE", "FULL NAME", "EMAIL", "PHONE", "ADDRESS / VEHICLE"};
        userTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(userTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        refreshUserTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        UITheme.CardPanel tableCard = new UITheme.CardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        tableCard.add(scroll, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                currentSearchQuery = searchField.getText().trim().toLowerCase();
                refreshUserTable();
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });

        addBtn.addActionListener(e -> showAddUserDialog());

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a user row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String targetId = (String) userTableModel.getValueAt(row, 0);
            String targetName = (String) userTableModel.getValueAt(row, 2);
            if (targetId.equals(currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "To delete your own account, use 'Account Settings'.", "Action Blocked", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Remove user " + targetName + " (" + targetId + ")?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                userService.deleteUser(targetId);
                refreshUserTable();
            }
        });

        page.add(toolbar, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Create New User Account", true);
        dialog.setSize(440, 470);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel heading = new JLabel("Register New User");
        heading.setFont(UITheme.fontBold(18));
        heading.setForeground(UITheme.TEXT_PRIMARY);

        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"CUSTOMER", "RIDER", "ADMIN"});
        roleCombo.setFont(UITheme.fontBold(13));
        UITheme.ModernTextField nameF = new UITheme.ModernTextField(16).withPlaceholder("Full Name");
        UITheme.ModernTextField emailF = new UITheme.ModernTextField(16).withPlaceholder("email@food.com");
        UITheme.ModernTextField phoneF = new UITheme.ModernTextField(16).withPlaceholder("077XXXXXXX");
        UITheme.ModernPasswordField passF = new UITheme.ModernPasswordField(16).withPlaceholder("Password (min 4 chars)");
        UITheme.ModernTextField extraF = new UITheme.ModernTextField(16).withPlaceholder("Address or Vehicle Plate");

        JPanel form = new JPanel(new GridLayout(6, 1, 0, 8));
        form.setOpaque(false);
        form.add(fieldBlock("ROLE", roleCombo));
        form.add(fieldBlock("FULL NAME", nameF));
        form.add(fieldBlock("EMAIL", emailF));
        form.add(fieldBlock("PHONE", phoneF));
        form.add(fieldBlock("PASSWORD", passF));
        form.add(fieldBlock("DELIVERY ADDRESS / VEHICLE PLATE", extraF));

        JLabel err = new JLabel(" ");
        err.setFont(UITheme.fontBold(12));
        err.setForeground(UITheme.DANGER);

        UITheme.ModernButton save = UITheme.ModernButton.primary("Create User");
        save.addActionListener(ev -> {
            try {
                userService.registerUser(
                        (String) roleCombo.getSelectedItem(),
                        nameF.getText(),
                        emailF.getText(),
                        phoneF.getText(),
                        new String(passF.getPassword()),
                        extraF.getText()
                );
                refreshUserTable();
                dialog.dispose();
            } catch (IllegalArgumentException ex) {
                err.setText(ex.getMessage());
            }
        });

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(err, BorderLayout.NORTH);
        bottom.add(save, BorderLayout.SOUTH);

        content.add(heading, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private void refreshUserTable() {
        if (userTableModel == null) return;
        userTableModel.setRowCount(0);
        for (User u : userService.getAllUsers()) {
            if (!currentSearchQuery.isEmpty()) {
                String haystack = (u.getId() + " " + u.getRoleName() + " " + u.getName() + " " + u.getEmail() + " " + u.getPhone() + " " + u.getExtraDetail()).toLowerCase();
                if (!haystack.contains(currentSearchQuery)) {
                    continue;
                }
            }
            userTableModel.addRow(new Object[]{
                    u.getId(), u.getRoleName(), u.getName(), u.getEmail(), u.getPhone(), u.getExtraDetail()
            });
        }
    }

    private void logout() {
        new AuthFrame(userService).setVisible(true);
        this.dispose();
    }
}
