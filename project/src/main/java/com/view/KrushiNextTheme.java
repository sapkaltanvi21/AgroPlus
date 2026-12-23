package com.view;

import java.net.URL;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

/**
 * Central styling class for every KrushiNext dashboard and feature page.
 *
 * Keep shared colours and reusable component styles here. Dashboard/page
 * classes should call these methods instead of defining their own theme CSS.
 */
public final class KrushiNextTheme {

    private KrushiNextTheme() {
        // Utility class
    }

    // ---------------------------------------------------------------------
    // COMMON COLOUR PALETTE
    // ---------------------------------------------------------------------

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
    public static final String MUTED_TEXT = TEXT_DARK;
    public static final String BORDER_GREEN = "#B8DCC0";
    public static final String INPUT_BACKGROUND = "#D6F4D6";
    public static final String SUCCESS_GREEN = "#23834E";
    public static final String WARNING_AMBER = "#B7791F";
    public static final String ERROR_RED = "#B83B3B";

    // ---------------------------------------------------------------------
    // BACKGROUND IMAGES
    // ---------------------------------------------------------------------

    private static final String DASHBOARD_BACKGROUND_PATH =
            "/assets/newBackground.jpeg";

    private static final String SIDEBAR_BACKGROUND_PATH =
            "/assets/krushinext_sidebar_background.png";

    private static String createDashboardBackgroundStyle() {
        URL imageUrl = KrushiNextTheme.class.getResource(
                DASHBOARD_BACKGROUND_PATH);

        if (imageUrl == null) {
            System.err.println(
                    "KrushiNextTheme: Missing " + DASHBOARD_BACKGROUND_PATH);
            return "-fx-background-color: " + BACKGROUND + ";";
        }

        return "-fx-background-image: url('" + imageUrl.toExternalForm() + "');"
                + "-fx-background-size: cover;"
                + "-fx-background-position: center center;"
                + "-fx-background-repeat: no-repeat;";
    }

    public static final String DASHBOARD_BACKGROUND =
            createDashboardBackgroundStyle();

    // ---------------------------------------------------------------------
    // MAIN LAYOUT, SIDEBAR AND HEADER
    // ---------------------------------------------------------------------

    public static final String ROOT_STYLE =
            "-fx-background-color: " + BACKGROUND + ";";

    public static final String SIDEBAR_STYLE =
            "-fx-background-color: linear-gradient(to bottom, "
                    + DARK_GREEN + ", " + SIDEBAR_GREEN + ");"
                    + "-fx-padding: 20;";

    // Header intentionally uses the same emerald family as the sidebar.
    public static final String HEADER_STYLE =
            "-fx-background-color: linear-gradient(to right, "
                    + DARK_GREEN + ", " + SIDEBAR_GREEN + ");"
                    + "-fx-padding: 15 25 15 25;"
                    + "-fx-background-radius: 0 0 15 15;";

    public static final String CONTENT_OVERLAY_STYLE =
            "-fx-background-color: rgba(232,247,229,0.12);";

    // ---------------------------------------------------------------------
    // CARDS AND PANELS
    // ---------------------------------------------------------------------

    public static final String CARD_STYLE =
            "-fx-background-color: rgba(193,235,190,0.72);"
                    + "-fx-background-radius: 18;"
                    + "-fx-border-color: rgba(255,255,255,0.78);"
                    + "-fx-border-radius: 18;"
                    + "-fx-border-width: 1.2;"
                    + "-fx-padding: 14;"
                    + "-fx-effect: dropshadow(gaussian, "
                    + "rgba(6,69,47,0.18), 14, 0, 0, 4);";

    public static final String INNER_CARD_STYLE =
            "-fx-background-color: rgba(193,235,190,0.65);"
                    + "-fx-background-radius: 16;"
                    + "-fx-border-color: rgba(255,255,255,0.55);"
                    + "-fx-border-radius: 16;"
                    + "-fx-border-width: 1;"
                    + "-fx-padding: 15;";

