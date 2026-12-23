package com.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AICropRecommendationPage {

    private final String GREEN = "#16834A";
    private final String DARK_GREEN = "#075332";
    private final String TEXT_COLOR = "#234B35";
    private final String MUTED_TEXT = "#5F7B68";

    private TextField locationField;
    private TextField areaField;
    private TextField soilPHField;

    private ComboBox<String> soilBox;
    private ComboBox<String> waterBox;
    private ComboBox<String> seasonBox;

    private FlowPane recommendationContainer;
    private Label resultMessage;

    private CropRecommendationEngine engine =
        new RuleBasedRecommendationEngine();


    // MAIN PAGE
    public Parent getView() {

        VBox mainContent = new VBox(25);

        mainContent.setPadding(new Insets(30));

        mainContent.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #E9F7E8, #D7F0D9);"
        );

        mainContent.getChildren().addAll(
            createPageHeading(),
            createInformationCards(),
            createFarmInputSection(),
            createRecommendationSection()
        );

        ScrollPane scrollPane = new ScrollPane(mainContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;" +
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
            "Arial", FontWeight.BOLD, 28
        ));

        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
            "Discover the most suitable crops for your farm " +
            "with smart agricultural recommendations."
        );

        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#657568"));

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
            "-fx-background-color: rgba(255,255,255,0.76);" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: rgba(28,130,75,0.14);" +
            "-fx-border-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(23));

        Label titleLabel = new Label(title);

        titleLabel.setFont(Font.font(
            "Arial", FontWeight.BOLD, 15
        ));

        titleLabel.setTextFill(Color.web(DARK_GREEN));

        Label descLabel = new Label(description);

        descLabel.setFont(Font.font(12));
        descLabel.setTextFill(Color.web("#758477"));

        card.getChildren().addAll(
            iconLabel, titleLabel, descLabel
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }


    // FARM INFORMATION FORM
    private VBox createFarmInputSection() {

        VBox section = new VBox(20);

        section.setPadding(new Insets(25));

        section.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);" +
            "-fx-background-radius: 17;" +
            "-fx-border-color: rgba(28,130,75,0.14);" +
            "-fx-border-radius: 17;" +
            "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        Label heading = new Label(
            "📋 Enter Your Farm Details"
        );

        heading.setFont(Font.font(
            "Arial", FontWeight.BOLD, 19
        ));

        heading.setTextFill(Color.web(DARK_GREEN));

        Label description = new Label(
            "Provide your farm conditions to get suitable crop suggestions."
        );

        description.setTextFill(Color.web("#718071"));

        GridPane form = new GridPane();

        form.setHgap(25);
        form.setVgap(18);

        locationField = new TextField();
        locationField.setPromptText("e.g. Pune, Maharashtra");

        areaField = new TextField();
        areaField.setPromptText("e.g. 2.5");

        soilBox = new ComboBox<>();

        soilBox.getItems().addAll(
            "Black Soil",
            "Red Soil",
            "Sandy Soil",
            "Clayey Soil",
            "Loamy Soil"
        );

        soilBox.setPromptText("Select soil type");

        soilPHField = new TextField();

        soilPHField.setPromptText(
            "Enter soil pH (0 - 14)"
        );

        waterBox = new ComboBox<>();

        waterBox.getItems().addAll(
            "Low",
            "Moderate",
            "High"
        );

        waterBox.setPromptText("Select water availability");

        seasonBox = new ComboBox<>();

        seasonBox.getItems().addAll(
            "Kharif (Monsoon)",
            "Rabi (Winter)",
            "Summer"
        );

        seasonBox.setPromptText("Select season");


        form.add(createField("Farm Location"), 0, 0);
        form.add(locationField, 0, 1);

        form.add(createField("Land Area (Acres)"), 1, 0);
        form.add(areaField, 1, 1);

        form.add(createField("Soil Type"), 0, 2);
        form.add(soilBox, 0, 3);

        form.add(createField("Water Availability"), 1, 2);
        form.add(waterBox, 1, 3);

        form.add(createField("Growing Season"), 0, 4);
        form.add(seasonBox, 0, 5);

        form.add(createField("Soil pH (0 - 14)"), 1, 4);
        form.add(soilPHField, 1, 5);


        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                new ColumnConstraints();

            column.setHgrow(Priority.ALWAYS);
            column.setPercentWidth(50);

            form.getColumnConstraints().add(column);
        }


        // COMMON FIELD STYLING
        for (javafx.scene.Node node : form.getChildren()) {

            if (node instanceof TextField) {

                ((TextField) node).setStyle(
                    "-fx-background-color: #FFFFFF;" +
                    "-fx-background-radius: 9;" +
                    "-fx-border-color: #C8DFCC;" +
                    "-fx-border-radius: 9;" +
                    "-fx-padding: 10 12;" +
                    "-fx-font-size: 13px;" +
                    "-fx-text-fill: #234B35;"
                );
            }

            if (node instanceof ComboBox) {

                ((ComboBox<?>) node).setStyle(
                    "-fx-background-color: #FFFFFF;" +
                    "-fx-background-radius: 9;" +
                    "-fx-border-color: #C8DFCC;" +
                    "-fx-border-radius: 9;" +
                    "-fx-padding: 5 8;" +
                    "-fx-font-size: 13px;"
                );
            }
        }


        // RECOMMEND BUTTON
        Button recommendButton = new Button(
            "🌱  Generate Crop Recommendations"
        );

        recommendButton.setPrefHeight(45);
        recommendButton.setMaxWidth(Double.MAX_VALUE);

        recommendButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #087345, #15965A);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 22;" +
            "-fx-padding: 10 18;" +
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
            "Arial", FontWeight.BOLD, 13
        ));

        label.setTextFill(Color.web(TEXT_COLOR));

        return label;
    }


    // RECOMMENDATION SECTION
    private VBox createRecommendationSection() {

        VBox section = new VBox(18);

        Label heading = new Label(
            "🌿 Recommended Crops For Your Farm"
        );

        heading.setFont(Font.font(
            "Arial", FontWeight.BOLD, 20
        ));

        heading.setTextFill(Color.web(DARK_GREEN));

        resultMessage = new Label(
            "Enter your farm details and click Generate Crop Recommendations."
        );

        resultMessage.setTextFill(Color.web("#718071"));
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


        double soilPH;

        try {

            soilPH = Double.parseDouble(
                soilPHField.getText().trim()
            );

        } catch (NumberFormatException ex) {

            showError("Please enter a valid soil pH value.");
            return;
        }

        if (!Double.isFinite(soilPH) ||
            soilPH < 0 || soilPH > 14) {

            showError(
                "Soil pH must be between 0 and 14."
            );

            return;
        }


        if (soilBox.getValue() == null ||
            waterBox.getValue() == null ||
            seasonBox.getValue() == null) {

            showError("Please select all farm conditions.");
            return;
        }


        FarmInput input = new FarmInput(
            location,
            area,
            soilBox.getValue(),
            soilPH,
            waterBox.getValue(),
            seasonBox.getValue()
        );

        List<CropRecommendation> recommendations =
            engine.recommend(input);

        recommendationContainer.getChildren().clear();

        if (recommendations.isEmpty()) {

            resultMessage.setText(
                "No crop suggestions are available."
            );

            return;
        }

        for (CropRecommendation crop : recommendations) {

            recommendationContainer.getChildren().add(
                createCropCard(crop, area)
            );
        }

        resultMessage.setText(
            "Showing " + recommendations.size() +
            " crop suggestions for " + location +
            " (Soil pH: " + soilPH + ")."
        );
    }


    // CROP RECOMMENDATION CARD
    private VBox createCropCard(
            CropRecommendation crop, double area) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));
        card.setPrefWidth(275);
        card.setMinHeight(250);

        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: rgba(28,130,75,0.14);" +
            "-fx-border-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        Label cropIcon = new Label(crop.icon);
        cropIcon.setFont(Font.font(35));

        Label cropName = new Label(crop.name);

        cropName.setFont(Font.font(
            "Arial", FontWeight.BOLD, 18
        ));

        cropName.setTextFill(Color.web(DARK_GREEN));

        Label score = new Label(
            crop.score + "% Suitable"
        );

        score.setStyle(
            "-fx-background-color: #DDF4D9;" +
            "-fx-text-fill: #06452F;" +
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

            label.setFont(Font.font(12));
            label.setTextFill(Color.web("#657568"));
        }

        Button detailsButton = new Button(
            "View Crop Details"
        );

        detailsButton.setMaxWidth(Double.MAX_VALUE);
        detailsButton.setPrefHeight(38);

        detailsButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #087345, #15965A);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20;" +
            "-fx-padding: 9 14;" +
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
        double soilPH;
        String water;
        String season;

        FarmInput(
                String location,
                double area,
                String soil,
                double soilPH,
                String water,
                String season) {

            this.location = location;
            this.area = area;
            this.soil = soil;
            this.soilPH = soilPH;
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

        double minPH;
        double maxPH;

        Crop(
                String name,
                String icon,
                String duration,
                String water,
                String yield,
                String guidance,
                String[] soils,
                String preferredWater,
                String preferredSeason,
                double minPH,
                double maxPH) {

            this.name = name;
            this.icon = icon;
            this.duration = duration;
            this.water = water;
            this.yield = yield;
            this.guidance = guidance;
            this.soils = soils;
            this.preferredWater = preferredWater;
            this.preferredSeason = preferredSeason;
            this.minPH = minPH;
            this.maxPH = maxPH;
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


    // RULE-BASED RECOMMENDATION ENGINE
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
                "Kharif (Monsoon)",
                5.5,
                7.5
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
                "Rabi (Winter)",
                6.0,
                8.0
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
                "Kharif (Monsoon)",
                5.5,
                7.5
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
                "Rabi (Winter)",
                6.0,
                7.5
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
                "Summer",
                5.5,
                7.5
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
                "Rabi (Winter)",
                5.5,
                7.5
            ));
        }


        @Override
        public List<CropRecommendation> recommend(FarmInput input) {

            List<CropRecommendation> results =
                new ArrayList<>();

            for (Crop crop : crops) {

                int score = 45;

                for (String soil : crop.soils) {

                    if (input.soil.equals(soil)) {

                        score += 25;
                        break;
                    }
                }

                if (input.water.equals(crop.preferredWater)) {

                    score += 12;

                } else {

                    score += 5;
                }

                if (input.season.equals(crop.preferredSeason)) {
                    score += 10;
                }

                if (input.soilPH >= crop.minPH &&
                    input.soilPH <= crop.maxPH) {

                    score += 15;

                } else {

                    score -= 10;
                }

                score = Math.max(0, Math.min(score, 98));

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