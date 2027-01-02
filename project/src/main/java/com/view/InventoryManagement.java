
package com.view;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;

import com.controller.NurseryProductController;
import com.dao.NurseryProductDao.InventoryItem;
import com.google.cloud.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;

import java.util.Optional;

public class InventoryManagement {

    private final VBox content;
    private final Runnable backAction;
    private final String nurseryUid;
    private final NurseryProductController productController = new NurseryProductController();

    private final ObservableList<Plant> plants =
            FXCollections.observableArrayList();

    private FilteredList<Plant> filteredPlants;

    private Label totalProductsLabel;
    private Label totalStockLabel;
    private Label lowStockLabel;
    private Label outOfStockLabel;
    private Label inventoryValueLabel;
    private Label dataMessageLabel;

    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> statusFilter;

    private TableView<Plant> inventoryTable;
    private boolean updatingCategoryOptions;

    private ListenerRegistration inventoryListener;
    private long listenerGeneration;

    private int nextId = 5;

    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String LIGHT_GREEN = KrushiNextTheme.LIGHT_GREEN;
    private final String BACKGROUND = KrushiNextTheme.BACKGROUND;

    public InventoryManagement(VBox content, Runnable backAction, String nurseryUid) {
        this.content = content;
        this.backAction = backAction;
        this.nurseryUid = nurseryUid;
    }

    public void close() {
        listenerGeneration++;
        if (inventoryListener != null) {
            inventoryListener.remove();
            inventoryListener = null;
        }
    }