    public static final String GLASS_CARD_STYLE =
            "-fx-background-color: rgba(241,251,239,0.78);"
                    + "-fx-background-radius: 18;"
                    + "-fx-border-color: rgba(255,255,255,0.82);"
                    + "-fx-border-radius: 18;"
                    + "-fx-border-width: 1.2;"
                    + "-fx-effect: dropshadow(gaussian, "
                    + "rgba(6,69,47,0.14), 16, 0.12, 0, 4);";

    public static final String CARD_HOVER_STYLE =
            "-fx-background-color: rgba(200,235,203,0.88);"
                    + "-fx-background-radius: 18;"
                    + "-fx-border-color: " + FRESH_GREEN + ";"
                    + "-fx-border-radius: 18;"
                    + "-fx-border-width: 1.6;"
                    + "-fx-effect: dropshadow(gaussian, "
                    + "rgba(6,69,47,0.23), 19, 0.16, 0, 6);";

    public static final String SECTION_STYLE =
            "-fx-background-color: rgba(241,251,239,0.68);"
                    + "-fx-background-radius: 18;"
                    + "-fx-border-color: rgba(184,220,192,0.85);"
                    + "-fx-border-radius: 18;"
                    + "-fx-border-width: 1;"
                    + "-fx-padding: 22;";


    // Farmer dashboard glass treatments. Keep these here so feature pages
    // share one source for their colours and visual states.
    public static final String FARMER_PANEL_STYLE = GLASS_CARD_STYLE;

    public static final String FARMER_PANEL_HOVER_STYLE = CARD_HOVER_STYLE;

    public static final String CROP_TILE_STYLE =
            "-fx-background-color: rgba(255,255,255,0.30);"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: rgba(54,123,80,0.25);"
                    + "-fx-border-radius: 12;";

    public static final String CROP_TILE_HOVER_STYLE =
            "-fx-background-color: rgba(220,233,216,0.48);"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: " + PRIMARY_GREEN + ";"
                    + "-fx-border-radius: 12;";

    public static final String QUICK_ACTION_STYLE =
            "-fx-background-color: rgba(220,233,216,0.38);"
                    + "-fx-background-radius: 13;"
                    + "-fx-border-color: rgba(54,123,80,0.20);"
                    + "-fx-border-radius: 13;";

    public static final String QUICK_ACTION_HOVER_STYLE =
            "-fx-background-color: rgba(220,233,216,0.70);"
                    + "-fx-background-radius: 13;"
                    + "-fx-border-color: " + PRIMARY_GREEN + ";"
                    + "-fx-border-radius: 13;";

    // ---------------------------------------------------------------------
    // BUTTONS
    // ---------------------------------------------------------------------

    public static final String PRIMARY_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to right, "
                    + SIDEBAR_GREEN + ", " + PRIMARY_GREEN + ");"
                    + "-fx-text-fill: " + WHITE + ";"
                    + "-fx-font-size: 14px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 24;"
                    + "-fx-padding: 11 23 11 23;"
                    + "-fx-cursor: hand;";

    public static final String PRIMARY_BUTTON_HOVER_STYLE =
            "-fx-background-color: " + FRESH_GREEN + ";"
                    + "-fx-text-fill: " + WHITE + ";"
                    + "-fx-font-size: 14px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 24;"
                    + "-fx-padding: 11 23 11 23;"
                    + "-fx-cursor: hand;";

    public static final String SECONDARY_BUTTON_STYLE =
            "-fx-background-color: rgba(200,235,203,0.82);"
                    + "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-font-size: 13px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 22;"
                    + "-fx-border-color: " + BORDER_GREEN + ";"
                    + "-fx-border-radius: 22;"
                    + "-fx-padding: 10 20 10 20;"
                    + "-fx-cursor: hand;";

    public static final String NAV_BUTTON_STYLE =
            "-fx-background-color: transparent;"
                    + "-fx-text-fill: " + TEXT_LIGHT + ";"
                    + "-fx-font-size: 14px;"
                    + "-fx-background-radius: 25;"
                    + "-fx-padding: 12 15 12 15;"
                    + "-fx-alignment: CENTER_LEFT;"
                    + "-fx-cursor: hand;";

