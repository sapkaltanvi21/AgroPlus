
package com.view;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;

import java.util.Optional;

public class InventoryManagement {

    private final VBox content;
    private final Runnable backAction;

    private final ObservableList<Plant> plants =
            FXCollections.observableArrayList();

    private FilteredList<Plant> filteredPlants;

    private Label totalProductsLabel;
    private Label totalStockLabel;
    private Label lowStockLabel;
    private Label outOfStockLabel;

    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> statusFilter;

    private TableView<Plant> inventoryTable;

    private int nextId = 5;

    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String LIGHT_GREEN = KrushiNextTheme.LIGHT_GREEN;
    private final String BACKGROUND = KrushiNextTheme.BACKGROUND;

    public InventoryManagement(VBox content, Runnable backAction) {
        this.content = content;
        this.backAction = backAction;
        addSamplePlants();
    }

    private void addSamplePlants() {

        plants.addAll(
            new Plant("P001", "Rose", "Flower", 120, 50),
            new Plant("P002", "Mango", "Fruit", 15, 80),
            new Plant("P003", "Neem", "Tree", 0, 40),
            new Plant("P004", "Tulsi", "Medicinal", 75, 30)
        );
    }

    public void showInventoryManagement() {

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
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 27));
        heading.setStyle("-fx-text-fill: " + DARK_GREEN + ";");

        Label subtitle = new Label(
            "Manage your nursery plants and monitor stock."
        );
        subtitle.setFont(Font.font("Arial", 14));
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

        summaryCards.getChildren().addAll(
            createSummaryCard("🌿 Total Products", totalProductsLabel),
            createSummaryCard("📦 Total Stock", totalStockLabel),
            createSummaryCard("⚠ Low Stock", lowStockLabel),
            createSummaryCard("❌ Out of Stock", outOfStockLabel)
        );

        // ==============================
        // SEARCH AND FILTER SECTION
        // ==============================

        VBox filterBox = new VBox(15);
        filterBox.setPadding(new Insets(20));
        KrushiNextTheme.applyCard(filterBox);

        Label filterHeading = new Label("Search and Filter Plants");
        filterHeading.setFont(Font.font("Arial", FontWeight.BOLD, 18));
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
            "Available",
            "Low Stock",
            "Out of Stock"
        );
        statusFilter.setValue("All Statuses");
        styleComboBox(statusFilter);

        Button addButton = new Button("+ Add Product");
        styleButton(addButton);
        addButton.setOnAction(e -> showProductDialog(null));

        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.getChildren().addAll(
            searchField,
            categoryFilter,
            statusFilter,
            addButton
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
        // PRODUCT ID COLUMN
        // ==============================

        TableColumn<Plant, String> idColumn =
                new TableColumn<>("Product ID");

        idColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().getId()
            )
        );

        // ==============================
        // PLANT NAME COLUMN
        // ==============================

        TableColumn<Plant, String> nameColumn =
                new TableColumn<>("Plant Name");

        nameColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().getName()
            )
        );

        // ==============================
        // CATEGORY COLUMN
        // ==============================

        TableColumn<Plant, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().getCategory()
            )
        );

        // ==============================
        // QUANTITY COLUMN
        // ==============================

        TableColumn<Plant, Number> quantityColumn =
                new TableColumn<>("Quantity");

        quantityColumn.setCellValueFactory(
            data -> new SimpleIntegerProperty(
                data.getValue().getQuantity()
            )
        );

        // ==============================
        // PRICE COLUMN
        // ==============================

        TableColumn<Plant, Number> priceColumn =
                new TableColumn<>("Price");

        priceColumn.setCellValueFactory(
            data -> new SimpleDoubleProperty(
                data.getValue().getPrice()
            )
        );

        priceColumn.setCellFactory(column ->
            new TableCell<Plant, Number>() {

                @Override
                protected void updateItem(Number item, boolean empty) {

                    super.updateItem(item, empty);

                    setText(
                        empty || item == null
                        ? null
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

                        if (item.equals("Available")) {

                            setStyle(
                                "-fx-text-fill: #08784F;" +
                                "-fx-font-weight: bold;"
                            );

                        } else if (item.equals("Low Stock")) {

                            setStyle(
                                "-fx-text-fill: #D97706;" +
                                "-fx-font-weight: bold;"
                            );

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
            idColumn,
            nameColumn,
            categoryColumn,
            quantityColumn,
            priceColumn,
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

        categoryFilter.setOnAction(e -> applyFilters());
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
            "-fx-background-color: " + DARK_GREEN + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> backAction.run());

        // ==============================
        // ADD ALL COMPONENTS
        // ==============================

        content.getChildren().addAll(
            headingBox,
            backButton,
            summaryCards,
            filterBox,
            tableHeading,
            inventoryTable
        );

        updateSummary();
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

        String search = searchField.getText()
                .toLowerCase().trim();

        String category = categoryFilter.getValue();
        String status = statusFilter.getValue();

        filteredPlants.setPredicate(plant -> {

            boolean matchesSearch =
                plant.getName().toLowerCase().contains(search)
                || plant.getId().toLowerCase().contains(search);

            boolean matchesCategory =
                category.equals("All Categories")
                || plant.getCategory().equals(category);

            boolean matchesStatus =
                status.equals("All Statuses")
                || plant.getStatus().equals(status);

            return matchesSearch
                    && matchesCategory
                    && matchesStatus;
        });
    }

    // ==============================
    // UPDATE SUMMARY
    // ==============================

    private void updateSummary() {

        int totalStock = 0;
        int lowStock = 0;
        int outOfStock = 0;

        for (Plant plant : plants) {

            totalStock += plant.getQuantity();

            if (plant.getStatus().equals("Low Stock")) {

                lowStock++;

            } else if (plant.getStatus().equals("Out of Stock")) {

                outOfStock++;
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

        categoryBox.getItems().addAll(
            "Flower",
            "Fruit",
            "Tree",
            "Medicinal",
            "Indoor",
            "Other"
        );

        categoryBox.setPromptText("Select category");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Enter quantity");

        TextField priceField = new TextField();
        priceField.setPromptText("Enter price");

        if (existingPlant != null) {

            nameField.setText(existingPlant.getName());
            categoryBox.setValue(existingPlant.getCategory());

            quantityField.setText(
                String.valueOf(existingPlant.getQuantity())
            );

            priceField.setText(
                String.valueOf(existingPlant.getPrice())
            );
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
                            || category == null
                            || quantity < 0
                            || price < 0) {

                        throw new IllegalArgumentException();
                    }

                    String id = existingPlant == null
                            ? String.format("P%03d", nextId++)
                            : existingPlant.getId();

                    return new Plant(
                        id,
                        name,
                        category,
                        quantity,
                        price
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

            if (existingPlant == null) {

                plants.add(plant);

            } else {

                existingPlant.setName(plant.getName());
                existingPlant.setCategory(plant.getCategory());
                existingPlant.setQuantity(plant.getQuantity());
                existingPlant.setPrice(plant.getPrice());

                inventoryTable.refresh();
            }

            updateSummary();
            applyFilters();
        });
    }

    // ==============================
    // UPDATE STOCK
    // ==============================

    private void updateStock(Plant plant) {

        TextInputDialog dialog = new TextInputDialog(
            String.valueOf(plant.getQuantity())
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

                plant.setQuantity(quantity);

                inventoryTable.refresh();
                updateSummary();
                applyFilters();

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

            plants.remove(plant);

            updateSummary();
            applyFilters();
        }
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

        private String id;
        private String name;
        private String category;
        private int quantity;
        private double price;

        public Plant(
                String id,
                String name,
                String category,
                int quantity,
                double price) {

            this.id = id;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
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

        public int getQuantity() {
            return quantity;
        }

        public double getPrice() {
            return price;
        }

        public String getStatus() {

            if (quantity == 0) {
                return "Out of Stock";
            }

            if (quantity <= 20) {
                return "Low Stock";
            }

            return "Available";
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }
}
