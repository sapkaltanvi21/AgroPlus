
package com.view;

//import java.io.File;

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
    
    public void show(Stage stage) {
        this.primaryStage=stage;


        StackPane root = new StackPane();
        // BACK TO HOME BUTTON
                Button backButton = new Button("← Back to Home");

                backButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
                backButton.setStyle(
                        "-fx-background-color: white;" +
                        "-fx-text-fill: " + darkGreen + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;"
                );

                backButton.setOnAction(e -> {
                new HomePage().show(primaryStage);
                });

// 1. BACKGROUND IMAGE

    var imageURL = getClass().getResource("/assets/backgroundImage.png");

    if (imageURL != null) {

        Image backgroundImage1 = new Image(
                imageURL.toExternalForm(),
                false
        );

        if (backgroundImage1.isError()) {

            System.out.println("Image loading error: "
                    + backgroundImage1.getException());

        } else {

            ImageView background = new ImageView(backgroundImage1);

            background.setPreserveRatio(false);

            background.fitWidthProperty().bind(root.widthProperty());
            background.fitHeightProperty().bind(root.heightProperty());

            root.getChildren().add(background);
        }

    } else {

        System.out.println("BACKGROUND IMAGE NOT FOUND IN RESOURCES!");

        root.setStyle(
                "-fx-background-color: linear-gradient(to right, #dcefdc, #6da77c);"
        );
    }



        // 2. SLIGHT DARK OVERLAY
        Rectangle overlay = new Rectangle();

        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());

        overlay.setFill(Color.rgb(0, 30, 15, 0.12));

        root.getChildren().add(overlay);

        // 3. MAIN LAYOUT
        HBox mainLayout = new HBox();

        mainLayout.setAlignment(Pos.CENTER_LEFT);
        mainLayout.setPadding(new Insets(25, 50, 25, 20));

        // 4. LOGIN CARD
                VBox card = new VBox(10);

                card.setPrefWidth(370);
                card.setMinWidth(370);
                card.setMaxWidth(370);

                // Keep the card size constant for Login and Register
                card.setPrefHeight(550);
                card.setMinHeight(550);
                card.setMaxHeight(550);
        //card.setMaxHeight(Region.USE_COMPUTED_SIZE);
        card.setPadding(new Insets(10, 25, 10, 25));
                card.setAlignment(Pos.CENTER_LEFT);

        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.96);" +
                "-fx-background-radius: 22;" +
                "-fx-border-radius: 22;" +
                "-fx-border-color: #d9eadf;" +
                "-fx-border-width: 1.2;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 22, 0.15, 0, 8);"
        );

        // Heading
        Label heading = new Label("Welcome, Farmer! 🌱");

        heading.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label("Join KrushiNext and grow smarter.");

        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#63766A"));

        // 5. REGISTER AND LOGIN TABS
        HBox tabs = new HBox(10);

        // LOGIN AND REGISTER TABS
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

                tabs.getChildren().addAll(loginTab, registerTab);
        // Form container
        formContent = new VBox(13);

        // Tab actions
        registerTab.setOnAction(e -> showRegisterForm());
        loginTab.setOnAction(e -> showLoginForm());

        // Initial screen - Show Login form first
                updateTabs();
                showLoginForm();
        card.getChildren().addAll(
                heading,
                subtitle,
                tabs,
                formContent
        );
         // 6. MAIN LAYOUT - FEATURES IN ONE ROW AT BOTTOM

        

        
        // Main layout
        mainLayout.getChildren().clear();

        mainLayout.setSpacing(25);
        mainLayout.setAlignment(Pos.CENTER_LEFT);
        mainLayout.setPadding(new Insets(25, 20, 15, 20));

        mainLayout.prefWidthProperty().bind(root.widthProperty());
        mainLayout.prefHeightProperty().bind(root.heightProperty());

        mainLayout.setAlignment(Pos.CENTER_LEFT);
        mainLayout.setFillHeight(false);

        // Back to Home button below login card
//Button backButton = new Button("← Back to Home");

backButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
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

        backButton.setOnAction(e -> {
        new HomePage().show(primaryStage);
        });

        // Put card and button vertically
        VBox cardContainer = new VBox(15);
        cardContainer.setAlignment(Pos.CENTER);
        cardContainer.getChildren().addAll(card, backButton);

        mainLayout.getChildren().add(cardContainer);

        //root.getChildren().add(mainLayout);
        // Add main layout
                root.getChildren().add(mainLayout);

                // Add Back to Home button at top-left
                // StackPane.setAlignment(backButton, Pos.TOP_LEFT);
                // StackPane.setMargin(backButton, new Insets(20, 0, 0, 25));

                // root.getChildren().add(backButton);
        
        // 7. SCENE AND STAGE
        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("KrushiNext - Farmer Access");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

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

        bottomText.setTextFill(Color.web(green));
        bottomText.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        bottomText.setOnMouseClicked(e -> showLoginForm());

        registerButton.setOnAction(e -> {

            String name = nameField.getText().trim();
            String mobile = mobileField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (name.isEmpty() || mobile.isEmpty() ||
                    email.isEmpty() || password.isEmpty() ||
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

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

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

            if (!password.equals(confirmPassword)) {

                showAlert(
                        "Password Mismatch",
                        "Both passwords must be the same."
                );

                return;
            }

           /*  showAlert(
                    "Registration UI Ready",
                    "Your details are valid. Firebase registration will be connected next."
            );*/
            showLoginForm();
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

        CheckBox rememberMe = new CheckBox("Keep me logged in");

        rememberMe.setStyle("-fx-text-fill: #52665A; -fx-font-size: 12px;");

        Button loginButton = createMainButton("Login to KrushiNext");

        Label bottomText = new Label("New to KrushiNext? Create an account");

        bottomText.setTextFill(Color.web(green));
        bottomText.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        bottomText.setOnMouseClicked(e -> showRegisterForm());

         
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

    try {

        FarmerDashboard dashboard = new FarmerDashboard();
        dashboard.show(primaryStage);

    } catch (Exception ex) {

        ex.printStackTrace();

        showAlert(
            "Dashboard Error",
            ex.getMessage() == null
                ? ex.toString()
                : ex.getMessage()
        );
    }
});


        formContent.getChildren().addAll(
                emailField,
                passwordField,
                rememberMe,
                loginButton,
                bottomText
        );
    }

    private TextField createTextField(String prompt) {

        TextField field = new TextField();

        field.setPromptText(prompt);
        field.setPrefHeight(45);
        field.setFont(Font.font("Arial", 13));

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
        field.setFont(Font.font("Arial", 13));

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
                Font.font("Arial", FontWeight.BOLD, 14)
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

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private VBox featureCard(String title, String imageName) {

        VBox feature = new VBox(7);

        feature.setAlignment(Pos.CENTER);
        feature.setPrefSize(150, 105);
        feature.setMinSize(130, 100);
        feature.setMaxSize(150, 105);

        feature.setPadding(new Insets(8));

        String path = "/assets/" + imageName;

        var imageURL = getClass().getResource(path);

        if (imageURL != null) {

            Image image = new Image(imageURL.toExternalForm());

            ImageView imageView = new ImageView(image);

            imageView.setFitWidth(48);
            imageView.setFitHeight(48);
            imageView.setPreserveRatio(true);

            feature.getChildren().add(imageView);

        } else {

            System.out.println("Feature image not found: " + path);
        }

        Label name = new Label(title);

        name.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        name.setTextFill(Color.web(darkGreen));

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
