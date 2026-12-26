package com.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.Optional;


public class AdminNurseryManagement {

    // =====================================================
    // 1. COLOR THEME
    // =====================================================

    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String OLIVE_GREEN = "#64764B";
    private final String CREAM = KrushiNextTheme.BACKGROUND;
    private final String WHITE = "#FFFFFF";
    private final String LIGHT_GREEN = "#E8F2E5";
    private final String BORDER_COLOR = KrushiNextTheme.BORDER_GREEN;
    private final String BLUE = "#2876C7";
    private final String RED = "#D9534F";
    private final String ORANGE = "#E49B35";

    // =====================================================
    // 2. MAIN VARIABLES
    // =====================================================

    private final ObservableList<Nursery> nurseries =
            FXCollections.observableArrayList();

    private FilteredList<Nursery> filteredNurseries;

    private ScrollPane pageContent;
    private Runnable backAction;


    private Label totalLabel;
    private Label activeLabel;
    private Label pendingLabel;
    private Label approvedLabel;
    private Label rejectedLabel;

    private TextField searchField;

    private ComboBox<String> statusFilter;
    private ComboBox<String> locationFilter;

    private TableView<Nursery> nurseryTable;

    public void setBackAction(Runnable backAction) {
    this.backAction = backAction;
}

    // =====================================================
    // 3. CONSTRUCTOR
    // =====================================================

    public AdminNurseryManagement() {

        loadDummyData();

        filteredNurseries = new FilteredList<>(
                nurseries,
                nursery -> true
        );

        pageContent = createMainContent();
    }

    // =====================================================
    // 4. GET PAGE CONTENT
    // =====================================================

    public ScrollPane getPageContent() {

        return pageContent;
    }

    // =====================================================
    // 5. MAIN CONTENT
    // =====================================================

    private ScrollPane createMainContent() {

        VBox mainContainer = new VBox(22);

        mainContainer.setPadding(new Insets(16, 18, 18, 18));
        mainContainer.setFillWidth(true);
        mainContainer.setMinWidth(0);
        mainContainer.setStyle(KrushiNextTheme.SCROLL_CONTENT_STYLE);
        mainContainer.setBackground(Background.EMPTY);

        // Page Heading
        HBox heading = createPageHeading();

        // Overview Cards
        HBox overviewCards = createOverviewCards();

        // Nursery Details Section
        VBox nurserySection = createNurserySection();

        // Footer
        Label footer = new Label(
                "© 2026 AgroPlus. All Rights Reserved."
        );

        footer.setStyle(
                "-fx-text-fill: #64764B;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 15 0 5 0;"
        );

        mainContainer.getChildren().addAll(
                heading,
                overviewCards,
                nurserySection,
                footer
        );

        ScrollPane scrollPane = new ScrollPane(mainContainer);

        KrushiNextTheme.applyScrollPane(scrollPane);

        return scrollPane;
    }

    // =====================================================
    // 6. PAGE HEADING
    // =====================================================

    private HBox createPageHeading() {

        VBox titleBox = new VBox(6);

        Label title = new Label("Nursery Management");

        title.setStyle(KrushiNextTheme.PAGE_TITLE_STYLE);

        Label subtitle = new Label(
                "Manage, Monitor & Verify Nursery Owners"
        );

        KrushiNextTheme.applySubheading(subtitle);

        titleBox.getChildren().addAll(title, subtitle);
        Button backButton = new Button("← Back to Dashboard");

        KrushiNextTheme.applySecondaryButton(backButton);

        backButton.setOnAction(e -> {

                if (backAction != null) {
                        backAction.run();
                }

        });

        Button addButton = new Button("+ Add New Nursery");

        KrushiNextTheme.applyPrimaryButton(addButton);

        addButton.setOnAction(e -> showNurseryForm(null));

        Region spacer = new Region();
        HBox heading = new HBox(
        15,
        backButton,
        titleBox,
        spacer,
        addButton
);


        

        heading.setAlignment(Pos.CENTER_LEFT);

        return heading;
    }

    // =====================================================
    // 7. OVERVIEW CARDS
    // =====================================================

