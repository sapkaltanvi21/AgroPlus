
package com.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class MyFarmPage {

    private final String DARK_GREEN = KrushiNextTheme.TEXT_DARK;
    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String LIGHT_GREEN = KrushiNextTheme.LIGHT_GREEN;
    private final String CARD_COLOR = KrushiNextTheme.CARD_GREEN;
    private final String BORDER_COLOR = KrushiNextTheme.MINT_GREEN;

    private final String FIELD_COLOR = "#D6F4D6";

    public Parent getView() {

        VBox main = new VBox(18);
        main.setPadding(new Insets(25));

        main.setStyle(
            "-fx-background-color: transparent;"
        );

        Label title = new Label("🌱 My Farm");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        Label subtitle = descriptionLabel(
            "Manage your farm details, crops, soil and activities."
        );

        TabPane tabs = new TabPane();

        tabs.setTabClosingPolicy(
            TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabs.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-control-inner-background: transparent;" +
            "-fx-tab-min-height: 34px;" +
            "-fx-tab-max-height: 34px;"
        );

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

        // Apply tab styling after JavaFX creates the TabPane skin.
        tabs.sceneProperty().addListener((obs, oldScene, newScene) -> {

            if (newScene != null) {

                Platform.runLater(() -> styleTabPane(tabs));
            }
        });

        VBox.setVgrow(tabs, Priority.ALWAYS);

        main.getChildren().addAll(title, subtitle, tabs);

        return main;
    }


    // TAB PANE STYLING

    private void styleTabPane(TabPane tabs) {

        Node headerBackground =
            tabs.lookup(".tab-header-background");

        if (headerBackground != null) {

            headerBackground.setStyle(
                "-fx-background-color: transparent;"
            );
        }

        Node headerArea = tabs.lookup(".tab-header-area");

        if (headerArea != null) {

            headerArea.setStyle(
                "-fx-background-color: transparent;"
            );
        }

        for (Node tabNode : tabs.lookupAll(".tab")) {

            tabNode.setStyle(
                "-fx-background-color: " + FIELD_COLOR + ";" +
                "-fx-background-radius: 8 8 0 0;" +
                "-fx-background-insets: 0 4 0 4;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 8 8 0 0;" +
                "-fx-border-insets: 0 4 0 4;" +
                "-fx-border-width: 1 1 0 1;"
            );

            Node tabLabel = tabNode.lookup(".tab-label");

            if (tabLabel instanceof Label) {

                ((Label) tabLabel).setTextFill(
                    Color.web(DARK_GREEN)
                );
            }
        }
    }


    // COMMON HEADING

    private Label heading(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        return label;
    }


    // COMMON DESCRIPTION LABEL

    private Label descriptionLabel(String text) {

        Label label = new Label(text);

        label.setWrapText(true);

        label.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        return label;
    }


    // COMMON TEXT FIELD

    private TextField field(String prompt) {

        TextField tf = new TextField();

        tf.setPromptText(prompt);
        tf.setPrefHeight(38);

        tf.setStyle(
            "-fx-control-inner-background: " + FIELD_COLOR + ";" +
            "-fx-background-color: " + FIELD_COLOR + ";" +
            "-fx-text-fill: " + DARK_GREEN + ";" +
            "-fx-prompt-text-fill: " + DARK_GREEN + ";" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 9;" +
            "-fx-padding: 8 11 8 11;"
        );

        return tf;
    }


    // COMMON DROPDOWN

    private ComboBox<String> combo(String... options) {

        ComboBox<String> cb = new ComboBox<>();

        cb.getItems().addAll(options);

        cb.setPromptText("Select option");
        cb.setPrefWidth(280);
        cb.setPrefHeight(38);

        cb.setStyle(
            "-fx-background-color: " + FIELD_COLOR + ";" +
            "-fx-control-inner-background: " + FIELD_COLOR + ";" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 9;" +
            "-fx-background-radius: 9;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        cb.setButtonCell(new ListCell<String>() {

            @Override
            protected void updateItem(String item, boolean empty) {

                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(cb.getPromptText());
                } else {
                    setText(item);
                }

                setTextFill(Color.web(DARK_GREEN));

                setStyle(
                    "-fx-background-color: " + FIELD_COLOR + ";" +
                    "-fx-text-fill: " + DARK_GREEN + ";"
                );
            }
        });

        cb.setCellFactory(listView ->
            new ListCell<String>() {

                @Override
                protected void updateItem(String item, boolean empty) {

                    super.updateItem(item, empty);

                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);
                    }

                    setTextFill(Color.web(DARK_GREEN));

                    setStyle(
                        "-fx-background-color: " + FIELD_COLOR + ";" +
                        "-fx-text-fill: " + DARK_GREEN + ";"
                    );
                }
            }
        );

        return cb;
    }


    // COMMON FORM LAYOUT

    private GridPane formGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(20);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));

        grid.setStyle(
            "-fx-background-color: transparent;"
        );

        return grid;
    }


    // COMMON FIELD LABEL

    private Label fieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        return label;
    }


    // COMMON SAVE BUTTON

    private Button saveButton(String text) {

        Button button = new Button(text);

        button.setStyle(
            "-fx-background-color: " + GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 25 10 25;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        button.setOnAction(e -> {

            Alert alert = new Alert(
                Alert.AlertType.INFORMATION
            );

            alert.setTitle("KrushiNext");
            alert.setHeaderText(null);
            alert.setContentText(
                "Details saved in this demo!"
            );

            alert.showAndWait();
        });

        return button;
    }


    // 1. FARM PROFILE

    private ScrollPane createProfileTab() {

        VBox box = new VBox(18);

        box.setPadding(new Insets(25));
        applyGlassCard(box);

        box.getChildren().add(
            heading("Farm Profile")
        );

        GridPane grid = formGrid();

        TextField farmName = field("Enter farm name");
        TextField ownerName = field("Enter owner name");
        TextField location = field("Location will appear here");
        location.setEditable(false);

        Button selectLocation = saveButton("📍 Select Location");

        selectLocation.setOnAction(e -> {

            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("Select Home Location");
            dialog.setHeaderText("Choose your farm location on the map");

            ButtonType confirmButton = new ButtonType(
                "Confirm Location",
                ButtonBar.ButtonData.OK_DONE
            );

            dialog.getDialogPane().getButtonTypes().addAll(
                confirmButton,
                ButtonType.CANCEL
            );

            // Open MapView

            MapView mapView = new MapView();

            mapView.setPrefSize(750, 450);
            mapView.setMinSize(750, 450);
            mapView.setMaxSize(750, 450);

            dialog.getDialogPane().setContent(mapView);

            dialog.getDialogPane().setPrefSize(820, 560);
            dialog.getDialogPane().setMinSize(820, 560);
            dialog.showAndWait();
        });

        TextField area = field("Enter land area in acres");

        grid.add(fieldLabel("Farm Name"), 0, 0);
        grid.add(farmName, 1, 0);

        grid.add(fieldLabel("Owner Name"), 0, 1);
        grid.add(ownerName, 1, 1);

        grid.add(fieldLabel("Location"), 0, 2);
        HBox locationBox = new HBox(10, location, selectLocation);
        locationBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        grid.add(locationBox, 1, 2);

        grid.add(fieldLabel("Total Land Area"), 0, 3);
        grid.add(area, 1, 3);

        box.getChildren().addAll(
            descriptionLabel("Enter your basic farm details."),
            grid,
            saveButton("Save Farm Details")
        );

        return createScroll(box);
    }


    // 2. SOIL INFORMATION

    private ScrollPane createSoilTab() {

        VBox box = new VBox(18);

        box.setPadding(new Insets(25));
        applyGlassCard(box);

        box.getChildren().add(
            heading("Soil Information")
        );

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

        Label note = descriptionLabel(
            "Note: Enter soil test values from a laboratory report."
        );

        box.getChildren().addAll(
            descriptionLabel(
                "Add details from your soil testing report."
            ),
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
        applyGlassCard(box);

        box.getChildren().add(
            heading("Water & Irrigation")
        );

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

        box.getChildren().addAll(
            descriptionLabel(
                "Manage your farm's water resources."
            ),
            grid,
            saveButton("Save Water Details")
        );

        return createScroll(box);
    }


    // 4. MY CROPS

    private ScrollPane createCropsTab() {

        VBox box = new VBox(18);

        box.setPadding(new Insets(25));
        applyGlassCard(box);

        box.getChildren().add(
            heading("My Crops")
        );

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
        applyGlassCard(box);

        box.getChildren().add(
            heading("Farm Equipment")
        );

        TextField equipmentName = field(
            "Enter equipment name"
        );

        TextField quantity = field(
            "Enter quantity"
        );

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

                showWarning(
                    "Please fill all equipment details."
                );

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
        applyGlassCard(box);

        box.getChildren().add(
            heading("Farm Activities")
        );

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

        description.setPromptText(
            "Enter activity details..."
        );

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

                showWarning(
                    "Please fill all activity details."
                );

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


    // COMMON SCROLL PANE

    private ScrollPane createScroll(VBox content) {

    ScrollPane scroll = new ScrollPane(content);

    scroll.setFitToWidth(true);

    scroll.setPadding(new Insets(7, 0, 0, 0));

    scroll.setStyle(
        "-fx-background: transparent;" +
        "-fx-background-color: transparent;" +
        "-fx-border-color: transparent;"
    );

    return scroll;
}


    // COMMON GLASS CARD

    
private void applyGlassCard(Region card) {

    String normalStyle =
        "-fx-background-color: rgba(255,255,255,0.34);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: rgba(54,123,80,0.22);" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.2;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);";

    String hoverStyle =
        "-fx-background-color: rgba(255,255,255,0.34);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: " + GREEN + ";" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.6;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.22), 20, 0.18, 0, 6);";

    card.setStyle(normalStyle);

    card.setOnMouseEntered(e -> {
        card.setStyle(hoverStyle);
        card.setTranslateY(-3);
    });

    card.setOnMouseExited(e -> {
        card.setStyle(normalStyle);
        card.setTranslateY(0);
    });
}


    // TEXT AREA STYLING

    private void styleTextArea(TextArea area) {

        area.setStyle(
            "-fx-control-inner-background: " + FIELD_COLOR + ";" +
            "-fx-background-color: " + FIELD_COLOR + ";" +
            "-fx-text-fill: " + DARK_GREEN + ";" +
            "-fx-prompt-text-fill: " + DARK_GREEN + ";" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 9;"
        );
    }


    // WARNING ALERT

    private void showWarning(String message) {

        Alert alert = new Alert(
            Alert.AlertType.WARNING
        );

        alert.setTitle("KrushiNext");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
