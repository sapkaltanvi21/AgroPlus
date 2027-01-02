package com.view;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/** Adds a clipped, blurred copy of a page background behind a glass login card. */
final class GlassLoginEffect {
    private GlassLoginEffect() { }

    static void addBackgroundImage(StackPane pageRoot, Image image,
            boolean coverBackground) {
        ImageView background = new ImageView(image);
        background.setPreserveRatio(false);
        pageRoot.getChildren().add(0, background);
        Runnable update = () -> {
            double width = pageRoot.getWidth();
            double height = pageRoot.getHeight();
            if (width <= 0 || height <= 0) return;
            background.setFitWidth(width);
            background.setFitHeight(height);
            background.setViewport(viewportFor(image, width, height, coverBackground));
        };
        pageRoot.widthProperty().addListener((obs, oldValue, newValue) -> update.run());
        pageRoot.heightProperty().addListener((obs, oldValue, newValue) -> update.run());
        image.progressProperty().addListener((obs, oldValue, newValue) -> update.run());
        Platform.runLater(update);
    }

    static void addBlurredLayer(StackPane pageRoot, Image image, Node card,
            int layerIndex, boolean coverBackground) {
        Pane blurLayer = new Pane();
        blurLayer.setMouseTransparent(true);
        blurLayer.setPickOnBounds(false);
        StackPane.setAlignment(blurLayer, Pos.TOP_LEFT);

        ImageView blurredBackground = new ImageView(image);
        blurredBackground.setPreserveRatio(false);
        blurredBackground.setEffect(new GaussianBlur(18));
        Rectangle clip = new Rectangle();
        clip.setArcWidth(36);
        clip.setArcHeight(36);
        blurredBackground.setClip(clip);
        blurLayer.getChildren().add(blurredBackground);
        pageRoot.getChildren().add(Math.min(layerIndex, pageRoot.getChildren().size()), blurLayer);

        Runnable update = () -> {
            double width = pageRoot.getWidth();
            double height = pageRoot.getHeight();
            if (width <= 0 || height <= 0) return;

            blurredBackground.setFitWidth(width);
            blurredBackground.setFitHeight(height);
            blurredBackground.setViewport(
                viewportFor(image, width, height, coverBackground)
            );

            if (card.getScene() != null) {
                Bounds bounds = card.localToScene(card.getBoundsInLocal());
                clip.setX(bounds.getMinX());
                clip.setY(bounds.getMinY());
                clip.setWidth(bounds.getWidth());
                clip.setHeight(bounds.getHeight());
            }
        };

        pageRoot.widthProperty().addListener((obs, oldValue, newValue) -> update.run());
        pageRoot.heightProperty().addListener((obs, oldValue, newValue) -> update.run());
        image.progressProperty().addListener((obs, oldValue, newValue) -> update.run());
        card.localToSceneTransformProperty().addListener(
            (obs, oldValue, newValue) -> update.run()
        );
        card.boundsInLocalProperty().addListener(
            (obs, oldValue, newValue) -> update.run()
        );
        Platform.runLater(update);
    }

    private static Rectangle2D viewportFor(Image image, double width,
            double height, boolean coverBackground) {
        if (!coverBackground) return null;
        double imageWidth = image.getWidth();
        double imageHeight = image.getHeight();
        if (imageWidth <= 0 || imageHeight <= 0) return null;
        double sceneAspect = width / height;
        double imageAspect = imageWidth / imageHeight;
        double x = 0;
        double y = 0;
        double viewportWidth = imageWidth;
        double viewportHeight = imageHeight;
        if (imageAspect > sceneAspect) {
            viewportWidth = imageHeight * sceneAspect;
            x = (imageWidth - viewportWidth) / 2;
        } else {
            viewportHeight = imageWidth / sceneAspect;
            y = (imageHeight - viewportHeight) / 2;
        }
        return new Rectangle2D(x, y, viewportWidth, viewportHeight);
    }
}
