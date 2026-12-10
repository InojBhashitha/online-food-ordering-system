package com.foodorder;

import com.foodorder.delivery.service.DeliveryService;
import com.foodorder.menu.service.MenuService;
import com.foodorder.order.service.OrderService;
import com.foodorder.user.model.User;
import com.foodorder.user.service.UserService;
import com.foodorder.user.ui.AuthView;
import com.foodorder.user.ui.MainLayoutView;
import com.foodorder.user.ui.ThemeManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX Application Entry Point with AtlantaFX Theme.
 */
public class Main extends Application {
    private UserService userService;
    private MenuService menuService;
    private OrderService orderService;
    private DeliveryService deliveryService;
    private Stage primaryStage;
    private Scene mainScene;

    @Override
    public void start(Stage stage) {
        ThemeManager.applyDefaultTheme();
        this.userService = new UserService();
        this.menuService = new MenuService();
        this.orderService = new OrderService(this.menuService);
        this.deliveryService = new DeliveryService(this.orderService, this.userService);
        this.primaryStage = stage;

        AuthView authView = new AuthView(userService, this::openWorkspace);
        this.mainScene = new Scene(authView, 1100, 700);

        stage.setTitle("QuickBite — Online Food Ordering & Delivery System");
        stage.setMinWidth(920);
        stage.setMinHeight(620);
        stage.setScene(mainScene);
        stage.show();
    }

    private void openWorkspace(User authenticatedUser) {
        MainLayoutView workspace = new MainLayoutView(
                userService, menuService, orderService, deliveryService, authenticatedUser, this::showAuthScreen
        );
        mainScene.setRoot(workspace);
        primaryStage.setTitle("QuickBite — " + authenticatedUser.getRoleName() + " (" + authenticatedUser.getName() + ")");
    }

    private void showAuthScreen() {
        AuthView authView = new AuthView(userService, this::openWorkspace);
        mainScene.setRoot(authView);
        primaryStage.setTitle("QuickBite — Online Food Ordering & Delivery System");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
