import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginScreen extends Application {

    @Override
    public void start(Stage primaryStage) {
        showLoginScreen(primaryStage);
    }


    // LOGIN SCREEN

    public void showLoginScreen(Stage stage) {

        // Title
        Label appTitle = new Label("Hostel Management System");
        appTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 26));
        appTitle.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Please login to continue");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setStyle("-fx-text-fill: #aaaaaa;");

        VBox titleBox = new VBox(6, appTitle, subtitle);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 20, 0));

        // Username
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(42);
        usernameField.setStyle(inputStyle());

        // Password
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px; -fx-font-weight: bold;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(42);
        passwordField.setStyle(inputStyle());

        // Error label
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        // Login Button
        Button loginBtn = new Button("Login");
        loginBtn.setPrefWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(44);
        loginBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        loginBtn.setStyle(primaryBtnStyle("#3498db"));
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(primaryBtnStyle("#2980b9")));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(primaryBtnStyle("#3498db")));

        // Register Button
        Button registerBtn = new Button("New User? Register Here");
        registerBtn.setPrefWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(44);
        registerBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        registerBtn.setStyle(primaryBtnStyle("#27ae60"));
        registerBtn.setOnMouseEntered(e -> registerBtn.setStyle(primaryBtnStyle("#219a52")));
        registerBtn.setOnMouseExited(e -> registerBtn.setStyle(primaryBtnStyle("#27ae60")));

        // Divider label
        Label orLabel = new Label("─────────  OR  ─────────");
        orLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        orLabel.setAlignment(Pos.CENTER);

        // Login action
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password!");
            } else if (!userExists(username)) {
                errorLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 12px;");
                errorLabel.setText("User not found! Please register yourself first.");
            } else if (checkLogin(username, password)) {
                Dashboard dashboard = new Dashboard();
                dashboard.show(stage, username);
            } else {
                errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                errorLabel.setText("Incorrect password! Please try again.");
                passwordField.clear();
            }
        });

        // Register action
        registerBtn.setOnAction(e -> showRegisterScreen(stage));

        // Card
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(40));
        card.setMaxWidth(420);
        card.setStyle(
                "-fx-background-color: #1e2d3d;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 24, 0, 0, 6);"
        );
        card.getChildren().addAll(
                titleBox,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                errorLabel,
                loginBtn,
                orLabel,
                registerBtn
        );

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #1a252f;");

        Scene scene = new Scene(root, 680, 600);
        stage.setTitle("Hostel Management System - Login");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(600);
        stage.setMinHeight(550);
        stage.show();
    }

    // ═══════════════════════════════════════════════════════════
    // REGISTER SCREEN
    // ═══════════════════════════════════════════════════════════
    private void showRegisterScreen(Stage stage) {

        Label appTitle = new Label("Create Your Account");
        appTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        appTitle.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Register to access Hostel Management System");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setStyle("-fx-text-fill: #aaaaaa;");

        VBox titleBox = new VBox(6, appTitle, subtitle);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 20, 0));

        // Username
        Label usernameLabel = new Label("Choose Username");
        usernameLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter a username");
        usernameField.setPrefHeight(42);
        usernameField.setStyle(inputStyle());

        // Password
        Label passwordLabel = new Label("Choose Password");
        passwordLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px; -fx-font-weight: bold;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter a password");
        passwordField.setPrefHeight(42);
        passwordField.setStyle(inputStyle());

        // Confirm Password
        Label confirmLabel = new Label("Confirm Password");
        confirmLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px; -fx-font-weight: bold;");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Re-enter your password");
        confirmField.setPrefHeight(42);
        confirmField.setStyle(inputStyle());

        // Status label
        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        statusLabel.setWrapText(true);

        // Register Button
        Button registerBtn = new Button("Register");
        registerBtn.setPrefWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(44);
        registerBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        registerBtn.setStyle(primaryBtnStyle("#27ae60"));
        registerBtn.setOnMouseEntered(e -> registerBtn.setStyle(primaryBtnStyle("#219a52")));
        registerBtn.setOnMouseExited(e -> registerBtn.setStyle(primaryBtnStyle("#27ae60")));

        // Back to Login Button
        Button backBtn = new Button("Already have an account? Login");
        backBtn.setPrefWidth(Double.MAX_VALUE);
        backBtn.setPrefHeight(44);
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        backBtn.setStyle(primaryBtnStyle("#3498db"));
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(primaryBtnStyle("#2980b9")));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(primaryBtnStyle("#3498db")));

        Label orLabel = new Label("─────────  OR  ─────────");
        orLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        orLabel.setAlignment(Pos.CENTER);

        // Register action
        registerBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String confirm  = confirmField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                statusLabel.setText("Please fill in all fields!");
            } else if (!password.equals(confirm)) {
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                statusLabel.setText("Passwords do not match! Please try again.");
                confirmField.clear();
            } else if (userExists(username)) {
                statusLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 12px;");
                statusLabel.setText("Username already exists! Please choose another.");
            } else if (registerUser(username, password)) {
                statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12px;");
                statusLabel.setText("Registration successful! You can now login.");
                usernameField.clear();
                passwordField.clear();
                confirmField.clear();
            } else {
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                statusLabel.setText("Registration failed! Please try again.");
            }
        });

        // Back to login
        backBtn.setOnAction(e -> showLoginScreen(stage));

        // Card
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(40));
        card.setMaxWidth(420);
        card.setStyle(
                "-fx-background-color: #1e2d3d;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 24, 0, 0, 6);"
        );
        card.getChildren().addAll(
                titleBox,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                confirmLabel,  confirmField,
                statusLabel,
                registerBtn,
                orLabel,
                backBtn
        );

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #1a252f;");

        Scene scene = new Scene(root, 680, 660);
        stage.setTitle("Hostel Management System - Register");
        stage.setScene(scene);
        stage.show();
    }

    // ═══════════════════════════════════════════════════════════
    // DATABASE METHODS
    // ═══════════════════════════════════════════════════════════

    // Check if user exists
    private boolean userExists(String username) {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Check login credentials
    private boolean checkLogin(String username, String password) {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            return false;
        }
    }

    // Register new user
    private boolean registerUser(String username, String password) {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Register error: " + e.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    // STYLE HELPERS
    // ═══════════════════════════════════════════════════════════
    private String inputStyle() {
        return "-fx-background-color: #243447;" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: #666666;" +
                "-fx-border-color: #2e4057;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 8 12 8 12;" +
                "-fx-font-size: 13px;";
    }

    private String primaryBtnStyle(String color) {
        return "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;" +
                "-fx-font-size: 13px;";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
