
package com.view;

import java.net.URL;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

public class KrushiNextTheme {

    // COMMON COLOUR PALETTE
    public static final String DARK_GREEN = "#06452F";
    public static final String SIDEBAR_GREEN = "#075438";
    public static final String PRIMARY_GREEN = "#08784F";
    public static final String FRESH_GREEN = "#32A86B";
    public static final String LIGHT_GREEN = "#DDF4D9";
    public static final String BACKGROUND = "#E8F7E5";
    public static final String CARD_GREEN = "#F1FBEF";
    public static final String MINT_GREEN = "#C8EBCB";
    public static final String WHITE = "#FFFFFF";
    public static final String TEXT_DARK = "#073F2B";
    public static final String TEXT_LIGHT = "#EFFFF0";
    public static final String INPUT_GREEN = "#d6f4d6";
    public static final String MUTED_TEXT = "#55715E";

    // DASHBOARD BACKGROUND IMAGE
    private static String createDashboardBackgroundStyle() {

        URL imageUrl = KrushiNextTheme.class.getResource(
                "/assets/newBackground.jpeg"
        );

        if (imageUrl == null) {
            System.err.println(
                    "ERROR: /assets/newBackground.jpeg not found!"
            );
            return "-fx-background-color: " + BACKGROUND + ";";
        }

        return "-fx-background-image: url('"
                + imageUrl.toExternalForm() + "');"
                + "-fx-background-size: cover;"
                + "-fx-background-position: center center;"
                + "-fx-background-repeat: no-repeat;";
    }

    public static final String DASHBOARD_BACKGROUND =
            createDashboardBackgroundStyle();

    // SIDEBAR
    public static final String SIDEBAR_STYLE =
            "-fx-background-color: linear-gradient(to bottom, #06452F, #08784F);"
            + "-fx-padding: 20;";

    // HEADER
    public static final String HEADER_STYLE =
            "-fx-background-color: linear-gradient(to right, #06452F, #08784F);"
            + "-fx-padding: 15 25 15 25;"
            + "-fx-background-radius: 0 0 15 15;";

    // DASHBOARD CARDS
    public static final String CARD_STYLE =
            "-fx-background-color: rgba(193,235,190,0.72);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.75);"
            + "-fx-border-radius: 18;"
            + "-fx-border-width: 1.2;"
            + "-fx-padding: 14;"
            + "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);";

    // COMMON GLASS CARD
    public static final String GLASS_CARD_STYLE =
            "-fx-background-color: rgba(255,255,255,0.30);"
            + "-fx-background-radius: 16;"
            + "-fx-border-color: rgba(8,120,79,0.35);"
            + "-fx-border-radius: 16;"
            + "-fx-border-width: 1.2;"
            + "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.15), 14, 0.14, 0, 4);";

    public static final String GLASS_CARD_HOVER_STYLE =
            "-fx-background-color: rgba(220,233,216,0.48);"
            + "-fx-background-radius: 16;"
            + "-fx-border-color: rgba(8,120,79,0.70);"
            + "-fx-border-radius: 16;"
            + "-fx-border-width: 1.6;"
            + "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.23), 19, 0.18, 0, 6);";

    // INNER CARDS
    public static final String INNER_CARD_STYLE =
            "-fx-background-color: rgba(193,235,190,0.65);"
            + "-fx-background-radius: 18;"
            + "-fx-padding: 15;";

    // INPUT FIELD
    public static final String INPUT_FIELD_STYLE =
            "-fx-background-color: #d6f4d6;"
            + "-fx-text-fill: #073F2B;"
            + "-fx-prompt-text-fill: #829889;"
            + "-fx-border-color: #B9D8BE;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 10;";

    // COMBO BOX
    public static final String COMBO_BOX_STYLE =
            "-fx-background-color: #d6f4d6;"
            + "-fx-text-fill: #073F2B;"
            + "-fx-prompt-text-fill: #55715E;"
            + "-fx-border-color: #B9D8BE;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;";

    // DATE PICKER
    public static final String DATE_PICKER_STYLE =
            "-fx-background-color: #d6f4d6;"
            + "-fx-control-inner-background: #d6f4d6;"
            + "-fx-text-fill: #073F2B;"
            + "-fx-border-color: #B9D8BE;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 3;";

    // TEXT AREA
    public static final String TEXT_AREA_STYLE =
            "-fx-control-inner-background: #d6f4d6;"
            + "-fx-text-fill: #073F2B;"
            + "-fx-prompt-text-fill: #829889;"
            + "-fx-border-color: #B9D8BE;"
            + "-fx-border-radius: 7;"
            + "-fx-background-radius: 7;"
            + "-fx-padding: 5;";

    // PRIMARY BUTTON - DARK GREEN
    // Used by dashboard and other feature buttons.
    // My Farm buttons use their own local light-green style.
    public static final String PRIMARY_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to right, #06452F, #08784F);"
            + "-fx-text-fill: #FFFFFF;"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-border-color: #06452F;"
            + "-fx-border-radius: 25;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 8 18 8 18;"
            + "-fx-cursor: hand;";

