package com.ems.view;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;

/**
 * Admin login page with modern dark-themed UI.
 * Default credentials: admin / admin123
 * Supports multiple admin accounts stored in-memory.
 */
public class LoginView {

    private final StackPane root;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;
    private Runnable onLoginSuccess;

    // Admin credentials store (username -> password)
    private static final Map<String, String> ADMIN_ACCOUNTS = new HashMap<>();
    static {
        ADMIN_ACCOUNTS.put("admin", "admin123");
        ADMIN_ACCOUNTS.put("manager", "manager123");
    }

    public LoginView() {
        root = new StackPane();
        root.setStyle("-fx-background-color: #0a0a1a;");

        // Animated background circles
        Pane bgPane = createAnimatedBackground();

        // Login card
        VBox loginCard = createLoginCard();

        root.getChildren().addAll(bgPane, loginCard);
        StackPane.setAlignment(loginCard, Pos.CENTER);
    }

    /**
     * Create the animated background with floating circles.
     */
    private Pane createAnimatedBackground() {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);

        // Create floating circles with different sizes and colors
        double[][] circles = {
            {100, 150, 80, 0.06}, {800, 100, 120, 0.04}, {400, 500, 60, 0.08},
            {200, 400, 100, 0.05}, {700, 350, 70, 0.07}, {500, 200, 90, 0.03},
            {150, 600, 50, 0.09}, {900, 500, 110, 0.04}, {600, 650, 75, 0.06},
        };

        for (double[] c : circles) {
            Circle circle = new Circle(c[2]);
            circle.setFill(Color.color(0.91, 0.27, 0.37, c[3])); // #e94560 with opacity
            circle.setCenterX(c[0]);
            circle.setCenterY(c[1]);

            // Floating animation
            TranslateTransition tt = new TranslateTransition(Duration.seconds(4 + Math.random() * 6), circle);
            tt.setByY(-30 + Math.random() * 60);
            tt.setByX(-20 + Math.random() * 40);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setInterpolator(Interpolator.EASE_BOTH);
            tt.play();

            pane.getChildren().add(circle);
        }

        return pane;
    }

    /**
     * Create the centered login card with form fields.
     */
    private VBox createLoginCard() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);
        card.setMaxHeight(520);
        card.setPadding(new Insets(40, 45, 40, 45));
        card.setStyle(
            "-fx-background-color: rgba(22, 33, 62, 0.92);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(233, 69, 96, 0.3);" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(30, Color.color(0, 0, 0, 0.5)));

        // Logo / icon area
        Label logoIcon = new Label("🔐");
        logoIcon.setStyle("-fx-font-size: 48px;");

        Label appTitle = new Label("EMS Admin Panel");
        appTitle.setStyle(
            "-fx-text-fill: #e94560;" +
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        Label appSubtitle = new Label("Sign in to continue");
        appSubtitle.setStyle(
            "-fx-text-fill: #8892b0;" +
            "-fx-font-size: 13px;"
        );

        // Spacer
        Region spacer1 = new Region();
        spacer1.setMinHeight(10);

        // Username field
        Label userLabel = new Label("USERNAME");
        userLabel.setStyle(
            "-fx-text-fill: #8892b0;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 0 0 4 2;"
        );

        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(
            "-fx-background-color: #233554;" +
            "-fx-text-fill: #ccd6f6;" +
            "-fx-prompt-text-fill: #5a6a8a;" +
            "-fx-border-color: #344563;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 16;" +
            "-fx-font-size: 14px;"
        );

        VBox userBox = new VBox(2, userLabel, usernameField);

        // Password field
        Label passLabel = new Label("PASSWORD");
        passLabel.setStyle(
            "-fx-text-fill: #8892b0;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 0 0 4 2;"
        );

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(
            "-fx-background-color: #233554;" +
            "-fx-text-fill: #ccd6f6;" +
            "-fx-prompt-text-fill: #5a6a8a;" +
            "-fx-border-color: #344563;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 16;" +
            "-fx-font-size: 14px;"
        );

        VBox passBox = new VBox(2, passLabel, passwordField);

        // Error message label (hidden by default)
        errorLabel = new Label();
        errorLabel.setStyle(
            "-fx-text-fill: #e74c3c;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 0 0 0 2;"
        );
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Login button
        Button loginBtn = new Button("Sign In →");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
            "-fx-background-color: #e94560;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 13 24;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(233, 69, 96, 0.4), 10, 0, 0, 3);"
        );

        // Hover effect
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
            "-fx-background-color: #d63851;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 13 24;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(233, 69, 96, 0.6), 15, 0, 0, 4);"
        ));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
            "-fx-background-color: #e94560;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 13 24;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(233, 69, 96, 0.4), 10, 0, 0, 3);"
        ));

        loginBtn.setOnAction(e -> handleLogin());

        // Allow Enter key to submit
        passwordField.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        // Credentials hint
        Label hint = new Label("Default: admin / admin123");
        hint.setStyle(
            "-fx-text-fill: #5a6a8a;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 5 0 0 0;"
        );

        card.getChildren().addAll(
            logoIcon, appTitle, appSubtitle,
            spacer1, userBox, passBox, errorLabel,
            loginBtn, hint
        );

        // Entry animation — fade + slide up
        card.setOpacity(0);
        card.setTranslateY(30);
        FadeTransition fade = new FadeTransition(Duration.millis(800), card);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(800), card);
        slide.setFromY(30);
        slide.setToY(0);
        ParallelTransition entry = new ParallelTransition(fade, slide);
        entry.setInterpolator(Interpolator.EASE_OUT);
        entry.play();

        return card;
    }

    /**
     * Handle login button click — validate credentials.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        String storedPassword = ADMIN_ACCOUNTS.get(username);
        if (storedPassword != null && storedPassword.equals(password)) {
            // Login success — trigger callback
            if (onLoginSuccess != null) {
                onLoginSuccess.run();
            }
        } else {
            showError("Invalid username or password");
            shakeCard();
        }
    }

    /**
     * Show an error message below the form fields.
     */
    private void showError(String message) {
        errorLabel.setText("⚠ " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);

        // Fade in error
        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /**
     * Shake the login card on failed login attempt.
     */
    private void shakeCard() {
        VBox card = (VBox) root.getChildren().get(1);
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), card);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> card.setTranslateX(0));
        shake.play();

        // Flash border red
        card.setStyle(
            "-fx-background-color: rgba(22, 33, 62, 0.92);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(231, 76, 60, 0.7);" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;"
        );

        // Reset border after delay
        PauseTransition pause = new PauseTransition(Duration.millis(1500));
        pause.setOnFinished(e -> card.setStyle(
            "-fx-background-color: rgba(22, 33, 62, 0.92);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(233, 69, 96, 0.3);" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;"
        ));
        pause.play();
    }

    /**
     * Set the callback to execute on successful login.
     */
    public void setOnLoginSuccess(Runnable callback) {
        this.onLoginSuccess = callback;
    }

    public StackPane getRoot() {
        return root;
    }
}
