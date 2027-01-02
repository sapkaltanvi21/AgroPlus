package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import com.controller.AuthController;
import javafx.application.Platform;
import javafx.concurrent.Task;
//import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class DeliveryPartnerAccessPage {

    private final String darkGreen = "#06231D";
    private final String green = "#076653";
    private final String lightGreen = "#E3EF26";
    private final String background = "#E2FBCE";
    private final String muted = "#66736A";

    private Stage primaryStage;
    private VBox formContent;

    private Button loginTab;
    private Button registerTab;

    private TextField loginEmail;
    private PasswordField loginPassword;

    private TextField fullName;
    private TextField mobileNumber;
    private TextField registerEmail;
    private PasswordField registerPassword;
    private final AuthController authController = new AuthController();

    public void show(Stage stage) {

        primaryStage = stage;

        BorderPane root = new BorderPane();
        StackPane appRoot = new StackPane();
        Image bgImage = new Image(
            getClass().getResource("/assets/KrushiNext Farm Delivery Rider.png").toExternalForm()
        );

        // LEFT SIDE INFORMATION PANEL

        // VBox leftPanel = new VBox(22);
        // leftPanel.setAlignment(Pos.CENTER_LEFT);
        // leftPanel.setPadding(new Insets(55));
        // leftPanel.setPrefWidth(500);

        // leftPanel.setStyle(
        //     "-fx-background-color: " + darkGreen + ";"
        // );

        // Label logo = new Label("🌿 KrushiNext");
        // logo.setFont(Font.font("System", FontWeight.BOLD, 31));
        // logo.setTextFill(Color.WHITE);

        // Label title = new Label(
        //     "Deliver Fresh.\nDeliver Smart."
        // );
        // title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 39));
        // title.setTextFill(Color.web(lightGreen));
        // title.setWrapText(true);

        // Label description = new Label(
        //     "Join our delivery network and help farmers "
        //     + "receive plants, seeds and agricultural products "
        //     + "on time."
        // );

        // description.setFont(Font.font(17));
        // description.setTextFill(Color.WHITE);
        // description.setWrapText(true);

        // Label feature1 = new Label("🚚  Manage delivery assignments");
        // Label feature2 = new Label("📦  Track pickup and delivery");
        // Label feature3 = new Label("📊  Monitor your delivery history");

        // for (Label feature : new Label[]{
        //     feature1, feature2, feature3
        // }) {
        //     feature.setFont(Font.font(15));
        //     feature.setTextFill(Color.WHITE);
        // }

        // leftPanel.getChildren().addAll(
        //     logo,
        //     new Region(),
        //     title,
        //     description,
        //     feature1,
        //     feature2,
        //     feature3
        // );

        // RIGHT SIDE LOGIN PANEL

        VBox rightPanel = new VBox(18);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(30));

        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        VBox loginCard = new VBox(16);
            loginCard.setAlignment(Pos.CENTER);
            loginCard.setPadding(new Insets(25, 40, 25, 40));
            loginCard.setMaxWidth(500);
            loginCard.setPrefWidth(500);
            loginCard.setPrefHeight(650);
            loginCard.setMaxHeight(650);
        loginCard.setStyle(
            "-fx-background-color: rgba(239,248,243,0.68);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.9);"
            + "-fx-border-width: 1.5;"
            + "-fx-border-radius: 18;"
            + "-fx-effect: dropshadow(three-pass-box, "
            + "rgba(0,38,25,0.22), 18, 0, 0, 5);"
        );

        Label heading = new Label("Delivery Partner Access");
        heading.setFont(Font.font("System", FontWeight.BOLD, 25));
        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label(
            "Login or create your delivery partner account"
        );
        subtitle.setFont(Font.font(14));
        subtitle.setTextFill(Color.web(muted));

        // LOGIN AND REGISTER TABS

        HBox tabs = new HBox(10);
        tabs.setAlignment(Pos.CENTER);

        loginTab = new Button("Login");
        registerTab = new Button("Register");

        loginTab.setMaxWidth(Double.MAX_VALUE);
        registerTab.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(loginTab, Priority.ALWAYS);
        HBox.setHgrow(registerTab, Priority.ALWAYS);

        tabs.getChildren().addAll(loginTab, registerTab);

        formContent = new VBox(15);
        formContent.setAlignment(Pos.CENTER_LEFT);

        loginTab.setOnAction(e -> showLoginForm());
        registerTab.setOnAction(e -> showRegisterForm());

        showLoginForm();

        Button backButton = new Button("← Back to Home");
        backButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: " + green + ";"
            + "-fx-font-weight: bold;"
            + "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {
            try {
                new HomePage().show(primaryStage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        loginCard.getChildren().addAll(
            heading,
            subtitle,
            tabs,
            formContent,
            backButton
        );

        rightPanel.getChildren().add(loginCard);
        // root.setLeft(leftPanel);
        root.setRight(rightPanel);
        appRoot.getChildren().add(root);
        GlassLoginEffect.addBackgroundImage(appRoot, bgImage, true);
        GlassLoginEffect.addBlurredLayer(appRoot, bgImage, loginCard, 1, true);

        // BorderPane.setAlignment(leftPanel, Pos.CENTER);
        BorderPane.setAlignment(rightPanel, Pos.CENTER);

        BorderPane.setMargin(rightPanel, new Insets(0, 50, 0, 0));


        BorderPane.setMargin(
            loginCard,
            new Insets(0, 0, 0, 50)
        );

        Scene scene = new Scene(appRoot, 1540, 790);

        primaryStage.setScene(scene);
        primaryStage.setTitle("KrushiNext - Delivery Partner Login");
        // ScreenUtil.setScreenSize(primaryStage);
        primaryStage.show();
    }

    // LOGIN FORM

private void showLoginForm() {

    formContent.getChildren().clear();

    loginTab.setStyle(activeTabStyle());
    registerTab.setStyle(inactiveTabStyle());

    Label emailLabel = fieldLabel("Email Address");

    loginEmail = new TextField();
    loginEmail.setPromptText("Enter your email");
    styleField(loginEmail);

    Label passwordLabel = fieldLabel("Password");

    loginPassword = new PasswordField();
    loginPassword.setPromptText("Enter your password");
    styleField(loginPassword);

    Button loginButton = greenButton("Login to Dashboard");
    loginButton.setMaxWidth(Double.MAX_VALUE);

    loginButton.setOnAction(e -> {

        String email = loginEmail.getText().trim();
        String password = loginPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert(
                "Missing Details",
                "Please enter your email and password."
            );
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Logging in...");

        Task<Boolean> loginTask = new Task<>() {

            @Override
            protected Boolean call() {

                if (!authController.signIn(email, password)) {
                    return false;
                }

                return authController.verifyUserRole("delivery");
            }
        };

        loginTask.setOnSucceeded(event -> {

            loginButton.setDisable(false);
            loginButton.setText("Login to Dashboard");

            if (loginTask.getValue()) {

                new DeliveryPartnerDashboard(authController.getLocalId()).show(primaryStage);

            } else {

                showAlert(
                    "Login Failed",
                    authController.getErrorMessage()
                );
            }
        });

        loginTask.setOnFailed(event -> {

            loginButton.setDisable(false);
            loginButton.setText("Login to Dashboard");

            showAlert(
                "Login Error",
                "Something went wrong. Please try again."
            );
        });

        Thread thread = new Thread(loginTask);
        thread.setDaemon(true);
        thread.start();
    });

    formContent.getChildren().addAll(
        emailLabel,
        loginEmail,
        passwordLabel,
        loginPassword,
        loginButton
    );
}

    // REGISTER FORM
private void showRegisterForm() {

    formContent.getChildren().clear();

    loginTab.setStyle(inactiveTabStyle());
    registerTab.setStyle(activeTabStyle());

    Label nameLabel = fieldLabel("Full Name");

    fullName = new TextField();
    fullName.setPromptText("Enter your full name");
    styleField(fullName);

    Label mobileLabel = fieldLabel("Mobile Number");

    mobileNumber = new TextField();
    mobileNumber.setPromptText("Enter your mobile number");
    styleField(mobileNumber);

    Label emailLabel = fieldLabel("Email Address");

    registerEmail = new TextField();
    registerEmail.setPromptText("Enter your email");
    styleField(registerEmail);

    Label passwordLabel = fieldLabel("Create Password");

    registerPassword = new PasswordField();
    registerPassword.setPromptText("Create a password");
    styleField(registerPassword);

    Button registerButton = greenButton("Create Account");
    registerButton.setMaxWidth(Double.MAX_VALUE);

    registerButton.setOnAction(e -> {

        String name = fullName.getText().trim();
        String mobile = mobileNumber.getText().trim();
        String email = registerEmail.getText().trim();
        String password = registerPassword.getText();

        if (name.isEmpty() || mobile.isEmpty()
                || email.isEmpty() || password.isEmpty()) {

            showAlert(
                "Missing Details",
                "Please fill in all the registration fields."
            );
            return;
        }

        if (!mobile.matches("[0-9]{10}")) {
            showAlert(
                "Invalid Mobile Number",
                "Please enter a valid 10-digit mobile number."
            );
            return;
        }

        if (password.length() < 6) {
            showAlert(
                "Weak Password",
                "Password must contain at least 6 characters."
            );
            return;
        }

        registerButton.setDisable(true);
        registerButton.setText("Creating Account...");

        Task<Boolean> registerTask = new Task<>() {

            @Override
            protected Boolean call() {

                if (!authController.signUp(email, password)) {
                    return false;
                }

                return authController.saveUserProfile(
                    name,
                    mobile,
                    email,
                    "delivery"
                );
            }
        };

        registerTask.setOnSucceeded(event -> {

            registerButton.setDisable(false);
            registerButton.setText("Create Account");

            if (registerTask.getValue()) {

                showAlert(
                    "Registration Successful",
                    "Your Delivery Partner account has been created successfully!"
                );

                showLoginForm();

            } else {

                showAlert(
                    "Registration Failed",
                    authController.getErrorMessage()
                );
            }
        });

        registerTask.setOnFailed(event -> {

            registerButton.setDisable(false);
            registerButton.setText("Create Account");

            showAlert(
                "Registration Error",
                "Unable to create account. Please try again."
            );
        });

        Thread thread = new Thread(registerTask);
        thread.setDaemon(true);
        thread.start();
    });

    formContent.getChildren().addAll(
        nameLabel,
        fullName,
        mobileLabel,
        mobileNumber,
        emailLabel,
        registerEmail,
        passwordLabel,
        registerPassword,
        registerButton
    );
}

    // REUSABLE DESIGN METHODS

    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setFont(Font.font("System", FontWeight.BOLD, 14));
        label.setTextFill(Color.web(darkGreen));

        return label;
    }

    private void styleField(TextField field) {

        field.setPrefHeight(42);

        field.setStyle(
            "-fx-background-color: #F5FAF1;"
            + "-fx-border-color: #D4E5D0;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10;"
        );
    }

    private Button greenButton(String text) {

        Button button = new Button(text);

        button.setPrefHeight(45);

        button.setStyle(
            "-fx-background-color: " + green + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 15;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 8;"
            + "-fx-cursor: hand;"
        );

        return button;
    }

    private String activeTabStyle() {

        return
            "-fx-background-color: " + green + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
    }

    private String inactiveTabStyle() {

        return
            "-fx-background-color: #EAF3E7;"
            + "-fx-text-fill: " + darkGreen + ";"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