    public void showInventoryManagement() {

        close();
        long currentGeneration = listenerGeneration;

        content.getChildren().clear();
        content.setSpacing(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: transparent;");

        // ==============================
        // HEADING SECTION
        // ==============================

        VBox headingBox = new VBox(10);
        headingBox.setPadding(new Insets(25));
        KrushiNextTheme.applyCard(headingBox);

        Label heading = new Label("🌱 Inventory Management");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        heading.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        Label subtitle = new Label(
            "Manage your nursery plants and monitor stock."
        );
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        headingBox.getChildren().addAll(heading, subtitle);

        // ==============================
        // SUMMARY CARDS
        // ==============================

        HBox summaryCards = new HBox(15);
        summaryCards.setAlignment(Pos.CENTER);

        totalProductsLabel = new Label("0");
        totalStockLabel = new Label("0");
        lowStockLabel = new Label("0");
        outOfStockLabel = new Label("0");
        inventoryValueLabel = new Label("—");

        summaryCards.getChildren().addAll(
            createSummaryCard("🌿 Total Products", totalProductsLabel),
            createSummaryCard("📦 Total Available Stock", totalStockLabel),
            createSummaryCard("⚠ Low Stock", lowStockLabel),
            createSummaryCard("❌ Out of Stock", outOfStockLabel)
        );
        summaryCards.getChildren().add(
            createSummaryCard("Total Inventory Value", inventoryValueLabel)
        );

        // ==============================
        // SEARCH AND FILTER SECTION
        // ==============================

        VBox filterBox = new VBox(15);
        filterBox.setPadding(new Insets(20));
        KrushiNextTheme.applyCard(filterBox);

        Label filterHeading = new Label("Search and Filter Plants");
        filterHeading.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        filterHeading.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        searchField = new TextField();
        searchField.setPromptText(
            "Search by plant name or product ID..."
        );
        searchField.setPrefWidth(300);
        searchField.setStyle(
            "-fx-background-color: rgba(255,255,255,0.85);" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: rgba(8,120,79,0.35);" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 10;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        categoryFilter = new ComboBox<>();
        categoryFilter.setValue("All Categories");
        categoryFilter.getItems().setAll("All Categories");
        categoryFilter.getItems().addAll(
            "All Categories",
            "Flower",
            "Fruit",
            "Tree",
            "Medicinal",
            "Indoor",
            "Other"
        );
        categoryFilter.setValue("All Categories");
        styleComboBox(categoryFilter);

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
            "All Statuses",
            "In Stock",
            "Available",
            "Low Stock",
            "Out of Stock"
        );
        statusFilter.setValue("All Statuses");
        styleComboBox(statusFilter);

        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.getChildren().addAll(
            searchField,
            categoryFilter,
            statusFilter
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);

        filterBox.getChildren().addAll(filterHeading, filterRow);

        // ==============================
        // TABLE HEADING
        // ==============================

        Label tableHeading = new Label("🌱 Plant Inventory");
        tableHeading.setFont(Font.font("Arial", FontWeight.BOLD, 21));
        tableHeading.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        // ==============================
        // INVENTORY TABLE
        // ==============================

        inventoryTable = new TableView<>();

        inventoryTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        inventoryTable.setPrefHeight(350);
        inventoryTable.setFixedCellSize(45);

        inventoryTable.setStyle(
            "-fx-background-color: rgba(193,235,190,0.75);" +
            "-fx-control-inner-background: rgba(221,244,217,0.92);" +
            "-fx-control-inner-background-alt: rgba(200,235,203,0.92);" +
            "-fx-table-cell-border-color: rgba(6,69,47,0.16);" +
            "-fx-selection-bar: #32A86B;" +
            "-fx-selection-bar-non-focused: #C8EBCB;" +
            "-fx-table-header-border-color: #08784F;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: rgba(255,255,255,0.85);" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 14;"
        );

        inventoryTable.setRowFactory(table -> {

            TableRow<Plant> row = new TableRow<>();

            row.setStyle(
                "-fx-background-color: rgba(221,244,217,0.92);"
            );

            row.setOnMouseEntered(e -> {
                if (!row.isEmpty() && !row.isSelected()) {
                    row.setStyle(
                        "-fx-background-color: #B8E5B9;"
                    );
                }
            });

            row.setOnMouseExited(e -> {
                if (!row.isEmpty() && !row.isSelected()) {
                    row.setStyle(
                        "-fx-background-color: rgba(221,244,217,0.92);"
                    );
                }
            });

            return row;
        });

        // ==============================
        // PRODUCT IMAGE COLUMN
        TableColumn<Plant, String> imageColumn = new TableColumn<>("Image");
        imageColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getImageUrl()));
        imageColumn.setCellFactory(column -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            @Override
            protected void updateItem(String imageUrl, boolean empty) {
                super.updateItem(imageUrl, empty);
                if (empty || imageUrl == null || imageUrl.isBlank()) {
                    setGraphic(null);
                    setText("—");
                } else {
                    try {
                        imageView.setImage(new Image(imageUrl, 48, 38, true, true, true));
                        imageView.setFitWidth(48);
                        imageView.setFitHeight(38);
                        setText(null);
                        setGraphic(imageView);
                    } catch (RuntimeException error) {
                        setGraphic(null);
                        setText("—");
                    }
                }
            }
        });

        // PRODUCT ID COLUMN
        // ==============================

        TableColumn<Plant, String> idColumn =
                new TableColumn<>("Product ID");

        idColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                display(data.getValue().getId())
            )
        );

        // ==============================
        // PLANT NAME COLUMN
        // ==============================

        TableColumn<Plant, String> nameColumn =
                new TableColumn<>("Product Name");

        nameColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                display(data.getValue().getName())
            )
        );

        // ==============================
        // QUANTITY COLUMN
        // ==============================

        TableColumn<Plant, Number> quantityColumn =
                new TableColumn<>("Available Stock");

        quantityColumn.setCellValueFactory(
            data -> new SimpleObjectProperty<>(
                data.getValue().getQuantity()
            )
        );

        // ==============================
        // PRICE COLUMN
        // ==============================

        TableColumn<Plant, Number> priceColumn =
                new TableColumn<>("Price");

        priceColumn.setCellValueFactory(
            data -> new SimpleObjectProperty<>(
                data.getValue().getPrice()
            )
        );

        TableColumn<Plant, String> descriptionColumn =
                new TableColumn<>("Product Description");
        descriptionColumn.setCellValueFactory(data ->
            new SimpleStringProperty(display(data.getValue().getDescription())));

        priceColumn.setCellFactory(column ->
            new TableCell<Plant, Number>() {

                @Override
                protected void updateItem(Number item, boolean empty) {

                    super.updateItem(item, empty);

                    setText(
                        empty || item == null
                        ? "—"
                        : "₹" + String.format("%.2f", item.doubleValue())
                    );

                    setTextFill(
                        javafx.scene.paint.Color.web(DARK_GREEN)
                    );
                }
            }
        );

        // ==============================
        // STOCK STATUS COLUMN
        // ==============================

        TableColumn<Plant, String> statusColumn =
                new TableColumn<>("Stock Status");

        statusColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().getStatus()
            )
        );

        statusColumn.setCellFactory(column ->
            new TableCell<Plant, String>() {

                @Override
                protected void updateItem(String item, boolean empty) {

                    super.updateItem(item, empty);

                    if (empty || item == null) {

                        setText(null);
                        setStyle("");

                    } else {

                        setText(item);

                        if (item.equals("In Stock")) {

                            setStyle(
                                "-fx-text-fill: #08784F;" +
                                "-fx-font-weight: bold;"
                            );

                        } else if (item.equals("Low Stock")) {

                            setStyle(
                                "-fx-text-fill: #D97706;" +
                                "-fx-font-weight: bold;"
                            );

                        } else if (item.equals("Unknown")) {
                            setStyle("-fx-text-fill: #68776D;");
                        } else {

                            setStyle(
                                "-fx-text-fill: #C62828;" +
                                "-fx-font-weight: bold;"
                            );
                        }
                    }
                }
            }
        );

        // ==============================
        // ACTION COLUMN
        // ==============================

        TableColumn<Plant, Void> actionColumn =
                new TableColumn<>("Actions");

        actionColumn.setCellFactory(column ->
            new TableCell<Plant, Void>() {

                private final Button editButton =
                        new Button("Edit");

                private final Button stockButton =
                        new Button("Stock");

                private final Button deleteButton =
                        new Button("Delete");

                private final HBox buttons =
                        new HBox(5, editButton, stockButton, deleteButton);

                {
                    editButton.setStyle(
                        "-fx-background-color: #D9F2D0;" +
                        "-fx-text-fill: #06452F;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-cursor: hand;"
                    );

                    stockButton.setStyle(
                        "-fx-background-color: #DCEBFA;" +
                        "-fx-text-fill: #174A75;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-cursor: hand;"
                    );

                    deleteButton.setStyle(
                        "-fx-background-color: #FCE1E1;" +
                        "-fx-text-fill: #B00020;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-cursor: hand;"
                    );

                    editButton.setOnAction(e -> {

                        Plant plant = getTableView()
                                .getItems().get(getIndex());

                        showProductDialog(plant);
                    });

                    stockButton.setOnAction(e -> {

                        Plant plant = getTableView()
                                .getItems().get(getIndex());

                        updateStock(plant);
                    });

                    deleteButton.setOnAction(e -> {

                        Plant plant = getTableView()
                                .getItems().get(getIndex());

                        deletePlant(plant);
                    });

                    buttons.setAlignment(Pos.CENTER);
                }

                @Override
                protected void updateItem(Void item, boolean empty) {

                    super.updateItem(item, empty);

                    setGraphic(empty ? null : buttons);
                }
            }
        );

        inventoryTable.getColumns().addAll(
            imageColumn,
            idColumn,
            nameColumn,
            quantityColumn,
            priceColumn,
            descriptionColumn,
            statusColumn,
            actionColumn
        );

        // ==============================
        // TABLE HEADER STYLING
        // ==============================

        inventoryTable.sceneProperty().addListener(
            (observable, oldScene, newScene) -> {

                if (newScene != null) {

                    Platform.runLater(() -> {

                        inventoryTable.lookupAll(
                            ".column-header-background"
                        ).forEach(node ->
                            node.setStyle(
                                "-fx-background-color: linear-gradient(to right, #06452F, #08784F);"
                            )
                        );

                        inventoryTable.lookupAll(
                            ".column-header"
                        ).forEach(node ->
                            node.setStyle(
                                "-fx-background-color: transparent;" +
                                "-fx-size: 45px;"
                            )
                        );

                        inventoryTable.lookupAll(
                            ".column-header .label"
                        ).forEach(node ->
                            node.setStyle(
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 13px;"
                            )
                        );
                    });
                }
            }
        );

        // ==============================
        // SEARCH AND FILTER FUNCTIONALITY
        // ==============================

        filteredPlants = new FilteredList<>(plants, p -> true);

        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> applyFilters()
        );

        categoryFilter.setOnAction(e -> {
            if (!updatingCategoryOptions) applyFilters();
        });
        statusFilter.setOnAction(e -> applyFilters());

        SortedList<Plant> sortedPlants =
                new SortedList<>(filteredPlants);

        sortedPlants.comparatorProperty().bind(
            inventoryTable.comparatorProperty()
        );

        inventoryTable.setItems(sortedPlants);

        // ==============================
        // BACK BUTTON
        // ==============================

        Button backButton = new Button("← Back to Dashboard");

        backButton.setStyle(
            "-fx-background-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {
            close();
            backAction.run();
        });

        // ==============================
        // ADD ALL COMPONENTS
        // ==============================

        dataMessageLabel = new Label("Loading inventory from Firestore...");
        content.getChildren().addAll(
            headingBox,
            backButton,
            summaryCards,
            dataMessageLabel,
            tableHeading,
            inventoryTable
        );

        updateSummary();
        inventoryListener = productController.listenToNurseryInventory(
            nurseryUid,
            (records, error) -> Platform.runLater(() -> {
                if (currentGeneration != listenerGeneration) return;
                if (error != null) {
                    String detail = error.getMessage() == null
                        ? "Unknown Firebase error." : error.getMessage();
                    dataMessageLabel.setText(plants.isEmpty()
                        ? "Inventory could not be loaded from Firestore: " + detail
                        : "Could not refresh inventory. Showing the last loaded information. " + detail);
                    dataMessageLabel.setVisible(true);
                    return;
                }
                Map<String, Plant> loadedByProductId = new LinkedHashMap<>();
                for (InventoryItem record : records == null ? List.<InventoryItem>of() : records) {
                    if (record == null || record.getDocumentId() == null) continue;
                    loadedByProductId.putIfAbsent(
                        record.getDocumentId(), new Plant(record));
                }
                List<Plant> loaded = new ArrayList<>(loadedByProductId.values());
                plants.setAll(loaded);
                updateCategoryOptions();
                dataMessageLabel.setText(loaded.isEmpty()
                    ? "No products were found for this nursery." : "");
                dataMessageLabel.setVisible(loaded.isEmpty());
                updateSummary();
                applyFilters();
                inventoryTable.refresh();
            })
        );
    }

    // ==============================
    // COMBOBOX STYLING
    // ==============================

    private void styleComboBox(ComboBox<String> comboBox) {

        comboBox.setStyle(
            "-fx-background-color: rgba(255,255,255,0.88);" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: rgba(8,120,79,0.35);" +
            "-fx-border-radius: 9;" +
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        comboBox.setPrefHeight(38);
    }

    // ==============================
    // SUMMARY CARD
    // ==============================

    private VBox createSummaryCard(
            String title,
            Label valueLabel) {

        VBox card = new VBox(15);

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setPrefWidth(250);
        card.setMinHeight(115);

        KrushiNextTheme.applyCard(card);

        Label titleLabel = new Label(title);

        titleLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 14)
        );

        titleLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
        );

        valueLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
        );

        valueLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
        );

        card.getChildren().addAll(
            titleLabel,
            valueLabel
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ==============================
    // APPLY FILTERS
    // ==============================

    private void applyFilters() {
        if (filteredPlants == null) return;

        String search = searchField == null
            ? "" : safe(searchField.getText()).toLowerCase(Locale.ROOT).trim();

        String category = categoryFilter == null
            ? "All Categories" : safe(categoryFilter.getValue());
        String status = statusFilter == null
            ? "All Statuses" : safe(statusFilter.getValue());

        filteredPlants.setPredicate(plant -> {
            if (plant == null) return false;

            boolean matchesSearch =
                safe(plant.getName()).toLowerCase(Locale.ROOT).contains(search)
                || safe(plant.getId()).toLowerCase(Locale.ROOT).contains(search);

            boolean matchesCategory =
                "All Categories".equals(category)
                || Objects.equals(category, plant.getCategory());

            boolean matchesStatus =
                "All Statuses".equals(status)
                || Objects.equals(status, safe(plant.getStatus()));

            return matchesSearch
                    && matchesCategory
                    && matchesStatus;
        });
    }

    private void updateCategoryOptions() {
        if (categoryFilter == null) return;

        String selected = safe(categoryFilter.getValue());
        LinkedHashSet<String> categories = new LinkedHashSet<>();
        for (Plant plant : plants) {
            if (plant != null && plant.getCategory() != null
                    && !plant.getCategory().isBlank()) {
                categories.add(plant.getCategory());
            }
        }
        List<String> options = new ArrayList<>();
        options.add("All Categories");
        options.addAll(categories);
        String nextSelection = options.contains(selected) ? selected : "All Categories";
        if (categoryFilter.getItems().equals(options)
                && Objects.equals(categoryFilter.getValue(), nextSelection)) return;

        updatingCategoryOptions = true;
        try {
            if (!categoryFilter.getItems().equals(options)) {
                categoryFilter.getItems().setAll(options);
            }
            categoryFilter.setValue(nextSelection);
        } finally {
            updatingCategoryOptions = false;
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String display(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    // ==============================
    // UPDATE SUMMARY
    // ==============================

    private void updateSummary() {

        int totalStock = 0;
        int lowStock = 0;
        int outOfStock = 0;
        double inventoryValue = 0;
        boolean hasInventoryValue = false;

        for (Plant plant : plants) {

            if (plant.getQuantity() != null) totalStock += plant.getQuantity();

            if (plant.getStatus().equals("Low Stock")) {

                lowStock++;

            } else if (plant.getStatus().equals("Out of Stock")) {

                outOfStock++;
            }
            if (plant.getQuantity() != null && plant.getPrice() != null) {
                inventoryValue += plant.getQuantity() * plant.getPrice();
                hasInventoryValue = true;
            }
        }

        totalProductsLabel.setText(
            String.valueOf(plants.size())
        );

        totalStockLabel.setText(
            String.valueOf(totalStock)
        );

        lowStockLabel.setText(
            String.valueOf(lowStock)
        );

        outOfStockLabel.setText(
            String.valueOf(outOfStock)
        );
        inventoryValueLabel.setText(hasInventoryValue
            ? "₹" + String.format("%.2f", inventoryValue) : "Not available");
    }

    // ==============================
    // ADD / EDIT PRODUCT
    // ==============================

    private void showProductDialog(Plant existingPlant) {

        Dialog<Plant> dialog = new Dialog<>();

        dialog.setTitle(
            existingPlant == null
            ? "Add New Product"
            : "Edit Product"
        );

        dialog.setHeaderText(
            existingPlant == null
            ? "Enter plant information"
            : "Update plant information"
        );

        ButtonType saveButton =
                new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
            saveButton,
            ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Enter plant name");

        ComboBox<String> categoryBox = new ComboBox<>();

        categoryBox.getItems().setAll(categoryFilter.getItems().stream()
                .filter(category -> !category.equals("All Categories")).toList());

        categoryBox.setPromptText("Select category");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Enter quantity");

        TextField priceField = new TextField();
        priceField.setPromptText("Enter price");
        TextField unitField = new TextField();
        unitField.setPromptText("Unit (if available)");
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Product description (if available)");

        if (existingPlant != null) {

            nameField.setText(safe(existingPlant.getName()));
            categoryBox.setValue(existingPlant.getCategory());
            quantityField.setText(existingPlant.getQuantity() == null
                ? "" : String.valueOf(existingPlant.getQuantity()));
            priceField.setText(existingPlant.getPrice() == null
                ? "" : String.valueOf(existingPlant.getPrice()));
            unitField.setText(safe(existingPlant.getUnit()));
            descriptionField.setText(safe(existingPlant.getDescription()));
        }

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Plant Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryBox, 1, 1);

        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(quantityField, 1, 2);

        grid.add(new Label("Price (₹):"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Unit:"), 0, 4);
        grid.add(unitField, 1, 4);
        grid.add(new Label("Description:"), 0, 5);
        grid.add(descriptionField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {

            if (button == saveButton) {

                try {

                    String name = nameField.getText().trim();
                    String category = categoryBox.getValue();

                    int quantity = Integer.parseInt(
                        quantityField.getText().trim()
                    );

                    double price = Double.parseDouble(
                        priceField.getText().trim()
                    );

                    if (name.isEmpty()
                            || quantity < 0
                            || price < 0) {

                        throw new IllegalArgumentException();
                    }

                    return new Plant(
                        existingPlant == null ? null : existingPlant.getId(),
                        name,
                        category,
                        quantity,
                        price,
                        existingPlant == null ? null : existingPlant.getImageUrl(),
                        unitField.getText().trim(),
                        descriptionField.getText().trim()
                    );

                } catch (Exception ex) {

                    showAlert(
                        "Invalid Information",
                        "Please enter a valid name, category, quantity and price."
                    );

                    return null;
                }
            }

            return null;
        });

        Optional<Plant> result = dialog.showAndWait();

        result.ifPresent(plant -> {
            if (existingPlant == null) return;
            Map<String, Object> changes = new LinkedHashMap<>();
            changes.put("name", plant.getName());
            changes.put("quantity", plant.getQuantity());
            changes.put("price", plant.getPrice());
            if (plant.getCategory() != null && !plant.getCategory().isBlank()) {
                changes.put("category", plant.getCategory());
            }
            if (!plant.getUnit().isBlank()) changes.put("unit", plant.getUnit());
            if (!plant.getDescription().isBlank()) changes.put("description", plant.getDescription());
            submitWrite(() -> productController.updateNurseryInventoryProduct(
                nurseryUid, existingPlant.getId(), changes));
        });
    }

    // ==============================
    // UPDATE STOCK
    // ==============================

    private void updateStock(Plant plant) {

        TextInputDialog dialog = new TextInputDialog(
            plant.getQuantity() == null ? "" : String.valueOf(plant.getQuantity())
        );

        dialog.setTitle("Update Stock");

        dialog.setHeaderText(
            "Update stock for " + plant.getName()
        );

        dialog.setContentText("Enter new quantity:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(value -> {

            try {

                int quantity = Integer.parseInt(value.trim());

                if (quantity < 0) {
                    throw new NumberFormatException();
                }

                submitWrite(() -> productController.updateNurseryInventoryProduct(
                    nurseryUid, plant.getId(), Map.of("quantity", quantity)));

            } catch (NumberFormatException ex) {

                showAlert(
                    "Invalid Quantity",
                    "Please enter a valid non-negative whole number."
                );
            }
        });
    }

    // ==============================
    // DELETE PRODUCT
    // ==============================

    private void deletePlant(Plant plant) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Product");

        alert.setHeaderText(
            "Delete " + plant.getName() + "?"
        );

        alert.setContentText(
            "Are you sure you want to remove this product?"
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            submitWrite(() -> productController.deleteNurseryInventoryProduct(
                nurseryUid, plant.getId()));
        }
    }

    private void submitWrite(Runnable write) {
        java.util.concurrent.CompletableFuture.runAsync(() -> {
            try {
                write.run();
            } catch (RuntimeException error) {
                Platform.runLater(() -> showAlert("Inventory Update Failed",
                    error.getMessage() == null ? "Firestore operation failed." : error.getMessage()));
            }
        });
    }

    // ==============================
    // BUTTON STYLING
    // ==============================

    private void styleButton(Button button) {

        KrushiNextTheme.applyPrimaryButton(button);

        button.setOnMouseEntered(e ->
            button.setOpacity(0.88)
        );

        button.setOnMouseExited(e ->
            button.setOpacity(1.0)
        );
    }

    // ==============================
    // ALERT
    // ==============================

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // ==============================
    // PLANT CLASS
    // ==============================

    public static class Plant {

        private final String id;
        private final String name;
        private final String category;
        private final Integer quantity;
        private final Double price;
        private final String imageUrl;
        private final String unit;
        private final String description;

        public Plant(
                String id,
                String name,
                String category,
                Integer quantity,
                Double price,
                String imageUrl,
                String unit,
                String description) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
            this.imageUrl = imageUrl;
            this.unit = unit == null ? "" : unit;
            this.description = description == null ? "" : description;
        }

        public Plant(InventoryItem item) {
            this(item.getDocumentId(), item.getName(), item.getCategory(),
                    item.getQuantity(), item.getPrice(), item.getImageUrl(),
                    item.getUnit(), item.getDescription());
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public Double getPrice() {
            return price;
        }

        public String getImageUrl() { return imageUrl; }
        public String getUnit() { return unit; }
        public String getDescription() { return description; }

        public String getStatus() {

            if (quantity == null) return "Unknown";
            if (quantity == 0) {
                return "Out of Stock";
            }

            if (quantity <= 20) {
                return "Low Stock";
            }

            return "In Stock";
        }
    }
}