    // SIDEBAR MENU BUTTONS
    public static final String NAV_BUTTON_STYLE =
            "-fx-background-color: transparent;"
            + "-fx-text-fill: #F0FFF2;"
            + "-fx-font-size: 14px;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 15 12 15;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-cursor: hand;";

    public static final String ACTIVE_NAV_STYLE =
            "-fx-background-color: #43A765;"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 15 12 15;"
            + "-fx-alignment: CENTER_LEFT;"
            + "-fx-cursor: hand;";

    // TEXT STYLES
    public static final String HEADING_STYLE =
            "-fx-text-fill: #073F2B;"
            + "-fx-font-size: 22px;"
            + "-fx-font-weight: bold;";

    public static final String SUBHEADING_STYLE =
            "-fx-text-fill: #073F2B;"
            + "-fx-font-size: 15px;";

    // FARM TAB STYLES - LIGHT GREEN
    // These styles are exclusive to My Farm tabs.
    private static final String FARM_TAB_NORMAL_STYLE =
            "-fx-background-color: #F1FBEF;"
            + "-fx-background-radius: 10 10 0 0;"
            + "-fx-border-color: #B9D8BE;"
            + "-fx-border-radius: 10 10 0 0;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 9 13 9 13;";

    private static final String FARM_TAB_HOVER_STYLE =
            "-fx-background-color: #C8EBCB;"
            + "-fx-background-radius: 10 10 0 0;"
            + "-fx-border-color: #A9D6AE;"
            + "-fx-border-radius: 10 10 0 0;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 9 13 9 13;";

    private static final String FARM_TAB_SELECTED_STYLE =
            "-fx-background-color: #DDF4D9;"
            + "-fx-background-radius: 10 10 0 0;"
            + "-fx-border-color: #87C994;"
            + "-fx-border-radius: 10 10 0 0;"
            + "-fx-border-width: 1.5;"
            + "-fx-padding: 9 13 9 13;";

    private static final String FARM_TAB_LABEL_STYLE =
            "-fx-text-fill: #073F2B;"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 12px;";

    // APPLY DASHBOARD BACKGROUND
    public static void applyDashboardBackground(Region region) {
        region.setStyle(DASHBOARD_BACKGROUND);
    }

    // APPLY TRANSPARENT FEATURE CONTENT
    public static void applyFeatureBackground(Region region) {
        region.setStyle("-fx-background-color: transparent;");
    }

    // APPLY DARK GREEN TEXT TO FEATURE CONTENT
    public static void applyDarkGreenText(Parent parent) {

        for (Node node : parent.getChildrenUnmodifiable()) {

            if (node instanceof Label) {
                ((Label) node).setTextFill(
                        Color.web(TEXT_DARK)
                );
            }

            if (node instanceof TextField) {
                ((TextField) node).setStyle(
                        INPUT_FIELD_STYLE
                );
            }

            if (node instanceof TextArea) {
                ((TextArea) node).setStyle(
                        TEXT_AREA_STYLE
                );
            }

            if (node instanceof ComboBox<?>) {
                ((ComboBox<?>) node).setStyle(
                        COMBO_BOX_STYLE
                );
            }

            if (node instanceof DatePicker) {
                ((DatePicker) node).setStyle(
                        DATE_PICKER_STYLE
                );
            }

            if (node instanceof Parent) {
                applyDarkGreenText((Parent) node);
            }
        }
    }

    // APPLY SIDEBAR IMAGE
    public static void applySidebar(Region region) {

        URL imageUrl = KrushiNextTheme.class.getResource(
                "/assets/krushinext_sidebar_background.png"
        );

        if (imageUrl != null) {

            Image sidebarImage = new Image(
                    imageUrl.toExternalForm()
            );

            BackgroundImage backgroundImage = new BackgroundImage(
                    sidebarImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(0, 0, false, false, false, true)
            );

            region.setBackground(
                    new Background(backgroundImage)
            );

            region.setStyle("-fx-padding: 20;");

        } else {

            region.setStyle(SIDEBAR_STYLE);

            System.err.println(
                    "ERROR: Sidebar background image not found!"
            );
        }
    }

    // APPLY HEADER
    public static void applyHeader(Region region) {
        region.setStyle(HEADER_STYLE);
    }

    // APPLY DASHBOARD CARD
    public static void applyCard(Region region) {
        region.setStyle(CARD_STYLE);
    }

    // APPLY COMMON GLASS CARD WITH HOVER EFFECT
    public static void applyGlassCard(Region region) {

        region.setStyle(GLASS_CARD_STYLE);

        region.setOnMouseEntered(event -> {
            region.setStyle(GLASS_CARD_HOVER_STYLE);
            region.setTranslateY(-3);
        });

        region.setOnMouseExited(event -> {
            region.setStyle(GLASS_CARD_STYLE);
            region.setTranslateY(0);
        });
    }

