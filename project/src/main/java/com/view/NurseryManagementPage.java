package com.view;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;

public class NurseryManagementPage extends Application {

    // ================= COLORS =================

    private final String GREEN = "#08784F";
    private final String DARK_GREEN = "#06452F";
    private final String BACKGROUND = "#F5FAF1";
    private final String LIGHT_GREEN = "#E6F5E3";
    private final String TEXT_COLOR = "#52665A";
    private final String BORDER = "#D7E9D5";

    private final String ORANGE = "#E69A36";
    private final String RED = "#D9534F";
    private final String BLUE = "#2876C7";

    // ================= DATA =================

    private final ObservableList<Nursery> nurseryList =
            FXCollections.observableArrayList();

    private final ObservableList<Product> productList =
            FXCollections.observableArrayList();

    private FilteredList<Nursery> filteredNurseries;
    private FilteredList<Product> filteredProducts;

    // ================= UI COMPONENTS =================

    private Label totalNurseriesValue;
    private Label activeNurseriesValue;
    private Label pendingValue;
    private Label approvedValue;
    private Label rejectedValue;

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> locationFilter;

    private TableView<Nursery> nurseryTable;
    private TableView<Product> productTable;

    // ================= PAGE CONTENT =================

    public ScrollPane getPageContent() {
        System.out.println("NURSERY MANAGEMENT PAGE LOADED");

        loadDummyData();
        


        VBox mainContent = new VBox(22);
        mainContent.setPadding(new Insets(25, 30, 30, 30));
        KrushiNextTheme.applyDashboardBackground(mainContent);
        mainContent.getChildren().addAll(
                createPageHeading(),
                createOverviewCards(),
                createNurserySection(),
                createProductSection()
        );

        ScrollPane scrollPane = new ScrollPane(mainContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        KrushiNextTheme.applyScrollPane(scrollPane);

        return scrollPane;
    }

    // ================= PAGE HEADING =================
     
private VBox createPageHeading() {

    Label title = new Label("Nursery Management 🌱");
    title.setFont(Font.font("Arial", FontWeight.BOLD, 29));
    title.setTextFill(Color.web("#245C40"));

    Label subtitle = new Label(
            "Manage nursery owners, registrations and nursery products."
    );

    subtitle.setFont(Font.font("Arial", 14));
    subtitle.setTextFill(Color.web("#52665A"));

    VBox heading = new VBox(7, title, subtitle);
    heading.setPadding(new Insets(5, 0, 8, 0));

    return heading;
}

    
    // ================= OVERVIEW CARDS =================

    private HBox createOverviewCards() {

        totalNurseriesValue = new Label("0");
        activeNurseriesValue = new Label("0");
        pendingValue = new Label("0");
        approvedValue = new Label("0");
        rejectedValue = new Label("0");

        HBox cards = new HBox(15);

        cards.getChildren().addAll(
                createStatCard("Total Nurseries", "🏡",
                        totalNurseriesValue, GREEN),

                createStatCard("Active Nurseries", "🌿",
                        activeNurseriesValue, BLUE),

                createStatCard("Pending Approvals", "⏳",
                        pendingValue, ORANGE),

                createStatCard("Approved", "✔",
                        approvedValue, GREEN),

                createStatCard("Rejected", "✖",
                        rejectedValue, RED)
        );

        for (var node : cards.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        updateOverviewCards();

        return cards;
    }

private VBox createStatCard(
        String title,
        String icon,
        Label value,
        String accentColor
) {

    Label iconLabel = new Label(icon);
    iconLabel.setFont(Font.font(24));

    value.setFont(Font.font("Arial", FontWeight.BOLD, 27));
    value.setTextFill(Color.web("#245C40"));

    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font("Arial", 13));
    titleLabel.setTextFill(Color.web("#52665A"));

    VBox card = new VBox(9, iconLabel, value, titleLabel);

    card.setPadding(new Insets(18));
    card.setMinHeight(130);
    card.setAlignment(Pos.CENTER_LEFT);

    card.setStyle(
            "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #DCE9D8;" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1;" +
            "-fx-border-left-color: " + accentColor + ";" +
            "-fx-border-left-width: 4;"
    );

    return card;
}


    

    private void updateOverviewCards() {

        if (totalNurseriesValue == null) return;

        int total = nurseryList.size();

        long active = nurseryList.stream()
                .filter(n -> n.getStatus().equals("Active"))
                .count();

        long pending = nurseryList.stream()
                .filter(n -> n.getStatus().equals("Pending"))
                .count();

        long approved = nurseryList.stream()
                .filter(n -> n.getStatus().equals("Approved"))
                .count();

        long rejected = nurseryList.stream()
                .filter(n -> n.getStatus().equals("Rejected"))
                .count();

        totalNurseriesValue.setText(String.valueOf(total));
        activeNurseriesValue.setText(String.valueOf(active));
        pendingValue.setText(String.valueOf(pending));
        approvedValue.setText(String.valueOf(approved));
        rejectedValue.setText(String.valueOf(rejected));
    }

    // ================= NURSERY SECTION =================

    private VBox createNurserySection() {

        Label heading = new Label("Nursery Records");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        heading.setTextFill(Color.web("#245C40"));
        Label description = new Label(
                "View and manage all registered nurseries."
        );
        description.setTextFill(Color.web(TEXT_COLOR));

        VBox headingBox = new VBox(5, heading, description);

        HBox filters = createNurseryFilters();

        createNurseryTable();

        VBox section = new VBox(18,
                headingBox,
                filters,
                nurseryTable
        );
        section.setPadding(new Insets(24));

section.setStyle(
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 16;" +
        "-fx-border-color: #DCE9D8;" +
        "-fx-border-radius: 16;" +
        "-fx-border-width: 1;"
);

        

        return section;
    }

    // ================= NURSERY FILTERS =================

    private HBox createNurseryFilters() {

        searchField = new TextField();
        searchField.setPromptText("Search nursery or owner...");
        searchField.setPrefWidth(240);
        searchField.setStyle(inputStyle());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
                "All Status",
                "Active",
                "Inactive",
                "Pending",
                "Approved",
                "Rejected",
                "Blocked"
        );
        statusFilter.setValue("All Status");

        locationFilter = new ComboBox<>();
        locationFilter.getItems().addAll(
                "All Locations",
                "Pune",
                "Nashik",
                "Satara",
                "Kolhapur",
                "Sangli"
        );
        locationFilter.setValue("All Locations");
        statusFilter.setStyle(inputStyle());
locationFilter.setStyle(inputStyle());

        Button resetButton = new Button("Reset Filters");
        resetButton.setStyle(
        "-fx-background-color: #DCE9D8;" +
        "-fx-text-fill: #245C40;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 9 15;" +
        "-fx-background-radius: 8;" +
        "-fx-cursor: hand;"
);
        

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> applyNurseryFilters()
        );