    private HBox createOverviewCards() {

        totalLabel = new Label("0");
        activeLabel = new Label("0");
        pendingLabel = new Label("0");
        approvedLabel = new Label("0");
        rejectedLabel = new Label("0");

        HBox cards = new HBox(15);

        cards.getChildren().addAll(

                createStatCard(
                        "Total Nurseries",
                        totalLabel,
                        "Registered Nurseries",
                        "🌱",
                        DARK_GREEN
                ),

                createStatCard(
                        "Active Nurseries",
                        activeLabel,
                        "Currently Active",
                        "●",
                        GREEN
                ),

                createStatCard(
                        "Pending Approval",
                        pendingLabel,
                        "Waiting for Review",
                        "◷",
                        ORANGE
                ),

                createStatCard(
                        "Approved Nurseries",
                        approvedLabel,
                        "Verified Nurseries",
                        "✓",
                        OLIVE_GREEN
                ),

                createStatCard(
                        "Rejected Nurseries",
                        rejectedLabel,
                        "Rejected Requests",
                        "✕",
                        RED
                )
        );

        updateCards();

        return cards;
    }

    // =====================================================
    // 8. SINGLE STAT CARD
    // =====================================================

    private VBox createStatCard(
            String title,
            Label valueLabel,
            String description,
            String icon,
            String color
    ) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(17));

        card.setPrefHeight(135);

        card.setMinWidth(150);

        card.setMaxWidth(Double.MAX_VALUE);

        card.setMinWidth(145);
        card.setPrefHeight(112);
        card.setMaxHeight(125);
        applyGlassHover(card);

        HBox top = new HBox();

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: " + DARK_GREEN + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label iconLabel = new Label(icon);

        iconLabel.setStyle(
                "-fx-text-fill: " + DARK_GREEN + ";" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        top.getChildren().addAll(
                titleLabel,
                spacer,
                iconLabel
        );

        valueLabel.setStyle(
                "-fx-text-fill: " + DARK_GREEN + ";" +
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;"
        );

        Label descriptionLabel = new Label(description);

        descriptionLabel.setStyle(
                "-fx-text-fill: " + KrushiNextTheme.MUTED_TEXT + ";" +
                "-fx-font-size: 11px;"
        );

        card.getChildren().addAll(
                top,
                valueLabel,
                descriptionLabel
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // =====================================================
    // 9. NURSERY MANAGEMENT SECTION
    // =====================================================

    private VBox createNurserySection() {

        VBox section = new VBox(18);

        section.setPadding(new Insets(22));

        applyGlassHover(section);

        // Section Heading
        Label sectionTitle = new Label(
                "Nursery Registration & Details"
        );

        KrushiNextTheme.applyHeading(sectionTitle);

        Label sectionSubtitle = new Label(
                "View and manage all registered nursery owners"
        );

        KrushiNextTheme.applyMutedText(sectionSubtitle);

        VBox headingBox = new VBox(5);

        headingBox.getChildren().addAll(
                sectionTitle,
                sectionSubtitle
        );

        // Search and Filters
        HBox filterBox = createFilterSection();

        // Table
        nurseryTable = createNurseryTable();

        VBox.setVgrow(nurseryTable, Priority.ALWAYS);

        section.getChildren().addAll(
                headingBox,
                filterBox,
                nurseryTable
        );

        return section;
    }

    // =====================================================
    // 10. SEARCH AND FILTER SECTION
    // =====================================================

    private HBox createFilterSection() {

        searchField = new TextField();

        searchField.setPromptText(
                "Search Nursery ID, Name or Owner..."
        );

        searchField.setPrefWidth(280);

        KrushiNextTheme.applyInput(searchField);

        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
                "All Status",
                "Active",
                "Pending",
                "Approved",
                "Rejected"
        );

        statusFilter.setValue("All Status");

        locationFilter = new ComboBox<>();

        locationFilter.getItems().addAll(
                "All Locations",
                "Pune",
                "Satara",
                "Nashik",
                "Kolhapur",
                "Sangli"
        );

        locationFilter.setValue("All Locations");

        styleComboBox(statusFilter);
        styleComboBox(locationFilter);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        statusFilter.setOnAction(e -> applyFilters());

        locationFilter.setOnAction(e -> applyFilters());

        HBox filters = new HBox(
                12,
                searchField,
                statusFilter,
                locationFilter
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        return filters;
    }

    // =====================================================
    // 11. COMBOBOX STYLE
    // =====================================================

    private void styleComboBox(ComboBox<String> comboBox) {

        comboBox.setPrefWidth(145);

        KrushiNextTheme.applyInput(comboBox);
    }

    // =====================================================
    // 12. NURSERY TABLE
    // =====================================================

    private TableView<Nursery> createNurseryTable() {

        TableView<Nursery> table = new TableView<>();

        table.setItems(filteredNurseries);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
                new Label("No nursery records found.")
        );

        table.setPrefHeight(430);

        table.setStyle(
                "-fx-background-color: rgba(193,235,190,0.52);" +
                "-fx-control-inner-background: rgba(241,251,239,0.62);" +
                "-fx-control-inner-background-alt: rgba(221,244,217,0.54);" +
                "-fx-table-cell-border-color: rgba(6,69,47,0.12);" +
                "-fx-selection-bar: " + KrushiNextTheme.FRESH_GREEN + ";" +
                "-fx-selection-bar-non-focused: " + KrushiNextTheme.MINT_GREEN + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: rgba(255,255,255,0.82);" +
                "-fx-border-radius: 14;" +
                "-fx-font-size: 12px;"
        );
        table.setFixedCellSize(44);

        // Nursery ID
        TableColumn<Nursery, String> idColumn =
                new TableColumn<>("Nursery ID");

        idColumn.setCellValueFactory(
                data -> data.getValue().idProperty()
        );

        idColumn.setMinWidth(85);

        // Nursery Name
        TableColumn<Nursery, String> nameColumn =
                new TableColumn<>("Nursery Name");

        nameColumn.setCellValueFactory(
                data -> data.getValue().nameProperty()
        );

        nameColumn.setMinWidth(130);

        // Owner Name
        TableColumn<Nursery, String> ownerColumn =
                new TableColumn<>("Owner Name");

        ownerColumn.setCellValueFactory(
                data -> data.getValue().ownerProperty()
        );

        ownerColumn.setMinWidth(120);

        // Mobile Number
        TableColumn<Nursery, String> mobileColumn =
                new TableColumn<>("Mobile Number");

        mobileColumn.setCellValueFactory(
                data -> data.getValue().mobileProperty()
        );

        mobileColumn.setMinWidth(115);

        mobileColumn.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {

                super.updateItem(item, empty);

                if (empty || item == null) {

                    setText(null);

                } else {

                    setText(item);

                    setStyle(
                            "-fx-text-fill: " + BLUE + ";" +
                            "-fx-font-weight: bold;"
                    );
                }
            }
        });

        // Location
        TableColumn<Nursery, String> locationColumn =
                new TableColumn<>("Location");

        locationColumn.setCellValueFactory(
                data -> data.getValue().locationProperty()
        );

        locationColumn.setMinWidth(90);

        // Total Plants
        TableColumn<Nursery, String> plantsColumn =
                new TableColumn<>("Total Plants");

        plantsColumn.setCellValueFactory(
                data -> data.getValue().plantsProperty()
        );

        plantsColumn.setMinWidth(85);

        // Status
        TableColumn<Nursery, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                data -> data.getValue().statusProperty()
        );

        statusColumn.setMinWidth(95);

        statusColumn.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(String status, boolean empty) {

                super.updateItem(status, empty);

                if (empty || status == null) {

                    setText(null);

                    setStyle("");

                } else {

                    setText(status);

                    String background;
                    String textColor;

                    switch (status) {

                        case "Approved":
                            background = "#E1F3E5";
                            textColor = "#21834A";
                            break;

                        case "Active":
                            background = "#DFF1E7";
                            textColor = "#176B45";
                            break;

                        case "Pending":
                            background = "#FFF1D6";
                            textColor = "#C58A20";
                            break;

                        case "Rejected":
                            background = "#FCE4E4";
                            textColor = "#D9534F";
                            break;

                        default:
                            background = "#EEEEEE";
                            textColor = "#555555";
                    }

                    setStyle(
                            "-fx-text-fill: " + textColor + ";" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-color: " + background + ";" +
                            "-fx-background-radius: 12;" +
                            "-fx-alignment: CENTER;"
                    );
                }
            }
        });

        // Actions
        TableColumn<Nursery, Void> actionColumn =
                new TableColumn<>("Actions");

        actionColumn.setMinWidth(160);

        actionColumn.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = new Button("View");

            private final Button editButton = new Button("Edit");

            private final Button moreButton = new Button("⋮");

            private final HBox actionBox = new HBox(
                    6,
                    viewButton,
                    editButton,
                    moreButton
            );

            {
                viewButton.setStyle(
                        "-fx-background-color: #E5F0FA;" +
                        "-fx-text-fill: " + BLUE + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 10px;" +
                        "-fx-cursor: hand;"
                );

                editButton.setStyle(
                        "-fx-background-color: #E5F2E3;" +
                        "-fx-text-fill: " + GREEN + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 10px;" +
                        "-fx-cursor: hand;"
                );

                moreButton.setStyle(
                        "-fx-background-color: #F0F0F0;" +
                        "-fx-text-fill: #444444;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
                );

                actionBox.setAlignment(Pos.CENTER);

                viewButton.setOnAction(e -> {

                    Nursery nursery = getTableView()
                            .getItems()
                            .get(getIndex());

                    showNurseryProfile(nursery);
                });

                editButton.setOnAction(e -> {

                    Nursery nursery = getTableView()
                            .getItems()
                            .get(getIndex());

                    showNurseryForm(nursery);
                });

                moreButton.setOnAction(e -> {

                    Nursery nursery = getTableView()
                            .getItems()
                            .get(getIndex());

                    showMoreActions(moreButton, nursery);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                if (empty) {

                    setGraphic(null);

                } else {

                    setGraphic(actionBox);
                }
            }
        });

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                ownerColumn,
                mobileColumn,
                locationColumn,
                plantsColumn,
                statusColumn,
                actionColumn
        );

        Runnable styleTableHeader = () -> javafx.application.Platform.runLater(() -> {
            for (Node header : table.lookupAll(".column-header-background")) {
                header.setStyle(
                        "-fx-background-color: linear-gradient(to right, " +
                        KrushiNextTheme.DARK_GREEN + ", " +
                        KrushiNextTheme.PRIMARY_GREEN + ");"
                );
            }

            for (Node header : table.lookupAll(".column-header")) {
                header.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent rgba(255,255,255,0.18) " +
                        "rgba(255,255,255,0.18) transparent;"
                );
            }

            for (Node label : table.lookupAll(".column-header .label")) {
                if (label instanceof Label) {
                    ((Label) label).setTextFill(Color.WHITE);
                    ((Label) label).setStyle("-fx-font-weight: bold;");
                }
            }

            for (Node node : table.lookupAll(".scroll-bar")) {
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

        return table;
    }

    private void applyGlassHover(Region panel) {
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

    // =====================================================
    // 13. APPLY SEARCH FILTERS
    // =====================================================

    private void applyFilters() {

        String search = searchField.getText()
                .toLowerCase()
                .trim();

        String status = statusFilter.getValue();

        String location = locationFilter.getValue();

        filteredNurseries.setPredicate(nursery -> {

            boolean matchesSearch =

                    nursery.getId().toLowerCase().contains(search)

                    || nursery.getName().toLowerCase().contains(search)

                    || nursery.getOwner().toLowerCase().contains(search)

                    || nursery.getMobile().contains(search);

            boolean matchesStatus =

                    status.equals("All Status")

                    || nursery.getStatus().equals(status);

            boolean matchesLocation =

                    location.equals("All Locations")

                    || nursery.getLocation().equals(location);

            return matchesSearch
                    && matchesStatus
                    && matchesLocation;
        });
    }

    // =====================================================
    // 14. UPDATE OVERVIEW CARDS
    // =====================================================

    private void updateCards() {

        int total = nurseries.size();

        int active = 0;

        int pending = 0;

        int approved = 0;

        int rejected = 0;

        for (Nursery nursery : nurseries) {

            switch (nursery.getStatus()) {

                case "Active":
                    active++;
                    break;

                case "Pending":
                    pending++;
                    break;

                case "Approved":
                    approved++;
                    break;

                case "Rejected":
                    rejected++;
                    break;
            }
        }

        totalLabel.setText(String.valueOf(total));

        activeLabel.setText(String.valueOf(active));

        pendingLabel.setText(String.valueOf(pending));

        approvedLabel.setText(String.valueOf(approved));

        rejectedLabel.setText(String.valueOf(rejected));
    }

    // =====================================================
    // 15. VIEW NURSERY PROFILE
    // =====================================================

    private void showNurseryProfile(Nursery nursery) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Nursery Profile");

        alert.setHeaderText(
                nursery.getName() + " - Nursery Details"
        );

        Label details = new Label(

                "Nursery ID: " + nursery.getId() +

                "\n\nNursery Name: " + nursery.getName() +

                "\n\nOwner Name: " + nursery.getOwner() +

                "\n\nMobile Number: " + nursery.getMobile() +

                "\n\nEmail: " + nursery.getEmail() +

                "\n\nLocation: " + nursery.getLocation() +

                "\n\nAddress: " + nursery.getAddress() +

                "\n\nTotal Plants: " + nursery.getPlants() +

                "\n\nRegistration Date: " + nursery.getDate() +

                "\n\nStatus: " + nursery.getStatus() +

                "\n\nDescription: " + nursery.getDescription() +

                "\n\nAdmin Remarks: " + nursery.getRemarks()
        );

        details.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + DARK_GREEN + ";" +
                "-fx-padding: 10;"
        );

        details.setWrapText(true);

        alert.getDialogPane().setContent(details);

        alert.getDialogPane().setPrefWidth(430);

        alert.showAndWait();
    }

    // =====================================================
    // 16. ADD / EDIT NURSERY FORM
    // =====================================================

    private void showNurseryForm(Nursery existingNursery) {

        boolean isEdit = existingNursery != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                isEdit ? "Edit Nursery" : "Add New Nursery"
        );

        dialog.setHeaderText(
                isEdit
                        ? "Update Nursery Information"
                        : "Enter New Nursery Information"
        );

        ButtonType saveButton = new ButtonType(
                isEdit ? "Update Nursery" : "Save Nursery",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();

        nameField.setPromptText("Enter Nursery Name");

        TextField ownerField = new TextField();

        ownerField.setPromptText("Enter Owner Name");

        TextField mobileField = new TextField();

        mobileField.setPromptText("Enter 10 Digit Mobile Number");

        TextField emailField = new TextField();

        emailField.setPromptText("Enter Email Address");

        TextField addressField = new TextField();

        addressField.setPromptText("Enter Full Address");

        ComboBox<String> districtField = new ComboBox<>();

        districtField.getItems().addAll(
                "Pune",
                "Satara",
                "Nashik",
                "Kolhapur",
                "Sangli"
        );

        districtField.setPromptText("Select District");

        TextField plantsField = new TextField();

        plantsField.setPromptText("Enter Total Plants");

        TextArea descriptionField = new TextArea();

        descriptionField.setPromptText("Enter Nursery Description");

        descriptionField.setPrefRowCount(3);

        if (isEdit) {

            nameField.setText(existingNursery.getName());

            ownerField.setText(existingNursery.getOwner());

            mobileField.setText(existingNursery.getMobile());

            emailField.setText(existingNursery.getEmail());

            addressField.setText(existingNursery.getAddress());

            districtField.setValue(existingNursery.getLocation());

            plantsField.setText(existingNursery.getPlants());

            descriptionField.setText(
                    existingNursery.getDescription()
            );
        }

        GridPane form = new GridPane();

        form.setHgap(15);

        form.setVgap(13);

        form.setPadding(new Insets(15));

        addFormRow(form, 0, "Nursery Name:", nameField);

        addFormRow(form, 1, "Owner Name:", ownerField);

        addFormRow(form, 2, "Mobile Number:", mobileField);

        addFormRow(form, 3, "Email Address:", emailField);

        addFormRow(form, 4, "Full Address:", addressField);

        addFormRow(form, 5, "District:", districtField);

        addFormRow(form, 6, "Total Plants:", plantsField);

        addFormRow(form, 7, "Description:", descriptionField);

        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().setPrefWidth(520);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            String name = nameField.getText().trim();

            String owner = ownerField.getText().trim();

            String mobile = mobileField.getText().trim();

            String email = emailField.getText().trim();

            String address = addressField.getText().trim();

            String district = districtField.getValue();

            String plants = plantsField.getText().trim();

            String description = descriptionField.getText().trim();

            // Validation

            if (name.isEmpty()
                    || owner.isEmpty()
                    || mobile.isEmpty()
                    || email.isEmpty()
                    || address.isEmpty()
                    || district == null
                    || plants.isEmpty()) {

                showError("Please fill all required fields.");

                return;
            }

            if (!mobile.matches("[0-9]{10}")) {

                showError(
                        "Please enter a valid 10 digit mobile number."
                );

                return;
            }

            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
            )) {

                showError("Please enter a valid email address.");

                return;
            }

            try {

                int plantCount = Integer.parseInt(plants);

                if (plantCount < 0) {

                    showError("Total plants cannot be negative.");

                    return;
                }

            } catch (NumberFormatException ex) {

                showError("Please enter a valid number of plants.");

                return;
            }

            if (isEdit) {

                existingNursery.setName(name);

                existingNursery.setOwner(owner);

                existingNursery.setMobile(mobile);

                existingNursery.setEmail(email);

                existingNursery.setAddress(address);

                existingNursery.setLocation(district);

                existingNursery.setPlants(plants);

                existingNursery.setDescription(description);

            } else {

                Nursery newNursery = new Nursery(

                        generateNurseryId(),

                        name,

                        owner,

                        mobile,

                        email,

                        address,

                        district,

                        plants,

                        "Pending",

                        java.time.LocalDate.now().toString(),

                        description,

                        "Not Reviewed"
                );

                nurseries.add(newNursery);
            }

            nurseryTable.refresh();

            updateCards();

            applyFilters();

            showSuccess(
                    isEdit
                            ? "Nursery updated successfully!"
                            : "New nursery added successfully!"
            );
        }
    }

    // =====================================================
    // 17. FORM ROW
    // =====================================================

    private void addFormRow(
            GridPane grid,
            int row,
            String labelText,
            Node control
    ) {

        Label label = new Label(labelText);

        label.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + DARK_GREEN + ";"
        );

        control.setStyle(
                "-fx-font-size: 12px;"
        );

        if (control instanceof TextField) {

            ((TextField) control).setPrefWidth(300);

        } else if (control instanceof ComboBox) {

            ((ComboBox<?>) control).setPrefWidth(300);

        } else if (control instanceof TextArea) {

            ((TextArea) control).setPrefWidth(300);
        }

        grid.add(label, 0, row);

        grid.add(control, 1, row);
    }

    // =====================================================
    // 18. MORE ACTIONS
    // =====================================================

    private void showMoreActions(
            Button button,
            Nursery nursery
    ) {

        ContextMenu menu = new ContextMenu();

        MenuItem approveItem = new MenuItem("✓ Approve");

        MenuItem rejectItem = new MenuItem("✕ Reject");

        MenuItem deleteItem = new MenuItem("Delete Nursery");

        MenuItem remarksItem = new MenuItem("Add Admin Remark");

        approveItem.setOnAction(e -> {

            nursery.setStatus("Approved");

            nursery.setRemarks("Approved by Admin");

            refreshData();

            showSuccess("Nursery approved successfully!");
        });

        rejectItem.setOnAction(e -> {

            nursery.setStatus("Rejected");

            nursery.setRemarks("Rejected by Admin");

            refreshData();

            showSuccess("Nursery rejected.");
        });

        remarksItem.setOnAction(e -> {

            TextInputDialog remarkDialog =
                    new TextInputDialog(nursery.getRemarks());

            remarkDialog.setTitle("Admin Remarks");

            remarkDialog.setHeaderText("Add Admin Remark");

            remarkDialog.setContentText("Remark:");

            remarkDialog.showAndWait().ifPresent(remark -> {

                nursery.setRemarks(remark);

                refreshData();

                showSuccess("Admin remark updated.");
            });
        });

        deleteItem.setOnAction(e -> {

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Delete Nursery");

            confirmation.setHeaderText(
                    "Are you sure you want to delete this nursery?"
            );

            confirmation.setContentText(
                    nursery.getName()
            );

            Optional<ButtonType> result =
                    confirmation.showAndWait();

            if (result.isPresent()
                    && result.get() == ButtonType.OK) {

                nurseries.remove(nursery);

                refreshData();

                showSuccess("Nursery deleted successfully!");
            }
        });

        menu.getItems().addAll(
                approveItem,
                rejectItem,
                new SeparatorMenuItem(),
                remarksItem,
                deleteItem
        );

        menu.show(
                button,
                javafx.geometry.Side.BOTTOM,
                0,
                0
        );
    }

    // =====================================================
    // 19. REFRESH DATA
    // =====================================================

    private void refreshData() {

        nurseryTable.refresh();

        updateCards();

        applyFilters();
    }

    // =====================================================
    // 20. GENERATE UNIQUE NURSERY ID
    // =====================================================

    private String generateNurseryId() {

        int number = 1;

        while (true) {

            String id = String.format("N%03d", number);

            boolean exists = false;

            for (Nursery nursery : nurseries) {

                if (nursery.getId().equals(id)) {

                    exists = true;

                    break;
                }
            }

            if (!exists) {

                return id;
            }

            number++;
        }
    }

    // =====================================================
    // 21. ALERT METHODS
    // =====================================================

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Validation Error");

        alert.setHeaderText("Invalid Information");

        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showSuccess(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Success");

        alert.setHeaderText("Operation Successful");

        alert.setContentText(message);

        alert.showAndWait();
    }

    // =====================================================
    // 22. DUMMY DATA
    // =====================================================

    private void loadDummyData() {

        nurseries.addAll(

                new Nursery(
                        "N001",
                        "Green Garden Nursery",
                        "Rahul Patil",
                        "9876543210",
                        "rahul@gmail.com",
                        "Kothrud, Pune",
                        "Pune",
                        "1200",
                        "Approved",
                        "2026-12-01",
                        "Organic and quality nursery.",
                        "Approved by Admin"
                ),

                new Nursery(
                        "N002",
                        "Sai Nursery",
                        "Amit Shinde",
                        "9876543211",
                        "amit@gmail.com",
                        "Karad, Satara",
                        "Satara",
                        "850",
                        "Pending",
                        "2026-12-02",
                        "Quality plants available.",
                        "Not Reviewed"
                ),

                new Nursery(
                        "N003",
                        "Nature Plant Nursery",
                        "Sneha Jadhav",
                        "9876543212",
                        "sneha@gmail.com",
                        "Nashik Road",
                        "Nashik",
                        "1500",
                        "Active",
                        "2026-12-03",
                        "Large nursery with many plants.",
                        "Active Account"
                ),

                new Nursery(
                        "N004",
                        "Shree Nursery",
                        "Prakash More",
                        "9876543213",
                        "prakash@gmail.com",
                        "Kolhapur",
                        "Kolhapur",
                        "700",
                        "Rejected",
                        "2026-12-04",
                        "Nursery registration submitted.",
                        "Documents incomplete"
                ),

                new Nursery(
                        "N005",
                        "Green Earth Nursery",
                        "Priya Pawar",
                        "9876543214",
                        "priya@gmail.com",
                        "Sangli",
                        "Sangli",
                        "950",
                        "Approved",
                        "2026-12-05",
                        "Nursery for local farmers.",
                        "Approved by Admin"
                ),

                new Nursery(
                        "N006",
                        "Fresh Leaf Nursery",
                        "Sagar Kale",
                        "9876543215",
                        "sagar@gmail.com",
                        "Pune",
                        "Pune",
                        "1100",
                        "Active",
                        "2026-12-06",
                        "Fresh and healthy plants.",
                        "Active Account"
                ),

                new Nursery(
                        "N007",
                        "Sai Green Nursery",
                        "Rohit Deshmukh",
                        "9876543216",
                        "rohit@gmail.com",
                        "Satara",
                        "Satara",
                        "600",
                        "Pending",
                        "2026-12-07",
                        "New nursery registration.",
                        "Not Reviewed"
                ),

                new Nursery(
                        "N008",
                        "Nature Care Nursery",
                        "Pooja Patil",
                        "9876543217",
                        "pooja@gmail.com",
                        "Nashik",
                        "Nashik",
                        "1800",
                        "Approved",
                        "2026-12-08",
                        "Providing quality plants.",
                        "Approved by Admin"
                ),

                new Nursery(
                        "N009",
                        "Royal Green Nursery",
                        "Vijay Shinde",
                        "9876543218",
                        "vijay@gmail.com",
                        "Kolhapur",
                        "Kolhapur",
                        "750",
                        "Active",
                        "2026-12-09",
                        "Local nursery services.",
                        "Active Account"
                ),

                new Nursery(
                        "N010",
                        "Farm Fresh Nursery",
                        "Neha More",
                        "9876543219",
                        "neha@gmail.com",
                        "Sangli",
                        "Sangli",
                        "1300",
                        "Rejected",
                        "2026-12-10",
                        "Registration under review.",
                        "Verification failed"
                ),

                new Nursery(
                        "N011",
                        "Green Valley Nursery",
                        "Ajay Pawar",
                        "9876543220",
                        "ajay@gmail.com",
                        "Pune",
                        "Pune",
                        "900",
                        "Pending",
                        "2026-12-11",
                        "New nursery owner.",
                        "Not Reviewed"
                ),

                new Nursery(
                        "N012",
                        "Blooming Garden",
                        "Kiran Jadhav",
                        "9876543221",
                        "kiran@gmail.com",
                        "Satara",
                        "Satara",
                        "1050",
                        "Approved",
                        "2026-12-12",
                        "Registered nursery.",
                        "Approved by Admin"
                )
        );
    }

    // =====================================================
    // 23. NURSERY MODEL CLASS
    // =====================================================

    public static class Nursery {

        private final SimpleStringProperty id;

        private final SimpleStringProperty name;

        private final SimpleStringProperty owner;

        private final SimpleStringProperty mobile;

        private final SimpleStringProperty email;

        private final SimpleStringProperty address;

        private final SimpleStringProperty location;

        private final SimpleStringProperty plants;

        private final SimpleStringProperty status;

        private final SimpleStringProperty date;

        private final SimpleStringProperty description;

        private final SimpleStringProperty remarks;

        public Nursery(
                String id,
                String name,
                String owner,
                String mobile,
                String email,
                String address,
                String location,
                String plants,
                String status,
                String date,
                String description,
                String remarks
        ) {

            this.id = new SimpleStringProperty(id);

            this.name = new SimpleStringProperty(name);

            this.owner = new SimpleStringProperty(owner);

            this.mobile = new SimpleStringProperty(mobile);

            this.email = new SimpleStringProperty(email);

            this.address = new SimpleStringProperty(address);

            this.location = new SimpleStringProperty(location);

            this.plants = new SimpleStringProperty(plants);

            this.status = new SimpleStringProperty(status);

            this.date = new SimpleStringProperty(date);

            this.description = new SimpleStringProperty(description);

            this.remarks = new SimpleStringProperty(remarks);
        }

        // Getters

        public String getId() {
            return id.get();
        }

        public String getName() {
            return name.get();
        }

        public String getOwner() {
            return owner.get();
        }

        public String getMobile() {
            return mobile.get();
        }

        public String getEmail() {
            return email.get();
        }

        public String getAddress() {
            return address.get();
        }

        public String getLocation() {
            return location.get();
        }

        public String getPlants() {
            return plants.get();
        }

        public String getStatus() {
            return status.get();
        }

        public String getDate() {
            return date.get();
        }

        public String getDescription() {
            return description.get();
        }

        public String getRemarks() {
            return remarks.get();
        }

        // Setters

        public void setName(String value) {
            name.set(value);
        }

        public void setOwner(String value) {
            owner.set(value);
        }

        public void setMobile(String value) {
            mobile.set(value);
        }

        public void setEmail(String value) {
            email.set(value);
        }

        public void setAddress(String value) {
            address.set(value);
        }

        public void setLocation(String value) {
            location.set(value);
        }

        public void setPlants(String value) {
            plants.set(value);
        }

        public void setStatus(String value) {
            status.set(value);
        }

        public void setDescription(String value) {
            description.set(value);
        }

        public void setRemarks(String value) {
            remarks.set(value);
        }

        // Properties

        public SimpleStringProperty idProperty() {
            return id;
        }

        public SimpleStringProperty nameProperty() {
            return name;
        }

        public SimpleStringProperty ownerProperty() {
            return owner;
        }

        public SimpleStringProperty mobileProperty() {
            return mobile;
        }

        public SimpleStringProperty locationProperty() {
            return location;
        }

        public SimpleStringProperty plantsProperty() {
            return plants;
        }

        public SimpleStringProperty statusProperty() {
            return status;
        }
    }
}
