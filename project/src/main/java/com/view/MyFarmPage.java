

package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;

public class MyFarmPage {

    private final String GREEN = "#06452F";
    private final String LIGHT_GREEN = "#F1F8E9";

    public Parent getView() {

        VBox main = new VBox(18);
        main.setPadding(new Insets(25));
        main.setStyle("-fx-background-color: " + LIGHT_GREEN + ";");

        Label title = new Label("🌱 My Farm");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + GREEN + ";"
        );

        Label subtitle = new Label(
            "Manage your farm details, crops, soil and activities."
        );
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #607D68;");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: " + LIGHT_GREEN + ";");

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

        VBox.setVgrow(tabs, Priority.ALWAYS);

        main.getChildren().addAll(title, subtitle, tabs);

        return main;
    }

    // Common heading
    private Label heading(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + GREEN + ";"
        );
        return label;
    }

    // Common text field
    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(38);
        return tf;
    }

    // Common dropdown
    private ComboBox<String> combo(String... options) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(options);
        cb.setPromptText("Select option");
        cb.setPrefWidth(280);
        cb.setPrefHeight(38);
        return cb;
    }

    // Common form layout
    private GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        return grid;
    }

    // Common field label
    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #355E3B;"
        );
        return label;
    }

    // Common save button
    private Button saveButton(String text) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: " + GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 25 10 25;" +
            "-fx-background-radius: 7;"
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

        box.getChildren().addAll(
            new Label("Enter your basic farm details."),
            grid,
            saveButton("Save Farm Details")
        );

        return createScroll(box);
    }

    // 2. SOIL INFORMATION
    private ScrollPane createSoilTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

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

       // TextField ph = field("Enter soil pH from soil test");
        TextField nitrogen = field("Enter nitrogen value");
        TextField phosphorus = field("Enter phosphorus value");
        TextField potassium = field("Enter potassium value");

        grid.add(fieldLabel("Soil Type"), 0, 0);
        grid.add(soilType, 1, 0);

       // grid.add(fieldLabel("Soil pH"), 0, 1);
       // grid.add( 1, 1);

        grid.add(fieldLabel("Nitrogen"), 0, 2);
        grid.add(nitrogen, 1, 2);

        grid.add(fieldLabel("Phosphorus"), 0, 3);
        grid.add(phosphorus, 1, 3);

        grid.add(fieldLabel("Potassium"), 0, 4);
        grid.add(potassium, 1, 4);

        Label note = new Label(
            "Note: Enter soil test values from a laboratory report."
        );
        note.setStyle("-fx-text-fill: #607D68;");

        box.getChildren().addAll(
            new Label("Add details from your soil testing report."),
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

        TextField availability = field("Example: Available throughout the year");
        TextField storage = field("Enter water storage capacity");

        grid.add(fieldLabel("Water Source"), 0, 0);
        grid.add(waterSource, 1, 0);

        grid.add(fieldLabel("Irrigation Method"), 0, 1);
        grid.add(irrigation, 1, 1);

        grid.add(fieldLabel("Water Availability"), 0, 2);
        grid.add(availability, 1, 2);

        grid.add(fieldLabel("Storage Capacity"), 0, 3);
        grid.add(storage, 1, 3);

        box.getChildren().addAll(
            new Label("Manage your farm's water resources."),
            grid,
            saveButton("Save Water Details")
        );

        return createScroll(box);
    }

    // 4. MY CROPS
    private ScrollPane createCropsTab() {

        VBox box = new VBox(18);
        box.setPadding(new Insets(25));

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
        cropList.setPromptText("Your added crops will appear here...");
        cropList.setEditable(false);
        cropList.setPrefRowCount(8);

        Button add = saveButton("Add Crop");

        add.setOnAction(e -> {
            if (cropName.getText().trim().isEmpty()
                    || cropArea.getText().trim().isEmpty()
                    || stage.getValue() == null) {

                showWarning("Please enter crop name, area and growth stage.");
                return;
            }

            cropList.appendText(
                "Crop: " + cropName.getText() +
                " | Area: " + cropArea.getText() +
                " | Stage: " + stage.getValue() + "\n\n"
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

        box.getChildren().add(heading("Farm Equipment"));

        TextField equipmentName = field("Enter equipment name");
        TextField quantity = field("Enter quantity");

        ComboBox<String> condition = combo(
            "Good",
            "Needs Repair",
            "Under Maintenance"
        );

        TextArea equipmentList = new TextArea();
        equipmentList.setPromptText("Your equipment will appear here...");
        equipmentList.setEditable(false);
        equipmentList.setPrefRowCount(8);

        Button add = saveButton("Add Equipment");

        add.setOnAction(e -> {

            if (equipmentName.getText().trim().isEmpty()
                    || quantity.getText().trim().isEmpty()
                    || condition.getValue() == null) {

                showWarning("Please fill all equipment details.");
                return;
            }

            equipmentList.appendText(
                "Equipment: " + equipmentName.getText() +
                " | Quantity: " + quantity.getText() +
                " | Condition: " + condition.getValue() + "\n\n"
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

        TextArea activityList = new TextArea();
        activityList.setPromptText("Your farm activity records will appear here...");
        activityList.setEditable(false);
        activityList.setPrefRowCount(8);

        Button add = saveButton("Add Activity");

        add.setOnAction(e -> {

            if (activityDate.getText().trim().isEmpty()
                    || activityType.getValue() == null
                    || description.getText().trim().isEmpty()) {

                showWarning("Please fill all activity details.");
                return;
            }

            activityList.appendText(
                "Date: " + activityDate.getText() +
                " | Activity: " + activityType.getValue() +
                "\nDetails: " + description.getText() + "\n\n"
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

    // Common scroll pane
    private ScrollPane createScroll(VBox content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(
            "-fx-background: " + LIGHT_GREEN + ";" +
            "-fx-background-color: " + LIGHT_GREEN + ";"
        );
        return scroll;
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("KrushiNext");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