        statusFilter.setOnAction(e -> applyNurseryFilters());
        locationFilter.setOnAction(e -> applyNurseryFilters());

        resetButton.setOnAction(e -> {
            searchField.clear();
            statusFilter.setValue("All Status");
            locationFilter.setValue("All Locations");
            applyNurseryFilters();
        });

        HBox filters = new HBox(12,
                searchField,
                statusFilter,
                locationFilter,
                resetButton
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        return filters;
    }

    private void applyNurseryFilters() {

        if (filteredNurseries == null) return;

        String search = searchField.getText().toLowerCase().trim();
        String status = statusFilter.getValue();
        String location = locationFilter.getValue();

        filteredNurseries.setPredicate(nursery -> {

            boolean matchesSearch =
                    nursery.getNurseryName().toLowerCase().contains(search)
                    || nursery.getOwnerName().toLowerCase().contains(search);

            boolean matchesStatus =
                    status.equals("All Status")
                    || nursery.getStatus().equals(status);

            boolean matchesLocation =
                    location.equals("All Locations")
                    || nursery.getLocation().equalsIgnoreCase(location);

            return matchesSearch && matchesStatus && matchesLocation;
        });
    }

    // ================= NURSERY TABLE =================

    private void createNurseryTable() {

        filteredNurseries = new FilteredList<>(nurseryList, p -> true);

        nurseryTable = new TableView<>();
        nurseryTable.setItems(filteredNurseries);
        nurseryTable.setStyle(
        "-fx-background-color: #FFFFFF;" +
        "-fx-control-inner-background: #F3F5EF;" +
        "-fx-control-inner-background-alt: #DCE9D8;" +
        "-fx-table-cell-border-color: #DCE9D8;" +
        "-fx-selection-bar: #367B50;" +
        "-fx-selection-bar-non-focused: #DCE9D8;" +
        "-fx-table-header-border-color: #245C40;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #DCE9D8;" +
        "-fx-border-radius: 12;"
);

nurseryTable.setFixedCellSize(45);


        nurseryTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        nurseryTable.setPrefHeight(340);
        nurseryTable.setMinHeight(300);

        TableColumn<Nursery, String> idCol =
                new TableColumn<>("Nursery ID");
        idCol.setCellValueFactory(data ->
                data.getValue().idProperty());

        TableColumn<Nursery, String> nameCol =
                new TableColumn<>("Nursery Name");
        nameCol.setCellValueFactory(data ->
                data.getValue().nurseryNameProperty());

        TableColumn<Nursery, String> ownerCol =
                new TableColumn<>("Owner Name");
        ownerCol.setCellValueFactory(data ->
                data.getValue().ownerNameProperty());

        TableColumn<Nursery, String> mobileCol =
                new TableColumn<>("Mobile Number");
        mobileCol.setCellValueFactory(data ->
                data.getValue().mobileProperty());

        TableColumn<Nursery, String> locationCol =
                new TableColumn<>("Location");
        locationCol.setCellValueFactory(data ->
                data.getValue().locationProperty());

        TableColumn<Nursery, String> productsCol =
                new TableColumn<>("Products");
        productsCol.setCellValueFactory(data ->
                data.getValue().totalProductsProperty());

        TableColumn<Nursery, String> dateCol =
                new TableColumn<>("Registration Date");
        dateCol.setCellValueFactory(data ->
                data.getValue().registrationDateProperty());

        TableColumn<Nursery, String> statusCol =
                new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                data.getValue().statusProperty());

