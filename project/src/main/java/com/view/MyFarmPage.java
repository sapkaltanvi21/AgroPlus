package com.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class MyFarmPage {

    private final String DARK_GREEN = "#075332";
    private final String GREEN = "#16834A";
    private final String MUTED_TEXT = "#5F7B68";

    // MY FARM BUTTON STYLE
    private static final String MY_FARM_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to right, #DDF4D9, #C8EBCB);"
            + "-fx-text-fill: #073F2B;"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-border-color: #A9D6AE;"
            + "-fx-border-radius: 25;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 6 15 6 15;"
            + "-fx-cursor: hand;";

    public Parent getView() {

        VBox main = new VBox(18);
        main.setPadding(new Insets(25));

        main.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #E9F7E8, #D7F0D9);"
        );

        Label title = new Label("🌱 My Farm");
        title.setStyle(
            "-fx-font-size: 27px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + DARK_GREEN + ";"
        );

        Label subtitle = new Label(
            "Manage your farm details, crops, soil and activities."
        );

        subtitle.setStyle(
            "-fx-font-size: 14px;"
            + "-fx-text-fill: " + DARK_GREEN + ";"
        );

        TabPane tabs = new TabPane();

        tabs.setTabClosingPolicy(
            TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabs.setTabClosingPolicy(
            TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabs.setStyle("-fx-background-color: transparent;");

        Tab profileTab = new Tab("Farm Profile");
        profileTab.setContent(createProfileTab());

        Tab soilTab = new Tab("Soil Info");
        soilTab.setContent(createSoilTab());

        Tab waterTab = new Tab("Water & Irrigation");
        waterTab.setContent(createWaterTab());

        Tab cropsTab = new Tab("My Crops");
        cropsTab.setContent(createCropsTab());

        Tab equipmentTab = new Tab("Equipment");
        equipmentTab.setContent(createEquipmentTab());

        Tab activitiesTab = new Tab("Activities");
        activitiesTab.setContent(createActivitiesTab());

        tabs.getTabs().addAll(
            profileTab,
            soilTab,
            waterTab,
            cropsTab,
            equipmentTab,
            activitiesTab
        );

        // Remove dark background behind tab buttons
        Platform.runLater(() -> removeTabHeaderBackground(tabs));

        VBox.setVgrow(tabs, Priority.ALWAYS);

        main.getChildren().addAll(
            title,
            subtitle,
            tabs
        );

        return main;
    }

    // REMOVE BLACK TAB HEADER BACKGROUND
    private void removeTabHeaderBackground(TabPane tabs) {

        tabs.applyCss();
        tabs.layout();

        Node header = tabs.lookup(".tab-header-area");

        if (header != null) {
            header.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: transparent;"
            );
        }

        Node headerBackground = tabs.lookup(".tab-header-background");

        if (headerBackground != null) {
            headerBackground.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: transparent;"
            );
        }
    }

    // COMMON HEADING
    private Label heading(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + DARK_GREEN + ";"
        );

        return label;
    }

    // COMMON TEXT FIELD
    private TextField field(String prompt) {

        TextField tf = new TextField();

        tf.setPromptText(prompt);

        tf.setStyle(
            "-fx-background-color: #FFFFFF;"
            + "-fx-background-radius: 9;"
            + "-fx-border-color: #C8DFCC;"
            + "-fx-border-radius: 9;"
            + "-fx-padding: 8 12;"
            + "-fx-text-fill: #234B35;"
        );

        tf.setPrefHeight(38);

        return tf;
    }

    // COMMON DROPDOWN
    private ComboBox<String> combo(String... options) {

        ComboBox<String> cb = new ComboBox<>();

        cb.getItems().addAll(options);
        cb.setPromptText("Select option");
        cb.setPrefWidth(280);

        cb.setStyle(
            "-fx-background-color: #FFFFFF;"
            + "-fx-background-radius: 9;"
            + "-fx-border-color: #C8DFCC;"
            + "-fx-border-radius: 9;"
            + "-fx-padding: 5 8;"
        );

        cb.setPrefHeight(38);

        return cb;
    }

    // COMMON FORM LAYOUT
    private GridPane formGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(20);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));

        grid.setStyle("-fx-background-color: transparent;");

        return grid;
    }

    // COMMON FIELD LABEL
    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: " + DARK_GREEN + ";"
        );

        return label;
    }

    // COMMON SAVE BUTTON
    private Button saveButton(String text) {

        Button button = new Button(text);

        button.setStyle(
            "-fx-background-color: linear-gradient(to right, #DDF4D9, #C8EBCB);"
            + "-fx-text-fill: #073F2B;"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-border-color: #A9D6AE;"
            + "-fx-border-radius: 25;"
            + "-fx-border-width: 1;"
            + "-fx-padding: 6 15 6 15;"
            + "-fx-cursor: hand;"
        );

        button.setOnAction(e -> {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("KrushiNext");
            alert.setHeaderText(null);
            alert.setContentText("Details saved in this demo!");
            alert.showAndWait();
        });

        return button;
    }

    // 1. FARM PROFILE
    private ScrollPane createProfileTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("Farm Profile"));

        GridPane grid = formGrid();

        TextField farmName = field("Enter farm name");
        TextField ownerName = field("Enter owner name");
        TextField location = field("Enter village / district");
        TextField area = field("Enter land area in acres");

        grid.add(fieldLabel("Farm Name"), 0, 0);
        grid.add(farmName, 1, 0);

        grid.add(fieldLabel("Owner Name"), 0, 1);
        grid.add(ownerName, 1, 1);

        grid.add(fieldLabel("Location"), 0, 2);
        grid.add(location, 1, 2);

        grid.add(fieldLabel("Total Land Area"), 0, 3);
        grid.add(area, 1, 3);

        Label description = new Label(
            "Enter your basic farm details."
        );

        description.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        box.getChildren().addAll(
            description,
            grid,
            saveButton("Save Farm Details")
        );

        return createScroll(box);
    }

    // 2. SOIL INFORMATION
    private ScrollPane createSoilTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("Soil Information"));

        GridPane grid = formGrid();

        ComboBox<String> soilType = combo(
            "Black Soil",
            "Red Soil",
            "Alluvial Soil",
            "Laterite Soil",
            "Sandy Soil",
            "Clay Soil"
        );

        TextField nitrogen = field("Enter nitrogen value");
        TextField phosphorus = field("Enter phosphorus value");
        TextField potassium = field("Enter potassium value");

        grid.add(fieldLabel("Soil Type"), 0, 0);
        grid.add(soilType, 1, 0);

        grid.add(fieldLabel("Nitrogen"), 0, 2);
        grid.add(nitrogen, 1, 2);

        grid.add(fieldLabel("Phosphorus"), 0, 3);
        grid.add(phosphorus, 1, 3);

        grid.add(fieldLabel("Potassium"), 0, 4);
        grid.add(potassium, 1, 4);

        Label note = new Label(
            "Note: Enter soil test values from a laboratory report."
        );

        note.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        Label description = new Label(
            "Add details from your soil testing report."
        );

        description.setTextFill(
            javafx.scene.paint.Color.web(DARK_GREEN)
        );

        box.getChildren().addAll(
            description,
            grid,
            note,
            saveButton("Save Soil Details")
        );

        return createScroll(box);
    }

    // 3. WATER AND IRRIGATION
    private ScrollPane createWaterTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("Water & Irrigation"));

        GridPane grid = formGrid();

        ComboBox<String> waterSource = combo(
            "Borewell",
            "Well",
            "River",
            "Canal",
            "Rainwater",
            "Other"
        );

        ComboBox<String> irrigation = combo(
            "Drip Irrigation",
            "Sprinkler Irrigation",
            "Flood Irrigation",
            "Manual Watering",
            "Other"
        );

        TextField availability = field(
            "Example: Available throughout the year"
        );

        TextField storage = field(
            "Enter water storage capacity"
        );

        grid.add(fieldLabel("Water Source"), 0, 0);
        grid.add(waterSource, 1, 0);

        grid.add(fieldLabel("Irrigation Method"), 0, 1);
        grid.add(irrigation, 1, 1);

        grid.add(fieldLabel("Water Availability"), 0, 2);
        grid.add(availability, 1, 2);

        grid.add(fieldLabel("Storage Capacity"), 0, 3);
        grid.add(storage, 1, 3);

        Label description = new Label(
            "Manage your farm's water resources."
        );

        description.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        box.getChildren().addAll(
            description,
            grid,
            saveButton("Save Water Details")
        );

        return createScroll(box);
    }

    // 4. MY CROPS
    private ScrollPane createCropsTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("My Crops"));

        TextField cropName = field("Enter crop name");
        TextField cropArea = field("Area in acres");

        ComboBox<String> stage = combo(
            "Planning",
            "Sowing",
            "Growing",
            "Flowering",
            "Harvesting",
            "Completed"
        );

        TextArea cropList = new TextArea();

        cropList.setPromptText(
            "Your added crops will appear here..."
        );

        cropList.setEditable(false);
        cropList.setPrefRowCount(8);

        styleTextArea(cropList);

        Button add = saveButton("Add Crop");

        add.setOnAction(e -> {

            if (cropName.getText().trim().isEmpty()
                    || cropArea.getText().trim().isEmpty()
                    || stage.getValue() == null) {

                showWarning(
                    "Please enter crop name, area and growth stage."
                );

                return;
            }

            cropList.appendText(
                "Crop: " + cropName.getText()
                + " | Area: " + cropArea.getText()
                + " | Stage: " + stage.getValue() + "\n\n"
            );

            cropName.clear();
            cropArea.clear();
            stage.setValue(null);
        });

        box.getChildren().addAll(
            fieldLabel("Crop Name"), cropName,
            fieldLabel("Cultivation Area"), cropArea,
            fieldLabel("Growth Stage"), stage,
            add,
            heading("Added Crops"),
            cropList
        );

        return createScroll(box);
    }

    // 5. FARM EQUIPMENT
    private ScrollPane createEquipmentTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("Farm Equipment"));

        TextField equipmentName = field("Enter equipment name");
        TextField quantity = field("Enter quantity");

        ComboBox<String> condition = combo(
            "Good",
            "Needs Repair",
            "Under Maintenance"
        );

        TextArea equipmentList = new TextArea();

        equipmentList.setPromptText(
            "Your equipment will appear here..."
        );

        equipmentList.setEditable(false);
        equipmentList.setPrefRowCount(8);

        styleTextArea(equipmentList);

        Button add = saveButton("Add Equipment");

        add.setOnAction(e -> {

            if (equipmentName.getText().trim().isEmpty()
                    || quantity.getText().trim().isEmpty()
                    || condition.getValue() == null) {

                showWarning("Please fill all equipment details.");

                return;
            }

            equipmentList.appendText(
                "Equipment: " + equipmentName.getText()
                + " | Quantity: " + quantity.getText()
                + " | Condition: " + condition.getValue() + "\n\n"
            );

            equipmentName.clear();
            quantity.clear();
            condition.setValue(null);
        });

        box.getChildren().addAll(
            fieldLabel("Equipment Name"), equipmentName,
            fieldLabel("Quantity"), quantity,
            fieldLabel("Condition"), condition,
            add,
            heading("Equipment List"),
            equipmentList
        );

        return createScroll(box);
    }

    // 6. FARM ACTIVITIES
    private ScrollPane createActivitiesTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

        box.setStyle(
            "-fx-background-color: rgba(255,255,255,0.76);"
            + "-fx-background-radius: 15;"
            + "-fx-border-color: rgba(28,130,75,0.14);"
            + "-fx-border-radius: 15;"
            + "-fx-effect: dropshadow(gaussian, rgba(30,90,50,0.08), 14, 0.10, 0, 4);"
        );

        box.getChildren().add(heading("Farm Activities"));

        TextField activityDate = field("Enter date");

        ComboBox<String> activityType = combo(
            "Irrigation",
            "Fertilizer Application",
            "Pesticide Application",
            "Sowing",
            "Weeding",
            "Harvesting",
            "Other"
        );

        TextArea description = new TextArea();

        description.setPromptText("Enter activity details...");
        description.setPrefRowCount(3);

        styleTextArea(description);

        TextArea activityList = new TextArea();

        activityList.setPromptText(
            "Your farm activity records will appear here..."
        );

        activityList.setEditable(false);
        activityList.setPrefRowCount(8);

        styleTextArea(activityList);

        Button add = saveButton("Add Activity");

        add.setOnAction(e -> {

            if (activityDate.getText().trim().isEmpty()
                    || activityType.getValue() == null
                    || description.getText().trim().isEmpty()) {

                showWarning("Please fill all activity details.");

                return;
            }

            activityList.appendText(
                "Date: " + activityDate.getText()
                + " | Activity: " + activityType.getValue()
                + "\nDetails: " + description.getText() + "\n\n"
            );

            activityDate.clear();
            activityType.setValue(null);
            description.clear();
        });

        box.getChildren().addAll(
            fieldLabel("Activity Date"), activityDate,
            fieldLabel("Activity Type"), activityType,
            fieldLabel("Description"), description,
            add,
            heading("Activity History"),
            activityList
        );

        return createScroll(box);
    }

    // COMMON SCROLL PANE
    private ScrollPane createScroll(VBox content) {

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);

        scroll.setStyle(
            "-fx-background: transparent;"
            + "-fx-background-color: transparent;"
            + "-fx-border-color: transparent;"
        );

        return scroll;
    }

    // COMMON TEXT AREA
    private void styleTextArea(TextArea area) {

        area.setStyle(
            "-fx-control-inner-background: #FFFFFF;"
            + "-fx-background-color: #FFFFFF;"
            + "-fx-border-color: #C8DFCC;"
            + "-fx-border-radius: 9;"
            + "-fx-background-radius: 9;"
            + "-fx-text-fill: #234B35;"
        );
    }

    // WARNING MESSAGE
    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("KrushiNext");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}