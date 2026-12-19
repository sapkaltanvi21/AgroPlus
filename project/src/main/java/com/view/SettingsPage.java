
package com.view;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class SettingsPage {

    private BorderPane root;

    public Scene SettingScene(Scene previousScene) {

        VBox root = new VBox(15);

        // Back Button
        Button backButton = new Button("← Back");

        backButton.setStyle(
            "-fx-background-color: #246B45;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8px;" +
            "-fx-padding: 8 18;"
        );

        backButton.setOnAction(e -> {
            SplashScreen.primaryStage.setScene(previousScene);
        });

        // Add your existing Settings UI below

        root.getChildren().add(backButton);

        return new Scene(root);
    }

    // SIDEBAR

    private VBox createSidebar() {

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(25, 15, 20, 15));
        sidebar.setPrefWidth(230);

        sidebar.setStyle(
            "-fx-background-color: #123D2B;"
        );

        Label logo = new Label("🌱 KrushiNext");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 21));
        logo.setTextFill(Color.WHITE);

        Label role = new Label("NURSERY PANEL");
        role.setTextFill(Color.web("#A8D76A"));
        role.setFont(Font.font(11));

        VBox logoBox = new VBox(7, logo, role);
        logoBox.setPadding(new Insets(5, 5, 30, 5));

        sidebar.getChildren().add(logoBox);

        String[] menuItems = {
            "Dashboard",
            "My Inventory",
            "Orders",
            "Customers",
            "Payments",
            "Reports",
            "Settings"
        };

        for (String item : menuItems) {

            Button btn = new Button(item);

            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setPadding(new Insets(12));

            if (item.equals("Settings")) {

                btn.setStyle(
                    "-fx-background-color: #246B45;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 8;" +
                    "-fx-font-weight: bold;"
                );

            } else {

                btn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #E4EFE5;" +
                    "-fx-background-radius: 8;"
                );

            }

            sidebar.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("↪  Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setStyle(
            "-fx-background-color: #1D5038;" +
            "-fx-text-fill: white;" +
            "-fx-padding: 12;" +
            "-fx-background-radius: 8;"
        );

        sidebar.getChildren().addAll(spacer, logout);

        return sidebar;
    }

    // HEADER

    private HBox createHeader() {

        HBox header = new HBox(15);
        header.setPadding(new Insets(18, 28, 18, 28));
        header.setAlignment(Pos.CENTER_LEFT);

        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-width: 0 0 1 0;"
        );

        Label pageTitle = new Label("Settings");
        pageTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 21)
        );
        pageTitle.setTextFill(Color.web("#123D2B"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField search = new TextField();
        search.setPromptText("Search settings...");
        search.setPrefWidth(220);

        Label notification = new Label("🔔");
        Label user = new Label("👤 Nursery Admin");

        header.getChildren().addAll(
            pageTitle, spacer, search, notification, user
        );

        return header;
    }

    // MAIN SETTINGS CONTENT

    private VBox createSettingsContent() {

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        Label heading = new Label("Account Settings");
        heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
        );
        heading.setTextFill(Color.web("#123D2B"));

        Label subtitle = new Label(
            "Manage your account, security and application preferences."
        );
        subtitle.setTextFill(Color.GRAY);

        VBox profile = createCard(
            "👤  Profile Settings",
            "Update your nursery account information"
        );

        TextField nursery = field("Nursery Name");
        TextField owner = field("Owner Name");
        TextField email = field("Email Address");
        TextField phone = field("Mobile Number");

        profile.getChildren().addAll(
            nursery, owner, email, phone
        );

        VBox security = createCard(
            "🔒  Security",
            "Manage your account password"
        );

        PasswordField oldPass = passwordField("Current Password");
        PasswordField newPass = passwordField("New Password");
        PasswordField confirmPass = passwordField("Confirm Password");

        security.getChildren().addAll(
            oldPass, newPass, confirmPass
        );

        VBox notification = createCard(
            "🔔  Notifications",
            "Choose which notifications you want to receive"
        );

        CheckBox emailNotify = new CheckBox("Email Notifications");
        CheckBox appNotify = new CheckBox("App Notifications");
        CheckBox orderNotify = new CheckBox("Order Updates");

        emailNotify.setSelected(true);
        appNotify.setSelected(true);
        orderNotify.setSelected(true);

        notification.getChildren().addAll(
            emailNotify, appNotify, orderNotify
        );

        VBox preferences = createCard(
            "🌐  Preferences",
            "Customize your application"
        );

        ComboBox<String> language = new ComboBox<>();
        language.getItems().addAll(
            "English", "Marathi", "Hindi"
        );
        language.setValue("English");
        language.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> theme = new ComboBox<>();
        theme.getItems().addAll(
            "Light Theme", "Dark Theme"
        );
        theme.setValue("Light Theme");
        theme.setMaxWidth(Double.MAX_VALUE);

        preferences.getChildren().addAll(
            new Label("Language"),
            language,
            new Label("Appearance"),
            theme
        );

        Button reset = new Button("Reset");
        Button save = new Button("Save Changes");

        reset.setStyle(
            "-fx-background-color: #E5EAE5;" +
            "-fx-text-fill: #123D2B;" +
            "-fx-padding: 11 22;" +
            "-fx-background-radius: 7;"
        );

        save.setStyle(
            "-fx-background-color: #246B45;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11 22;" +
            "-fx-background-radius: 7;"
        );

        reset.setOnAction(e -> {
            nursery.clear();
            owner.clear();
            email.clear();
            phone.clear();

            oldPass.clear();
            newPass.clear();
            confirmPass.clear();

            emailNotify.setSelected(true);
            appNotify.setSelected(true);
            orderNotify.setSelected(true);

            language.setValue("English");
            theme.setValue("Light Theme");
        });

        save.setOnAction(e -> {

            if (!newPass.getText().isEmpty()) {

                if (!newPass.getText().equals(confirmPass.getText())) {
                    showAlert("Error",
                        "Passwords do not match.");
                    return;
                }

                if (oldPass.getText().isEmpty()) {
                    showAlert("Error",
                        "Enter your current password.");
                    return;
                }
            }

            showAlert("Success",
                "Settings saved successfully!");
        });

        HBox actions = new HBox(12, reset, save);
        actions.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(
            heading,
            subtitle,
            profile,
            security,
            notification,
            preferences,
            actions
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #F4F7F2;");

        VBox container = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return container;
    }

    // REUSABLE CARD

    private VBox createCard(String title, String description) {

        Label heading = new Label(title);
        heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 17)
        );
        heading.setTextFill(Color.web("#123D2B"));

        Label desc = new Label(description);
        desc.setTextFill(Color.GRAY);

        VBox card = new VBox(14, heading, desc);
        card.setPadding(new Insets(20));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E3EAE3;" +
            "-fx-border-radius: 12;"
        );

        return card;
    }

    private TextField field(String placeholder) {

        TextField input = new TextField();
        input.setPromptText(placeholder);
        input.setPrefHeight(38);

        return input;
    }

    private PasswordField passwordField(String placeholder) {

        PasswordField input = new PasswordField();
        input.setPromptText(placeholder);
        input.setPrefHeight(38);

        return input;
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

