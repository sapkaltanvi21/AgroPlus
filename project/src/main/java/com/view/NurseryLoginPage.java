
package com.view;

import com.controller.AuthController;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class NurseryLoginPage {

    private final String darkGreen = "#004D20";
    private final String green = "#08752E";
    private final String muted = "#66736A";

    private Stage primaryStage;

    private VBox formContent;

    private Button loginTab;
    private Button registerTab;

    private TextField loginEmail;
    private PasswordField loginPassword;

    private TextField fullName;
    private TextField nurseryName;
    private TextField mobileNumber;
    private TextField registerEmail;
    private PasswordField registerPassword;

    private Button loginButton;
    private Button registerButton;

    // ===========================    // SHOW PAGE
    // ===========================
    public void show(Stage stage) {

        primaryStage = stage;

        BorderPane root = new BorderPane();

        // BACKGROUND IMAGE

        try {

            var imageUrl = getClass().getResource(
                "/assets/NurseryLoginPageBackgorund.jpeg"
            );

            if (imageUrl != null) {

                Image bgImage = new Image(
                    imageUrl.toExternalForm()
                );

                BackgroundImage background = new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(
                        1, 1, true, true, false, true
                    )
                );

                root.setBackground(
                    new Background(background)
                );

            } else {

                root.setStyle(
                    "-fx-background-color: #DCEFCF;"
                );
            }

        } catch (Exception ex) {

            root.setStyle(
                "-fx-background-color: #DCEFCF;"
            );

            System.out.println(
                "Background image could not load."
            );
        }

        // MAIN CONTAINER

        HBox mainContainer = new HBox();

        mainContainer.setAlignment(Pos.CENTER);

        // LEFT PANEL

        VBox leftPanel = new VBox(22);

        leftPanel.setAlignment(Pos.CENTER_LEFT);

        leftPanel.setPadding(
            new Insets(50, 45, 50, 65)
        );

        leftPanel.setPrefWidth(520);

        // RIGHT PANEL

        VBox rightPanel = new VBox();

        rightPanel.setAlignment(Pos.CENTER);

        rightPanel.setPadding(
            new Insets(30)
        );

        HBox.setHgrow(
            rightPanel,
            Priority.ALWAYS
        );

        // LOGIN CARD

        VBox loginCard = new VBox(15);

        loginCard.setAlignment(Pos.CENTER);

        loginCard.setPadding(
            new Insets(25, 40, 25, 40)
        );

        loginCard.setMinWidth(490);
        loginCard.setPrefWidth(490);
        loginCard.setMaxWidth(490);

        loginCard.setMinHeight(550);
        loginCard.setPrefHeight(550);
        loginCard.setMaxHeight(550);

        loginCard.setStyle(
            "-fx-background-color: rgba(255,255,255,0.97);"
            + "-fx-background-radius: 20;"
            + "-fx-effect: dropshadow(three-pass-box,"
            + "rgba(0,0,0,0.20),20,0,0,5);"
        );

        // HEADING

        Label heading = new Label(
            "Nursery Dashboard Access"
        );

        heading.setFont(
            Font.font(
                "System",
                FontWeight.BOLD,
                25
            )
        );

        heading.setTextFill(
            Color.web(darkGreen)
        );

        Label subtitle = new Label(
            "Login or create your nursery account"
        );

        subtitle.setFont(
            Font.font(13)
        );

        subtitle.setTextFill(
            Color.web(muted)
        );

        // TABS

        HBox tabs = new HBox(8);

        tabs.setAlignment(Pos.CENTER);

        loginTab = new Button("Login");

        registerTab = new Button("Register");

        loginTab.setMaxWidth(
            Double.MAX_VALUE
        );

        registerTab.setMaxWidth(
            Double.MAX_VALUE
        );

        HBox.setHgrow(
            loginTab,
            Priority.ALWAYS
        );

        HBox.setHgrow(
            registerTab,
            Priority.ALWAYS
        );

        tabs.getChildren().addAll(
            loginTab,
            registerTab
        );

        // FORM CONTENT

        formContent = new VBox(10);

        formContent.setAlignment(
            Pos.TOP_LEFT
        );

        formContent.setFillWidth(true);

        // SCROLL PANE

        ScrollPane formScroll = new ScrollPane();

        formScroll.setContent(formContent);

        formScroll.setFitToWidth(true);

        formScroll.setFitToHeight(false);

        formScroll.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        formScroll.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        formScroll.setPrefHeight(300);
        formScroll.setMinHeight(300);
        formScroll.setMaxHeight(300);

        formScroll.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-background: transparent;"
            + "-fx-border-color: transparent;"
        );

        // TAB ACTIONS

        loginTab.setOnAction(
            e -> showLoginForm()
        );

        registerTab.setOnAction(
            e -> showRegisterForm()
        );

        // BACK BUTTON

        Button backButton = new Button(
            "←  Back to Home"
        );

        backButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: " + green + ";"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 14;"
            + "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {

            new HomePage().show(primaryStage);

        });

        // ADD COMPONENTS

        loginCard.getChildren().addAll(
            heading,
            subtitle,
            tabs,
            formScroll,
            backButton
        );

        rightPanel.getChildren().add(
            loginCard
        );

        mainContainer.getChildren().addAll(
            leftPanel,
            rightPanel
        );

        root.setCenter(
            mainContainer
        );

        // DEFAULT FORM

        showLoginForm();

        Scene scene = new Scene(
            root,
            1200,
            750
        );

        primaryStage.setScene(scene);

        primaryStage.setTitle(
            "KrushiNext - Nursery Login"
        );

        primaryStage.setMinWidth(950);

        primaryStage.setMinHeight(650);

        primaryStage.show();
    }

    // ===========================    // LOGIN FORM
    // ===========================
    private void showLoginForm() {

        formContent.getChildren().clear();

        loginTab.setStyle(
            activeTabStyle()
        );

        registerTab.setStyle(
            inactiveTabStyle()
        );

        Label emailLabel = fieldLabel(
            "Email Address"
        );

        loginEmail = new TextField();

        loginEmail.setPromptText(
            "Enter your email"
        );

        styleField(loginEmail);

        Label passwordLabel = fieldLabel(
            "Password"
        );

        loginPassword = new PasswordField();

        loginPassword.setPromptText(
            "Enter your password"
        );

        styleField(loginPassword);

        loginButton = greenButton(
            "Login to Dashboard"
        );

        loginButton.setOnAction(
            e -> loginNursery()
        );

        formContent.getChildren().addAll(
            emailLabel,
            loginEmail,
            passwordLabel,
            loginPassword,
            loginButton
        );
    }

    // ===========================    // REGISTER FORM
    // ===========================
    private void showRegisterForm() {

        formContent.getChildren().clear();

        loginTab.setStyle(
            inactiveTabStyle()
        );

        registerTab.setStyle(
            activeTabStyle()
        );

        Label nameLabel = fieldLabel(
            "Owner Full Name"
        );

        fullName = new TextField();

        fullName.setPromptText(
            "Enter owner name"
        );

        styleField(fullName);

        Label nurseryLabel = fieldLabel(
            "Nursery Name"
        );

        nurseryName = new TextField();

        nurseryName.setPromptText(
            "Enter nursery name"
        );

        styleField(nurseryName);

        Label mobileLabel = fieldLabel(
            "Mobile Number"
        );

        mobileNumber = new TextField();

        mobileNumber.setPromptText(
            "Enter mobile number"
        );

        styleField(mobileNumber);

        Label emailLabel = fieldLabel(
            "Email Address"
        );

        registerEmail = new TextField();

        registerEmail.setPromptText(
            "Enter your email"
        );

        styleField(registerEmail);

        Label passwordLabel = fieldLabel(
            "Create Password"
        );

        registerPassword = new PasswordField();

        registerPassword.setPromptText(
            "Create a password"
        );

        styleField(registerPassword);

        registerButton = greenButton(
            "Create Nursery Account"
        );

        registerButton.setOnAction(
            e -> registerNursery()
        );

        formContent.getChildren().addAll(
            nameLabel,
            fullName,
            nurseryLabel,
            nurseryName,
            mobileLabel,
            mobileNumber,
            emailLabel,
            registerEmail,
            passwordLabel,
            registerPassword,
            registerButton
        );
    }

    // ===========================    // NURSERY REGISTRATION
    // ===========================
    private void registerNursery() {

        String name = fullName.getText().trim();

        String nursery = nurseryName.getText().trim();

        String mobile = mobileNumber.getText().trim();

        String email = registerEmail.getText().trim();

        String password = registerPassword.getText();

        // VALIDATION

        if (name.isEmpty()
                || nursery.isEmpty()
                || mobile.isEmpty()
                || email.isEmpty()
                || password.isEmpty()) {

            showAlert(
                "Missing Details",
                "Please fill in all registration fields."
            );

            return;
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            showAlert(
                "Invalid Email",
                "Please enter a valid email address."
            );

            return;
        }

        if (!mobile.matches("[0-9]{10}")) {

            showAlert(
                "Invalid Mobile",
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

        registerButton.setText(
            "Creating Account..."
        );

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() {

                AuthController auth = new AuthController();

                // Creates a new Auth account, or signs in to the existing one
                // so a previously failed Firestore profile write can be retried.
                if (!auth.authenticateForRegistration(email, password)) {
                    throw new RuntimeException(auth.getErrorMessage());
                }

                boolean saved = auth.saveRegistrationProfile(
                    name,
                    nursery,
                    mobile,
                    email,
                    "nursery"
                );

                if (!saved) {

                    throw new RuntimeException(
                        "Account created, but profile saving failed: "
                        + auth.getErrorMessage()
                    );
                }

                return true;
            }
        };

        task.setOnSucceeded(e -> {

            registerButton.setDisable(false);

            registerButton.setText(
                "Create Nursery Account"
            );

            showAlert(
                "Registration Successful",
                "Your Nursery account has been created successfully!"
            );

            showLoginForm();

            loginEmail.setText(email);

        });

        task.setOnFailed(e -> {

            registerButton.setDisable(false);

            registerButton.setText(
                "Create Nursery Account"
            );

            Throwable exception = task.getException();

            showAlert(
                "Registration Failed",
                exception != null
                    ? exception.getMessage()
                    : "Something went wrong. Please try again."
            );

        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);

        thread.start();
    }

    // ===========================    // NURSERY LOGIN
    // ===========================
    private void loginNursery() {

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

        loginButton.setText(
            "Please Wait..."
        );

        Task<String> task = new Task<>() {

            @Override
            protected String call() {

                AuthController auth = new AuthController();

                // STEP 1: FIREBASE LOGIN

                boolean loggedIn = auth.signIn(
                    email,
                    password
                );

                if (!loggedIn) {

                    throw new RuntimeException(
                        auth.getErrorMessage()
                    );
                }

                // STEP 2: GET USER ROLE

                String role = auth.getUserRole();

                if (role == null) {

                    throw new RuntimeException(
                        auth.getErrorMessage()
                    );
                }

                // STEP 3: VERIFY NURSERY ROLE

                if (!role.equalsIgnoreCase("nursery")) {

                    throw new RuntimeException(
                        "Access denied! This account is not registered as a Nursery."
                    );
                }

                String nurseryUid = auth.getLocalId();
                if (nurseryUid == null || nurseryUid.isBlank()) {
                    throw new RuntimeException("Firebase did not return a nursery owner UID.");
                }
                return nurseryUid;
            }
        };

            task.setOnSucceeded(e -> {

            loginButton.setDisable(false);

            loginButton.setText(
                "Login to Dashboard"
            );

            if (!com.config.FirebaseConfig.getFirebaseConfig()) {
                showAlert(
                    "Firebase Configuration Missing",
                    "Nursery dashboard needs Firebase. Set FIREBASE_SERVICE_ACCOUNT to the path of your Firebase service-account JSON file, then restart the app."
                );
                return;
            }

            showAlert(
                "Login Successful",
                "Welcome to KrushiNext Nursery Dashboard!"
            );

            String nurseryUid = task.getValue();
            if (nurseryUid == null || nurseryUid.isBlank()) {
                showAlert("Login Failed", "Firebase did not return a nursery owner UID.");
                return;
            }

            NurseryDashboard dashboard =
                new NurseryDashboard(nurseryUid);

            dashboard.show(primaryStage);

        });

        task.setOnFailed(e -> {

            loginButton.setDisable(false);

            loginButton.setText(
                "Login to Dashboard"
            );

            Throwable exception = task.getException();

            showAlert(
                "Login Failed",
                exception != null
                    ? exception.getMessage()
                    : "Something went wrong. Please try again."
            );

        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);

        thread.start();
    }

    // ===========================    // FIELD LABEL
    // ===========================
    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setFont(
            Font.font(
                "System",
                FontWeight.BOLD,
                13
            )
        );

        label.setTextFill(
            Color.web(darkGreen)
        );

        return label;
    }

    // ===========================    // FIELD STYLE
    // ===========================
    private void styleField(TextField field) {

        field.setPrefHeight(42);

        field.setMinHeight(42);

        field.setMaxWidth(
            Double.MAX_VALUE
        );

        field.setStyle(
            "-fx-background-color: #F5FAF1;"
            + "-fx-border-color: #D4E5D0;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10;"
            + "-fx-font-size: 13;"
        );
    }

    // ===========================    // GREEN BUTTON
    // ===========================
    private Button greenButton(String text) {

        Button button = new Button(text);

        button.setPrefHeight(45);

        button.setMinHeight(45);

        button.setMaxWidth(
            Double.MAX_VALUE
        );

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

    // ===========================    // ACTIVE TAB
    // ===========================
    private String activeTabStyle() {

        return
            "-fx-background-color: " + green + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
    }

    // ===========================    // INACTIVE TAB
    // ===========================
    private String inactiveTabStyle() {

        return
            "-fx-background-color: #EAF3E7;"
            + "-fx-text-fill: " + darkGreen + ";"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
    }

    // ===========================    // ALERT
    // ===========================
    private void showAlert(
            String title,
            String message) {

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
