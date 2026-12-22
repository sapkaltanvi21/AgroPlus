
package com.view;

import javafx.scene.layout.Region;
import javafx.scene.control.Button;
import java.net.URL;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

public class KrushiNextTheme {

    // KRUSHINEXT COMMON COLOUR PALETTE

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

    // DASHBOARD BACKGROUND IMAGE

    private static String createDashboardBackgroundStyle() {

        URL imageUrl = KrushiNextTheme.class
                .getResource("/assets/newBackground.jpeg");

        if (imageUrl == null) {
            System.err.println(
                "ERROR: dashboard_farm_background.png not found!"
            );

            return "-fx-background-color: " + BACKGROUND + ";";
        }

        return "-fx-background-image: url('" +
                imageUrl.toExternalForm() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center center;" +
                "-fx-background-repeat: no-repeat;";
    }

    public static final String DASHBOARD_BACKGROUND =
            createDashboardBackgroundStyle();

    // SIDEBAR

    public static final String SIDEBAR_STYLE =
        "-fx-background-color: linear-gradient(to bottom, " +
        "#06452F, #08784F);" +
        "-fx-padding: 20;";

    // HEADER

    public static final String HEADER_STYLE =
        "-fx-background-color: rgba(220, 248, 220, 0.65);" +
        "-fx-padding: 15 25 15 25;";

    // DASHBOARD CARDS

    public static final String CARD_STYLE =
        "-fx-background-color: rgba(193,235,190,0.72);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: rgba(255,255,255,0.75);" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.2;" +
        "-fx-padding: 14;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);";

    // INNER CARDS

    public static final String INNER_CARD_STYLE =
        "-fx-background-color: rgba(193,235,190,0.65);" +
        "-fx-background-radius: 18;" +
        "-fx-padding: 15;";

    // BUTTONS

    public static final String PRIMARY_BUTTON_STYLE =
        "-fx-background-color: linear-gradient(to right, " +
        "#075438, #08784F);" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 25;" +
        "-fx-padding: 12 25 12 25;" +
        "-fx-cursor: hand;";

    // SIDEBAR MENU BUTTONS

    public static final String NAV_BUTTON_STYLE =
        "-fx-background-color: transparent;" +
        "-fx-text-fill: #F0FFF2;" +
        "-fx-font-size: 14px;" +
        "-fx-background-radius: 25;" +
        "-fx-padding: 12 15 12 15;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-cursor: hand;";

    public static final String ACTIVE_NAV_STYLE =
        "-fx-background-color: #43A765;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 25;" +
        "-fx-padding: 12 15 12 15;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-cursor: hand;";

    // TEXT STYLES

    public static final String HEADING_STYLE =
        "-fx-text-fill: #06452F;" +
        "-fx-font-size: 22px;" +
        "-fx-font-weight: bold;";

    public static final String SUBHEADING_STYLE =
        "-fx-text-fill: #245E3D;" +
        "-fx-font-size: 15px;";

    // COMMON APPLY METHODS

    public static void applyDashboardBackground(Region region) {
        region.setStyle(DASHBOARD_BACKGROUND);
    }

   /* public static void applySidebar(Region region) {
        region.setStyle(SIDEBAR_STYLE);
    }*/
    public static void applySidebar(Region region) {

    URL imageUrl = KrushiNextTheme.class
            .getResource("/assets/krushinext_sidebar_background.png");

    if (imageUrl != null) {

        Image sidebarImage = new Image(
            imageUrl.toExternalForm()
        );

        BackgroundImage backgroundImage = new BackgroundImage(
            sidebarImage,
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.CENTER,
            new BackgroundSize(
                0, 0,
                false, false,
                false, true
            )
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

   /* public static void applyHeader(Region region) {
        region.setStyle(
            "-fx-background-color: " + SIDEBAR_GREEN + ";" +
            "-fx-background-radius: 0 0 15 15;"
        );
    }*/
    public static void applyHeader(Region region) {
    region.setStyle(
        "-fx-background-color: linear-gradient(to right, " +
        "#06452F, #08784F);" +
        "-fx-background-radius: 0 0 15 15;"
    );
    }

    public static void applyCard(Region region) {
        region.setStyle(CARD_STYLE);
    }

    public static void applyInnerCard(Region region) {
        region.setStyle(INNER_CARD_STYLE);
    }

    public static void applyPrimaryButton(Button button) {
        button.setStyle(PRIMARY_BUTTON_STYLE);
    }

    public static void applyNavButton(Button button) {
        button.setStyle(NAV_BUTTON_STYLE);
    }

    public static void applyActiveNavButton(Button button) {
        button.setStyle(ACTIVE_NAV_STYLE);
    }
}
