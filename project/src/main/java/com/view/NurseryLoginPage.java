
package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class NurseryLoginPage {

    private final String darkGreen = "#004D20";
    private final String green = "#08752E";
    private final String lightGreen = "#D8F36A";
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

    public void show(Stage stage) {

        primaryStage = stage;

        BorderPane root = new BorderPane();

        // BACKGROUND IMAGE

        try {

            Image bgImage = new Image(
                "assets/NurseryLoginPageBackgorund.jpeg"
            );

            ImageView bgView = new ImageView(bgImage);

            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(root.widthProperty());
            bgView.fitHeightProperty().bind(root.heightProperty());

            root.setBackground(new Background(
                new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(
                        1, 1, true, true, false, true
                    )
                )
            ));

        } catch (Exception ex) {

            root.setStyle("-fx-background-color: #DCEFCF;");
            System.out.println("Background image not found.");
        }

        // MAIN CONTAINER

        HBox mainContainer = new HBox();

        mainContainer.setAlignment(Pos.CENTER);

        // LEFT INFORMATION PANEL

        VBox leftPanel = new VBox(22);

        leftPanel.setAlignment(Pos.CENTER_LEFT);

        leftPanel.setPadding(
            new Insets(50, 45, 50, 65)
        );

        leftPanel.setPrefWidth(520);

        // RIGHT LOGIN PANEL

        VBox rightPanel = new VBox();

        rightPanel.setAlignment(Pos.CENTER);

        rightPanel.setPadding(new Insets(30));

        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        // LOGIN CARD

        VBox loginCard = new VBox(17);

        loginCard.setAlignment(Pos.CENTER);

        loginCard.setPadding(
            new Insets(30, 40, 30, 40)
        );

        loginCard.setMaxWidth(490);

        loginCard.setPrefWidth(490);

        loginCard.setPrefHeight(550);

        loginCard.setStyle(
            "-fx-background-color: rgba(255,255,255,0.97);"
            + "-fx-background-radius: 20;"
            + "-fx-effect: dropshadow(three-pass-box,"
            + "rgba(0,0,0,0.20),20,0,0,5);"
        );

        Label heading = new Label(
            "Nursery Dashboard Access"
        );

        heading.setFont(
            Font.font("System", FontWeight.BOLD, 25)
        );

        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label(
            "Login or create your nursery account"
        );

        subtitle.setFont(Font.font(13));

        subtitle.setTextFill(Color.web(muted));

        // LOGIN AND REGISTER TABS

        HBox tabs = new HBox(8);

        tabs.setAlignment(Pos.CENTER);

        loginTab = new Button("Login");

        registerTab = new Button("Register");

        loginTab.setMaxWidth(Double.MAX_VALUE);

        registerTab.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(loginTab, Priority.ALWAYS);

        HBox.setHgrow(registerTab, Priority.ALWAYS);

        tabs.getChildren().addAll(
            loginTab,
            registerTab
        );

        formContent = new VBox(14);

        formContent.setAlignment(Pos.CENTER_LEFT);

        loginTab.setOnAction(e -> showLoginForm());

        registerTab.setOnAction(e -> showRegisterForm());

        showLoginForm();

        // BACK TO HOME BUTTON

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

        loginCard.getChildren().addAll(
            heading,
            subtitle,
            tabs,
            formContent,
            backButton
        );

        rightPanel.getChildren().add(loginCard);

        mainContainer.getChildren().addAll(
            leftPanel,
            rightPanel
        );

        root.setCenter(mainContainer);

        Scene scene = new Scene(root, 1200, 750);

        primaryStage.setScene(scene);

        primaryStage.setTitle(
            "AgroPlus - Nursery Dashboard Login"
        );

        primaryStage.setMinWidth(950);

        primaryStage.setMinHeight(650);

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

        Button loginButton = greenButton(
            "Login to Dashboard"
        );

        loginButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setOnAction(e -> {

            if (loginEmail.getText().trim().isEmpty()
                    || loginPassword.getText().isEmpty()) {

                showAlert(
                    "Missing Details",
                    "Please enter your email and password."
                );

                return;
            }

            NurseryDashboard dashboard = new NurseryDashboard();

            dashboard.show(primaryStage);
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

        Label nameLabel = fieldLabel("Owner Full Name");

        fullName = new TextField();

        fullName.setPromptText("Enter owner name");

        styleField(fullName);

        Label nurseryLabel = fieldLabel("Nursery Name");

        nurseryName = new TextField();

        nurseryName.setPromptText("Enter nursery name");

        styleField(nurseryName);

        Label mobileLabel = fieldLabel("Mobile Number");

        mobileNumber = new TextField();

        mobileNumber.setPromptText("Enter mobile number");

        styleField(mobileNumber);

        Label emailLabel = fieldLabel("Email Address");

        registerEmail = new TextField();

        registerEmail.setPromptText("Enter your email");

        styleField(registerEmail);

        Label passwordLabel = fieldLabel("Create Password");

        registerPassword = new PasswordField();

        registerPassword.setPromptText("Create a password");

        styleField(registerPassword);

        Button registerButton = greenButton(
            "Create Nursery Account"
        );

        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setOnAction(e -> {

            if (fullName.getText().trim().isEmpty()
                    || nurseryName.getText().trim().isEmpty()
                    || mobileNumber.getText().trim().isEmpty()
                    || registerEmail.getText().trim().isEmpty()
                    || registerPassword.getText().isEmpty()) {

                showAlert(
                    "Missing Details",
                    "Please fill in all registration fields."
                );

                return;
            }

            showAlert(
                "Registration",
                "Your nursery registration form is ready. "
                + "Database registration will be connected later."
            );
        });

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

    // FIELD LABEL

    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setFont(
            Font.font("System", FontWeight.BOLD, 13)
        );

        label.setTextFill(Color.web(darkGreen));

        return label;
    }

    // FIELD STYLE

    private void styleField(TextField field) {

        field.setPrefHeight(42);

        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
            "-fx-background-color: #F5FAF1;"
            + "-fx-border-color: #D4E5D0;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10;"
            + "-fx-font-size: 13;"
        );
    }

    // GREEN BUTTON

    private Button greenButton(String text) {

        Button button = new Button(text);

        button.setPrefHeight(45);

        button.setMaxWidth(Double.MAX_VALUE);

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

    // ACTIVE TAB

    private String activeTabStyle() {

        return
            "-fx-background-color: " + green + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
    }

    // INACTIVE TAB STYLE

    private String inactiveTabStyle() {

        return "-fx-background-color: #EAF3E7;"
            + "-fx-text-fill: " + darkGreen + ";"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 10 25;";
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