    public static final String NAV_BUTTON_HOVER_STYLE =
            "-fx-background-color: rgba(50,168,107,0.28);"
                    + "-fx-text-fill: " + WHITE + ";"
                    + "-fx-font-size: 14px;"
                    + "-fx-background-radius: 25;"
                    + "-fx-padding: 12 15 12 15;"
                    + "-fx-alignment: CENTER_LEFT;"
                    + "-fx-cursor: hand;";

    public static final String ACTIVE_NAV_STYLE =
            "-fx-background-color: " + FRESH_GREEN + ";"
                    + "-fx-text-fill: " + WHITE + ";"
                    + "-fx-font-size: 14px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 25;"
                    + "-fx-padding: 12 15 12 15;"
                    + "-fx-alignment: CENTER_LEFT;"
                    + "-fx-cursor: hand;";

    public static final String DISABLED_BUTTON_STYLE =
            "-fx-background-color: #B8CDBD;"
                    + "-fx-text-fill: #64776A;"
                    + "-fx-background-radius: 22;"
                    + "-fx-opacity: 0.8;";

    // ---------------------------------------------------------------------
    // TYPOGRAPHY
    // ---------------------------------------------------------------------

    public static final String FONT_FAMILY = "Arial";

    public static final String PAGE_TITLE_STYLE =
            "-fx-text-fill: " + DARK_GREEN + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 25px;"
                    + "-fx-font-weight: bold;";

    public static final String HEADING_STYLE =
            "-fx-text-fill: " + DARK_GREEN + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 22px;"
                    + "-fx-font-weight: bold;";

    public static final String SUBHEADING_STYLE =
            "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 15px;"
                    + "-fx-font-weight: bold;";

    public static final String BODY_TEXT_STYLE =
            "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 13px;";

    public static final String MUTED_TEXT_STYLE =
            "-fx-text-fill: " + MUTED_TEXT + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 12px;";

    public static final String LIGHT_TEXT_STYLE =
            "-fx-text-fill: " + TEXT_LIGHT + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';";

    public static final String FIELD_LABEL_STYLE =
            "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-font-family: '" + FONT_FAMILY + "';"
                    + "-fx-font-size: 13px;"
                    + "-fx-font-weight: bold;";

    // ---------------------------------------------------------------------
    // INPUTS
    // ---------------------------------------------------------------------

    public static final String INPUT_STYLE =
            "-fx-background-color: " + INPUT_BACKGROUND + ";"
                    + "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-prompt-text-fill: #789080;"
                    + "-fx-border-color: " + BORDER_GREEN + ";"
                    + "-fx-border-width: 1;"
                    + "-fx-border-radius: 9;"
                    + "-fx-background-radius: 9;"
                    + "-fx-padding: 10 12 10 12;"
                    + "-fx-font-size: 13px;";

    public static final String INPUT_FOCUSED_STYLE =
            "-fx-background-color: " + INPUT_BACKGROUND + ";"
                    + "-fx-text-fill: " + TEXT_DARK + ";"
                    + "-fx-prompt-text-fill: #789080;"
                    + "-fx-border-color: " + PRIMARY_GREEN + ";"
                    + "-fx-border-width: 1.5;"
                    + "-fx-border-radius: 9;"
                    + "-fx-background-radius: 9;"
                    + "-fx-padding: 10 12 10 12;"
                    + "-fx-font-size: 13px;";

    public static final String COMBO_BOX_STYLE = INPUT_STYLE;

    public static final String TEXT_AREA_STYLE =
            INPUT_STYLE + "-fx-control-inner-background: " + INPUT_BACKGROUND + ";";

    // ---------------------------------------------------------------------
    // TABLES AND LISTS
    // ---------------------------------------------------------------------

    public static final String TABLE_STYLE =
            "-fx-background-color: rgba(241,251,239,0.82);"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: " + BORDER_GREEN + ";"
                    + "-fx-border-radius: 12;"
                    + "-fx-table-cell-border-color: rgba(184,220,192,0.65);";

