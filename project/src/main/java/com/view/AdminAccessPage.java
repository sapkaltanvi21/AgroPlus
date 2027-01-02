
package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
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
        StackPane appRoot = new StackPane();
        appRoot.setAlignment(Pos.TOP_LEFT);

        
        Image bgImage = new Image(
            getClass().getResource("/assets/AdminBackGround.png").toExternalForm()
        );
        ImageView backgroundView = new ImageView(bgImage);
        backgroundView.setPreserveRatio(false);
        ImageView frostedView = new ImageView(bgImage);
        frostedView.setPreserveRatio(false);
        frostedView.setEffect(new GaussianBlur(18));
        Rectangle glassClip = new Rectangle();
        glassClip.setArcWidth(36);
        glassClip.setArcHeight(36);
        frostedView.setClip(glassClip);
        appRoot.getChildren().addAll(backgroundView, frostedView, root);

        // LEFT INFORMATION PANEL

        VBox leftPanel = new VBox(22);

        leftPanel.setAlignment(Pos.CENTER_LEFT);
        leftPanel.setPadding(new Insets(55));
        leftPanel.setPrefWidth(500);

        // leftPanel.setStyle(
        //     "-fx-background-color: " + darkGreen + ";"
        // );

        // Label logo = new Label("🌿 KrushiNext");

        // logo.setFont(
        //     Font.font("System", FontWeight.BOLD, 31)
        // );

        // logo.setTextFill(Color.WHITE);

        // Label title = new Label(
        //     "Manage Smart.\nGrow Together."
        // );

        // title.setFont(
        //     Font.font("System", FontWeight.EXTRA_BOLD, 39)
        // );

        // title.setTextFill(Color.web(lightGreen));
        // title.setWrapText(true);

        // Label description = new Label(
        //     "Welcome to the KrushiNext Admin Portal. "
        //     + "Manage farmers, nurseries, crops and "
        //     + "agricultural activities from one place."
        // );

        // description.setFont(Font.font(17));
        // description.setTextFill(Color.WHITE);
        // description.setWrapText(true);

        // Label feature1 = new Label("👨‍🌾  Manage Farmer Accounts");
        // Label feature2 = new Label("🌱  Monitor Crop Activities");
        // Label feature3 = new Label("📊  Track Platform Performance");

            // for (Label feature : new Label[]{
            //     feature1, feature2, feature3
            // }) {

            //     feature.setFont(Font.font(15));
            //     feature.setTextFill(Color.WHITE);
            // }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        leftPanel.getChildren().addAll(
            // logo,
            spacer
            // title,
            // description,
            // feature1,
            // feature2,
            // feature3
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
        loginCard.setTranslateY(35);

        loginCard.setStyle(
            "-fx-background-color: rgba(239,248,243,0.68);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.9);"
            + "-fx-border-width: 1.5;"
            + "-fx-border-radius: 18;"
            + "-fx-effect: dropshadow(three-pass-box,"
            + "rgba(0,38,25,0.22),18,0,0,5);"
        );

        // HEADING

        Label heading = new Label("Admin Login");

        heading.setFont(
            Font.font("System", FontWeight.BOLD, 28)
        );

        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label(
            "Sign in to access your admin dashboard"
        );

        subtitle.setFont(Font.font(14));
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
                AdminPage adminPage = new AdminPage(
                    authController.getUserName(),
                    authController.getUserEmail()
                );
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

        Runnable updateGlassBackdrop = () -> {
            double width = appRoot.getWidth();
            double height = appRoot.getHeight();
            if (width <= 0 || height <= 0) return;

            backgroundView.setFitWidth(width);
            backgroundView.setFitHeight(height);
            frostedView.setFitWidth(width);
            frostedView.setFitHeight(height);

            double imageWidth = bgImage.getWidth();
            double imageHeight = bgImage.getHeight();
            double sceneAspect = width / height;
            double imageAspect = imageWidth / imageHeight;
            double viewportX = 0;
            double viewportY = 0;
            double viewportWidth = imageWidth;
            double viewportHeight = imageHeight;
            if (imageAspect > sceneAspect) {
                viewportWidth = imageHeight * sceneAspect;
                viewportX = (imageWidth - viewportWidth) / 2;
            } else {
                viewportHeight = imageWidth / sceneAspect;
                viewportY = (imageHeight - viewportHeight) / 2;
            }
            Rectangle2D viewport = new Rectangle2D(
                viewportX, viewportY, viewportWidth, viewportHeight
            );
            backgroundView.setViewport(viewport);
            frostedView.setViewport(viewport);

            if (loginCard.getScene() != null) {
                Bounds cardBounds = loginCard.localToScene(loginCard.getBoundsInLocal());
                glassClip.setX(cardBounds.getMinX());
                glassClip.setY(cardBounds.getMinY());
                glassClip.setWidth(cardBounds.getWidth());
                glassClip.setHeight(cardBounds.getHeight());
            }
        };
        appRoot.widthProperty().addListener((obs, oldValue, newValue) -> updateGlassBackdrop.run());
        appRoot.heightProperty().addListener((obs, oldValue, newValue) -> updateGlassBackdrop.run());
        loginCard.localToSceneTransformProperty().addListener(
            (obs, oldValue, newValue) -> updateGlassBackdrop.run()
        );
        loginCard.boundsInLocalProperty().addListener(
            (obs, oldValue, newValue) -> updateGlassBackdrop.run()
        );

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);

        BorderPane.setAlignment(
            loginCard,
            Pos.CENTER
        );

        Scene scene = new Scene(appRoot, 1540, 790);

        primaryStage.setScene(scene);
         ScreenUtil.setScreenSize(primaryStage);

        primaryStage.setTitle(
            "KrushiNext - Admin Login"
        );

       

        primaryStage.show();
        javafx.application.Platform.runLater(updateGlassBackdrop);
    }

    // FIELD LABEL

    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setFont(
            Font.font("System", FontWeight.BOLD, 14)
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
            + "-fx-font-size: 15;"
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
