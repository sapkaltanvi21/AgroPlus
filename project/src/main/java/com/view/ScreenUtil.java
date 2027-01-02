 package com.view;

// import javafx.application.Platform;
// import javafx.stage.Stage;
// import javafx.stage.WindowEvent;
// import java.util.Collections;
// import java.util.Set;
// import java.util.WeakHashMap;

// public class ScreenUtil {

//     private static final Set<Stage> FULL_SCREEN_STAGES =
//             Collections.newSetFromMap(new WeakHashMap<>());

//     /** Keeps the main application stage in full-screen mode across scene changes. */
//     public static void keepFullScreen(Stage stage) {
//         if (stage == null) return;
//         if (FULL_SCREEN_STAGES.add(stage)) {
//             stage.sceneProperty().addListener((observable, oldScene, newScene) -> enterFullScreenLater(stage));
//             stage.showingProperty().addListener((observable, wasShowing, isShowing) -> {
//                 if (isShowing) enterFullScreenLater(stage);
//             });
//             stage.fullScreenProperty().addListener((observable, wasFullScreen, isFullScreen) -> {
//                 if (!isFullScreen && stage.isShowing()) enterFullScreenLater(stage);
//             });
//             stage.addEventHandler(WindowEvent.WINDOW_SHOWN, event -> enterFullScreenLater(stage));
//         }
//         enterFullScreenLater(stage);
//     }

//     private static void enterFullScreenLater(Stage stage) {
//         Platform.runLater(() -> {
//             if (stage.isShowing() && !stage.isFullScreen()) stage.setFullScreen(true);
//         });
//     }
// }

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class ScreenUtil {

    public static void setScreenSize(Stage stage) {

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());

        // stage.setX(1920);
        //  stage.setY(1080);

        stage.setWidth(bounds.getWidth());
        stage.setHeight(bounds.getHeight());
    }
}