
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
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashScreen extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {

        primaryStage = stage;

        // Load splash screen image

        Text tx = new Text("");
        tx.setStyle("-fx-fill:green ; ");

        // Load logo image
       
        Image logoImage = new Image(
                getClass().getResource("/assets/main_logo-removebg-preview.png").toExternalForm()
                );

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

        // Title Animation

        FadeTransition titleFade =
                new FadeTransition(
                        Duration.millis(700), tx
                );

        titleFade.setFromValue(0);
        titleFade.setToValue(1);

        Text tagline = new Text("");
        tagline.setTextAlignment(TextAlignment.CENTER);

        // Tagline Animation

        FadeTransition taglineFade =
                new FadeTransition(
                        Duration.millis(700), tagline
                );

        taglineFade.setFromValue(0);
        taglineFade.setToValue(1);

        // Run animations one after another

        SequentialTransition animation =
                new SequentialTransition(
                        logoAnimation,
                        titleFade,
                        taglineFade
                );

        animation.play();

        VBox vb = new VBox(tx, logoContainer, tagline);
        vb.setAlignment(Pos.CENTER);
        vb.setSpacing(20);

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
        String splashImage = getClass()
    .getResource("/assets/splash.png")
    .toExternalForm();

    vb.setStyle(
        "-fx-background-image: url('" + splashImage + "');" +
        "-fx-background-repeat: no-repeat;" +
        "-fx-background-size: cover;" +
        "-fx-background-position: center center;"
    );

        Scene splashScene = new Scene(vb, 700, 600);

        primaryStage.setScene(splashScene);
        primaryStage.show();

        // After 5 seconds, open Home Page

        PauseTransition pause =
                new PauseTransition(Duration.seconds(5));

        pause.setOnFinished(event -> {

            new HomePage().show(primaryStage);

        });

        pause.play();
    }

    public static void main(String[] args) {

        launch(args);

    }
}

