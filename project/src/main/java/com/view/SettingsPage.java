
package com.view;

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

        root = new BorderPane();

        // COMMON DASHBOARD BACKGROUND
        KrushiNextTheme.applyDashboardBackground(root);

        // SIDEBAR
        VBox sidebar = createSidebar();

        // HEADER
        HBox header = createHeader();

        // SETTINGS CONTENT
        VBox settingsContent = createSettingsContent();

        ScrollPane scroll = new ScrollPane(settingsContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;" +
            "-fx-border-color: transparent;"
        );

        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox mainContent = new VBox(header, scroll);
        mainContent.setSpacing(0);
        mainContent.setStyle("-fx-background-color: transparent;");

        root.setLeft(sidebar);
        root.setCenter(mainContent);

        return new Scene(root, 1540, 790);
    }

    // COMMON HOVER EFFECT

    private void applyButtonHover(Button button) {

        String normal = button.getStyle();

        button.setOnMouseEntered(e -> {
            button.setOpacity(0.85);
            button.setScaleX(1.03);
            button.setScaleY(1.03);
        });

        button.setOnMouseExited(e -> {
            button.setOpacity(1);
            button.setScaleX(1);
            button.setScaleY(1);
            button.setStyle(normal);
        });
    }

    private void applyCardHover(VBox card) {

        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: rgba(170,225,170,0.85);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(255,255,255,0.95);" +
                "-fx-border-radius: 18;" +
                "-fx-border-width: 1.5;" +
                "-fx-padding: 20;" +
                "-fx-effect: dropshadow(gaussian, " +
                "rgba(6,69,47,0.30), 20, 0, 0, 6);"
            );
        });

        card.setOnMouseExited(e -> {
            KrushiNextTheme.applyCard(card);
        });
    }

    // SIDEBAR

    private VBox createSidebar() {

        VBox sidebar = new VBox(12);

        sidebar.setPadding(new Insets(25, 15, 20, 15));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(230);

        KrushiNextTheme.applySidebar(sidebar);

        Label logo = new Label("🌱 KrushiNext");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        logo.setTextFill(Color.WHITE);

        Label role = new Label("NURSERY PANEL");
        role.setTextFill(Color.web("#A8E8B4"));
        role.setFont(Font.font("Arial", 12));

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

                KrushiNextTheme.applyActiveNavButton(btn);

            } else {

                KrushiNextTheme.applyNavButton(btn);
            }

            applyButtonHover(btn);

            sidebar.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("↪  Logout");

        logout.setMaxWidth(Double.MAX_VALUE);

        KrushiNextTheme.applyNavButton(logout);
        applyButtonHover(logout);

        sidebar.getChildren().addAll(spacer, logout);

        return sidebar;
    }

    // HEADER

    private HBox createHeader() {

        HBox header = new HBox(15);

        header.setPadding(new Insets(18, 28, 18, 28));
        header.setAlignment(Pos.CENTER_LEFT);

        KrushiNextTheme.applyHeader(header);

        Label pageTitle = new Label("Settings");

        pageTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 22)
        );

        pageTitle.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField search = new TextField();

        search.setPromptText("Search settings...");
        search.setPrefWidth(220);
        search.setPrefHeight(36);

        search.setStyle(
            "-fx-background-color: rgba(255,255,255,0.88);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(200,235,203,0.9);" +
            "-fx-border-radius: 20;" +
            "-fx-padding: 8 14;" +
            "-fx-text-fill: #06452F;"
        );

        Label notification = new Label("🔔");
        notification.setFont(Font.font(20));

        Label user = new Label("👤 Nursery Admin");
        user.setTextFill(Color.WHITE);
        user.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        header.getChildren().addAll(
            pageTitle,
            spacer,
            search,
            notification,
            user
        );

        return header;
    }

    // MAIN SETTINGS CONTENT

    private VBox createSettingsContent() {

        VBox content = new VBox(20);

        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: transparent;");

        Label heading = new Label("Account Settings");

        heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 26)
        );

        heading.setTextFill(
            Color.web(KrushiNextTheme.TEXT_DARK)
        );

        Label subtitle = new Label(
            "Manage your account, security and application preferences."
        );

        subtitle.setTextFill(Color.web("#315E45"));

        // PROFILE SETTINGS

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

        // SECURITY

        VBox security = createCard(
            "🔒  Security",
            "Manage your account password"
        );

        PasswordField oldPass =
            passwordField("Current Password");

        PasswordField newPass =
            passwordField("New Password");

        PasswordField confirmPass =
            passwordField("Confirm Password");

        security.getChildren().addAll(
            oldPass, newPass, confirmPass
        );

        // NOTIFICATIONS

        VBox notification = createCard(
            "🔔  Notifications",
            "Choose which notifications you want to receive"
        );

        CheckBox emailNotify =
            new CheckBox("Email Notifications");

        CheckBox appNotify =
            new CheckBox("App Notifications");

        CheckBox orderNotify =
            new CheckBox("Order Updates");

        emailNotify.setSelected(true);
        appNotify.setSelected(true);
        orderNotify.setSelected(true);

        notification.getChildren().addAll(
            emailNotify, appNotify, orderNotify
        );

        // PREFERENCES

        VBox preferences = createCard(
            "🌐  Preferences",
            "Customize your application"
        );

        Label languageLabel = new Label("Language");
        Label themeLabel = new Label("Appearance");

        ComboBox<String> language = new ComboBox<>();

        language.getItems().addAll(
            "English", "Marathi", "Hindi"
        );

        language.setValue("English");
        language.setMaxWidth(Double.MAX_VALUE);
        applyDropdownStyle(language);

        ComboBox<String> theme = new ComboBox<>();

        theme.getItems().addAll(
            "Light Theme", "Dark Theme"
        );

        theme.setValue("Light Theme");
        theme.setMaxWidth(Double.MAX_VALUE);
        applyDropdownStyle(theme);

        preferences.getChildren().addAll(
            languageLabel,
            language,
            themeLabel,
            theme
        );

        // ACTION BUTTONS

        Button reset = new Button("Reset");
        Button save = new Button("Save Changes");

        reset.setStyle(
            "-fx-background-color: rgba(200,235,203,0.9);" +
            "-fx-text-fill: #06452F;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11 22;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );

        KrushiNextTheme.applyPrimaryButton(save);

        applyButtonHover(reset);
        applyButtonHover(save);

        // RESET ACTION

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

        // SAVE ACTION

        save.setOnAction(e -> {

            if (!newPass.getText().isEmpty()) {

                if (!newPass.getText().equals(
                        confirmPass.getText())) {

                    showAlert(
                        "Error",
                        "Passwords do not match."
                    );

                    return;
                }

                if (oldPass.getText().isEmpty()) {

                    showAlert(
                        "Error",
                        "Enter your current password."
                    );

                    return;
                }
            }

            showAlert(
                "Success",
                "Settings saved successfully!"
            );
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

        return content;
    }

    // REUSABLE CARD

    private VBox createCard(
            String title,
            String description) {

        Label heading = new Label(title);

        heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 18)
        );

        heading.setTextFill(
            Color.web(KrushiNextTheme.TEXT_DARK)
        );

        Label desc = new Label(description);

        desc.setTextFill(Color.web("#315E45"));

        VBox card = new VBox(14, heading, desc);

        card.setPadding(new Insets(20));

        KrushiNextTheme.applyCard(card);

        applyCardHover(card);

        return card;
    }

    // TEXT FIELDS

    private TextField field(String placeholder) {

        TextField input = new TextField();

        input.setPromptText(placeholder);
        input.setPrefHeight(40);

        input.setStyle(
            "-fx-background-color: rgba(255,255,255,0.85);" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #9ACFA5;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 8 12;" +
            "-fx-text-fill: #06452F;"
        );

        return input;
    }

    // PASSWORD FIELDS

    private PasswordField passwordField(
            String placeholder) {

        PasswordField input = new PasswordField();

        input.setPromptText(placeholder);
        input.setPrefHeight(40);

        input.setStyle(
            "-fx-background-color: rgba(255,255,255,0.85);" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #9ACFA5;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 8 12;" +
            "-fx-text-fill: #06452F;"
        );

        return input;
    }

    // DROPDOWN STYLING

    private void applyDropdownStyle(
            ComboBox<String> dropdown) {

        dropdown.setStyle(
            "-fx-background-color: rgba(255,255,255,0.88);" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #9ACFA5;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 5;" +
            "-fx-text-fill: #06452F;"
        );
    }

    // ALERT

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