    // APPLY INNER CARD
    public static void applyInnerCard(Region region) {
        region.setStyle(INNER_CARD_STYLE);
    }

    // APPLY TEXT FIELD
    public static void applyTextField(TextField field) {

        field.setPrefHeight(42);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle(INPUT_FIELD_STYLE);
    }

    // APPLY COMBO BOX
    public static void applyComboBox(ComboBox<?> comboBox) {

        comboBox.setPrefHeight(42);
        comboBox.setMaxWidth(Double.MAX_VALUE);
        comboBox.setStyle(COMBO_BOX_STYLE);
    }

    // APPLY DATE PICKER
    public static void applyDatePicker(DatePicker datePicker) {

        datePicker.setPrefHeight(42);
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(DATE_PICKER_STYLE);
    }

    // APPLY TEXT AREA
    public static void applyTextArea(TextArea textArea) {
        textArea.setStyle(TEXT_AREA_STYLE);
    }

    // APPLY FARM TABS
    public static void applyFarmTabs(TabPane tabs) {

        tabs.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-tab-min-height: 38px;"
                + "-fx-tab-max-height: 38px;"
        );

        Runnable updateTabStyles = () -> {

            tabs.applyCss();

            // Remove black background behind the tab buttons
            Node header = tabs.lookup(".tab-header-area");

            if (header != null) {
                header.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
                );
            }

            Node headerBackground =
                    tabs.lookup(".tab-header-background");

            if (headerBackground != null) {
                headerBackground.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
                );
            }

            for (Node tabNode : tabs.lookupAll(".tab")) {

                tabNode.setStyle(FARM_TAB_NORMAL_STYLE);

                tabNode.setOnMouseEntered(event -> {

                    if (!tabNode.getPseudoClassStates().contains(
                            PseudoClass.getPseudoClass("selected"))) {

                        tabNode.setStyle(FARM_TAB_HOVER_STYLE);
                    }
                });

                tabNode.setOnMouseExited(event ->
                        Platform.runLater(
                                updateTabStylesPlaceholder(tabs)
                        )
                );

                for (Node labelNode : tabNode.lookupAll(".tab-label")) {
                    labelNode.setStyle(FARM_TAB_LABEL_STYLE);
                }
            }

            // Selected tab
            for (Node selectedNode : tabs.lookupAll(".tab:selected")) {

                selectedNode.setStyle(FARM_TAB_SELECTED_STYLE);

                for (Node labelNode :
                        selectedNode.lookupAll(".tab-label")) {

                    labelNode.setStyle(FARM_TAB_LABEL_STYLE);
                }
            }
        };

        tabs.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) ->
                        Platform.runLater(updateTabStyles)
        );

        tabs.skinProperty().addListener(
                (obs, oldSkin, newSkin) ->
                        Platform.runLater(updateTabStyles)
        );

        Platform.runLater(updateTabStyles);
    }

    // REAPPLY TAB STYLES AFTER POINTER LEAVES A TAB
    private static Runnable updateTabStylesPlaceholder(TabPane tabs) {

        return () -> {

            tabs.applyCss();

            Node header = tabs.lookup(".tab-header-area");

            if (header != null) {
                header.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
                );
            }

            Node headerBackground =
                    tabs.lookup(".tab-header-background");

            if (headerBackground != null) {
                headerBackground.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
                );
            }

            for (Node tabNode : tabs.lookupAll(".tab")) {

                tabNode.setStyle(FARM_TAB_NORMAL_STYLE);

                for (Node labelNode : tabNode.lookupAll(".tab-label")) {
                    labelNode.setStyle(FARM_TAB_LABEL_STYLE);
                }
            }

            for (Node selectedNode : tabs.lookupAll(".tab:selected")) {

                selectedNode.setStyle(FARM_TAB_SELECTED_STYLE);

                for (Node labelNode :
                        selectedNode.lookupAll(".tab-label")) {

                    labelNode.setStyle(FARM_TAB_LABEL_STYLE);
                }
            }
        };
    }

    // APPLY SCROLL PANE
    public static void applyScrollPane(ScrollPane scrollPane) {

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: transparent;"
        );
    }

    // APPLY PRIMARY BUTTON - DARK GREEN
    public static void applyPrimaryButton(Button button) {
        button.setStyle(PRIMARY_BUTTON_STYLE);
    }

    // APPLY NAV BUTTON
    // Sidebar text intentionally remains light for contrast.
    public static void applyNavButton(Button button) {
        button.setStyle(NAV_BUTTON_STYLE);
    }

    // APPLY ACTIVE NAV BUTTON
    public static void applyActiveNavButton(Button button) {
        button.setStyle(ACTIVE_NAV_STYLE);
    }
}
