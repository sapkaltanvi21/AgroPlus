
package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import com.controller.AuthController;
import javafx.concurrent.Task;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class AdminAccessPage {

    private final String darkGreen = "#06231D";
    private final String green = "#076653";
    private final String lightGreen = "#E3EF26";
    private final String muted = "#66736A";

    private Stage primaryStage;
    private TextField adminEmail;
    private PasswordField adminPassword;
    private final AuthController authController = new AuthController();

    public void show(Stage stage) {

        primaryStage = stage;

        BorderPane root = new BorderPane();

        // BACKGROUND IMAGE

        try {

            Image bgImage = new Image(
                getClass().getResource(
                    "/assets/KrushiNext Farm Delivery Rider.png"
                ).toExternalForm()
            );

            BackgroundImage backgroundImage = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                    1, 1, true, true, false, true
                )
            );

            root.setBackground(new Background(backgroundImage));

        } catch (Exception ex) {
            System.out.println("Background image not found.");
        }

        // LEFT INFORMATION PANEL

        VBox leftPanel = new VBox(22);

        leftPanel.setAlignment(Pos.CENTER_LEFT);
        leftPanel.setPadding(new Insets(55));
        leftPanel.setPrefWidth(500);

        leftPanel.setStyle(
            "-fx-background-color: " + darkGreen + ";"
        );

        Label logo = new Label("🌿 KrushiNext");

        logo.setFont(
            Font.font("System", FontWeight.BOLD, 30)
        );

        logo.setTextFill(Color.WHITE);

        Label title = new Label(
            "Manage Smart.\nGrow Together."
        );

        title.setFont(
            Font.font("System", FontWeight.EXTRA_BOLD, 38)
        );

        title.setTextFill(Color.web(lightGreen));
        title.setWrapText(true);

        Label description = new Label(
            "Welcome to the KrushiNext Admin Portal. "
            + "Manage farmers, nurseries, crops and "
            + "agricultural activities from one place."
        );

        description.setFont(Font.font(16));
        description.setTextFill(Color.WHITE);
        description.setWrapText(true);

        Label feature1 = new Label("👨‍🌾  Manage Farmer Accounts");
        Label feature2 = new Label("🌱  Monitor Crop Activities");
        Label feature3 = new Label("📊  Track Platform Performance");

        for (Label feature : new Label[]{
            feature1, feature2, feature3
        }) {

            feature.setFont(Font.font(14));
            feature.setTextFill(Color.WHITE);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        leftPanel.getChildren().addAll(
            logo,
            spacer,
            title,
            description,
            feature1,
            feature2,
            feature3
        );

        // RIGHT LOGIN PANEL

        VBox rightPanel = new VBox();

        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(30));

        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        // LOGIN CARD

        VBox loginCard = new VBox(20);

        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(
            new Insets(40, 45, 40, 45)
        );

        loginCard.setMaxWidth(480);
        loginCard.setPrefWidth(480);
        loginCard.setPrefHeight(530);
        loginCard.setMaxHeight(530);

        loginCard.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 18;"
            + "-fx-effect: dropshadow(three-pass-box,"
            + "rgba(0,0,0,0.15),15,0,0,4);"
        );

        // HEADING

        Label heading = new Label("Admin Login");

        heading.setFont(
            Font.font("System", FontWeight.BOLD, 27)
        );

        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label(
            "Sign in to access your admin dashboard"
        );

        subtitle.setFont(Font.font(13));
        subtitle.setTextFill(Color.web(muted));

        // ADMIN EMAIL

        Label emailLabel = fieldLabel("Admin Email Address");

        adminEmail = new TextField();

        adminEmail.setPromptText("Enter your admin email");

        styleField(adminEmail);

        // ADMIN PASSWORD

        Label passwordLabel = fieldLabel("Password");

        adminPassword = new PasswordField();

        adminPassword.setPromptText("Enter your password");

        styleField(adminPassword);

        // LOGIN BUTTON

        Button loginButton = greenButton(
            "Login to Admin Dashboard"
        );

        loginButton.setMaxWidth(Double.MAX_VALUE);

       loginButton.setOnAction(e -> {

    String email = adminEmail.getText().trim();
    String password = adminPassword.getText();

    if (email.isEmpty() || password.isEmpty()) {

        showAlert(
            "Missing Details",
            "Please enter your email and password."
        );

        return;
    }

    loginButton.setDisable(true);
    loginButton.setText("Verifying Admin...");

    Task<Boolean> loginTask = new Task<>() {

        @Override
        protected Boolean call() {

            // Firebase Authentication
            if (!authController.signIn(email, password)) {
                return false;
            }

            // Verify Admin Role from Firestore
            return authController.verifyUserRole("admin");
        }
    };

    loginTask.setOnSucceeded(event -> {

        loginButton.setDisable(false);
        loginButton.setText("Login to Admin Dashboard");

        if (loginTask.getValue()) {

            // Admin Login Successful
            try {
                AdminPage adminPage = new AdminPage();
                String adminIdentifier = authController.getLocalId();
                if (adminIdentifier == null || adminIdentifier.isBlank()) {
                    adminIdentifier = authController.getUserEmail();
                }
                adminPage.setAdminIdentifier(adminIdentifier);
                adminPage.show(primaryStage);
            } catch (Exception ex) {
                ex.printStackTrace();
                authController.clearSession();
                showAlert(
                    "Dashboard Error",
                    ex.getMessage() == null
                        ? "Unable to open Admin Dashboard."
                        : ex.getMessage()
                );
            }

        } else {

            String error = authController.getErrorMessage();
            authController.clearSession();
            showAlert(
                "Admin Login Failed",
                error == null || error.isEmpty()
                    ? "Invalid email/password or this account is not registered as an Admin."
                    : error
            );
        }
            });

            loginTask.setOnFailed(event -> {

                loginButton.setDisable(false);
                loginButton.setText("Login to Admin Dashboard");

                showAlert(
                    "Login Error",
                    "Something went wrong. Please try again."
                );
            });

            Thread thread = new Thread(loginTask);
            thread.setDaemon(true);
            thread.start();
        });
        // BACK BUTTON

        Button backButton = new Button("← Back to Home");

        backButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: " + green + ";"
            + "-fx-font-weight: bold;"
            + "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {
            new HomePage().show(primaryStage);
        });

        // ADD COMPONENTS

        loginCard.getChildren().addAll(
            heading,
            subtitle,
            emailLabel,
            adminEmail,
            passwordLabel,
            adminPassword,
            loginButton,
            backButton
        );

        rightPanel.getChildren().add(loginCard);

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);

        BorderPane.setAlignment(
            loginCard,
            Pos.CENTER
        );

        Scene scene = new Scene(root, 1100, 700);

        primaryStage.setScene(scene);

        primaryStage.setTitle(
            "KrushiNext - Admin Login"
        );

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        primaryStage.show();
    }

    // FIELD LABEL

    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setFont(
            Font.font("System", FontWeight.BOLD, 13)
        );

        label.setTextFill(Color.web(darkGreen));

        return label;
    }

    // TEXT FIELD DESIGN

    private void styleField(TextField field) {

        field.setPrefHeight(45);

        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
            "-fx-background-color: #F5FAF1;"
            + "-fx-border-color: #D4E5D0;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10;"
        );
    }

    // GREEN BUTTON

    private Button greenButton(String text) {

        Button button = new Button(text);

        button.setPrefHeight(46);

        button.setStyle(
            "-fx-background-color: " + green + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 14;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;"
        );

        return button;
    }

    // ALERT

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
