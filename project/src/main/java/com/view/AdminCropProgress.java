package com.view;

import com.config.FirebaseConfig;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.ListenerRegistration;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminCropProgress {

    private VBox contentArea;

    private TableView<CropRecord> table;
    private ObservableList<CropRecord> cropList;
    private FilteredList<CropRecord> filteredList;
    private ListenerRegistration cropProgressRegistration;
    private ListenerRegistration farmPlanRegistration;
    private ListenerRegistration cropFarmersRegistration;
    private Label totalCropCount;
    private Label onTrackCount;
    private final java.util.Map<String, CropRecord> growthRecords = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, CropRecord> farmPlanRecords = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, String> cropFarmerNames = new java.util.HashMap<>();

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> seasonFilter;

    // Theme Colors
    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String TEXT_DARK = KrushiNextTheme.TEXT_DARK;
    private final String GREY = KrushiNextTheme.MUTED_TEXT;

    // Main Page
    public VBox getPageContent() {

        contentArea = new VBox(18);
        contentArea.setPadding(new Insets(18, 24, 24, 24));
        contentArea.setFillWidth(true);
        contentArea.setMinWidth(0);
        KrushiNextTheme.applyDashboardBackground(contentArea);

        contentArea.getChildren().addAll(
                createPageHeader(),
                createSummaryCards(),
                createSearchFilter(),
                createCropProgressTable()
        );

        ScrollPane scrollPane = new ScrollPane(contentArea);

        KrushiNextTheme.applyScrollPane(scrollPane);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(true);

        VBox page = new VBox(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return page;
    }

    // PAGE HEADER
    private HBox createPageHeader() {

        Label title = new Label("Crop Progress");

        title.setStyle(KrushiNextTheme.PAGE_TITLE_STYLE);

        Label subtitle = new Label(
                "Monitor and track farmers' crop growth.");

        KrushiNextTheme.applySubheading(subtitle);

        VBox titleBox = new VBox(6, title, subtitle);

        Button refreshButton = new Button("↻ Refresh");

        KrushiNextTheme.applyPrimaryButton(refreshButton);
        refreshButton.setOnMouseEntered(e ->
                KrushiNextTheme.applyPrimaryButtonHover(refreshButton, true));
        refreshButton.setOnMouseExited(e ->
                KrushiNextTheme.applyPrimaryButtonHover(refreshButton, false));

        refreshButton.setOnAction(e -> refreshData());

        HBox header = new HBox(titleBox, refreshButton);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);

        HBox.setHgrow(titleBox, Priority.ALWAYS);

        return header;
    }

    // SUMMARY CARDS
    private HBox createSummaryCards() {

        HBox cards = new HBox(18);

        cards.setAlignment(Pos.CENTER);

        VBox totalCard = createProgressCard(
                "🌱", "Loading…",
                "Total Crops",
                "Registered Crops",
                KrushiNextTheme.CARD_GREEN
        );

        VBox onTrackCard = createProgressCard(
                "✓", "Loading…",
                "On Track",
                "Growing Successfully",
                KrushiNextTheme.CARD_GREEN
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(onTrackCard, Priority.ALWAYS);
        totalCropCount = (Label) totalCard.getChildren().get(1);
        onTrackCount = (Label) onTrackCard.getChildren().get(1);

        cards.getChildren().addAll(
                totalCard,
                onTrackCard
        );

        return cards;
    }

    // GLASS EFFECT CARD
    private VBox createProgressCard(
            String icon,
            String number,
            String title,
            String description,
            String color) {

        VBox card = new VBox(8);

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setPrefHeight(135);
        card.setMinHeight(125);
        card.setMaxWidth(Double.MAX_VALUE);

        applyCropGlassEffect(card);

        Label iconLabel = new Label(icon);

        iconLabel.setFont(Font.font(23));
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setTextFill(Color.BLACK);
        iconLabel.setMinSize(45, 45);
        iconLabel.setPrefSize(45, 45);

        iconLabel.setStyle(
                "-fx-text-fill: black;" +
                "-fx-background-color: rgba(255,255,255,0.62);" +
                "-fx-background-radius: 13;"
        );

        Label count = new Label(number);

        count.setFont(Font.font(
                "Arial", FontWeight.BOLD, 27));

        count.setTextFill(Color.web(DARK_GREEN));

        Label name = new Label(title);

        name.setFont(Font.font(
                "Arial", FontWeight.BOLD, 15));

        name.setTextFill(Color.web(TEXT_DARK));

        Label detail = new Label(description);

        detail.setFont(Font.font("Arial", 12));
        detail.setTextFill(Color.web(GREY));

        card.getChildren().addAll(
                iconLabel, count, name, detail);

        return card;
    }

    private void applyCropGlassEffect(VBox panel) {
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
                "-fx-border-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
                "-fx-border-radius: 18;" +
                "-fx-border-width: 1.6;" +
                "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.22), 20, 0.18, 0, 6);";

        panel.setStyle(normalStyle);
        panel.setOnMouseEntered(e -> {
            panel.setStyle(hoverStyle);
            panel.setTranslateY(-3);
        });
        panel.setOnMouseExited(e -> {
            panel.setStyle(normalStyle);
            panel.setTranslateY(0);
        });
    }

    // SEARCH AND FILTER
    private VBox createSearchFilter() {

        VBox box = new VBox(15);

        box.setPadding(new Insets(20));

        applyCropGlassEffect(box);

        Label heading = new Label("Search & Filter");

        KrushiNextTheme.applyHeading(heading);

        searchField = new TextField();

        searchField.setPromptText(
                "Search Farmer Name / Crop Name");

        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
                "All Status",
                "On Track",
                "Needs Attention",
                "Completed"
        );

        statusFilter.setValue("All Status");

        seasonFilter = new ComboBox<>();

        seasonFilter.getItems().addAll(
                "All Seasons",
                "Kharif",
                "Rabi",
                "Summer",
                "Annual"
        );

        seasonFilter.setValue("All Seasons");

        KrushiNextTheme.applyInput(searchField);
        KrushiNextTheme.applyInput(statusFilter);
        KrushiNextTheme.applyInput(seasonFilter);

        HBox filterRow = new HBox(12);

        filterRow.setAlignment(Pos.CENTER_LEFT);

        filterRow.getChildren().addAll(
                searchField,
                statusFilter,
                seasonFilter
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);
        HBox.setHgrow(statusFilter, Priority.ALWAYS);
        HBox.setHgrow(seasonFilter, Priority.ALWAYS);

        searchField.setMaxWidth(Double.MAX_VALUE);
        statusFilter.setMaxWidth(Double.MAX_VALUE);
        seasonFilter.setMaxWidth(Double.MAX_VALUE);

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        statusFilter.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        seasonFilter.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        box.getChildren().addAll(heading, filterRow);

        return box;
    }

    // CROP PROGRESS TABLE
    private VBox createCropProgressTable() {

        VBox box = new VBox(15);

        box.setPadding(new Insets(20));

        applyCropGlassEffect(box);

        Label heading = new Label("Crop Progress Records");

        KrushiNextTheme.applyHeading(heading);

        table = new TableView<>();

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        table.setPrefHeight(350);
        table.setMinHeight(300);

        table.setStyle(
                "-fx-background-color: rgba(193,235,190,0.52);" +
                "-fx-control-inner-background: rgba(241,251,239,0.62);" +
                "-fx-control-inner-background-alt: rgba(221,244,217,0.54);" +
                "-fx-table-cell-border-color: rgba(6,69,47,0.12);" +
                "-fx-selection-bar: " + KrushiNextTheme.FRESH_GREEN + ";" +
                "-fx-selection-bar-non-focused: " + KrushiNextTheme.MINT_GREEN + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: rgba(255,255,255,0.82);" +
                "-fx-border-radius: 14;"
        );
        table.setFixedCellSize(44);

        TableColumn<CropRecord, String> farmerCol =
                new TableColumn<>("Farmer Name");

        farmerCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().farmer));

        TableColumn<CropRecord, String> cropCol =
                new TableColumn<>("Crop Name");

        cropCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().crop));

        TableColumn<CropRecord, String> seasonCol =
                new TableColumn<>("Season");

        seasonCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().season));

        TableColumn<CropRecord, String> landCol =
                new TableColumn<>("Land Area");

        landCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().land));

        // PROGRESS BAR COLUMN
        TableColumn<CropRecord, Number> progressCol =
                new TableColumn<>("Progress");

        progressCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().progress));

        progressCol.setCellFactory(column ->
                new TableCell<CropRecord, Number>() {

                    private final ProgressBar progressBar =
                            new ProgressBar();

                    private final Label percentage =
                            new Label();

                    private final HBox container =
                            new HBox(7, progressBar, percentage);

                    {
                        progressBar.setPrefWidth(65);
                        progressBar.setPrefHeight(9);
                        progressBar.setStyle(
                                "-fx-accent: " + KrushiNextTheme.PRIMARY_GREEN + ";"
                        );

                        container.setAlignment(Pos.CENTER_LEFT);

                        percentage.setFont(Font.font(
                                "Arial", FontWeight.BOLD, 12));

                        percentage.setTextFill(
                                Color.web(DARK_GREEN));
                    }

                    @Override
                    protected void updateItem(
                            Number value, boolean empty) {

                        super.updateItem(value, empty);

                        if (empty || value == null) {

                            setGraphic(null);

                        } else {

                            int progress = value.intValue();

                            progressBar.setProgress(
                                    progress / 100.0);

                            percentage.setText(
                                    progress + "%");

                            setGraphic(container);
                        }
                    }
                });

        // STATUS COLUMN
        TableColumn<CropRecord, String> statusCol =
                new TableColumn<>("Status");

        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().status));

        statusCol.setCellFactory(column ->
                new TableCell<CropRecord, String>() {

                    private final Label badge = new Label();

                    @Override
                    protected void updateItem(
                            String status, boolean empty) {

                        super.updateItem(status, empty);

                        if (empty || status == null) {

                            setGraphic(null);

                        } else {

                            badge.setText(status);

                            badge.setFont(Font.font(
                                    "Arial", FontWeight.BOLD, 11));

                            badge.setPadding(
                                    new Insets(6, 9, 6, 9));

                            badge.setStyle(
                                    getStatusStyle(status));

                            setGraphic(badge);
                        }
                    }
                });

        // ACTION COLUMN
        TableColumn<CropRecord, Void> actionCol =
                new TableColumn<>("Action");

        actionCol.setCellFactory(column ->
                new TableCell<CropRecord, Void>() {

                    private final Button viewButton =
                            new Button("View");

                    {
                        KrushiNextTheme.applyPrimaryButton(viewButton);
                        viewButton.setOnMouseEntered(e ->
                                KrushiNextTheme.applyPrimaryButtonHover(viewButton, true));
                        viewButton.setOnMouseExited(e ->
                                KrushiNextTheme.applyPrimaryButtonHover(viewButton, false));

                        viewButton.setOnAction(e -> {

                            CropRecord record =
                                    getTableView().getItems()
                                            .get(getIndex());

                            showCropDetails(record);
                        });
                    }

                    @Override
                    protected void updateItem(
                            Void item, boolean empty) {

                        super.updateItem(item, empty);

                        setGraphic(empty ? null : viewButton);
                    }
                });

        table.getColumns().addAll(
                farmerCol,
                cropCol,
                seasonCol,
                landCol,
                progressCol,
                statusCol,
                actionCol
        );

        Runnable styleTableHeader = () -> javafx.application.Platform.runLater(() -> {
            for (javafx.scene.Node header :
                    table.lookupAll(".column-header-background")) {
                header.setStyle(
                        "-fx-background-color: linear-gradient(to right, " +
                        KrushiNextTheme.DARK_GREEN + ", " +
                        KrushiNextTheme.PRIMARY_GREEN + ");"
                );
            }

            for (javafx.scene.Node header : table.lookupAll(".column-header")) {
                header.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent rgba(255,255,255,0.18) " +
                        "rgba(255,255,255,0.18) transparent;"
                );
            }

            for (javafx.scene.Node node :
                    table.lookupAll(".column-header .label")) {
                if (node instanceof Label) {
                    ((Label) node).setTextFill(Color.WHITE);
                    ((Label) node).setFont(
                            Font.font("Arial", FontWeight.BOLD, 13)
                    );
                }
            }

            for (javafx.scene.Node node : table.lookupAll(".scroll-bar")) {
                if (node instanceof ScrollBar) {
                    ScrollBar bar = (ScrollBar) node;
                    bar.setOpacity(0);
                    bar.setMouseTransparent(true);
                    bar.setMinWidth(0);
                    bar.setPrefWidth(0);
                    bar.setMaxWidth(0);
                    bar.setMinHeight(0);
                    bar.setPrefHeight(0);
                    bar.setMaxHeight(0);
                }
            }
        });

        table.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                styleTableHeader.run();
            }
        });
        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                styleTableHeader.run();
            }
        });

        loadCropData();

        table.setItems(filteredList);

        box.getChildren().addAll(
                heading,
                table
        );

        return box;
    }

    // STATUS BADGE COLORS
    private String getStatusStyle(String status) {

        switch (status) {

            case "On Track":
                return
                        "-fx-background-color: #DDF3E2;" +
                        "-fx-text-fill: #176B45;" +
                        "-fx-background-radius: 15;";

            case "Needs Attention":
                return
                        "-fx-background-color: #FFF0D5;" +
                        "-fx-text-fill: #B87913;" +
                        "-fx-background-radius: 15;";

            case "Completed":
                return
                        "-fx-background-color: #DCEBFA;" +
                        "-fx-text-fill: #2463A0;" +
                        "-fx-background-radius: 15;";

            default:
                return
                        "-fx-background-color: #EEEEEE;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-background-radius: 15;";
        }
    }

    // SAMPLE DATA
    private void loadCropData() {
        if (cropProgressRegistration != null) cropProgressRegistration.remove();
        if (farmPlanRegistration != null) farmPlanRegistration.remove();
        if (cropFarmersRegistration != null) cropFarmersRegistration.remove();
        cropList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(cropList, record -> true);
        growthRecords.clear();
        farmPlanRecords.clear();
        cropFarmerNames.clear();
        try {
            FirebaseConfig.getFirebaseConfig();
            cropFarmersRegistration = FirebaseConfig.getFirestore().collection("users")
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null || snapshot == null) return;
                        cropFarmerNames.clear();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            Object name = document.get("name");
                            if (name == null) name = document.get("fullName");
                            if (name != null && !name.toString().isBlank()) {
                                cropFarmerNames.put(document.getId(), name.toString().trim());
                            }
                        }
                        publishCropRows();
                    });
            cropProgressRegistration = FirebaseConfig.getFirestore().collectionGroup("crops")
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null || snapshot == null) return;
                        ObservableList<CropRecord> live = FXCollections.observableArrayList();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            Object rawProgress = document.get("progress");
                            double raw = rawProgress instanceof Number ? ((Number) rawProgress).doubleValue() : 0;
                            int progress = (int) Math.round(raw <= 1 ? raw * 100 : raw);
                            String health = cropValue(document, "health", "status");
                            String status = progress >= 100 ? "Completed"
                                    : health.toLowerCase().contains("attention") || health.toLowerCase().contains("poor")
                                            || health.toLowerCase().contains("critical")
                                            ? "Needs Attention" : "On Track";
                            String farmer = cropValue(document, "farmerName", "farmer", "uid");
                            if ("—".equals(farmer)) {
                                try { farmer = document.getReference().getParent().getParent().getId(); }
                                catch (RuntimeException ignored) { farmer = "—"; }
                            }
                            live.add(new CropRecord(farmer,
                                    cropValue(document, "cropName", "name"), cropValue(document, "season"),
                                    cropValue(document, "landArea", "land"), cropValue(document, "sowingDate", "createdAt"),
                                    cropValue(document, "harvestDate"), progress, status));
                        }
                        growthRecords.clear();
                        for (CropRecord record : live) growthRecords.put(cropKey(record.farmer, record.crop), record);
                        publishCropRows();
                    });
            farmPlanRegistration = FirebaseConfig.getFirestore().collectionGroup("farmPlans")
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null || snapshot == null) return;
                        farmPlanRecords.clear();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            String farmer = cropOwnerId(document);
                            String cropName = cropValue(document, "cropName");
                            farmPlanRecords.put(cropKey(farmer, cropName), new CropRecord(farmer, cropName,
                                    cropValue(document, "season"),
                                    cropValue(document, "cultivationAreaAcres", "landAreaAcres"),
                                    cropValue(document, "plannedStartDate"), "—", 0, "Planning"));
                        }
                        publishCropRows();
                    });
        } catch (RuntimeException error) {
            if (totalCropCount != null) totalCropCount.setText("Unavailable");
            if (onTrackCount != null) onTrackCount.setText("Unavailable");
        }
    }

    private void publishCropRows() {
        java.util.Map<String, CropRecord> merged = new java.util.LinkedHashMap<>(farmPlanRecords);
        merged.putAll(growthRecords);
        ObservableList<CropRecord> rows = FXCollections.observableArrayList();
        for (CropRecord record : merged.values()) {
            String farmerName = cropFarmerNames.getOrDefault(record.farmer, record.farmer);
            rows.add(new CropRecord(farmerName, record.crop, record.season, record.land,
                    record.sowingDate, record.harvestDate, record.progress, record.status));
        }
        javafx.application.Platform.runLater(() -> {
            cropList.setAll(rows);
            if (totalCropCount != null) totalCropCount.setText(String.valueOf(rows.size()));
            if (onTrackCount != null) onTrackCount.setText(String.valueOf(rows.stream()
                    .filter(record -> "On Track".equals(record.status)).count()));
            applyFilters();
            if (table != null) table.refresh();
        });
    }

    private static String cropOwnerId(DocumentSnapshot document) {
        try { return document.getReference().getParent().getParent().getId(); }
        catch (RuntimeException ignored) { return "—"; }
    }

    private static String cropKey(String farmer, String crop) {
        return farmer.toLowerCase(java.util.Locale.ROOT) + "|" + crop.toLowerCase(java.util.Locale.ROOT);
    }

    private static String cropValue(DocumentSnapshot document, String... fields) {
        for (String field : fields) {
            Object value = document.get(field);
            if (value != null && !value.toString().isBlank()) return value.toString().trim();
        }
        return "—";
    }

    private void loadDummyCropData() {

        cropList = FXCollections.observableArrayList(

                new CropRecord(
                        "Rahul Patil",
                        "Wheat",
                        "Rabi",
                        "2 Acres",
                        "10 Nov 2026",
                        "15 Mar 2027",
                        65,
                        "On Track"
                ),

                new CropRecord(
                        "Sneha Jadhav",
                        "Rice",
                        "Kharif",
                        "3 Acres",
                        "15 Jun 2026",
                        "20 Oct 2026",
                        100,
                        "Completed"
                ),

                new CropRecord(
                        "Amit Shinde",
                        "Soybean",
                        "Kharif",
                        "2.5 Acres",
                        "20 Jun 2026",
                        "15 Oct 2026",
                        40,
                        "Needs Attention"
                ),

                new CropRecord(
                        "Priya Pawar",
                        "Cotton",
                        "Kharif",
                        "4 Acres",
                        "25 Jun 2026",
                        "10 Dec 2026",
                        75,
                        "On Track"
                ),

                new CropRecord(
                        "Rohit Kale",
                        "Sugarcane",
                        "Annual",
                        "5 Acres",
                        "05 Jan 2026",
                        "05 Jan 2027",
                        55,
                        "On Track"
                )
        );

        filteredList = new FilteredList<>(
                cropList, record -> true);
    }

    // SEARCH AND FILTER FUNCTIONALITY
    private void applyFilters() {

        if (filteredList == null) {
            return;
        }

        String search = searchField.getText()
                .trim().toLowerCase();

        String selectedStatus = statusFilter.getValue();
        String selectedSeason = seasonFilter.getValue();

        filteredList.setPredicate(record -> {

            boolean matchesSearch =
                    record.farmer.toLowerCase().contains(search)
                    ||
                    record.crop.toLowerCase().contains(search);

            boolean matchesStatus =
                    selectedStatus.equals("All Status")
                    ||
                    record.status.equals(selectedStatus);

            boolean matchesSeason =
                    selectedSeason.equals("All Seasons")
                    ||
                    record.season.equals(selectedSeason);

            return matchesSearch
                    && matchesStatus
                    && matchesSeason;
        });
    }

    // VIEW DETAILS POPUP
    private void showCropDetails(CropRecord record) {

        Dialog<Void> dialog = new Dialog<>();

        dialog.setTitle("Crop Details");
        dialog.setHeaderText("Crop Progress Information");

        VBox details = new VBox(12);

        details.setPadding(new Insets(15));

        details.setStyle(KrushiNextTheme.GLASS_CARD_STYLE);

        Label farmer = createDetailLabel(
                "Farmer Name: " + record.farmer);

        Label crop = createDetailLabel(
                "Crop Name: " + record.crop);

        Label season = createDetailLabel(
                "Season: " + record.season);

        Label land = createDetailLabel(
                "Land Area: " + record.land);

        Label sowing = createDetailLabel(
                "Sowing Date: " + record.sowingDate);

        Label harvest = createDetailLabel(
                "Expected Harvest: " + record.harvestDate);

        Label progress = createDetailLabel(
                "Crop Progress: " + record.progress + "%");

        Label status = createDetailLabel(
                "Current Status: " + record.status);

        ProgressBar bar = new ProgressBar(
                record.progress / 100.0);

        bar.setPrefWidth(280);

        details.getChildren().addAll(
                farmer,
                crop,
                season,
                land,
                sowing,
                harvest,
                progress,
                bar,
                status
        );

        dialog.getDialogPane().setContent(details);
        dialog.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);

        dialog.getDialogPane().getButtonTypes().add(
                ButtonType.CLOSE);

        dialog.showAndWait();
    }

    private Label createDetailLabel(String text) {

        Label label = new Label(text);

        label.setFont(Font.font(
                "Arial", FontWeight.NORMAL, 14));

        label.setTextFill(Color.web(TEXT_DARK));

        return label;
    }

    // REFRESH FUNCTIONALITY
    private void refreshData() {

        searchField.clear();

        statusFilter.setValue("All Status");

        seasonFilter.setValue("All Seasons");

        loadCropData();

        table.setItems(filteredList);

        table.refresh();
    }

    // CROP RECORD MODEL
    private static class CropRecord {

        String farmer;
        String crop;
        String season;
        String land;
        String sowingDate;
        String harvestDate;
        int progress;
        String status;

        CropRecord(
                String farmer,
                String crop,
                String season,
                String land,
                String sowingDate,
                String harvestDate,
                int progress,
                String status) {

            this.farmer = farmer;
            this.crop = crop;
            this.season = season;
            this.land = land;
            this.sowingDate = sowingDate;
            this.harvestDate = harvestDate;
            this.progress = progress;
            this.status = status;
        }
    }
}
