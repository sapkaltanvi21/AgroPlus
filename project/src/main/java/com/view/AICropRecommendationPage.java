
package com.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.model.ChatMessage;
import com.service.SarvamAIService;
import com.service.TextToSpeechService;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AICropRecommendationPage {

    // All common colours are taken from the shared KrushiNext theme.
    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String TEXT_COLOR = KrushiNextTheme.TEXT_DARK;
    private final String MUTED_TEXT = KrushiNextTheme.MUTED_TEXT;
    private final String CARD_COLOR = KrushiNextTheme.CARD_GREEN;
    private final String BORDER_COLOR = KrushiNextTheme.MINT_GREEN;
    private final String BOX_BORDER = "#AAB2AC";

    private TextField locationField;
    private TextField areaField;

    private ComboBox<String> soilBox;
    private ComboBox<String> waterBox;
    private ComboBox<String> seasonBox;

    private FlowPane recommendationContainer;
    private Label resultMessage;
    private double selectedLatitude;
    private double selectedLongitude;
    private final SarvamAIService aiService = new SarvamAIService();
    private final TextToSpeechService textToSpeechService = new TextToSpeechService();
    private TextToSpeechService.Playback activePlayback;
    private final String responseLanguage;

    private CropRecommendationEngine engine =
            new RuleBasedRecommendationEngine();

    public AICropRecommendationPage() {
        this("English");
    }

    public AICropRecommendationPage(String responseLanguage) {
        this.responseLanguage = responseLanguage == null || responseLanguage.isBlank()
                ? "English" : responseLanguage;
    }


    // MAIN PAGE

    public Parent getView() {

        VBox mainContent = new VBox(25);

        mainContent.setPadding(new Insets(30));
        mainContent.getChildren().addAll(
            createPageHeading(),
            createInformationCards(),
            createFarmInputSection(),
            createRecommendationSection());

        ScrollPane scrollPane = new ScrollPane(mainContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(true);
        mainContent.setFillWidth(true);
        mainContent.setMinWidth(0);
        mainContent.setMaxWidth(Double.MAX_VALUE);
        mainContent.setMinHeight(Region.USE_PREF_SIZE);
        applyDarkGreenText(mainContent);

        // Keep the themed background visible behind the page content.
        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );

        return scrollPane;
    }


    // PAGE HEADING

    private VBox createPageHeading() {

        VBox heading = new VBox(8);

        Label title = new Label(
            "🌱 AI Crop Recommendation"
        );

        title.setFont(Font.font(
            "Arial", FontWeight.BOLD, 29
        ));

        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
            "Discover the most suitable crops for your farm " +
            "with smart agricultural recommendations."
        );

        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setTextFill(Color.web(MUTED_TEXT));

        heading.getChildren().addAll(title, subtitle);

        return heading;
    }


    // INFORMATION CARDS

    private HBox createInformationCards() {

        HBox cards = new HBox(15);

        cards.getChildren().addAll(
            createInfoCard(
                "🌾", "Smart Suggestions",
                "Farm-based crop selection"
            ),
            createInfoCard(
                "🌤", "Season Based",
                "Suitable seasonal crops"
            ),
            createInfoCard(
                "💧", "Water Analysis",
                "Water requirement matching"
            )
        );

        return cards;
    }


    private VBox createInfoCard(
            String icon, String title, String description) {

        VBox card = new VBox(9);

        card.setPadding(new Insets(20));
        card.setPrefWidth(250);
        card.setMinHeight(110);

        card.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(24));
        iconLabel.setTextFill(Color.web(DARK_GREEN));

        Label titleLabel = new Label(title);

        titleLabel.setFont(Font.font(
            "Arial", FontWeight.BOLD, 16
        ));

        titleLabel.setTextFill(Color.web(DARK_GREEN));

        Label descLabel = new Label(description);

        descLabel.setFont(Font.font(13));
        descLabel.setTextFill(Color.web(MUTED_TEXT));

        card.getChildren().addAll(
            iconLabel, titleLabel, descLabel
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        String normalCardStyle =
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);";

        String hoverCardStyle =
            "-fx-background-color: rgba(200,235,203,0.52);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + GREEN + ";" +
            "-fx-background-color: rgba(200,235,203,0.24);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: #7C887F;" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.7;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.20), 19, 0.18, 0, 6);";

        card.setOnMouseEntered(e -> {
            card.setStyle(hoverCardStyle);
            card.setTranslateY(-3);
        });

        card.setOnMouseExited(e -> {
            card.setStyle(normalCardStyle);
            card.setTranslateY(0);
        });

        return card;
    }


    // FARM INFORMATION FORM

    private VBox createFarmInputSection() {

        VBox section = new VBox(20);

        section.setPadding(new Insets(25));

        section.setStyle(
            "-fx-background-color: rgba(255,255,255,0.34);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.3;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.13), 16, 0.15, 0, 4);"
        );

        Label heading = new Label(
            "📋 Enter Your Farm Details"
        );

        heading.setFont(Font.font(
            "Arial", FontWeight.BOLD, 20
        ));

        heading.setTextFill(Color.web(DARK_GREEN));

        Label description = new Label(
            "Provide your farm conditions to get suitable crop suggestions."
        );

        description.setTextFill(Color.web(MUTED_TEXT));

        GridPane form = new GridPane();

        form.setHgap(25);
        form.setVgap(18);
        form.setMaxWidth(Double.MAX_VALUE);

        // Location

        locationField = new TextField();
        locationField.setPromptText("e.g. Pune, Maharashtra");
        locationField.setPrefHeight(42);
        locationField.setMaxWidth(Double.MAX_VALUE);
        locationField.setStyle(
            "-fx-control-inner-background: #D6F4D6;" +
            "-fx-background-color: #D6F4D6;" +
            "-fx-text-fill: #073F2B;" +
            "-fx-prompt-text-fill: #073F2B;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10;"
        );
        Button chooseLocation = new Button("\uD83D\uDCCD Select Location");
        chooseLocation.setPrefHeight(42);
        chooseLocation.setStyle(
            "-fx-background-color: " + GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9 16;" +
            "-fx-background-radius: 7;"
        );
        chooseLocation.setOnAction(event -> chooseFarmLocation());
        HBox locationRow = new HBox(10, locationField, chooseLocation);
        locationRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(locationField, Priority.ALWAYS);

        // Land Area

        areaField = new TextField();
        areaField.setPromptText("e.g. 2.5");

        // Soil Type

        soilBox = new ComboBox<>();

        soilBox.getItems().addAll(
            "Black Soil",
            "Red Soil",
            "Sandy Soil",
            "Clayey Soil",
            "Loamy Soil"
        );

        soilBox.setPromptText("Select soil type");
        soilBox.setTooltip(new Tooltip(
            "Black soil holds moisture; red and sandy soils drain faster; clayey soil holds water; loamy soil is balanced."));

        // Water Availability

        waterBox = new ComboBox<>();

        waterBox.getItems().addAll(
            "Low",
            "Moderate",
            "High"
        );

        waterBox.setPromptText("Select water availability");
        waterBox.setTooltip(new Tooltip(
            "Low: limited irrigation or rainfall. Moderate: some reliable water. High: reliable, regular water."));

        // Season

        seasonBox = new ComboBox<>();

        seasonBox.getItems().addAll(
            "Kharif (Monsoon)",
            "Rabi (Winter)",
            "Summer"
        );

        seasonBox.setPromptText("Select season");
        seasonBox.setTooltip(new Tooltip(
            "Kharif is the monsoon season, Rabi is the winter season, and Summer is the hot season."));

        Label soilInfo = new Label(
            "Black holds moisture; sandy and red soils drain faster; loamy soil is balanced.");
        Label waterInfo = new Label(
            "Choose the usual water supply available through the growing period.");
        Label seasonInfo = new Label(
            "Kharif: monsoon  |  Rabi: winter  |  Summer: hot season");
        for (Label info : List.of(soilInfo, waterInfo, seasonInfo)) {
            info.setWrapText(true);
            info.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED_TEXT + ";");
        }
        soilBox.valueProperty().addListener((observable, oldSoil, soil) -> {
            soilInfo.setText(soil == null
                    ? "Select soil to see its drainage and crop-planning notes."
                    : soilGuidance(soil));
        });
        waterBox.valueProperty().addListener((observable, oldWater, water) -> {
            waterInfo.setText(water == null
                    ? "Select water availability to see irrigation-planning notes."
                    : waterGuidance(water));
        });

        // Add fields to form

        form.add(createField("Farm Location"), 0, 0);
        form.add(locationRow, 0, 1);

        form.add(createField("Land Area (Acres)"), 1, 0);
        form.add(areaField, 1, 1);

        form.add(createField("Soil Type"), 0, 2);
        form.add(soilBox, 0, 3);

        form.add(createField("Water Availability"), 1, 2);
        form.add(waterBox, 1, 3);

        form.add(soilInfo, 0, 4);
        form.add(waterInfo, 1, 4);
        form.add(createField("Growing Season"), 0, 5);
        form.add(seasonBox, 0, 6);
        form.add(seasonInfo, 0, 7);

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                new ColumnConstraints();

            column.setHgrow(Priority.ALWAYS);
            column.setPercentWidth(50);
            column.setFillWidth(true);
            column.setMinWidth(0);

            form.getColumnConstraints().add(column);
        }

        GridPane.setFillWidth(locationRow, true);
        GridPane.setHgrow(locationRow, Priority.ALWAYS);
        GridPane.setFillWidth(areaField, true);
        GridPane.setHgrow(areaField, Priority.ALWAYS);
        GridPane.setFillWidth(soilBox, true);
        GridPane.setHgrow(soilBox, Priority.ALWAYS);
        GridPane.setFillWidth(waterBox, true);
        GridPane.setHgrow(waterBox, Priority.ALWAYS);
        GridPane.setFillWidth(seasonBox, true);
        GridPane.setHgrow(seasonBox, Priority.ALWAYS);

        // Common field styling

        for (Node node : form.getChildren()) {

            if (node instanceof TextField) {

                TextField field = (TextField) node;

                field.setPrefHeight(42);
                field.setMaxWidth(Double.MAX_VALUE);

                field.setStyle(
                    "-fx-control-inner-background: #D6F4D6;" +
                    "-fx-background-color: #D6F4D6;" +
                    "-fx-text-fill: #073F2B;" +
                    "-fx-prompt-text-fill: #073F2B;" +
                    "-fx-border-color: " + BORDER_COLOR + ";" +
                    "-fx-border-radius: 7;" +
                    "-fx-background-radius: 7;" +
                    "-fx-padding: 10;"
                );
            }

            if (node instanceof ComboBox) {

                @SuppressWarnings("unchecked")
                ComboBox<String> combo =
                    (ComboBox<String>) node;

                combo.setPrefHeight(42);
                combo.setMaxWidth(Double.MAX_VALUE);

                combo.setStyle(
                    "-fx-background-color: #D6F4D6;" +
                    "-fx-control-inner-background: #D6F4D6;" +
                    "-fx-border-color: " + BORDER_COLOR + ";" +
                    "-fx-border-radius: 7;" +
                    "-fx-background-radius: 7;" +
                    "-fx-text-fill: #073F2B;"
                );

                // Style selected value and prompt text

                combo.setButtonCell(new ListCell<String>() {

                    @Override
                    protected void updateItem(String item, boolean empty) {

                        super.updateItem(item, empty);

                        if (empty || item == null) {
                            setText(combo.getPromptText());
                        } else {
                            setText(item);
                        }

                        setTextFill(Color.web("#073F2B"));

                        setStyle(
                            "-fx-background-color: #D6F4D6;" +
                            "-fx-text-fill: #073F2B;"
                        );
                    }
                });

                // Style dropdown options

                combo.setCellFactory(listView ->
                    new ListCell<String>() {

                        @Override
                        protected void updateItem(String item, boolean empty) {

                            super.updateItem(item, empty);

                            if (empty || item == null) {
                                setText(null);
                            } else {
                                setText(item);
                            }

                            setTextFill(Color.web("#073F2B"));

                            setStyle(
                                "-fx-background-color: #D6F4D6;" +
                                "-fx-text-fill: #073F2B;"
                            );
                        }
                    }
                );
            }
        }

        Button recommendButton = new Button(
            "🌱  Generate Crop Recommendations"
        );

        recommendButton.setPrefHeight(45);
        recommendButton.setMaxWidth(Double.MAX_VALUE);

        recommendButton.setStyle(
            "-fx-background-color: " + GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 9;" +
            "-fx-cursor: hand;"
        );

        recommendButton.setOnAction(
            e -> generateRecommendations()
        );

        VBox.setMargin(
            recommendButton,
            new Insets(5, 0, 0, 0)
        );

        section.getChildren().addAll(
            heading,
            description,
            form,
            recommendButton
        );

        return section;
    }


    private Label createField(String text) {

        Label label = new Label(text);

        label.setFont(Font.font(
            "Arial", FontWeight.BOLD, 14
        ));

        label.setTextFill(Color.web(TEXT_COLOR));

        return label;
    }

    private void applyDarkGreenText(Node node) {
        if (node instanceof Label) {
            Label label = (Label) node;
            label.setTextFill(Color.web(DARK_GREEN));
            String existingStyle = label.getStyle() == null ? "" : label.getStyle();
            label.setStyle(existingStyle + "-fx-text-fill: " + DARK_GREEN + ";");
        }
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                applyDarkGreenText(child);
            }
        }
    }


    // RECOMMENDATION SECTION

    private VBox createRecommendationSection() {

        VBox section = new VBox(18);
        section.setPadding(new Insets(22));
        section.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.2;"
        );

        Label heading = new Label(
            "🌿 Recommended Crops For Your Farm"
        );

        heading.setFont(Font.font(
            "Arial", FontWeight.BOLD, 21
        ));

        heading.setTextFill(Color.web(DARK_GREEN));

        resultMessage = new Label(
            "Enter your farm details and click Generate Crop Recommendations."
        );

        resultMessage.setTextFill(Color.web(MUTED_TEXT));
        resultMessage.setWrapText(true);

        recommendationContainer = new FlowPane();

        recommendationContainer.setHgap(18);
        recommendationContainer.setVgap(18);

        section.getChildren().addAll(
            heading,
            resultMessage,
            recommendationContainer
        );

        return section;
    }


    // GENERATE RECOMMENDATIONS
    private void chooseFarmLocation() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Select Farm Location");
        dialog.setHeaderText("Choose your farm location on the map");
        ButtonType confirm = new ButtonType("Use this location", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);
        MapView map = new MapView();
        map.setPrefSize(1200, 760);
        map.setMinSize(0, 0);
        map.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        dialog.getDialogPane().setContent(map);
        dialog.getDialogPane().setMinSize(0, 0);
        dialog.getDialogPane().setPrefSize(1200, 800);
        dialog.setResizable(true);
        dialog.showAndWait().ifPresent(choice -> {
            if (choice != confirm) return;
            selectedLatitude = map.getLatitude();
            selectedLongitude = map.getLongitude();
            MyFarmPage.getPlaceName(selectedLatitude, selectedLongitude, locationField);
        });
    }


    // GENERATE AI RECOMMENDATIONS

    private void generateRecommendations() {

        String location = locationField.getText().trim();

        if (location.isEmpty()) {

            showError("Please enter your farm location.");
            return;
        }

        double area;

        try {

            area = Double.parseDouble(
                areaField.getText().trim()
            );

        } catch (NumberFormatException ex) {

            showError("Please enter a valid land area.");
            return;
        }

        if (!Double.isFinite(area) || area <= 0) {

            showError("Land area must be greater than zero.");
            return;
        }

        if (soilBox.getValue() == null ||
            waterBox.getValue() == null ||
            seasonBox.getValue() == null) {

            showError("Please select all farm conditions.");
            return;
        }

        recommendationContainer.getChildren().clear();
        stopActivePlayback();
        resultMessage.setText("AI is reviewing your farm conditions...");
        String coordinates = selectedLatitude == 0.0 && selectedLongitude == 0.0
                ? "Not selected" : selectedLatitude + ", " + selectedLongitude;
        String prompt = "Recommend 3 to 5 crops for this farm in India. Base every suggestion "
                + "on all provided details and explain why each crop suits them. For each crop, "
                + "include water needs, suitable planting window, approximate growing duration, "
                + "and one practical risk or caution. Do not promise yield or profit and do not "
                + "invent local weather or soil test results. If any input limits a reliable "
                + "recommendation, say so. Use concise numbered plain-text sections.\n\n"
                + "Farm location: " + location + "\n"
                + "Map coordinates: " + coordinates + "\n"
                + "Land area: " + area + " acres\n"
                + "Soil type: " + soilBox.getValue() + "\n"
                + "Soil planning notes: " + soilGuidance(soilBox.getValue()) + "\n"
                + "Water availability: " + waterBox.getValue() + "\n"
                + "Water planning notes: " + waterGuidance(waterBox.getValue()) + "\n"
                + "Growing season: " + seasonBox.getValue();

        Task<String> recommendationTask = new Task<>() {
            @Override protected String call() throws Exception {
                return aiService.ask(List.of(new ChatMessage("user", prompt)), responseLanguage);
            }
        };
        recommendationTask.setOnSucceeded(event -> {
            stopActivePlayback();
            TextArea suggestions = new TextArea(recommendationTask.getValue());
            suggestions.setEditable(false);
            suggestions.setWrapText(true);
            suggestions.setPrefRowCount(12);
            suggestions.setMaxWidth(Double.MAX_VALUE);
            suggestions.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR
                    + "; -fx-control-inner-background: rgba(255,255,255,0.48);"
                    + " -fx-background-radius: 12;");
            Button readAnswer = new Button("Read Answer");
            Button stopReading = new Button("Stop Reading");
            styleSpeechButton(readAnswer, true);
            styleSpeechButton(stopReading, false);
            stopReading.setDisable(true);
            readAnswer.setOnAction(readEvent -> {
                stopActivePlayback();
                TextToSpeechService.Playback playback =
                        textToSpeechService.createPlayback(suggestions.getText(), responseLanguage);
                activePlayback = playback;
                readAnswer.setDisable(true);
                stopReading.setDisable(false);
                Task<Void> speechTask = new Task<>() {
                    @Override protected Void call() throws Exception {
                        playback.speak();
                        return null;
                    }
                };
                Runnable finish = () -> {
                    if (activePlayback == playback) activePlayback = null;
                    readAnswer.setDisable(false);
                    stopReading.setDisable(true);
                };
                speechTask.setOnSucceeded(done -> finish.run());
                speechTask.setOnFailed(failed -> {
                    finish.run();
                    Throwable error = speechTask.getException();
                    showError(error == null || error.getMessage() == null
                            ? "Unable to read the answer aloud." : error.getMessage());
                });
                Thread speechThread = new Thread(speechTask, "crop-recommendation-reading");
                speechThread.setDaemon(true);
                speechThread.start();
            });
            stopReading.setOnAction(stopEvent -> {
                stopActivePlayback();
                readAnswer.setDisable(false);
                stopReading.setDisable(true);
            });
            HBox speechControls = new HBox(12, readAnswer, stopReading);
            speechControls.setAlignment(Pos.CENTER_LEFT);
            suggestions.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR
                    + "; -fx-padding: 16; -fx-background-color: rgba(255,255,255,0.48);"
                    + " -fx-background-radius: 12;");
            recommendationContainer.getChildren().setAll(suggestions, speechControls);
            resultMessage.setText("AI crop suggestions for " + location + " (" + responseLanguage + "):");
        });
        recommendationTask.setOnFailed(event -> {
            Throwable error = recommendationTask.getException();
            resultMessage.setText(error == null ? "AI recommendation failed. Please try again."
                    : "AI recommendation failed: " + error.getMessage());
        });
        Thread request = new Thread(recommendationTask, "ai-crop-recommendation");
        request.setDaemon(true);
        request.start();
    }

    private void stopActivePlayback() {
        if (activePlayback != null) {
            activePlayback.stop();
            activePlayback = null;
        }
    }

    private void styleSpeechButton(Button button, boolean primary) {
        button.setStyle("-fx-background-color: " + (primary ? GREEN : DARK_GREEN) + ";"
                + " -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-padding: 9 16; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    private String soilGuidance(String soil) {
        return switch (soil) {
            case "Black Soil" -> "Often retains moisture well; check drainage and avoid working it when overly wet. Consider crops suited to heavier soil.";
            case "Red Soil" -> "Usually drains faster and may need organic matter and planned irrigation; use soil-test results for nutrient decisions.";
            case "Sandy Soil" -> "Drains quickly and holds less water; plan more frequent, measured irrigation and protect nutrients with organic matter.";
            case "Clayey Soil" -> "Can retain water and become waterlogged; check drainage and avoid excess irrigation.";
            case "Loamy Soil" -> "Often provides a useful balance of drainage and moisture retention; confirm fertility and pH with a soil test.";
            default -> "Confirm soil texture, drainage and fertility with a soil test before choosing a crop.";
        };
    }

    private String waterGuidance(String availability) {
        return switch (availability) {
            case "Low" -> "Prefer crops suited to limited water, conserve moisture with mulch and plan irrigation around crop stage.";
            case "Moderate" -> "Choose crops matching dependable seasonal water and schedule irrigation using rainfall and soil moisture.";
            case "High" -> "Reliable water expands crop options, but avoid overwatering and check drainage and crop-specific demand.";
            default -> "Estimate dependable rainfall and irrigation across the full growing season.";
        };
    }


    // CROP RECOMMENDATION CARD

    private VBox createCropCard(
            CropRecommendation crop, double area) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));
        card.setPrefWidth(275);
        card.setMinHeight(250);

        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.38);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);"
        );

        Label cropIcon = new Label(crop.icon);
        cropIcon.setFont(Font.font(36));

        Label cropName = new Label(crop.name);

        cropName.setFont(Font.font(
            "Arial", FontWeight.BOLD, 19
        ));

        cropName.setTextFill(Color.web(DARK_GREEN));

        Label score = new Label(
            crop.score + "% Suitable"
        );

        score.setStyle(
            "-fx-background-color: " + KrushiNextTheme.LIGHT_GREEN + ";" +
            "-fx-text-fill: " + GREEN + ";" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 7 12;" +
            "-fx-background-radius: 15;"
        );

        Label duration = new Label(
            "⏳ Duration: " + crop.duration
        );

        Label water = new Label(
            "💧 Water: " + crop.water
        );

        Label yield = new Label(
            "🌾 Expected yield: " + crop.yield
        );

        for (Label label : List.of(duration, water, yield)) {

            label.setFont(Font.font(13));
            label.setTextFill(Color.web(MUTED_TEXT));
        }

        Button detailsButton = new Button(
            "View Crop Details"
        );

        detailsButton.setMaxWidth(Double.MAX_VALUE);
        detailsButton.setPrefHeight(38);

        detailsButton.setStyle(
            "-fx-background-color: " + GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        detailsButton.setOnAction(
            e -> showCropDetails(crop, area)
        );

        card.getChildren().addAll(
            cropIcon,
            cropName,
            score,
            duration,
            water,
            yield,
            detailsButton
        );

        String normalCardStyle =
            "-fx-background-color: rgba(255,255,255,0.38);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + BOX_BORDER + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);";

        String hoverCardStyle =
            "-fx-background-color: rgba(200,235,203,0.56);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + GREEN + ";" +
            "-fx-border-color: #7C887F;" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.8;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.22), 20, 0.20, 0, 6);";

        card.setOnMouseEntered(e -> {
            card.setStyle(hoverCardStyle);
            card.setTranslateY(-4);
        });

        card.setOnMouseExited(e -> {
            card.setStyle(normalCardStyle);
            card.setTranslateY(0);
        });

        return card;
    }


    // CROP DETAILS POPUP

    private void showCropDetails(
            CropRecommendation crop, double area) {

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle("Crop Information");

        alert.setHeaderText(
            crop.icon + " " + crop.name
        );

        alert.setContentText(
            "Crop: " + crop.name +

            "\n\nSuitability Score: " + crop.score + "%" +

            "\n\nGrowing Duration: " + crop.duration +

            "\n\nWater Requirement: " + crop.water +

            "\n\nExpected Yield: " + crop.yield +

            "\n\nLand Area: " + area + " acres" +

            "\n\nCultivation Guidance:\n" + crop.guidance +

            "\n\nNote: Yield and suitability are indicative " +
            "demo estimates, not guaranteed results."
        );

        alert.showAndWait();
    }


    // ERROR MESSAGE

    private void showError(String message) {

        Alert alert = new Alert(
            Alert.AlertType.WARNING
        );

        alert.setTitle("Farm Information");
        alert.setHeaderText("Please check your details");
        alert.setContentText(message);

        alert.showAndWait();
    }


    // FARM INPUT MODEL

    private static class FarmInput {

        String location;
        double area;
        String soil;
        String water;
        String season;

        FarmInput(
                String location,
                double area,
                String soil,
                String water,
                String season) {

            this.location = location;
            this.area = area;
            this.soil = soil;
            this.water = water;
            this.season = season;
        }
    }


    // CROP MODEL

    private static class Crop {

        String name;
        String icon;
        String duration;
        String water;
        String yield;
        String guidance;

        String[] soils;
        String preferredWater;
        String preferredSeason;

        Crop(
                String name,
                String icon,
                String duration,
                String water,
                String yield,
                String guidance,
                String[] soils,
                String preferredWater,
                String preferredSeason) {

            this.name = name;
            this.icon = icon;
            this.duration = duration;
            this.water = water;
            this.yield = yield;
            this.guidance = guidance;
            this.soils = soils;
            this.preferredWater = preferredWater;
            this.preferredSeason = preferredSeason;
        }
    }


    // CROP RECOMMENDATION MODEL

    private static class CropRecommendation {

        String name;
        String icon;
        String duration;
        String water;
        String yield;
        String guidance;

        int score;

        CropRecommendation(Crop crop, int score) {

            this.name = crop.name;
            this.icon = crop.icon;
            this.duration = crop.duration;
            this.water = crop.water;
            this.yield = crop.yield;
            this.guidance = crop.guidance;

            this.score = score;
        }
    }


    // RECOMMENDATION ENGINE INTERFACE

    private interface CropRecommendationEngine {

        List<CropRecommendation> recommend(FarmInput input);
    }


    // BASIC RULE-BASED RECOMMENDATION ENGINE

    private static class RuleBasedRecommendationEngine
            implements CropRecommendationEngine {

        private final List<Crop> crops = new ArrayList<>();

        RuleBasedRecommendationEngine() {

            crops.add(new Crop(
                "Pearl Millet",
                "🌾",
                "75–90 days",
                "Low",
                "8–12 quintals/acre",
                "Prepare a well-drained field, sow with suitable " +
                "spacing and avoid waterlogging.",
                new String[]{
                    "Black Soil", "Red Soil", "Sandy Soil"
                },
                "Low",
                "Kharif (Monsoon)"
            ));

            crops.add(new Crop(
                "Chickpea",
                "🫘",
                "90–120 days",
                "Low",
                "4–8 quintals/acre",
                "Use suitable chickpea varieties, well-drained soil " +
                "and timely weed management.",
                new String[]{
                    "Black Soil", "Loamy Soil", "Red Soil"
                },
                "Low",
                "Rabi (Winter)"
            ));

            crops.add(new Crop(
                "Turmeric",
                "🟠",
                "7–9 months",
                "High",
                "80–120 quintals/acre",
                "Use healthy rhizomes, organic matter, mulch and " +
                "well-managed irrigation.",
                new String[]{
                    "Black Soil", "Red Soil", "Loamy Soil"
                },
                "High",
                "Kharif (Monsoon)"
            ));

            crops.add(new Crop(
                "Tomato",
                "🍅",
                "90–120 days",
                "Moderate",
                "80–120 quintals/acre",
                "Use healthy seedlings, provide support where needed " +
                "and monitor pests and diseases.",
                new String[]{
                    "Red Soil", "Loamy Soil", "Sandy Soil"
                },
                "Moderate",
                "Rabi (Winter)"
            ));

            crops.add(new Crop(
                "Dragon Fruit",
                "🐉",
                "18–24 months for initial commercial harvest",
                "Moderate",
                "Varies by variety and farm management",
                "Use well-drained soil, suitable support structures " +
                "and avoid excessive irrigation.",
                new String[]{
                    "Sandy Soil", "Red Soil", "Loamy Soil"
                },
                "Moderate",
                "Summer"
            ));

            crops.add(new Crop(
                "Mushroom",
                "🍄",
                "25–45 days per crop cycle",
                "Moderate",
                "Varies by species and growing system",
                "Use a suitable growing room, clean substrate, " +
                "controlled humidity and proper hygiene.",
                new String[]{
                    "Loamy Soil", "Black Soil", "Red Soil",
                    "Sandy Soil", "Clayey Soil"
                },
                "Moderate",
                "Rabi (Winter)"
            ));
        }


        @Override
        public List<CropRecommendation> recommend(FarmInput input) {

            List<CropRecommendation> results =
                new ArrayList<>();

            for (Crop crop : crops) {

                int score = 45;

                // Soil matching

                for (String soil : crop.soils) {

                    if (input.soil.equals(soil)) {

                        score += 25;
                        break;
                    }
                }

                // Water matching

                if (input.water.equals(crop.preferredWater)) {

                    score += 12;

                } else {

                    score += 5;
                }

                // Season matching

                if (input.season.equals(crop.preferredSeason)) {

                    score += 10;
                }

                score = Math.min(score, 98);

                results.add(
                    new CropRecommendation(crop, score)
                );
            }

            Collections.sort(
                results,
                Comparator.comparingInt(
                    (CropRecommendation c) -> c.score
                ).reversed()
            );

            return results;
        }
    }
}