    public static final String TABLE_HEADER_STYLE =
            "-fx-background-color: " + SIDEBAR_GREEN + ";"
                    + "-fx-text-fill: " + WHITE + ";"
                    + "-fx-font-weight: bold;";

    public static final String TABLE_ROW_STYLE =
            "-fx-background-color: rgba(241,251,239,0.78);"
                    + "-fx-text-fill: " + TEXT_DARK + ";";

    public static final String TABLE_ROW_HOVER_STYLE =
            "-fx-background-color: rgba(200,235,203,0.85);"
                    + "-fx-text-fill: " + TEXT_DARK + ";";

    // ---------------------------------------------------------------------
    // STATUS LABELS / BADGES
    // ---------------------------------------------------------------------

    public static final String SUCCESS_BADGE_STYLE =
            "-fx-background-color: rgba(50,168,107,0.18);"
                    + "-fx-text-fill: " + SUCCESS_GREEN + ";"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 5 10 5 10;"
                    + "-fx-background-radius: 15;";

    public static final String WARNING_BADGE_STYLE =
            "-fx-background-color: rgba(183,121,31,0.16);"
                    + "-fx-text-fill: " + WARNING_AMBER + ";"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 5 10 5 10;"
                    + "-fx-background-radius: 15;";

    public static final String ERROR_BADGE_STYLE =
            "-fx-background-color: rgba(184,59,59,0.14);"
                    + "-fx-text-fill: " + ERROR_RED + ";"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 5 10 5 10;"
                    + "-fx-background-radius: 15;";

    // ---------------------------------------------------------------------
    // SCROLLPANE
    // ---------------------------------------------------------------------

    public static final String SCROLL_PANE_STYLE =
            "-fx-background-color: transparent;"
                    + "-fx-background: transparent;"
                    + "-fx-border-color: transparent;"
                    + "-fx-padding: 0;";

    public static final String SCROLL_CONTENT_STYLE =
            "-fx-background-color: transparent;";

    // Hiding the bars visually while preserving normal scrolling.
    public static final String HIDDEN_SCROLLBAR_STYLE =
            ".scroll-bar:vertical, .scroll-bar:horizontal {"
                    + "-fx-pref-width: 0;"
                    + "-fx-pref-height: 0;"
                    + "-fx-opacity: 0;"
                    + "-fx-padding: 0;"
                    + "}"
                    + ".scroll-bar .thumb {"
                    + "-fx-background-color: transparent;"
                    + "}";

    // ---------------------------------------------------------------------
    // DIALOGS
    // ---------------------------------------------------------------------

    public static final String DIALOG_PANE_STYLE =
            "-fx-background-color: " + CARD_GREEN + ";"
                    + "-fx-border-color: " + BORDER_GREEN + ";"
                    + "-fx-border-radius: 12;"
                    + "-fx-background-radius: 12;";

    public static final String DIALOG_HEADER_STYLE =
            "-fx-text-fill: " + DARK_GREEN + ";"
                    + "-fx-font-size: 17px;"
                    + "-fx-font-weight: bold;";

    // ---------------------------------------------------------------------
    // COMMON APPLY METHODS
    // ---------------------------------------------------------------------

    public static void applyDashboardBackground(Region region) {
        if (region != null) {
            region.setStyle(DASHBOARD_BACKGROUND);
        }
    }

    public static void applyRoot(Region region) {
        if (region != null) {
            region.setStyle(ROOT_STYLE);
        }
    }

    public static void applySidebar(Region region) {
        if (region == null) {
            return;
        }

        URL imageUrl = KrushiNextTheme.class.getResource(
                SIDEBAR_BACKGROUND_PATH);

        if (imageUrl != null) {
            Image sidebarImage = new Image(
                    imageUrl.toExternalForm(), false);

            BackgroundImage backgroundImage = new BackgroundImage(
                    sidebarImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(
                            1, 1, true, true, false, true));

            region.setBackground(new Background(backgroundImage));
            region.setStyle("-fx-padding: 20;");
        } else {
            region.setStyle(SIDEBAR_STYLE);
            System.err.println(
                    "KrushiNextTheme: Missing " + SIDEBAR_BACKGROUND_PATH);
        }
    }