        statusCol.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);

                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(status);
                    badge.setPadding(new Insets(5, 10, 5, 10));
                    String bgColor;
String textColor;

switch (status) {
    case "Approved", "Active" -> {
        bgColor = "#DCE9D8";
        textColor = "#245C40";
    }
    case "Pending" -> {
        bgColor = "#FFF0D6";
        textColor = "#A66A12";
    }
    case "Rejected", "Blocked" -> {
        bgColor = "#FCE2E2";
        textColor = "#C0392B";
    }
    default -> {
        bgColor = "#E8EEF5";
        textColor = "#52665A";
    }
}

badge.setStyle(
        "-fx-background-color: " + bgColor + ";" +
        "-fx-text-fill: " + textColor + ";" +
        "-fx-background-radius: 12;" +
        "-fx-font-size: 12px;" +
        "-fx-font-weight: bold;"
);

                   

                    setGraphic(badge);
                }
            }
        });

        TableColumn<Nursery, Void> actionCol =
                new TableColumn<>("Actions");

        actionCol.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = smallButton("View", BLUE);
            private final Button editButton = smallButton("Edit", GREEN);

            private final HBox box = new HBox(6,
                    viewButton, editButton);

            {
                box.setAlignment(Pos.CENTER);

                viewButton.setOnAction(e -> {
                    Nursery nursery = getTableView()
                            .getItems().get(getIndex());
                    showNurseryDetails(nursery);
                });

                editButton.setOnAction(e -> {
                    Nursery nursery = getTableView()
                            .getItems().get(getIndex());
                    editNursery(nursery);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        nurseryTable.getColumns().addAll(
                idCol, nameCol, ownerCol, mobileCol,
                locationCol, productsCol, dateCol,
                statusCol, actionCol
        );
        javafx.application.Platform.runLater(() -> {

    for (javafx.scene.Node header :
            nurseryTable.lookupAll(".column-header-background")) {

        header.setStyle(
                "-fx-background-color: #245C40;"
        );
    }

    for (javafx.scene.Node header :
            nurseryTable.lookupAll(".column-header")) {

        header.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent #367B50 #367B50 transparent;"
        );
    }

    for (javafx.scene.Node node :
            nurseryTable.lookupAll(".column-header .label")) {

        if (node instanceof Label) {
            ((Label) node).setTextFill(Color.WHITE);
            ((Label) node).setFont(
                    Font.font("Arial", FontWeight.BOLD, 14)
            );
        }
    }
});


        nurseryTable.setPlaceholder(
                new Label("No nursery records found.")
        );
    }

    // ================= NURSERY DETAILS =================

    private void showNurseryDetails(Nursery nursery) {

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Nursery Details");
        dialog.setHeaderText(nursery.getNurseryName());

        VBox content = new VBox(12);

        content.getChildren().addAll(
                detailLabel("Nursery ID", nursery.getId()),
                detailLabel("Nursery Name", nursery.getNurseryName()),
                detailLabel("Owner Name", nursery.getOwnerName()),
                detailLabel("Mobile Number", nursery.getMobile()),
                detailLabel("Email", nursery.getEmail()),
                detailLabel("Address", nursery.getAddress()),
                detailLabel("Location", nursery.getLocation()),
                detailLabel("Description", nursery.getDescription()),
                detailLabel("Registration Date",
                        nursery.getRegistrationDate()),
                detailLabel("Total Products",
                        nursery.getTotalProducts()),
                detailLabel("Stock", nursery.getStock()),
                detailLabel("Total Orders", nursery.getTotalOrders()),
                detailLabel("Customer Rating", nursery.getRating()),
                detailLabel("Status", nursery.getStatus())
        );

        content.setPadding(new Insets(15));
        content.setPrefWidth(420);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(480);

        dialog.getDialogPane().setContent(scroll);
        dialog.getDialogPane().setStyle(
        "-fx-background-color: #F3F5EF;"
);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    private Label detailLabel(String title, String value) {

    Label label = new Label(title + " : " + value);

    label.setWrapText(true);
    label.setMaxWidth(Double.MAX_VALUE);
    label.setFont(Font.font("Arial", 14));
    label.setTextFill(Color.web("#52665A"));

    label.setPadding(new Insets(12));

    label.setStyle(
            "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: #DCE9D8;" +
            "-fx-border-radius: 9;"
    );

    return label;
}

    // ================= EDIT NURSERY =================

    private void editNursery(Nursery nursery) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Nursery");
        dialog.setHeaderText("Update Nursery Information");

        TextField nameField = new TextField(nursery.getNurseryName());
        TextField ownerField = new TextField(nursery.getOwnerName());
        TextField mobileField = new TextField(nursery.getMobile());
        TextField emailField = new TextField(nursery.getEmail());
        TextField locationField = new TextField(nursery.getLocation());
        TextField addressField = new TextField(nursery.getAddress());

        TextArea descriptionField =
                new TextArea(nursery.getDescription());

        descriptionField.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.addRow(0, new Label("Nursery Name"), nameField);
        grid.addRow(1, new Label("Owner Name"), ownerField);
        grid.addRow(2, new Label("Mobile Number"), mobileField);
        grid.addRow(3, new Label("Email"), emailField);
        grid.addRow(4, new Label("Location"), locationField);
        grid.addRow(5, new Label("Address"), addressField);
        grid.addRow(6, new Label("Description"), descriptionField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setStyle(
        "-fx-background-color: #F3F5EF;"
);

String fieldStyle =
        "-fx-background-color: #FFFFFF;" +
        "-fx-border-color: #DCE9D8;" +
        "-fx-border-radius: 8;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 9;" +
        "-fx-text-fill: #245C40;";

nameField.setStyle(fieldStyle);
ownerField.setStyle(fieldStyle);
mobileField.setStyle(fieldStyle);
emailField.setStyle(fieldStyle);
locationField.setStyle(fieldStyle);
addressField.setStyle(fieldStyle);
descriptionField.setStyle(fieldStyle);

for (javafx.scene.Node node : grid.getChildren()) {
    if (node instanceof Label) {
        ((Label) node).setTextFill(Color.web("#245C40"));
        ((Label) node).setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );
    }
}

        ButtonType saveButton =
                new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );
        Button save = (Button) dialog.getDialogPane()
        .lookupButton(saveButton);

Button cancel = (Button) dialog.getDialogPane()
        .lookupButton(ButtonType.CANCEL);

save.setStyle(
        "-fx-background-color: #245C40;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 8 16;" +
        "-fx-cursor: hand;"
);

cancel.setStyle(
        "-fx-background-color: #DCE9D8;" +
        "-fx-text-fill: #245C40;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 8 16;" +
        "-fx-cursor: hand;"
);

        dialog.setResultConverter(button -> button);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            if (nameField.getText().isBlank()
                    || ownerField.getText().isBlank()
                    || mobileField.getText().isBlank()) {

                showAlert("Missing Details",
                        "Please enter the required nursery details.");
                return;
            }

            nursery.setNurseryName(nameField.getText());
            nursery.setOwnerName(ownerField.getText());
            nursery.setMobile(mobileField.getText());
            nursery.setEmail(emailField.getText());
            nursery.setLocation(locationField.getText());
            nursery.setAddress(addressField.getText());
            nursery.setDescription(descriptionField.getText());

            nurseryTable.refresh();
            showAlert("Success", "Nursery details updated successfully.");
        }
    }

    // ================= PRODUCT SECTION =================

    private VBox createProductSection() {

        Label heading = new Label("Product Management");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        heading.setTextFill(Color.web("#245C40"));

        Label description = new Label(
                "Monitor nursery products, stock and product approvals."
        );
        description.setTextFill(Color.web(TEXT_COLOR));

        createProductTable();

        VBox section = new VBox(15,
                heading,
                description,
                productTable
        );
        section.setPadding(new Insets(24));

section.setStyle(
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 16;" +
        "-fx-border-color: #DCE9D8;" +
        "-fx-border-radius: 16;" +
        "-fx-border-width: 1;"
);

        

        return section;
    }

    // ================= PRODUCT TABLE =================

    private void createProductTable() {

        filteredProducts = new FilteredList<>(productList, p -> true);

        productTable = new TableView<>();
        productTable.setItems(filteredProducts);
        productTable.setStyle(
        "-fx-background-color: #FFFFFF;" +
        "-fx-control-inner-background: #F3F5EF;" +
        "-fx-control-inner-background-alt: #DCE9D8;" +
        "-fx-table-cell-border-color: #DCE9D8;" +
        "-fx-selection-bar: #367B50;" +
        "-fx-selection-bar-non-focused: #DCE9D8;" +
        "-fx-table-header-border-color: #245C40;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #DCE9D8;" +
        "-fx-border-radius: 12;"
);

productTable.setFixedCellSize(45);

        productTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        productTable.setPrefHeight(330);
        productTable.setMinHeight(280);

        TableColumn<Product, String> idCol =
                new TableColumn<>("Product ID");
        idCol.setCellValueFactory(data ->
                data.getValue().idProperty());

        TableColumn<Product, String> nameCol =
                new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(data ->
                data.getValue().nameProperty());

        TableColumn<Product, String> nurseryCol =
                new TableColumn<>("Nursery Name");
        nurseryCol.setCellValueFactory(data ->
                data.getValue().nurseryNameProperty());

        TableColumn<Product, String> categoryCol =
                new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data ->
                data.getValue().categoryProperty());

        TableColumn<Product, String> priceCol =
                new TableColumn<>("Price");
        priceCol.setCellValueFactory(data ->
                data.getValue().priceProperty());

        TableColumn<Product, String> stockCol =
                new TableColumn<>("Stock");
        stockCol.setCellValueFactory(data ->
                data.getValue().stockProperty());

        TableColumn<Product, String> statusCol =
                new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                data.getValue().statusProperty());
                statusCol.setCellFactory(column -> new TableCell<>() {

    @Override
    protected void updateItem(String status, boolean empty) {
        super.updateItem(status, empty);

        if (empty || status == null) {
            setGraphic(null);
        } else {

            Label badge = new Label(status);
            badge.setPadding(new Insets(5, 10, 5, 10));

            String bgColor;
            String textColor;

            switch (status) {
                case "Available" -> {
                    bgColor = "#DCE9D8";
                    textColor = "#245C40";
                }
                case "Pending" -> {
                    bgColor = "#FFF0D6";
                    textColor = "#A66A12";
                }
                case "Rejected" -> {
                    bgColor = "#FCE2E2";
                    textColor = "#C0392B";
                }
                case "Out of Stock" -> {
                    bgColor = "#E8EEF5";
                    textColor = "#52665A";
                }
                default -> {
                    bgColor = "#DCE9D8";
                    textColor = "#245C40";
                }
            }

            badge.setStyle(
                    "-fx-background-color: " + bgColor + ";" +
                    "-fx-text-fill: " + textColor + ";" +
                    "-fx-background-radius: 12;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;"
            );

            setGraphic(badge);
        }
    }
});
                

        TableColumn<Product, String> dateCol =
                new TableColumn<>("Listed Date");
        dateCol.setCellValueFactory(data ->
                data.getValue().listedDateProperty());

        TableColumn<Product, Void> actionCol =
                new TableColumn<>("Actions");

        actionCol.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = smallButton("View", BLUE);
            private final Button approveButton = smallButton("Approve", GREEN);
            private final Button rejectButton = smallButton("Reject", RED);

            private final HBox box = new HBox(5,
                    viewButton, approveButton, rejectButton);

            {
                box.setAlignment(Pos.CENTER);

                viewButton.setOnAction(e -> {
                    Product product = getTableView()
                            .getItems().get(getIndex());
                    showProductDetails(product);
                });

                approveButton.setOnAction(e -> {
                    Product product = getTableView()
                            .getItems().get(getIndex());

                    product.setStatus("Available");
                    productTable.refresh();

                    showAlert("Product Approved",
                            product.getName() + " has been approved.");
                });

                rejectButton.setOnAction(e -> {
                    Product product = getTableView()
                            .getItems().get(getIndex());

                    product.setStatus("Rejected");
                    productTable.refresh();

                    showAlert("Product Rejected",
                            product.getName() + " has been rejected.");
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        productTable.getColumns().addAll(
                idCol, nameCol, nurseryCol, categoryCol,
                priceCol, stockCol, statusCol, dateCol, actionCol
        );
        javafx.application.Platform.runLater(() -> {

    for (javafx.scene.Node header :
            productTable.lookupAll(".column-header-background")) {

        header.setStyle(
                "-fx-background-color: #245C40;"
        );
    }

    for (javafx.scene.Node header :
            productTable.lookupAll(".column-header")) {

        header.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent #367B50 #367B50 transparent;"
        );
    }

    for (javafx.scene.Node node :
            productTable.lookupAll(".column-header .label")) {

        if (node instanceof Label) {
            ((Label) node).setTextFill(Color.WHITE);
            ((Label) node).setFont(
                    Font.font("Arial", FontWeight.BOLD, 14)
            );
        }
    }
});


        productTable.setPlaceholder(
                new Label("No products available.")
        );
    }

    // ================= PRODUCT DETAILS =================

    private void showProductDetails(Product product) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Product Details");
        alert.setHeaderText(product.getName());
        alert.getDialogPane().lookup(".header-panel .label")
        .setStyle(
                "-fx-text-fill: #245C40;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 17px;"
        );

        alert.setContentText(
                "Product ID : " + product.getId() +
                "\nNursery : " + product.getNurseryName() +
                "\nCategory : " + product.getCategory() +
                "\nPrice : " + product.getPrice() +
                "\nStock : " + product.getStock() +
                "\nStatus : " + product.getStatus() +
                "\nListed Date : " + product.getListedDate() +
                "\n\nNote: Product price is managed by the Nursery Owner."
        );
        alert.getDialogPane().setStyle(
        "-fx-background-color: #F3F5EF;"
);

alert.getDialogPane().lookup(".content.label")
        .setStyle(
                "-fx-text-fill: #52665A;" +
                "-fx-font-size: 14px;"
        );

alert.getDialogPane().lookup(".header-panel")
        .setStyle(
                "-fx-background-color: #DCE9D8;"
        );


        alert.showAndWait();
    }

    // ================= COMMON BUTTON =================
