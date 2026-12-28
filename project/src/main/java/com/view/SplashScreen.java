
package com.view;

import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.effect.*;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashScreen extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {

        primaryStage = stage;
        GlobalUiScale.install();

        // Load splash screen image

        Text tx = new Text("KrushiNext");
        tx.setTextAlignment(TextAlignment.CENTER);
        tx.setFont(Font.font("Georgia", FontWeight.BOLD, 48));
        tx.setStyle("-fx-fill: #06452F;"
                + " -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.85), 8, 0.3, 0, 2);");

        // Load logo image
       
        Image logoImage = loadImage("/assets/main_logo-removebg-preview.png");

                System.out.println("Logo loaded: " + !logoImage.isError());

                ImageView logo = new ImageView(logoImage);
                logo.setFitWidth(500);
                logo.setPreserveRatio(true);
                logo.setSmooth(true);

        // Logo initially hidden and small

        logo.setOpacity(0);
        logo.setScaleX(0.3);
        logo.setScaleY(0.3);

        // Create circular frosted background

        Circle blurBackground = new Circle(170);
        blurBackground.setFill(Color.rgb(255, 255, 255, 0.55));
        blurBackground.setEffect(new GaussianBlur(35));

        StackPane logoContainer = new StackPane();

        logoContainer.getChildren().addAll(
                blurBackground,
                logo
        );

        logoContainer.setMaxSize(350, 350);
        logoContainer.setMinSize(350, 350);
        logoContainer.setTranslateX(140);
        logoContainer.setTranslateY(100);

        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        // Logo Pop-up Animation

        ScaleTransition scale = new ScaleTransition(
                Duration.seconds(5), logo
        );

        scale.setFromX(0.3);
        scale.setFromY(0.3);
        scale.setToX(1.0);
        scale.setToY(1.0);

        // Logo Fade Animation

        FadeTransition fade = new FadeTransition(
                Duration.millis(900), logo
        );

        fade.setFromValue(0);
        fade.setToValue(1);

        // Logo animations together

        ParallelTransition logoAnimation =
                new ParallelTransition(scale, fade);

        Text tagline = new Text("Smart farming, better future");
        tagline.setTextAlignment(TextAlignment.CENTER);
        tagline.setFont(Font.font("Arial", FontWeight.MEDIUM, 20));
        tagline.setStyle("-fx-fill: #06452F;"
                + " -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.9), 5, 0.25, 0, 1);");

        // Animate only the logo; title and slogan stay visible immediately.
        logoAnimation.play();

        VBox logoLayout = new VBox(logoContainer);
        logoLayout.setAlignment(Pos.CENTER);

        VBox titleLayout = new VBox(6, tx, tagline);
        titleLayout.setAlignment(Pos.TOP_CENTER);
        titleLayout.setPadding(new javafx.geometry.Insets(28, 20, 0, 20));

        StackPane vb = new StackPane(logoLayout, titleLayout);

        /*vb.setStyle(
                "-fx-background-image: url('assets/image/splash.png');"
                + "-fx-background-repeat: no-repeat;"
                + "-fx-background-size: cover;"
                + "-fx-background-position: center center;"
        );*/
        // String splashImage = getClass()
        // .getResource("/assets/image/splash.png")
        // .toExternalForm();

        //     vb.setStyle(
        //         "-fx-background-image: url('" + splashImage + "');" +
        //         "-fx-background-repeat: no-repeat;" +
        //         "-fx-background-size: cover;" +
        //         "-fx-background-position: center center;"
        //     );
        String splashImage = getClass().getResource("/assets/splash.png").toExternalForm();

    vb.setStyle(
        "-fx-background-image: url('" + splashImage + "');" +
        "-fx-background-repeat: no-repeat;" +
        "-fx-background-size: cover;" +
        "-fx-background-position: center center;"
    );

        Scene splashScene = new Scene(vb);

        primaryStage.setScene(splashScene);
        ScreenUtil.setScreenSize(stage);
        primaryStage.show();

        // After 5 seconds, open Home Page

        PauseTransition pause =
                new PauseTransition(Duration.seconds(5));

        pause.setOnFinished(event -> {

            new HomePage().show(primaryStage);

        });

        pause.play();
    }

    private Image loadImage(String resourcePath) {
        var resource = getClass().getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Missing application image resource: " + resourcePath);
        }
        return new Image(resource.toExternalForm());
    }

}