    public static void applyHeader(Region region) {
        if (region != null) {
            region.setStyle(HEADER_STYLE);
        }
    }

    public static void applyCard(Region region) {
        if (region != null) {
            region.setStyle(CARD_STYLE);
        }
    }

    public static void applyInnerCard(Region region) {
        if (region != null) {
            region.setStyle(INNER_CARD_STYLE);
        }
    }

    public static void applyGlassCard(Region region) {
        if (region != null) {
            region.setStyle(GLASS_CARD_STYLE);
        }
    }

    public static void applySection(Region region) {
        if (region != null) {
            region.setStyle(SECTION_STYLE);
        }
    }

    public static void applyPrimaryButton(Button button) {
        if (button != null) {
            button.setStyle(PRIMARY_BUTTON_STYLE);
        }
    }

    public static void applySecondaryButton(Button button) {
        if (button != null) {
            button.setStyle(SECONDARY_BUTTON_STYLE);
        }
    }

    public static void applyNavButton(Button button) {
        if (button != null) {
            button.setStyle(NAV_BUTTON_STYLE);
        }
    }

    public static void applyActiveNavButton(Button button) {
        if (button != null) {
            button.setStyle(ACTIVE_NAV_STYLE);
        }
    }

    public static void applyInput(TextField field) {
        if (field != null) {
            field.setStyle(INPUT_STYLE);
        }
    }

    public static void applyInput(ComboBox<?> comboBox) {
        if (comboBox != null) {
            comboBox.setStyle(COMBO_BOX_STYLE);
        }
    }

    public static void applyInput(TextArea textArea) {
        if (textArea != null) {
            textArea.setStyle(TEXT_AREA_STYLE);
        }
    }

    public static void applyFieldLabel(Label label) {
        if (label != null) {
            label.setStyle(FIELD_LABEL_STYLE);
        }
    }

    public static void applyHeading(Label label) {
        if (label != null) {
            label.setStyle(HEADING_STYLE);
        }
    }

    public static void applySubheading(Label label) {
        if (label != null) {
            label.setStyle(SUBHEADING_STYLE);
        }
    }

    public static void applyMutedText(Label label) {
        if (label != null) {
            label.setStyle(MUTED_TEXT_STYLE);
        }
    }

    public static void applyScrollPane(ScrollPane scrollPane) {
        if (scrollPane == null) {
            return;
        }

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(true);
        scrollPane.setStyle(SCROLL_PANE_STYLE);
        scrollPane.setBackground(Background.EMPTY);
    }

    public static void applyCardHover(Region region, boolean hovered) {
        if (region == null) {
            return;
        }

        region.setStyle(hovered ? CARD_HOVER_STYLE : CARD_STYLE);
        region.setTranslateY(hovered ? -3 : 0);
    }

    public static void applyPrimaryButtonHover(Button button, boolean hovered) {
        if (button != null) {
            button.setStyle(
                    hovered ? PRIMARY_BUTTON_HOVER_STYLE
                            : PRIMARY_BUTTON_STYLE);
        }
    }

    public static void applyNavButtonHover(Button button, boolean hovered) {
        if (button != null) {
            button.setStyle(
                    hovered ? NAV_BUTTON_HOVER_STYLE : NAV_BUTTON_STYLE);
        }
    }

    public static void applyStatus(Label label, String status) {
        if (label == null || status == null) {
            return;
        }

        switch (status.trim().toLowerCase()) {
            case "success":
            case "completed":
            case "active":
                label.setStyle(SUCCESS_BADGE_STYLE);
                break;
            case "warning":
            case "pending":
                label.setStyle(WARNING_BADGE_STYLE);
                break;
            case "error":
            case "failed":
                label.setStyle(ERROR_BADGE_STYLE);
                break;
            default:
                label.setStyle(MUTED_TEXT_STYLE);
                break;
        }
    }
}
