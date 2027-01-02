package com.view;

import com.controller.AuthController;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class FarmerAccessPage {

    private final String green = "#08784F";
    private final String darkGreen = "#06452F";

    private VBox formContent;
    private Button registerTab;
    private Button loginTab;

    private boolean isLogin = false;
    private Stage primaryStage;

    // ==========================================
    // MAIN PAGE
    // ==========================================

    public void show(Stage stage) {

        this.primaryStage = stage;

        StackPane root = new StackPane();
        Image backgroundImageForGlass = null;

        // BACK TO HOME BUTTON
        Button backButton = new Button("← Back to Home");

        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        backButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + darkGreen + ";" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 18;" +
                "-fx-cursor: hand;"
        );

        backButton.setOnAction(e ->
                new HomePage().show(primaryStage)
        );

        // BACKGROUND IMAGE

        var imageURL = getClass().getResource(
                "/assets/backgroundImage.png"
        );

        if (imageURL != null) {

            Image backgroundImage1 = new Image(
                    imageURL.toExternalForm(),
                    false
            );
            backgroundImageForGlass = backgroundImage1;

            if (backgroundImage1.isError()) {

                System.out.println(
                        "Image loading error: "
                        + backgroundImage1.getException()
                );

            } else {

                ImageView background = new ImageView(
                        backgroundImage1
                );

                background.setPreserveRatio(false);

                background.fitWidthProperty().bind(
                        root.widthProperty()
                );

                background.fitHeightProperty().bind(
                        root.heightProperty()
                );

                root.getChildren().add(background);
            }

        } else {

            System.out.println(
                    "BACKGROUND IMAGE NOT FOUND IN RESOURCES!"
            );

            root.setStyle(
                    "-fx-background-color: linear-gradient(to right, #dcefdc, #6da77c);"
            );
        }

        // DARK OVERLAY

        Rectangle overlay = new Rectangle();

        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());

        overlay.setFill(
                Color.rgb(0, 30, 15, 0.12)
        );

        root.getChildren().add(overlay);

        // MAIN LAYOUT

        HBox mainLayout = new HBox();

        mainLayout.setAlignment(Pos.CENTER_LEFT);
        mainLayout.setPadding(
                new Insets(25, 20, 15, 20)
        );

        mainLayout.setSpacing(25);

        mainLayout.prefWidthProperty().bind(
                root.widthProperty()
        );

        mainLayout.prefHeightProperty().bind(
                root.heightProperty()
        );

        // LOGIN CARD

        VBox card = new VBox(10);

        card.setPrefWidth(370);
        card.setMinWidth(370);
        card.setMaxWidth(370);

        card.setPrefHeight(550);
        card.setMinHeight(550);
        card.setMaxHeight(550);

        card.setPadding(
                new Insets(10, 25, 10, 25)
        );

        card.setAlignment(Pos.CENTER_LEFT);

        card.setStyle(
                "-fx-background-color: rgba(239,248,243,0.68);" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;" +
                "-fx-border-color: rgba(255,255,255,0.9);" +
                "-fx-border-width: 1.5;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,38,25,0.22), 18, 0.15, 0, 5);"
        );

        // HEADING

        Label heading = new Label(
                "Welcome, Farmer! 🌱"
        );

        heading.setFont(
                Font.font("Arial", FontWeight.BOLD, 26)
        );

        heading.setTextFill(
                Color.web(darkGreen)
        );

        Label subtitle = new Label(
                "Join KrushiNext and grow smarter."
        );

        subtitle.setFont(
                Font.font("Arial", 15)
        );

        subtitle.setTextFill(
                Color.web("#63766A")
        );

        // LOGIN AND REGISTER TABS

        HBox tabs = new HBox(10);

        loginTab = new Button("Login");
        registerTab = new Button("Register");

        loginTab.setMaxWidth(Double.MAX_VALUE);
        registerTab.setMaxWidth(Double.MAX_VALUE);

        loginTab.setPrefHeight(42);
        registerTab.setPrefHeight(42);

        loginTab.setMinWidth(0);
        registerTab.setMinWidth(0);

        HBox.setHgrow(loginTab, Priority.ALWAYS);
        HBox.setHgrow(registerTab, Priority.ALWAYS);

        tabs.getChildren().addAll(
                loginTab,
                registerTab
        );

        formContent = new VBox(13);

        registerTab.setOnAction(e ->
                showRegisterForm()
        );

        loginTab.setOnAction(e ->
                showLoginForm()
        );

        // INITIAL SCREEN

        updateTabs();
        showLoginForm();

        card.getChildren().addAll(
                heading,
                subtitle,
                tabs,
                formContent
        );

        // BACK BUTTON DESIGN

        backButton.setPrefWidth(370);
        backButton.setPrefHeight(42);

        backButton.setStyle(
                "-fx-background-color: " + green + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        );

        backButton.setOnMouseEntered(e ->
                backButton.setStyle(
                        "-fx-background-color: " + darkGreen + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
                )
        );

        backButton.setOnMouseExited(e ->
                backButton.setStyle(
                        "-fx-background-color: " + green + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
                )
        );

        // CARD CONTAINER

        VBox cardContainer = new VBox(15);

        cardContainer.setAlignment(Pos.CENTER);

        cardContainer.getChildren().addAll(
                card,
                backButton
        );

        mainLayout.getChildren().add(cardContainer);

        root.getChildren().add(mainLayout);
        if (backgroundImageForGlass != null && !backgroundImageForGlass.isError()) {
                GlassLoginEffect.addBlurredLayer(root, backgroundImageForGlass, card, 1, false);
        }

        // SCENE AND STAGE

        Scene scene = new Scene(root, 1540, 790);
        //  ScreenUtil.setScreenSize(primaryStage);

        stage.setTitle(
                "KrushiNext - Farmer Access"
        );

        stage.setMinWidth(700);
        stage.setMinHeight(600);

        stage.setScene(scene);
        stage.show();
    }


    // ==========================================
    // REGISTER FORM
    // ==========================================

    private void showRegisterForm() {

        isLogin = false;

        updateTabs();

        formContent.getChildren().clear();

        TextField nameField = createTextField(
                "👤  Full Name"
        );

        TextField mobileField = createTextField(
                "📱  Mobile Number"
        );

        TextField emailField = createTextField(
                "✉  Email Address"
        );

        PasswordField passwordField = createPasswordField(
                "🔒  Create Password"
        );

        PasswordField confirmPasswordField = createPasswordField(
                "🔒  Confirm Password"
        );

        Button registerButton = createMainButton(
                "Create Farmer Account"
        );

        Label bottomText = new Label(
                "Already have an account? Login"
        );

        bottomText.setTextFill(
                Color.web(green)
        );

        bottomText.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        bottomText.setOnMouseClicked(e ->
                showLoginForm()
        );

        // REGISTER BUTTON ACTION

        registerButton.setOnAction(e -> {

            String name = nameField.getText().trim();

            String mobile = mobileField.getText().trim();

            String email = emailField.getText().trim();

            String password = passwordField.getText();

            String confirmPassword =
                    confirmPasswordField.getText();

            // VALIDATION

            if (name.isEmpty() ||
                    mobile.isEmpty() ||
                    email.isEmpty() ||
                    password.isEmpty() ||
                    confirmPassword.isEmpty()) {

                showAlert(
                        "Missing Details",
                        "Please fill in all the fields."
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

            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
            )) {

                showAlert(
                        "Invalid Email",
                        "Please enter a valid email address."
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

            System.out.println("Password Length: " + password.length());
            System.out.println("Confirm Password Length: " + confirmPassword.length());System.out.println("Passwords Match: " + password.equals(confirmPassword));
            if (!password.equals(confirmPassword)) {

                showAlert(
                        "Password Mismatch",
                        "Both passwords must be the same."
                );

                return;
            }

            // FIREBASE REGISTRATION

            registerButton.setDisable(true);

            registerButton.setText(
                    "Creating Account..."
            );

            AuthController authController =
                    new AuthController();

     Task<Boolean> registerTask = new Task<>() {

    @Override
    protected Boolean call() {

        // STEP 1: TRY NEW REGISTRATION

        boolean registered =
                authController.signUp(
                        email,
                        password
                );

        // STEP 2: IF ACCOUNT ALREADY EXISTS

        if (!registered) {

            String error =
                    authController.getErrorMessage();

            if (error != null &&
                    (error.contains("EMAIL_EXISTS") ||
                     error.equals("This email is already registered."))) {

                System.out.println("Account already exists. Trying login...");

                boolean loggedIn =
                        authController.signIn(
                                email,
                                password
                        );

                if (!loggedIn) {

                    System.out.println("Existing account login failed.");

                    return false;
                }

                System.out.println("Existing account login successful.");

            } else {

                System.out.println("Registration Error: " + error);

                return false;
            }
        }

        // STEP 3: SAVE FARMER PROFILE

        boolean profileSaved =
                authController.saveUserProfile(
                        name,
                        mobile,
                        email,
                        "farmer"
                );

        if (profileSaved) {

            System.out.println("Farmer profile saved successfully!");

        } else {

            System.out.println(
                    "Profile Save Failed: "
                    + authController.getErrorMessage()
            );
        }

        return profileSaved;
    }
};

            registerTask.setOnSucceeded(event -> {

                registerButton.setDisable(false);

                registerButton.setText(
                        "Create Farmer Account"
                );

                if (registerTask.getValue()) {

                    showAlert(
                            "Registration Successful",
                            "Your Farmer account has been created successfully!\n\nPlease login to continue."
                    );

                    showLoginForm();

                } else {

                    String error =
                            authController.getErrorMessage();

                    showAlert(
                            "Registration Failed",
                            error == null || error.isEmpty()
                                    ? "Unable to create your account. Please try again."
                                    : error
                    );
                }
            });

            registerTask.setOnFailed(event -> {

                registerButton.setDisable(false);

                registerButton.setText(
                        "Create Farmer Account"
                );

                registerTask.getException().printStackTrace();

                showAlert(
                        "Registration Error",
                        "Something went wrong during registration."
                );
            });

            Thread thread = new Thread(registerTask);

            thread.setDaemon(true);

            thread.start();
        });

        formContent.getChildren().addAll(
                nameField,
                mobileField,
                emailField,
                passwordField,
                confirmPasswordField,
                registerButton,
                bottomText
        );
    }


    // ==========================================
    // LOGIN FORM
    // ==========================================

    private void showLoginForm() {

        isLogin = true;

        updateTabs();

        formContent.getChildren().clear();

        TextField emailField = createTextField(
                "✉  Email Address"
        );

        PasswordField passwordField = createPasswordField(
                "🔒  Password"
        );

        // CheckBox rememberMe = new CheckBox(
        //         "Keep me logged in"
        // );

        // rememberMe.setStyle(
        //         "-fx-text-fill: #52665A; -fx-font-size: 13px;"
        // );

        Button loginButton = createMainButton(
                "Login to KrushiNext"
        );

        Label bottomText = new Label(
                "New to KrushiNext? Create an account"
        );

        bottomText.setTextFill(
                Color.web(green)
        );

        bottomText.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        bottomText.setOnMouseClicked(e ->
                showRegisterForm()
        );

        // LOGIN BUTTON ACTION

        loginButton.setOnAction(e -> {

            String email = emailField.getText().trim();

            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {

                showAlert(
                        "Missing Details",
                        "Please enter your email and password."
                );

                return;
            }

            loginButton.setDisable(true);

            loginButton.setText(
                    "Logging in..."
            );

            AuthController authController =
                    new AuthController();

            Task<Boolean> loginTask = new Task<>() {

                @Override
                protected Boolean call() {

                    // STEP 1: FIREBASE LOGIN

                    boolean loggedIn =
                            authController.signIn(
                                    email,
                                    password
                            );

                    if (!loggedIn) {
                        return false;
                    }

                    // STEP 2: VERIFY FARMER ROLE

                    return authController.verifyUserRole(
                            "farmer"
                    );
                }
            };

            loginTask.setOnSucceeded(event -> {

                loginButton.setDisable(false);

                loginButton.setText(
                        "Login to KrushiNext"
                );

                if (loginTask.getValue()) {

                    try {

                        // STEP 3: OPEN FARMER DASHBOARD

                        FarmerDashboard dashboard = new FarmerDashboard(authController);

                        dashboard.show(primaryStage);

                    } catch (Exception ex) {

                        ex.printStackTrace();

                        authController.clearSession();

                        showAlert(
                                "Dashboard Error",
                                ex.getMessage() == null
                                        ? "Unable to open Farmer Dashboard."
                                        : ex.getMessage()
                        );
                    }

                } else {

                    String error =
                            authController.getErrorMessage();

                    authController.clearSession();

                    showAlert(
                            "Login Failed",
                            error == null || error.isEmpty()
                                    ? "Invalid email/password or this account is not registered as a Farmer."
                                    : error
                    );
                }
            });

            loginTask.setOnFailed(event -> {

                loginButton.setDisable(false);

                loginButton.setText(
                        "Login to KrushiNext"
                );

                loginTask.getException().printStackTrace();

                showAlert(
                        "Login Error",
                        "Something went wrong during login."
                );
            });

            Thread thread = new Thread(loginTask);

            thread.setDaemon(true);

            thread.start();
        });

        formContent.getChildren().addAll(
                emailField,
                passwordField,
                loginButton,
                bottomText
        );
    }


    // ==========================================
    // TEXT FIELD DESIGN
    // ==========================================

    private TextField createTextField(String prompt) {

        TextField field = new TextField();

        field.setPromptText(prompt);

        field.setPrefHeight(45);

        field.setFont(
                Font.font("Arial", 14)
        );

        field.setStyle(
                "-fx-background-color: #F4F8F4;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: #D5E4D8;" +
                "-fx-padding: 10;" +
                "-fx-text-fill: #244A35;"
        );

        return field;
    }


    private PasswordField createPasswordField(String prompt) {

        PasswordField field = new PasswordField();

        field.setPromptText(prompt);

        field.setPrefHeight(45);

        field.setFont(
                Font.font("Arial", 14)
        );

        field.setStyle(
                "-fx-background-color: #F4F8F4;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: #D5E4D8;" +
                "-fx-padding: 10;"
        );

        return field;
    }


    // ==========================================
    // MAIN BUTTON DESIGN
    // ==========================================

    private Button createMainButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setPrefHeight(48);

        button.setFont(
                Font.font("Arial", FontWeight.BOLD, 15)
        );

        button.setStyle(
                "-fx-background-color: " + green + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: " + darkGreen + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: " + green + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
                )
        );

        return button;
    }


    // ==========================================
    // TAB DESIGN
    // ==========================================

    private void updateTabs() {

        if (isLogin) {

            loginTab.setStyle(
                    "-fx-background-color: " + green + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 9;"
            );

            registerTab.setStyle(
                    "-fx-background-color: #EAF3EB;" +
                    "-fx-text-fill: " + darkGreen + ";" +
                    "-fx-background-radius: 9;"
            );

        } else {

            registerTab.setStyle(
                    "-fx-background-color: " + green + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 9;"
            );

            loginTab.setStyle(
                    "-fx-background-color: #EAF3EB;" +
                    "-fx-text-fill: " + darkGreen + ";" +
                    "-fx-background-radius: 9;"
            );
        }
    }


    // ==========================================
    // ALERT MESSAGE
    // ==========================================

    private void showAlert(String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }


    // ==========================================
    // FEATURE CARD
    // ==========================================

    private VBox featureCard(String title, String imageName) {

        VBox feature = new VBox(7);

        feature.setAlignment(Pos.CENTER);

        feature.setPrefSize(150, 105);

        feature.setMinSize(130, 100);

        feature.setMaxSize(150, 105);

        feature.setPadding(
                new Insets(8)
        );

        String path = "/assets/" + imageName;

        var imageURL = getClass().getResource(path);

        if (imageURL != null) {

            Image image = new Image(
                    imageURL.toExternalForm()
            );

            ImageView imageView = new ImageView(image);

            imageView.setFitWidth(48);

            imageView.setFitHeight(48);

            imageView.setPreserveRatio(true);

            feature.getChildren().add(imageView);

        } else {

            System.out.println(
                    "Feature image not found: " + path
            );
        }

        Label name = new Label(title);

        name.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        name.setTextFill(
                Color.web(darkGreen)
        );

        feature.getChildren().add(name);

        feature.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 13;" +
                "-fx-border-radius: 13;" +
                "-fx-border-color: #DCEBDD;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 7, 0.1, 0, 2);"
        );

        return feature;
    }
}
