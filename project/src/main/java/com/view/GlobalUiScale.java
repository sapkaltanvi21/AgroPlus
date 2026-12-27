package com.view;

import java.util.IdentityHashMap;
import java.util.Map;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;

/**
 * Application-wide JavaFX zoom. The zoom value is shared by all scenes and
 * windows, including scenes installed later by navigation and dialogs.
 * Use Ctrl + Plus/Equals, Ctrl + Minus, or Ctrl + 0 to change/reset zoom.
 */
public final class GlobalUiScale {

    private static final double DEFAULT_ZOOM = 1.0;
    private static final double MIN_ZOOM = 0.70;
    private static final double MAX_ZOOM = 1.40;
    private static final double ZOOM_STEP = 0.10;

    private static final Map<Window, Boolean> observedWindows = new IdentityHashMap<>();
    private static final Map<Scene, SceneViewport> viewports = new IdentityHashMap<>();

    private static double zoom = DEFAULT_ZOOM;
    private static boolean installed;

    private GlobalUiScale() {
    }

    /** Install once after JavaFX starts. Later windows and scenes are observed automatically. */
    public static void install() {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(GlobalUiScale::install);
            return;
        }
        if (installed) {
            return;
        }
        installed = true;

        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    change.getAddedSubList().forEach(GlobalUiScale::observeWindow);
                }
            }
        });
        Window.getWindows().forEach(GlobalUiScale::observeWindow);
    }

    public static double getZoom() {
        return zoom;
    }

    public static void zoomIn() {
        setZoom(Math.min(MAX_ZOOM, zoom + ZOOM_STEP));
    }

    public static void zoomOut() {
        setZoom(Math.max(MIN_ZOOM, zoom - ZOOM_STEP));
    }

    public static void resetZoom() {
        setZoom(DEFAULT_ZOOM);
    }

    private static void setZoom(double value) {
        zoom = Math.round(value * 100.0) / 100.0;
        viewports.values().forEach(viewport -> viewport.setZoom(zoom));
    }

    private static void observeWindow(Window window) {
        if (observedWindows.putIfAbsent(window, Boolean.TRUE) != null) {
            return;
        }
        window.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                observeScene(newScene);
            }
        });
        if (window.getScene() != null) {
            observeScene(window.getScene());
        }
    }

    private static void observeScene(Scene scene) {
        SceneViewport existing = viewports.get(scene);
        if (existing != null) {
            existing.installRootIfNeeded();
            return;
        }

        SceneViewport viewport = new SceneViewport(scene, scene.getRoot());
        viewports.put(scene, viewport);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!event.isControlDown()) {
                return;
            }
            KeyCode code = event.getCode();
            if (code == KeyCode.PLUS || code == KeyCode.ADD || code == KeyCode.EQUALS) {
                zoomIn();
                event.consume();
            } else if (code == KeyCode.MINUS || code == KeyCode.SUBTRACT) {
                zoomOut();
                event.consume();
            } else if (code == KeyCode.DIGIT0 || code == KeyCode.NUMPAD0) {
                resetZoom();
                event.consume();
            }
        });
        viewport.installRootIfNeeded();
    }

    private static final class SceneViewport {
        private final Scene scene;
        private final ZoomRoot zoomRoot;
        private boolean replacingRoot;

        private SceneViewport(Scene scene, Parent content) {
            this.scene = scene;
            this.zoomRoot = new ZoomRoot(content);
            this.zoomRoot.setZoom(zoom);
            scene.rootProperty().addListener((observable, oldRoot, newRoot) -> {
                if (replacingRoot || newRoot == zoomRoot || newRoot == null) {
                    return;
                }
                zoomRoot.setContent(newRoot);
                installRootIfNeeded();
            });
        }

        private void installRootIfNeeded() {
            if (scene.getRoot() != zoomRoot) {
                replacingRoot = true;
                scene.setRoot(zoomRoot);
                replacingRoot = false;
            }
        }

        private void setZoom(double value) {
            zoomRoot.setZoom(value);
        }
    }

    /** Resizes the logical viewport inversely to zoom, then scales its contents. */
    private static final class ZoomRoot extends Region {
        private Parent content;
        private double zoom = DEFAULT_ZOOM;
        private final Rectangle clip = new Rectangle();

        private ZoomRoot(Parent content) {
            setMinSize(0, 0);
            setStyle("-fx-background-color: transparent;");
            setClip(clip);
            setContent(content);
        }

        private void setContent(Parent nextContent) {
            if (content != null) {
                getChildren().remove(content);
            }
            content = nextContent;
            if (content != null) {
                getChildren().setAll(content);
                content.setScaleX(zoom);
                content.setScaleY(zoom);
            }
            requestLayout();
        }

        private void setZoom(double value) {
            zoom = value;
            if (content != null) {
                content.setScaleX(value);
                content.setScaleY(value);
            }
            requestLayout();
        }

        @Override
        protected void layoutChildren() {
            double width = getWidth();
            double height = getHeight();
            clip.setWidth(width);
            clip.setHeight(height);
            if (content == null) {
                return;
            }

            double logicalWidth = width / zoom;
            double logicalHeight = height / zoom;
            if (content instanceof Region) {
                ((Region) content).resizeRelocate(0, 0, logicalWidth, logicalHeight);
            } else {
                content.relocate(0, 0);
            }
            // Node scale properties pivot around the node center. Offset the
            // root so its scaled bounds stay aligned to the viewport origin.
            content.setTranslateX((width - logicalWidth) / 2.0);
            content.setTranslateY((height - logicalHeight) / 2.0);
        }

        @Override
        protected double computePrefWidth(double height) {
            return content instanceof Region
                    ? ((Region) content).prefWidth(height) * zoom : 700;
        }

        @Override
        protected double computePrefHeight(double width) {
            return content instanceof Region
                    ? ((Region) content).prefHeight(width) * zoom : 600;
        }
    }
}
