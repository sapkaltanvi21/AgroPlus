package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminSettings {

    private final String GREEN = "#176B45";
    private final String DARK_GREEN = "#10452F";
    private final String BACKGROUND = "#F5EBD7";
    private final String GREY = "#718078";

    private TextField nameField;
    private TextField emailField;

    private ComboBox<String> languageBox;
    private ComboBox<String> dateFormatBox;

    private CheckBox farmerNotification;
    private CheckBox verificationNotification;
    private CheckBox orderNotification;
    private CheckBox paymentNotification;

    // =====================================
    // MAIN PAGE
    // =====================================

    public VBox getPageContent() {

        VBox content = new VBox(18);

        content.setPadding(new Insets(25));

        content.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        content.getChildren().addAll(
                createPageHeader(),
                createProfileSection(),
                createGeneralSettings(),
                createNotificationSettings(),
                createSecuritySettings(),
                createFooter()
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;"
        );

        VBox page = new VBox(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return page;
    }

    // =====================================
    // PAGE HEADER
    // =====================================

    private HBox createPageHeader() {

        VBox titleBox = new VBox(5);

        Label title = new Label("⚙ Settings");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 27)
        );

        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Manage your account and application preferences."
        );

        subtitle.setFont(Font.font("Arial", 13));

        subtitle.setTextFill(Color.web(GREY));

        titleBox.getChildren().addAll(
                title,
                subtitle
        );

        HBox header = new HBox(titleBox);

        header.setAlignment(Pos.CENTER_LEFT);

        header.setPadding(
                new Insets(5, 0, 10, 0)
        );

        return header;
    }

    // =====================================
    // ADMIN PROFILE
    // =====================================

    private VBox createProfileSection() {

        VBox card = createCard();

        Label heading = createSectionTitle(
                "👤  Admin Profile"
        );

        nameField = createTextField("Admin");

        emailField = createTextField(
                "admin@krushinext.com"
        );

        GridPane grid = new GridPane();

        grid.setHgap(20);

        grid.setVgap(14);

        grid.add(
                createFieldBox("Admin Name", nameField),
                0, 0
        );

        grid.add(
                createFieldBox("Email Address", emailField),
                1, 0
        );

        Label role = new Label("Administrator");

        role.setPadding(
                new Insets(9, 15, 9, 15)
        );

        role.setStyle(
                "-fx-background-color: #E5F3E5;" +
                "-fx-text-fill: #176B45;" +
                "-fx-background-radius: 8;" +
                "-fx-font-weight: bold;"
        );

        grid.add(
                createFieldBox("Account Role", role),
                0, 1
        );

        Button editButton = createButton(
                "Save Profile"
        );

        editButton.setOnAction(e -> {

            if (nameField.getText().trim().isEmpty()
                    || emailField.getText().trim().isEmpty()) {

                showMessage(
                        "Invalid Details",
                        "Please enter name and email."
                );

                return;
            }

            if (!emailField.getText().trim().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                showMessage(
                        "Invalid Email",
                        "Please enter a valid email address."
                );

                return;
            }

            showMessage(
                    "Success",
                    "Profile details saved successfully."
            );
        });

        card.getChildren().addAll(
                heading,
                grid,
                editButton
        );

        return card;
    }

    // =====================================
    // GENERAL SETTINGS
    // =====================================

    private VBox createGeneralSettings() {

        VBox card = createCard();

        Label heading = createSectionTitle(
                "⚙  General Settings"
        );

        languageBox = new ComboBox<>();

        languageBox.getItems().addAll(
                "English",
                "Marathi",
                "Hindi"
        );

        languageBox.setValue("English");

        dateFormatBox = new ComboBox<>();

        dateFormatBox.getItems().addAll(
                "DD-MM-YYYY",
                "MM-DD-YYYY",
                "YYYY-MM-DD"
        );

        dateFormatBox.setValue("DD-MM-YYYY");

        GridPane grid = new GridPane();

        grid.setHgap(20);

        grid.setVgap(14);

        grid.add(
                createFieldBox(
                        "Application Name",
                        createTextField("KrushiNext")
                ),
                0, 0
        );

        grid.add(
                createFieldBox(
                        "Language",
                        languageBox
                ),
                1, 0
        );

        grid.add(
                createFieldBox(
                        "Date Format",
                        dateFormatBox
                ),
                0, 1
        );

        Button saveButton = createButton(
                "Save Changes"
        );

        saveButton.setOnAction(e -> {

            showMessage(
                    "Settings Saved",
                    "General settings saved successfully."
            );

        });

        card.getChildren().addAll(
                heading,
                grid,
                saveButton
        );

        return card;
    }

    // =====================================
    // NOTIFICATION SETTINGS
    // =====================================

    private VBox createNotificationSettings() {

        VBox card = createCard();

        Label heading = createSectionTitle(
                "🔔  Notification Preferences"
        );

        farmerNotification = createCheckBox(
                "New Farmer Registration"
        );

        verificationNotification = createCheckBox(
                "Account Verification"
        );

        orderNotification = createCheckBox(
                "New Orders"
        );

        paymentNotification = createCheckBox(
                "Payment Updates"
        );

        farmerNotification.setSelected(true);

        verificationNotification.setSelected(true);

        orderNotification.setSelected(true);

        paymentNotification.setSelected(true);

        VBox options = new VBox(13);

        options.getChildren().addAll(
                createNotificationRow(farmerNotification),
                createNotificationRow(verificationNotification),
                createNotificationRow(orderNotification),
                createNotificationRow(paymentNotification)
        );

        Button saveButton = createButton(
                "Save Preferences"
        );

        saveButton.setOnAction(e -> {

            showMessage(
                    "Success",
                    "Notification preferences saved successfully."
            );

        });

        card.getChildren().addAll(
                heading,
                options,
                saveButton
        );

        return card;
    }

    // =====================================
    // SECURITY SETTINGS
    // =====================================

    private VBox createSecuritySettings() {

        VBox card = createCard();

        Label heading = createSectionTitle(
                "🔒  Security Settings"
        );

        Label description = new Label(
                "Manage your administrator account security."
        );

        description.setTextFill(Color.web(GREY));

        Button passwordButton = createButton(
                "Change Password"
        );

        Button logoutButton = new Button(
                "Logout"
        );

        logoutButton.setStyle(
                "-fx-background-color: #FCE8E6;" +
                "-fx-text-fill: #C0392B;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 20;" +
                "-fx-cursor: hand;"
        );

        passwordButton.setOnAction(e ->
                showChangePasswordDialog()
        );

        logoutButton.setOnAction(e -> {

            Alert alert = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            alert.setTitle("Logout");

            alert.setHeaderText("Confirm Logout");

            alert.setContentText(
                    "Are you sure you want to logout?"
            );

            alert.showAndWait().ifPresent(result -> {

                if (result == ButtonType.OK) {

                    showMessage(
                            "Logout",
                            "Connect this action to your login page."
                    );

                }

            });

        });

        HBox buttons = new HBox(12);

        buttons.getChildren().addAll(
                passwordButton,
                logoutButton
        );

        card.getChildren().addAll(
                heading,
                description,
                buttons
        );

        return card;
    }

    // =====================================
    // CHANGE PASSWORD DIALOG
    // =====================================

    private void showChangePasswordDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Change Password");

        dialog.setHeaderText(
                "Update Administrator Password"
        );

        PasswordField oldPassword = new PasswordField();

        oldPassword.setPromptText(
                "Enter Current Password"
        );

        PasswordField newPassword = new PasswordField();

        newPassword.setPromptText(
                "Enter New Password"
        );

        PasswordField confirmPassword = new PasswordField();

        confirmPassword.setPromptText(
                "Confirm New Password"
        );

        VBox form = new VBox(12);

        form.setPadding(new Insets(15));

        form.getChildren().addAll(
                new Label("Current Password"),
                oldPassword,
                new Label("New Password"),
                newPassword,
                new Label("Confirm Password"),
                confirmPassword
        );

        dialog.getDialogPane().setContent(form);

        ButtonType save = new ButtonType(
                "Update Password",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save,
                ButtonType.CANCEL
        );

        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(save);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    if (oldPassword.getText().isEmpty()
                            || newPassword.getText().isEmpty()
                            || confirmPassword.getText().isEmpty()) {

                        event.consume();

                        showMessage(
                                "Missing Information",
                                "Please fill all password fields."
                        );

                        return;
                    }

                    if (newPassword.getText().length() < 8) {

                        event.consume();

                        showMessage(
                                "Weak Password",
                                "New password must contain at least 8 characters."
                        );

                        return;
                    }

                    if (!newPassword.getText().equals(
                            confirmPassword.getText())) {

                        event.consume();

                        showMessage(
                                "Password Mismatch",
                                "New password and confirm password do not match."
                        );

                    }

                }
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == save) {

                showMessage(
                        "Password Update",
                        "Connect Firebase Authentication to securely update the password."
                );

            }

        });
    }

    // =====================================
    // COMMON CARD
    // =====================================

    private VBox createCard() {

        VBox card = new VBox(15);

        card.setPadding(
                new Insets(20)
        );

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #E8DFC8;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 14;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(30,80,45,0.07), 8, 0, 0, 3);"
        );

        return card;
    }

    // =====================================
    // SECTION TITLE
    // =====================================

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setFont(
                Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        17
                )
        );

        label.setTextFill(
                Color.web(DARK_GREEN)
        );

        return label;
    }

    // =====================================
    // TEXT FIELD
    // =====================================

    private TextField createTextField(String value) {

        TextField field = new TextField(value);

        field.setPrefHeight(38);

        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-border-color: #D9E6D9;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8;"
        );

        return field;
    }

    // =====================================
    // FIELD BOX
    // =====================================

    private VBox createFieldBox(
            String title,
            javafx.scene.Node input) {

        VBox box = new VBox(7);

        Label label = new Label(title);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );

        label.setTextFill(Color.web("#455447"));

        if (input instanceof Region) {

            ((Region) input).setMaxWidth(Double.MAX_VALUE);

        }

        box.getChildren().addAll(
                label,
                input
        );

        box.setMaxWidth(Double.MAX_VALUE);

        return box;
    }

    // =====================================
    // CHECKBOX
    // =====================================

    private CheckBox createCheckBox(String text) {

        CheckBox checkBox = new CheckBox(text);

        checkBox.setFont(
                Font.font("Arial", 13)
        );

        checkBox.setTextFill(
                Color.web("#20352A")
        );

        return checkBox;
    }

    // =====================================
    // NOTIFICATION ROW
    // =====================================

    private HBox createNotificationRow(CheckBox checkBox) {

        HBox row = new HBox();

        row.setAlignment(Pos.CENTER_LEFT);

        row.setPadding(
                new Insets(10, 12, 10, 12)
        );

        row.setStyle(
                "-fx-background-color: #F5F9F4;" +
                "-fx-background-radius: 8;"
        );

        row.getChildren().add(checkBox);

        return row;
    }

    // =====================================
    // BUTTON
    // =====================================

    private Button createButton(String text) {

        Button button = new Button(text);

        button.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );

        button.setTextFill(Color.WHITE);

        button.setPadding(
                new Insets(10, 20, 10, 20)
        );

        button.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        return button;
    }

    // =====================================
    // FOOTER
    // =====================================

    private Label createFooter() {

        Label footer = new Label(
                "© 2026 KrushiNext | Grow Smarter, Farm Greener."
        );

        footer.setMaxWidth(Double.MAX_VALUE);

        footer.setAlignment(Pos.CENTER);

        footer.setPadding(
                new Insets(12)
        );

        footer.setStyle(
                "-fx-text-fill: #647568;" +
                "-fx-font-size: 11px;"
        );

        return footer;
    }

    // =====================================
    // ALERT MESSAGE
    // =====================================

    private void showMessage(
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
