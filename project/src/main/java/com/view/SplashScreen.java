
package com.view;

import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.effect.*;
import javafx.geometry.Insets;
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

                // Load splash screen image

                Text tx = new Text("KrushiNext");
                tx.setTextAlignment(TextAlignment.CENTER);
                // tx.setTextAlignment(Pos.TOP_CENTER);setTextAlignment(Pos.TOP_CENTER);
                tx.setFont(Font.font("Georgia", FontWeight.BOLD, 62));
                tx.setFill(Color.web("#06452F"));
                tx.setStroke(Color.web("#F6E7B8"));
                tx.setStrokeWidth(1.2);
                tx.setEffect(new DropShadow(12, Color.rgb(255, 255, 255, 0.9)));

                Image turbanImage = new Image(
                                getClass().getResource("/assets/turban_green_gold.png").toExternalForm());
                ImageView turban = new ImageView(turbanImage);
                turban.setFitWidth(90);
                turban.setPreserveRatio(true);
                turban.setSmooth(true);
                turban.setRotate(-28);

                StackPane titleMark = new StackPane(tx, turban);
                double titleWidth = tx.getLayoutBounds().getWidth();
                titleMark.setPrefSize(titleWidth, 100);
                titleMark.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
                titleMark.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
                StackPane.setAlignment(turban, Pos.TOP_LEFT);
                turban.setTranslateX(-35);
                turban.setTranslateY(-32);

                // Load logo image

                Image logoImage = new Image(
                                getClass().getResource("/assets/main_logo-removebg-preview.png").toExternalForm());

                System.out.println("Logo loaded: " + !logoImage.isError());

                ImageView logo = new ImageView(logoImage);
                logo.setFitWidth(500);
                logo.setPreserveRatio(true);
                logo.setSmooth(true);

                // Logo initially hidden and small

                logo.setOpacity(0);
                logo.setScaleX(0.3);
                logo.setScaleY(3);

                // Create circular frosted background

                Circle blurBackground = new Circle(170);
                blurBackground.setFill(Color.rgb(255, 255, 255, 0.55));
                blurBackground.setEffect(new GaussianBlur(35));

                StackPane logoContainer = new StackPane();

                logoContainer.getChildren().addAll(
                                blurBackground,
                                logo);

                logoContainer.setMaxSize(350, 350);
                logoContainer.setMinSize(350, 350);
                logoContainer.setTranslateX(140);
                logoContainer.setTranslateY(130);

                logo.setFitWidth(300);
                logo.setPreserveRatio(true);

                // Logo Pop-up Animation

                ScaleTransition scale = new ScaleTransition(
                                Duration.seconds(5), logo);

                scale.setFromX(0.3);
                scale.setFromY(0.3);
                scale.setToX(1.0);
                scale.setToY(1.0);

                // Logo Fade Animation

                FadeTransition fade = new FadeTransition(
                                Duration.millis(900), logo);

                fade.setFromValue(0);
                fade.setToValue(1);

                // Logo animations together

                ParallelTransition logoAnimation = new ParallelTransition(scale, fade);

                // Title Animation

                FadeTransition titleFade = new FadeTransition(
                                Duration.millis(700), titleMark);

                titleFade.setFromValue(0);
                titleFade.setToValue(1);

                Text tagline = new Text("Smart farming, better future");
                tagline.setTextAlignment(TextAlignment.CENTER);
                tagline.setFont(Font.font("Trebuchet MS", FontWeight.SEMI_BOLD, 24));
                tagline.setStyle("-fx-fill: #174D32;"
                                + " -fx-font-style: italic;"
                                + " -fx-letter-spacing: 1.5px;"
                                + "-fx-letter-length: 1.5px;"
                                + " -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.9), 5, 0.25, 0, 1);");

                // Tagline Animation

                FadeTransition taglineFade = new FadeTransition(
                                Duration.millis(700), tagline);

                taglineFade.setFromValue(0);
                taglineFade.setToValue(1);

                // Fade the title and tagline in while the logo animates so they are
                // visible for the full splash-screen duration.
                ParallelTransition animation = new ParallelTransition(
                                logoAnimation,
                                titleFade,
                                taglineFade);

                animation.play();

                VBox branding = new VBox(titleMark, tagline);
                branding.setAlignment(Pos.CENTER);
                branding.setSpacing(6);

                VBox vb = new VBox(branding, logoContainer);
                vb.setAlignment(Pos.TOP_CENTER);
                vb.setPadding(new Insets(42, 20, 20, 20));
                vb.setSpacing(28);

                /*
                 * vb.setStyle(
                 * "-fx-background-image: url('assets/image/splash.png');"
                 * + "-fx-background-repeat: no-repeat;"
                 * + "-fx-background-size: cover;"
                 * + "-fx-background-position: center center;"
                 * );
                 */
                // String splashImage = getClass()
                // .getResource("/assets/image/splash.png")
                // .toExternalForm();

                // vb.setStyle(
                // "-fx-background-image: url('" + splashImage + "');" +
                // "-fx-background-repeat: no-repeat;" +
                // "-fx-background-size: cover;" +
                // "-fx-background-position: center center;"
                // );
                String splashImage = getClass()
                                .getResource("/assets/splash.png")
                                .toExternalForm();

                vb.setStyle(
                                "-fx-background-image: url('" + splashImage + "');" +
                                                "-fx-background-repeat: no-repeat;" +
                                                "-fx-background-size: cover;" +
                                                "-fx-background-position: center center;");

                Scene splashScene = new Scene(vb, 1540, 790);

                //primaryStage.setScene(splashScene);
                // Scene splashScene = new Scene(vb);

                // Open the application using the full available desktop window.
                // ScreenUtil.setScreenSize(primaryStage);
                primaryStage.setScene(splashScene);
                System.out.println("Primary Stage Size: " + primaryStage.getWidth() + " x " + primaryStage.getHeight());
                primaryStage.show();

                // After 5 seconds, open Home Page

                PauseTransition pause = new PauseTransition(Duration.seconds(5));

                pause.setOnFinished(event -> {

                        new HomePage().show(primaryStage);

                });

                pause.play();
        }
}
