package com.foodorder.user.ui;

import atlantafx.base.controls.Card;
import atlantafx.base.controls.Message;
import atlantafx.base.controls.PasswordTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Clean AtlantaFX Split-Card Authentication & Registration View with Food Imagery.
 * Completely decoupled from User domain classes.
 */
public class AuthView extends BorderPane {
    private final UserService userService;
    private final Consumer<User> onAuthenticated;
    private final StackPane formHost = new StackPane();

    public AuthView(UserService userService, Consumer<User> onAuthenticated) {
        this.userService = userService;
        this.onAuthenticated = onAuthenticated;

        getStyleClass().add(Styles.BG_SUBTLE);
        setTop(createTopHeader());
        setCenter(createCenterContent());
    }

    private Node createTopHeader() {
        Label brandBadge = new Label("QB");
        brandBadge.getStyleClass().addAll(Styles.TITLE_4, Styles.BG_ACCENT_EMPHASIS, Styles.TEXT_ON_EMPHASIS, Styles.ROUNDED);
        brandBadge.setPadding(new Insets(6, 10, 6, 10));

        Label brandTitle = new Label("QuickBite");
        brandTitle.getStyleClass().add(Styles.TITLE_3);

        Label brandSub = new Label("Online Food Ordering & Delivery");
        brandSub.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        VBox titleCol = new VBox(1, brandTitle, brandSub);
        HBox left = new HBox(12, brandBadge, titleCol);
        left.setAlignment(Pos.CENTER_LEFT);

        Label themeLbl = new Label("Theme:");
        themeLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        ComboBox<String> themeBox = ThemeManager.createThemeSelector();

        HBox right = new HBox(8, themeLbl, themeBox);
        right.setAlignment(Pos.CENTER_RIGHT);

        HBox bar = new HBox(16, left, new Spacer(), right);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 28, 14, 28));
        bar.getStyleClass().addAll(Styles.BG_DEFAULT, Styles.BORDER_SUBTLE);
        return bar;
    }

    private Node createCenterContent() {
        // Left Showcase Column: Food Hero Photo + Highlights + Quick Demo Login
        Card showcaseCard = new Card();
        showcaseCard.getStyleClass().add(Styles.ELEVATED_1);
        showcaseCard.setPrefWidth(390);
        showcaseCard.setMaxWidth(390);

        Node heroPhoto = ImageAssets.createRoundedBanner(ImageAssets.HERO_BANNER, 354, 210, 10);

        Label heroTitle = new Label("Fresh flavors delivered fast");
        heroTitle.getStyleClass().add(Styles.TITLE_3);

        Label heroDesc = new Label("Order gourmet burgers, woodfired pizza, Asian bowls, and combo feasts with live rider tracking.");
        heroDesc.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);
        heroDesc.setWrapText(true);

        HBox miniGallery = new HBox(10,
                ImageAssets.createRoundedBanner(ImageAssets.BURGER, 111, 70, 8),
                ImageAssets.createRoundedBanner(ImageAssets.PIZZA, 111, 70, 8),
                ImageAssets.createRoundedBanner(ImageAssets.COMBO_MEAL, 111, 70, 8)
        );
        miniGallery.setAlignment(Pos.CENTER);

        Label demoCaption = new Label("1-CLICK DEMO SIGN-IN");
        demoCaption.getStyleClass().addAll(Styles.TEXT_CAPTION, Styles.TEXT_BOLD, Styles.TEXT_MUTED);

        Button custDemo = createDemoBtn("Customer", "inoj@food.com", "pass123");
        Button adminDemo = createDemoBtn("Admin", "admin@food.com", "admin123");
        Button riderDemo = createDemoBtn("Rider", "rider@food.com", "rider123");

        HBox demoBtns = new HBox(8, custDemo, adminDemo, riderDemo);
        HBox.setHgrow(custDemo, Priority.ALWAYS);
        HBox.setHgrow(adminDemo, Priority.ALWAYS);
        HBox.setHgrow(riderDemo, Priority.ALWAYS);
        custDemo.setMaxWidth(Double.MAX_VALUE);
        adminDemo.setMaxWidth(Double.MAX_VALUE);
        riderDemo.setMaxWidth(Double.MAX_VALUE);

        VBox showcaseBody = new VBox(14,
                heroPhoto,
                new VBox(4, heroTitle, heroDesc),
                miniGallery,
                new Separator(),
                new VBox(8, demoCaption, demoBtns)
        );
        showcaseCard.setBody(showcaseBody);

        // Right Auth Form Card
        ToggleGroup modeGroup = new ToggleGroup();
        ToggleButton emailTab = createPillTab("Email Login", modeGroup, Styles.LEFT_PILL, true);
        ToggleButton otpTab = createPillTab("Phone + OTP", modeGroup, Styles.CENTER_PILL, false);
        ToggleButton regTab = createPillTab("Create Account", modeGroup, Styles.RIGHT_PILL, false);

        HBox pillSwitcher = new HBox(emailTab, otpTab, regTab);
        pillSwitcher.setAlignment(Pos.CENTER);

        Node emailForm = buildEmailLoginForm();
        Node otpForm = buildPhoneOtpForm();
        Node registerForm = buildRegisterForm();

        formHost.getChildren().setAll(emailForm);

        modeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
                return;
            }
            if (newToggle == emailTab) {
                formHost.getChildren().setAll(emailForm);
            } else if (newToggle == otpTab) {
                formHost.getChildren().setAll(otpForm);
            } else {
                formHost.getChildren().setAll(registerForm);
            }
        });

        Card authCard = new Card();
        authCard.getStyleClass().add(Styles.ELEVATED_2);
        authCard.setPrefWidth(480);
        authCard.setMaxWidth(480);
        VBox cardBody = new VBox(20, pillSwitcher, new Separator(), formHost);
        authCard.setBody(cardBody);

        HBox splitRow = new HBox(24, showcaseCard, authCard);
        splitRow.setAlignment(Pos.CENTER);
        splitRow.setPadding(new Insets(24));

        ScrollPane scroll = new ScrollPane(new StackPane(splitRow));
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return scroll;
    }

    private ToggleButton createPillTab(String text, ToggleGroup group, String pillStyle, boolean selected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setSelected(selected);
        btn.getStyleClass().add(pillStyle);
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        return btn;
    }

    private Button createDemoBtn(String roleLabel, String email, String pass) {
        Button btn = new Button(roleLabel);
        btn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SMALL);
        btn.setOnAction(e -> {
            User user = userService.login(email, pass);
            if (user != null) {
                onAuthenticated.accept(user);
            }
        });
        return btn;
    }

    // --- Form 1: Email & Password Login (Overload 1) ---
    private Node buildEmailLoginForm() {
        VBox box = new VBox(14);

        Label heading = new Label("Sign in to your account");
        heading.getStyleClass().add(Styles.TITLE_3);
        Label sub = new Label("Authenticate with your registered email and password");
        sub.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        TextField emailField = new TextField("inoj@food.com");
        emailField.setPromptText("name@example.com");

        PasswordTextField passField = new PasswordTextField("pass123");
        passField.setPromptText("Enter password");
        attachShowHideButton(passField);

        VBox alertHolder = new VBox();

        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add(Styles.ACCENT);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setDefaultButton(true);

        loginBtn.setOnAction(e -> {
            alertHolder.getChildren().clear();
            User user = userService.login(emailField.getText(), passField.getPassword());
            if (user != null) {
                onAuthenticated.accept(user);
            } else {
                Message err = new Message("Authentication Failed", "Invalid email address or password.");
                err.getStyleClass().add(Styles.DANGER);
                alertHolder.getChildren().setAll(err);
            }
        });

        box.getChildren().addAll(
                new VBox(2, heading, sub),
                labeledControl("Email Address", emailField),
                labeledControl("Password", passField),
                alertHolder,
                loginBtn
        );
        return box;
    }

    // --- Form 2: Phone + OTP Login (Overload 2) ---
    private Node buildPhoneOtpForm() {
        VBox box = new VBox(14);

        Label heading = new Label("Phone & OTP Login");
        heading.getStyleClass().add(Styles.TITLE_3);
        Label sub = new Label("Uses overloaded UserService.login(String phone, int otp)");
        sub.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_MUTED);

        TextField phoneField = new TextField("0772222222");
        phoneField.setPromptText("077XXXXXXX");

        Button sendOtpBtn = new Button("Send OTP");
        sendOtpBtn.getStyleClass().add(Styles.BUTTON_OUTLINED);
        sendOtpBtn.setMinWidth(Region.USE_PREF_SIZE);

        HBox phoneRow = new HBox(10, phoneField, sendOtpBtn);
        HBox.setHgrow(phoneField, Priority.ALWAYS);

        VBox messageHolder = new VBox();

        TextField otpField = new TextField();
        otpField.setPromptText("Enter 4-digit OTP code");

        Button verifyBtn = new Button("Verify OTP & Sign In");
        verifyBtn.getStyleClass().add(Styles.ACCENT);
        verifyBtn.setMaxWidth(Double.MAX_VALUE);

        sendOtpBtn.setOnAction(e -> {
            try {
                int otp = userService.generateOtp(phoneField.getText());
                otpField.setText(String.valueOf(otp));
                Message smsMsg = new Message("Simulated SMS OTP Sent", "Your 4-digit verification code is: " + otp);
                smsMsg.getStyleClass().add(Styles.SUCCESS);
                messageHolder.getChildren().setAll(smsMsg);
            } catch (IllegalArgumentException ex) {
                Message err = new Message("Phone Not Found", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                messageHolder.getChildren().setAll(err);
            }
        });

        verifyBtn.setOnAction(e -> {
            try {
                int otp = Integer.parseInt(otpField.getText().trim());
                User user = userService.login(phoneField.getText(), otp);
                if (user != null) {
                    onAuthenticated.accept(user);
                } else {
                    Message err = new Message("Verification Failed", "Invalid or expired OTP code.");
                    err.getStyleClass().add(Styles.DANGER);
                    messageHolder.getChildren().setAll(err);
                }
            } catch (NumberFormatException ex) {
                Message err = new Message("Invalid Input", "Please enter a valid 4-digit numeric OTP.");
                err.getStyleClass().add(Styles.WARNING);
                messageHolder.getChildren().setAll(err);
            }
        });

        box.getChildren().addAll(
                new VBox(2, heading, sub),
                labeledControl("Registered Phone Number", phoneRow),
                messageHolder,
                labeledControl("4-Digit OTP Code", otpField),
                verifyBtn
        );
        return box;
    }

    // --- Form 3: Create Account (Registration CRUD) ---
    private Node buildRegisterForm() {
        VBox box = new VBox(12);

        Label heading = new Label("Create an account");
        heading.getStyleClass().add(Styles.TITLE_3);

        ToggleGroup roleGroup = new ToggleGroup();
        ToggleButton custBtn = createPillTab("Customer", roleGroup, Styles.LEFT_PILL, true);
        ToggleButton riderBtn = createPillTab("Rider", roleGroup, Styles.CENTER_PILL, false);
        ToggleButton adminBtn = createPillTab("Admin", roleGroup, Styles.RIGHT_PILL, false);
        HBox roleBar = new HBox(custBtn, riderBtn, adminBtn);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField phoneField = new TextField();
        phoneField.setPromptText("077XXXXXXX");

        HBox row1 = new HBox(10, labeledControl("Full Name", nameField), labeledControl("Phone", phoneField));
        HBox.setHgrow(row1.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row1.getChildren().get(1), Priority.ALWAYS);

        TextField emailField = new TextField();
        emailField.setPromptText("name@example.com");

        PasswordTextField passField = new PasswordTextField();
        passField.setPromptText("Min. 4 characters");
        attachShowHideButton(passField);

        HBox row2 = new HBox(10, labeledControl("Email", emailField), labeledControl("Password", passField));
        HBox.setHgrow(row2.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row2.getChildren().get(1), Priority.ALWAYS);

        Label extraLbl = new Label("Delivery Address");
        extraLbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        TextField extraField = new TextField();
        extraField.setPromptText("Street, City (e.g. Colombo 07)");
        VBox extraBox = new VBox(5, extraLbl, extraField);

        roleGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                oldT.setSelected(true);
                return;
            }
            if (newT == custBtn) {
                extraLbl.setText("Delivery Address");
                extraField.setDisable(false);
                extraField.setPromptText("Street, City (e.g. Colombo 07)");
            } else if (newT == riderBtn) {
                extraLbl.setText("Vehicle Plate Number");
                extraField.setDisable(false);
                extraField.setPromptText("e.g. WP-BC-4521");
            } else {
                extraLbl.setText("Additional Info (Not required for Admin)");
                extraField.clear();
                extraField.setDisable(true);
            }
        });

        VBox alertHolder = new VBox();

        Button registerBtn = new Button("Create Account");
        registerBtn.getStyleClass().add(Styles.ACCENT);
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        registerBtn.setOnAction(e -> {
            alertHolder.getChildren().clear();
            String role = roleGroup.getSelectedToggle() == riderBtn ? "RIDER"
                    : roleGroup.getSelectedToggle() == adminBtn ? "ADMIN" : "CUSTOMER";
            try {
                User created = userService.registerUser(
                        role,
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        passField.getPassword(),
                        extraField.getText()
                );
                onAuthenticated.accept(created);
            } catch (IllegalArgumentException ex) {
                Message err = new Message("Registration Error", ex.getMessage());
                err.getStyleClass().add(Styles.DANGER);
                alertHolder.getChildren().setAll(err);
            }
        });

        box.getChildren().addAll(
                heading,
                labeledControl("Account Role", roleBar),
                row1,
                row2,
                extraBox,
                alertHolder,
                registerBtn
        );
        return box;
    }

    private static void attachShowHideButton(PasswordTextField field) {
        Button toggle = new Button("Show");
        toggle.getStyleClass().addAll(Styles.FLAT, Styles.SMALL);
        toggle.setCursor(javafx.scene.Cursor.HAND);
        toggle.setOnAction(e -> {
            boolean reveal = !field.getRevealPassword();
            field.setRevealPassword(reveal);
            toggle.setText(reveal ? "Hide" : "Show");
        });
        field.setRight(toggle);
    }

    private static VBox labeledControl(String labelText, Node control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().addAll(Styles.TEXT_SMALL, Styles.TEXT_BOLD);
        return new VBox(5, lbl, control);
    }
}