private Button smallButton(String text, String color) {

    Button button = new Button(text);

    button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 7 10;" +
            "-fx-cursor: hand;"
    );

    return button;
}
    
    private String inputStyle() {

        return "-fx-background-color: white;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 9;";
    }

    // ================= ALERT =================

    private void showAlert(String title, String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);

    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);

    alert.getDialogPane().setStyle(
            "-fx-background-color: #F3F5EF;"
    );

    alert.showAndWait();
}

    private boolean confirmAction(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle(
        "-fx-background-color: #F3F5EF;"
);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent()
                && result.get() == ButtonType.OK;
    }

    // ================= DUMMY DATA =================

    private void loadDummyData() {

        if (!nurseryList.isEmpty()) return;

        nurseryList.addAll(

                new Nursery(
                        "NUR001", "Green Valley Nursery",
                        "Rahul Patil", "9876543210",
                        "Pune", "12", "15 Dec 2026",
                        "Approved", "rahul@gmail.com",
                        "Katraj, Pune",
                        "A nursery providing quality plants and seeds.",
                        "450", "125", "4.5/5"
                ),

                new Nursery(
                        "NUR002", "Nature Fresh Nursery",
                        "Sneha Jadhav", "9876543211",
                        "Nashik", "8", "16 Dec 2026",
                        "Pending", "sneha@gmail.com",
                        "Nashik, Maharashtra",
                        "Organic plants and gardening products.",
                        "220", "60", "4.2/5"
                ),

                new Nursery(
                        "NUR003", "Shree Sai Nursery",
                        "Ajay Shinde", "9876543212",
                        "Satara", "15", "10 Dec 2026",
                        "Active", "ajay@gmail.com",
                        "Satara, Maharashtra",
                        "Fruit plants and agricultural supplies.",
                        "600", "180", "4.7/5"
                ),

                new Nursery(
                        "NUR004", "Green Earth Nursery",
                        "Priya More", "9876543213",
                        "Kolhapur", "6", "12 Dec 2026",
                        "Rejected", "priya@gmail.com",
                        "Kolhapur, Maharashtra",
                        "Plant and seed nursery.",
                        "100", "20", "3.8/5"
                ),

                new Nursery(
                        "NUR005", "Farm Fresh Plants",
                        "Amit Pawar", "9876543214",
                        "Sangli", "10", "17 Dec 2026",
                        "Blocked", "amit@gmail.com",
                        "Sangli, Maharashtra",
                        "Agriculture and garden plants.",
                        "300", "90", "4.1/5"
                )
        );

        productList.addAll(

                new Product(
                        "PRD001", "Mango Plant",
                        "Green Valley Nursery", "Plants",
                        "₹250", "50", "Available", "15 Dec 2026"
                ),

                new Product(
                        "PRD002", "Tomato Seeds",
                        "Nature Fresh Nursery", "Seeds",
                        "₹80", "100", "Pending", "16 Dec 2026"
                ),

                new Product(
                        "PRD003", "Organic Fertilizer",
                        "Shree Sai Nursery", "Fertilizers",
                        "₹350", "25", "Available", "10 Dec 2026"
                ),

                new Product(
                        "PRD004", "Rose Plant",
                        "Green Earth Nursery", "Plants",
                        "₹120", "0", "Out of Stock", "12 Dec 2026"
                ),

                new Product(
                        "PRD005", "Wheat Seeds",
                        "Farm Fresh Plants", "Seeds",
                        "₹150", "75", "Pending", "17 Dec 2026"
                )
        );
    }

    // ================= NURSERY MODEL =================

    public static class Nursery {

        private final StringProperty id;
        private final StringProperty nurseryName;
        private final StringProperty ownerName;
        private final StringProperty mobile;
        private final StringProperty location;
        private final StringProperty totalProducts;
        private final StringProperty registrationDate;
        private final StringProperty status;

        private final StringProperty email;
        private final StringProperty address;
        private final StringProperty description;
        private final StringProperty stock;
        private final StringProperty totalOrders;
        private final StringProperty rating;

        public Nursery(
                String id,
                String nurseryName,
                String ownerName,
                String mobile,
                String location,
                String totalProducts,
                String registrationDate,
                String status,
                String email,
                String address,
                String description,
                String stock,
                String totalOrders,
                String rating
        ) {

            this.id = new SimpleStringProperty(id);
            this.nurseryName = new SimpleStringProperty(nurseryName);
            this.ownerName = new SimpleStringProperty(ownerName);
            this.mobile = new SimpleStringProperty(mobile);
            this.location = new SimpleStringProperty(location);
            this.totalProducts = new SimpleStringProperty(totalProducts);
            this.registrationDate = new SimpleStringProperty(registrationDate);
            this.status = new SimpleStringProperty(status);

            this.email = new SimpleStringProperty(email);
            this.address = new SimpleStringProperty(address);
            this.description = new SimpleStringProperty(description);
            this.stock = new SimpleStringProperty(stock);
            this.totalOrders = new SimpleStringProperty(totalOrders);
            this.rating = new SimpleStringProperty(rating);
        }

        public String getId() { return id.get(); }
        public String getNurseryName() { return nurseryName.get(); }
        public String getOwnerName() { return ownerName.get(); }
        public String getMobile() { return mobile.get(); }
        public String getLocation() { return location.get(); }
        public String getTotalProducts() { return totalProducts.get(); }
        public String getRegistrationDate() { return registrationDate.get(); }
        public String getStatus() { return status.get(); }
        public String getEmail() { return email.get(); }
        public String getAddress() { return address.get(); }
        public String getDescription() { return description.get(); }
        public String getStock() { return stock.get(); }
        public String getTotalOrders() { return totalOrders.get(); }
        public String getRating() { return rating.get(); }

        public void setNurseryName(String value) { nurseryName.set(value); }
        public void setOwnerName(String value) { ownerName.set(value); }
        public void setMobile(String value) { mobile.set(value); }
        public void setLocation(String value) { location.set(value); }
        public void setEmail(String value) { email.set(value); }
        public void setAddress(String value) { address.set(value); }
        public void setDescription(String value) { description.set(value); }
        public void setStatus(String value) { status.set(value); }

        public StringProperty idProperty() { return id; }
        public StringProperty nurseryNameProperty() { return nurseryName; }
        public StringProperty ownerNameProperty() { return ownerName; }
        public StringProperty mobileProperty() { return mobile; }
        public StringProperty locationProperty() { return location; }
        public StringProperty totalProductsProperty() { return totalProducts; }
        public StringProperty registrationDateProperty() { return registrationDate; }
        public StringProperty statusProperty() { return status; }
    }

    // ================= PRODUCT MODEL =================

    public static class Product {

        private final StringProperty id;
        private final StringProperty name;
        private final StringProperty nurseryName;
        private final StringProperty category;
        private final StringProperty price;
        private final StringProperty stock;
        private final StringProperty status;
        private final StringProperty listedDate;

        public Product(
                String id,
                String name,
                String nurseryName,
                String category,
                String price,
                String stock,
                String status,
                String listedDate
        ) {

            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.nurseryName = new SimpleStringProperty(nurseryName);
            this.category = new SimpleStringProperty(category);
            this.price = new SimpleStringProperty(price);
            this.stock = new SimpleStringProperty(stock);
            this.status = new SimpleStringProperty(status);
            this.listedDate = new SimpleStringProperty(listedDate);
        }

        public String getId() { return id.get(); }
        public String getName() { return name.get(); }
        public String getNurseryName() { return nurseryName.get(); }
        public String getCategory() { return category.get(); }
        public String getPrice() { return price.get(); }
        public String getStock() { return stock.get(); }
        public String getStatus() { return status.get(); }
        public String getListedDate() { return listedDate.get(); }

        public void setStatus(String value) { status.set(value); }

        public StringProperty idProperty() { return id; }
        public StringProperty nameProperty() { return name; }
        public StringProperty nurseryNameProperty() { return nurseryName; }
        public StringProperty categoryProperty() { return category; }
        public StringProperty priceProperty() { return price; }
        public StringProperty stockProperty() { return stock; }
        public StringProperty statusProperty() { return status; }
        public StringProperty listedDateProperty() { return listedDate; }
    }

    // ================= STANDALONE TEST =================

    @Override
    public void start(Stage stage) {

        Scene scene = new Scene(getPageContent(), 700, 600);

        stage.setTitle("KrushiNext - Nursery Management");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(600);
        stage.show();
    }
    

}
