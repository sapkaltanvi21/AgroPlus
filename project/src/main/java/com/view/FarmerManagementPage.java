package com.view;

//import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
//import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
//import javafx.stage.Stage;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.TreeSet;

import com.controller.UserController;
import com.model.UserModel;

public class FarmerManagementPage {

        // ================= COLORS =================

        private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
        private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
        private final String LIGHT_GREEN = KrushiNextTheme.LIGHT_GREEN;
        private final String CREAM = KrushiNextTheme.BACKGROUND;
        private final String PINK = "#F6E1E7";
        private final String PINK_DARK = "#C97891";
        private final String BLUE = "#2876C7";
        private final String RED = "#D9534F";

        private ObservableList<Farmer> farmers = FXCollections.observableArrayList();

        private FilteredList<Farmer> filteredFarmers;

        private Label totalLabel;
        private Label activeLabel;
        private Label pendingLabel;
        private HBox overviewCards;

        private TextField searchField;
        private ComboBox<String> statusFilter;
        private ComboBox<String> locationFilter;

        private TableView<Farmer> farmerTable;

        public ScrollPane getPageContent() {
                ScrollPane page = createMainContent();
                loadFarmers();
                return page;
        }


        // ================= MAIN CONTENT =================
        private ScrollPane createMainContent() {

    VBox content = new VBox(18);
    content.setPadding(new Insets(18, 24, 24, 24));
    content.setFillWidth(true);
    content.setMinWidth(0);

    KrushiNextTheme.applyDashboardBackground(content);

    Label heading = new Label("Farmer Management");
    KrushiNextTheme.applyHeading(heading);

    Label subtitle = new Label(
            "Manage farmer registrations, profiles and account activities.");
    KrushiNextTheme.applyMutedText(subtitle);

    VBox headingBox = new VBox(7, heading, subtitle);

    HBox cards = createOverviewCards();
    VBox details = createFarmerDetails();

    content.getChildren().addAll(headingBox, cards, details);

    ScrollPane scroll = new ScrollPane(content);
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setPannable(true);

    KrushiNextTheme.applyScrollPane(scroll);
    scroll.setStyle(KrushiNextTheme.SCROLL_PANE_STYLE);

    scroll.getStylesheets().add("data:text/css," +
            ".scroll-bar:vertical { -fx-pref-width: 0; -fx-opacity: 0; }" +
            ".scroll-bar:horizontal { -fx-pref-height: 0; -fx-opacity: 0; }");

    return scroll;
}


        // ================= OVERVIEW CARDS =================

        private HBox createOverviewCards() {

                HBox cards = new HBox(15);
                overviewCards = cards;

                totalLabel = new Label("0");
                activeLabel = new Label("0");
                pendingLabel = new Label("0");

                cards.getChildren().addAll(

                                createCard("👨‍🌾", "Total Farmers",
                                                totalLabel, "#E5F2E3"),

                                createCard("🌱", "Active Farmers",
                                                activeLabel, "#DCEFE5"),

                                createCard("⏸", "Pending Farmers",
                                                pendingLabel, PINK));

                updateCards();

                return cards;
        }
        private VBox createCard(
        String icon,
        String title,
        Label count,
        String color) {

    Label iconLabel = new Label(icon);
    iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 23));
    iconLabel.setTextFill(Color.BLACK);
    iconLabel.setAlignment(Pos.CENTER);
    iconLabel.setMinSize(44, 44);
    iconLabel.setPrefSize(44, 44);
    iconLabel.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;"
    );

    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
    titleLabel.setTextFill(Color.web(KrushiNextTheme.DARK_GREEN));

    count.setFont(Font.font("Arial", FontWeight.BOLD, 25));
    count.setTextFill(Color.web(KrushiNextTheme.DARK_GREEN));

    VBox card = new VBox(12);
    card.setPadding(new Insets(18));
    card.setAlignment(Pos.CENTER_LEFT);

    card.getChildren().addAll(
            iconLabel,
            titleLabel,
            count
    );

    HBox.setHgrow(card, Priority.ALWAYS);
    card.setMaxWidth(Double.MAX_VALUE);

    applyCardInteraction(card);

    return card;
}



        // ================= FARMER DETAILS =================

        private VBox createFarmerDetails() {

                VBox section = new VBox(18);

                section.setPadding(new Insets(22));
                section.setStyle(KrushiNextTheme.CARD_HOVER_STYLE);
applyPanelInteraction(section);



                Label title = new Label("Farmer Details");
                KrushiNextTheme.applyHeading(title);

                Label subtitle = new Label(
                                "View and manage all registered farmers.");

                KrushiNextTheme.applyMutedText(subtitle);

                // Search

                searchField = new TextField();
                searchField.setPrefWidth(280);
KrushiNextTheme.applyInput(searchField);

                searchField.setPromptText(
                                "Search by name, Farmer ID or mobile number...");

                searchField.setPrefWidth(280);

                // Status Filter

                statusFilter = new ComboBox<>();

                statusFilter.getItems().addAll(
                                "All Status",
                                "Active",
                                "Pending",
                                "Approved",
                                "Rejected");

                statusFilter.setValue("All Status");


                // Location Filter

                locationFilter = new ComboBox<>();

                locationFilter.getItems().addAll(
                                "All Locations",
                                "Pune",
                                "Satara",
                                "Nashik",
                                "Kolhapur",
                                "Sangli");

                locationFilter.setValue("All Locations");
                KrushiNextTheme.applyInput(statusFilter);
                KrushiNextTheme.applyInput(locationFilter);
                searchField.setPrefWidth(280);
KrushiNextTheme.applyInput(searchField);

                HBox filters = new HBox(12);

                filters.setAlignment(Pos.CENTER_LEFT);

                filters.getChildren().addAll(
                                searchField,
                                statusFilter,
                                locationFilter);

                // Table

                createFarmerTable();
                farmerTable.setPlaceholder(new Label("Loading farmer profiles from Firebase..."));

                section.getChildren().addAll(
                                title,
                                subtitle,
                                filters,
                                farmerTable);

                VBox.setVgrow(farmerTable, Priority.ALWAYS);

                return section;
        }

        // ================= FARMER TABLE =================

        private void createFarmerTable() {

                farmerTable = new TableView<>();

                farmerTable.setColumnResizePolicy(
                                TableView.CONSTRAINED_RESIZE_POLICY);

                farmerTable.setPrefHeight(480);
                farmerTable.setMinHeight(400);
                farmerTable.setFixedCellSize(45);
                farmerTable.setStyle(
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

                TableColumn<Farmer, String> idCol = new TableColumn<>("Farmer ID");

                idCol.setCellValueFactory(data -> data.getValue().idProperty());

                TableColumn<Farmer, String> nameCol = new TableColumn<>("Farmer Name");

                nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

                TableColumn<Farmer, String> mobileCol = new TableColumn<>("Mobile Number");

                mobileCol.setCellValueFactory(data -> data.getValue().mobileProperty());

                mobileCol.setCellFactory(col -> new TableCell<>() {

                        @Override
                        protected void updateItem(String mobile, boolean empty) {

                                super.updateItem(mobile, empty);

                                if (empty || mobile == null) {
                                        setText(null);
                                        setStyle("");
                                } else {
                                        setText(mobile);

                                        setStyle(
                                                        "-fx-text-fill:#2876C7;" +
                                                                        "-fx-font-weight:bold;");
                                }
                        }
                });

                TableColumn<Farmer, String> locationCol = new TableColumn<>("Location");

                locationCol.setCellValueFactory(data -> data.getValue().locationProperty());

                TableColumn<Farmer, String> landCol = new TableColumn<>("Total Land");

                landCol.setCellValueFactory(data -> data.getValue().landProperty());

                TableColumn<Farmer, String> cropCol = new TableColumn<>("Main Crop");

                cropCol.setCellValueFactory(data -> data.getValue().cropProperty());

                TableColumn<Farmer, String> statusCol = new TableColumn<>("Status");

                statusCol.setCellValueFactory(data -> data.getValue().statusProperty());

                statusCol.setCellFactory(col -> new TableCell<>() {

                        @Override
                        protected void updateItem(String status, boolean empty) {

                                super.updateItem(status, empty);

                                if (empty || status == null) {

                                        setText(null);
                                        setStyle("");

                                } else {

                                        setText(status);

                                        String color;

                                        switch (status) {

                                                case "Active":
                                                case "Approved":
                                                        color = KrushiNextTheme.SUCCESS_GREEN;
                                                        break;

                                                case "Pending":
                                                        color = KrushiNextTheme.WARNING_AMBER;
                                                        break;

                                                case "Not provided":
                                                        color = KrushiNextTheme.MUTED_TEXT;
                                                        break;

                                                default:
                                                        color = KrushiNextTheme.ERROR_RED;
                                        }

                                        setStyle(
                                                        "-fx-text-fill:" + color + ";" +
                                                                        "-fx-font-weight:bold;");
                                }
                        }
                });

                TableColumn<Farmer, Void> actionCol = new TableColumn<>("Actions");

                actionCol.setCellFactory(col -> new TableCell<>() {

                        private final Button view = new Button("View");
                        private final Button edit = new Button("Edit");
                        private final Button more = new Button("⋮");

                        private final HBox box = new HBox(5, view, edit, more);

                        {
                                KrushiNextTheme.applySecondaryButton(view);
                                KrushiNextTheme.applyPrimaryButton(edit);

                                more.setStyle(
                                                "-fx-background-color:#EEEEEE;");

                                view.setOnAction(e -> {
                                        Farmer f = getTableView().getItems().get(getIndex());
                                        showProfile(f);
                                });

                                edit.setOnAction(e -> {
                                        Farmer f = getTableView().getItems().get(getIndex());
                                        showFarmerForm(f);
                                });

                                more.setOnAction(e -> {
                                        Farmer f = getTableView().getItems().get(getIndex());
                                        showActions(f);
                                });

                                box.setAlignment(Pos.CENTER);
                        }

                        @Override
                        protected void updateItem(Void item, boolean empty) {

                                super.updateItem(item, empty);

                                setGraphic(empty ? null : box);
                        }
                });

                farmerTable.getColumns().addAll(
                                idCol,
                                nameCol,
                                mobileCol,
                                locationCol,
                                landCol,
                                cropCol,
                                statusCol,
                                actionCol);

                applyFarmerTableTheme(farmerTable);

                filteredFarmers = new FilteredList<>(farmers, p -> true);

                farmerTable.setItems(filteredFarmers);

                searchField.textProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());

                statusFilter.valueProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());

                locationFilter.valueProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());
        }

        private void applyFarmerTableTheme(TableView<?> table) {
                Runnable styleTable = () -> javafx.application.Platform.runLater(() -> {
                        for (javafx.scene.Node header :
                                        table.lookupAll(".column-header-background")) {
                                header.setStyle(
                                                "-fx-background-color: linear-gradient(to right, " +
                                                KrushiNextTheme.DARK_GREEN + ", " +
                                                KrushiNextTheme.PRIMARY_GREEN + ");");
                        }
                        for (javafx.scene.Node header : table.lookupAll(".column-header")) {
                                header.setStyle(
                                                "-fx-background-color: transparent;" +
                                                "-fx-border-color: transparent rgba(255,255,255,0.18) " +
                                                "rgba(255,255,255,0.18) transparent;");
                        }
                        for (javafx.scene.Node node :
                                        table.lookupAll(".column-header .label")) {
                                if (node instanceof Label) {
                                        ((Label) node).setTextFill(Color.WHITE);
                                        ((Label) node).setFont(
                                                        Font.font("Arial", FontWeight.BOLD, 12));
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
                                styleTable.run();
                        }
                });
                table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
                        if (newSkin != null) {
                                styleTable.run();
                        }
                });
        }

        // ================= FILTERS =================

        private void applyFilters() {

                String search = safe(farmerFieldText(searchField.getText()))
                                .toLowerCase()
                                .trim();

                String status = statusFilter.getValue() == null
                                ? "All Status" : statusFilter.getValue();

                String location = locationFilter.getValue() == null
                                ? "All Locations" : locationFilter.getValue();

                filteredFarmers.setPredicate(f -> {

                        boolean matchesSearch = safe(f.getName()).toLowerCase().contains(search)
                                        || safe(f.getId()).toLowerCase().contains(search)
                                        || safe(f.getMobile()).contains(search);

                        boolean matchesStatus = status.equals("All Status")
                                        || safe(f.getStatus()).equalsIgnoreCase(status);

                        boolean matchesLocation = location.equals("All Locations")
                                        || safe(f.getLocation()).equalsIgnoreCase(location);

                        return matchesSearch
                                        && matchesStatus
                                        && matchesLocation;
                });
        }

        private String farmerFieldText(String value) {
                return value == null ? "" : value;
        }

        private String safe(String value) {
                return value == null ? "" : value;
        }

        private void loadFarmers() {
                farmers.clear();
                farmerTable.setPlaceholder(new Label("Loading farmer profiles from Firebase..."));
                updateCards();

                javafx.concurrent.Task<java.util.List<UserModel>> task =
                        new javafx.concurrent.Task<>() {
                                @Override
                                protected java.util.List<UserModel> call() {
                                        return new UserController().getFarmers();
                                }
                        };

                task.setOnSucceeded(event -> {
                        java.util.List<Farmer> loaded = task.getValue().stream()
                                        .map(FarmerManagementPage.this::toFarmer)
                                        .sorted(Comparator.comparing(Farmer::getName,
                                                        String.CASE_INSENSITIVE_ORDER))
                                        .toList();
                        farmers.setAll(loaded);
                        updateFilterOptions();
                        farmerTable.refresh();
                        updateCards();
                        farmerTable.setPlaceholder(new Label(loaded.isEmpty()
                                        ? "No registered Farmer profiles found."
                                        : "No farmers match the current filters."));
                        applyFilters();
                });

                task.setOnFailed(event -> {
                        farmers.clear();
                        updateCards();
                        Throwable error = task.getException();
                        String message = error == null || error.getMessage() == null
                                        ? "Unable to load farmer profiles from Firestore."
                                        : "Unable to load farmer profiles: " + error.getMessage();
                        Label errorLabel = new Label(message);
                        errorLabel.setWrapText(true);
                        farmerTable.setPlaceholder(errorLabel);
                });

                Thread loader = new Thread(task, "farmer-management-firestore-loader");
                loader.setDaemon(true);
                loader.start();
        }

        private Farmer toFarmer(UserModel user) {
                String notProvided = "Not provided";
                return new Farmer(
                                safe(user.getUid()),
                                valueOrFallback(user.getName(), notProvided),
                                valueOrFallback(user.getMobile(), notProvided),
                                valueOrFallback(user.getEmail(), notProvided),
                                valueOrFallback(user.getLocation(), notProvided),
                                notProvided,
                                valueOrFallback(user.getTotalLand(), notProvided),
                                valueOrFallback(user.getMainCrop(), notProvided),
                                notProvided,
                                notProvided,
                                notProvided,
                                valueOrFallback(user.getAccountStatus(), notProvided));
        }

        private String valueOrFallback(String value, String fallback) {
                return value == null || value.isBlank() ? fallback : value;
        }

        private void updateFilterOptions() {
                String selectedStatus = statusFilter.getValue();
                TreeSet<String> statuses = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
                for (Farmer farmer : farmers) statuses.add(valueOrFallback(farmer.getStatus(), "Not provided"));
                statusFilter.getItems().setAll("All Status");
                statusFilter.getItems().addAll(statuses);
                statusFilter.setValue(selectedStatus != null && statuses.contains(selectedStatus)
                                ? selectedStatus : "All Status");

                String selectedLocation = locationFilter.getValue();
                TreeSet<String> locations = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
                for (Farmer farmer : farmers) locations.add(valueOrFallback(farmer.getLocation(), "Not provided"));
                locationFilter.getItems().setAll("All Locations");
                locationFilter.getItems().addAll(locations);
                locationFilter.setValue(selectedLocation != null && locations.contains(selectedLocation)
                                ? selectedLocation : "All Locations");
        }

        // ================= UPDATE CARDS =================

        private void updateCards() {

                totalLabel.setText(String.valueOf(farmers.size()));

                long active = countStatus("Active");
                long pending = countStatus("Pending");
                activeLabel.setText(String.valueOf(active));
                pendingLabel.setText(String.valueOf(pending));
                if (overviewCards != null) {
                        Tooltip.install(overviewCards, new Tooltip(statusSummary()));
                }

        }

        private long countStatus(String expected) {
                return farmers.stream().filter(f -> statusIs(f.getStatus(), expected)).count();
        }

        private String statusSummary() {
                return "Account status counts — Active: " + countStatus("Active")
                                + ", Pending: " + countStatus("Pending")
                                + ", Approved: " + countStatus("Approved")
                                + ", Rejected: " + countStatus("Rejected")
                                + ", Inactive: " + countStatus("Inactive");
        }

        // ================= PROFILE =================

        private boolean statusIs(String value, String expected) {
                return value != null && expected.equalsIgnoreCase(value.trim());
        }

        private void showProfile(Farmer f) {

                Alert alert = new Alert(Alert.AlertType.INFORMATION);

                alert.setTitle("Farmer Profile");
                alert.setHeaderText("👨‍🌾 " + f.getName());

                alert.setContentText(

                                "Farmer ID: " + f.getId() +

                                                "\nMobile: " + f.getMobile() +

                                                "\nEmail: " + f.getEmail() +

                                                "\nLocation: " + f.getLocation() +

                                                "\nVillage: " + f.getVillage() +

                                                "\nTotal Land: " + f.getLand() +

                                                "\nMain Crop: " + f.getCrop() +

                                                "\nGender: " + f.getGender() +

                                                "\nIrrigation: " + f.getIrrigation() +

                                                "\nRegistration Date: " + f.getRegistrationDate() +

                                                "\nStatus: " + f.getStatus());

                alert.showAndWait();
        }

        // ================= ACTIONS =================

        private void showActions(Farmer f) {

                ButtonType approve = new ButtonType("Approve");
                ButtonType reject = new ButtonType("Reject");
                ButtonType delete = new ButtonType("Delete");

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

                alert.setTitle("Farmer Actions");
                alert.setHeaderText(f.getName());

                alert.setContentText("Select an action.");

                alert.getButtonTypes().setAll(
                                approve,
                                reject,
                                delete,
                                ButtonType.CANCEL);

                alert.showAndWait().ifPresent(response -> {

                        if (response == approve) {

                                f.setStatus("Approved");

                        } else if (response == reject) {

                                f.setStatus("Rejected");

                        } else if (response == delete) {

                                Alert confirm = new Alert(
                                                Alert.AlertType.CONFIRMATION);

                                confirm.setTitle("Delete Farmer");

                                confirm.setHeaderText("Delete " + f.getName() + "?");

                                confirm.setContentText(
                                                "Are you sure you want to delete this record?");

                                confirm.showAndWait().ifPresent(result -> {

                                        if (result == ButtonType.OK) {
                                                farmers.remove(f);
                                        }
                                });
                        }

                        farmerTable.refresh();
                        updateCards();
                });
        }

        // ================= ADD / EDIT FORM =================

        private void showFarmerForm(Farmer existing) {

                boolean isEdit = existing != null;

                Dialog<ButtonType> dialog = new Dialog<>();

                dialog.setTitle(
                                isEdit ? "Edit Farmer" : "Add New Farmer");

                dialog.setHeaderText(
                                isEdit ? "Update Farmer Details" : "Enter New Farmer Details");

                TextField name = new TextField();
                TextField mobile = new TextField();
                TextField email = new TextField();
                TextField location = new TextField();
                TextField village = new TextField();
                TextField land = new TextField();
                TextField crop = new TextField();
                TextField gender = new TextField();
                TextField irrigation = new TextField();

                name.setPromptText("Farmer Name");
                mobile.setPromptText("Mobile Number");
                email.setPromptText("Email Address");
                location.setPromptText("District");
                village.setPromptText("Village");
                land.setPromptText("Total Land");
                crop.setPromptText("Main Crop");
                gender.setPromptText("Gender");
                irrigation.setPromptText("Irrigation Type");

                if (isEdit) {

                        name.setText(existing.getName());
                        mobile.setText(existing.getMobile());
                        email.setText(existing.getEmail());
                        location.setText(existing.getLocation());
                        village.setText(existing.getVillage());
                        land.setText(existing.getLand());
                        crop.setText(existing.getCrop());
                        gender.setText(existing.getGender());
                        irrigation.setText(existing.getIrrigation());
                }

                GridPane grid = new GridPane();

                grid.setHgap(12);
                grid.setVgap(12);
                grid.setPadding(new Insets(15));

                addFormRow(grid, 0, "Farmer Name", name);
                addFormRow(grid, 1, "Mobile Number", mobile);
                addFormRow(grid, 2, "Email", email);
                addFormRow(grid, 3, "District", location);
                addFormRow(grid, 4, "Village", village);
                addFormRow(grid, 5, "Total Land", land);
                addFormRow(grid, 6, "Main Crop", crop);
                addFormRow(grid, 7, "Gender", gender);
                addFormRow(grid, 8, "Irrigation", irrigation);

                dialog.getDialogPane().setContent(grid);

                dialog.getDialogPane().getButtonTypes().addAll(
                                ButtonType.OK,
                                ButtonType.CANCEL);

                dialog.showAndWait().ifPresent(response -> {

                        if (response == ButtonType.OK) {

                                if (name.getText().isBlank()
                                                || mobile.getText().isBlank()
                                                || location.getText().isBlank()) {

                                        showError("Name, Mobile and District are required.");

                                        return;
                                }

                                if (!mobile.getText().matches("\\d{10}")) {

                                        showError("Enter a valid 10-digit mobile number.");

                                        return;
                                }

                                if (isEdit) {

                                        existing.setName(name.getText());
                                        existing.setMobile(mobile.getText());
                                        existing.setEmail(email.getText());
                                        existing.setLocation(location.getText());
                                        existing.setVillage(village.getText());
                                        existing.setLand(land.getText());
                                        existing.setCrop(crop.getText());
                                        existing.setGender(gender.getText());
                                        existing.setIrrigation(irrigation.getText());

                                } else {

                                        String id = String.format(
                                                        "F%03d",
                                                        farmers.size() + 1);

                                        farmers.add(new Farmer(
                                                        id,
                                                        name.getText(),
                                                        mobile.getText(),
                                                        email.getText(),
                                                        location.getText(),
                                                        village.getText(),
                                                        land.getText(),
                                                        crop.getText(),
                                                        gender.getText(),
                                                        irrigation.getText(),
                                                        LocalDate.now().toString(),
                                                        "Pending"));
                                }

                                farmerTable.refresh();
                                updateCards();
                        }
                });
        }

        private void addFormRow(
                        GridPane grid,
                        int row,
                        String label,
                        TextField field) {

                Label text = new Label(label);

                text.setFont(Font.font("Arial", FontWeight.BOLD, 12));

                field.setPrefWidth(240);

                grid.add(text, 0, row);
                grid.add(field, 1, row);
        }

        private void showError(String message) {

                Alert alert = new Alert(Alert.AlertType.ERROR);

                alert.setHeaderText("Invalid Information");
                alert.setContentText(message);

                alert.showAndWait();
        }

        // ================= FARMER MODEL =================

        public static class Farmer {

                private final javafx.beans.property.SimpleStringProperty id;
                private final javafx.beans.property.SimpleStringProperty name;
                private final javafx.beans.property.SimpleStringProperty mobile;
                private final javafx.beans.property.SimpleStringProperty email;
                private final javafx.beans.property.SimpleStringProperty location;
                private final javafx.beans.property.SimpleStringProperty village;
                private final javafx.beans.property.SimpleStringProperty land;
                private final javafx.beans.property.SimpleStringProperty crop;
                private final javafx.beans.property.SimpleStringProperty gender;
                private final javafx.beans.property.SimpleStringProperty irrigation;
                private final javafx.beans.property.SimpleStringProperty registrationDate;
                private final javafx.beans.property.SimpleStringProperty status;

                public Farmer(
                                String id,
                                String name,
                                String mobile,
                                String email,
                                String location,
                                String village,
                                String land,
                                String crop,
                                String gender,
                                String irrigation,
                                String registrationDate,
                                String status) {

                        this.id = new javafx.beans.property.SimpleStringProperty(id);
                        this.name = new javafx.beans.property.SimpleStringProperty(name);
                        this.mobile = new javafx.beans.property.SimpleStringProperty(mobile);
                        this.email = new javafx.beans.property.SimpleStringProperty(email);
                        this.location = new javafx.beans.property.SimpleStringProperty(location);
                        this.village = new javafx.beans.property.SimpleStringProperty(village);
                        this.land = new javafx.beans.property.SimpleStringProperty(land);
                        this.crop = new javafx.beans.property.SimpleStringProperty(crop);
                        this.gender = new javafx.beans.property.SimpleStringProperty(gender);
                        this.irrigation = new javafx.beans.property.SimpleStringProperty(irrigation);
                        this.registrationDate = new javafx.beans.property.SimpleStringProperty(registrationDate);
                        this.status = new javafx.beans.property.SimpleStringProperty(status);
                }

                public String getId() {
                        return id.get();
                }

                public void setId(String id) {
                        this.id.set(id);
                }

                public SimpleStringProperty idProperty() {
                        return id;
                }

                public String getName() {
                        return name.get();
                }

                public String getMobile() {
                        return mobile.get();
                }

                public String getEmail() {
                        return email.get();
                }

                public String getLocation() {
                        return location.get();
                }

                public String getVillage() {
                        return village.get();
                }

                public String getLand() {
                        return land.get();
                }

                public String getCrop() {
                        return crop.get();
                }

                public String getGender() {
                        return gender.get();
                }

                public String getIrrigation() {
                        return irrigation.get();
                }

                public String getRegistrationDate() {
                        return registrationDate.get();
                }

                public String getStatus() {
                        return status.get();
                }

                public javafx.beans.property.SimpleStringProperty registrationDateProperty() {
                        return registrationDate;
                }

                public javafx.beans.property.SimpleStringProperty nameProperty() {
                        return name;
                }

                public javafx.beans.property.SimpleStringProperty mobileProperty() {
                        return mobile;
                }

                public javafx.beans.property.SimpleStringProperty locationProperty() {
                        return location;
                }

                public javafx.beans.property.SimpleStringProperty landProperty() {
                        return land;
                }

                public javafx.beans.property.SimpleStringProperty cropProperty() {
                        return crop;
                }

                public javafx.beans.property.SimpleStringProperty statusProperty() {
                        return status;
                }

                public void setName(String value) {
                        name.set(value);
                }

                public void setMobile(String value) {
                        mobile.set(value);
                }

                public void setEmail(String value) {
                        email.set(value);
                }

                public void setLocation(String value) {
                        location.set(value);
                }

                public void setVillage(String value) {
                        village.set(value);
                }

                public void setLand(String value) {
                        land.set(value);
                }

                public void setCrop(String value) {
                        crop.set(value);
                }

                public void setGender(String value) {
                        gender.set(value);
                }

                public void setIrrigation(String value) {
                        irrigation.set(value);
                }

                public void setStatus(String value) {
                        status.set(value);
                }
        }
        // ================= CARD HOVER AND CLICK EFFECT =================

private void applyCardInteraction(Region card) {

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

    String selectedStyle =
            "-fx-background-color: rgba(255,255,255,0.34);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + KrushiNextTheme.FRESH_GREEN + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.8;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 16, 0.16, 0, 5);";

    card.setStyle(normalStyle);

    card.setOnMouseEntered(e -> {
        if (!Boolean.TRUE.equals(card.getProperties().get("selected"))) {
            card.setStyle(hoverStyle);
        }
        card.setTranslateY(-3);
    });

    card.setOnMouseExited(e -> {
        card.setTranslateY(0);
        if (Boolean.TRUE.equals(card.getProperties().get("selected"))) {
            card.setStyle(selectedStyle);
        } else {
            card.setStyle(normalStyle);
        }
    });

    card.setOnMouseClicked(e -> {
        boolean selected =
                Boolean.TRUE.equals(card.getProperties().get("selected"));

        card.getProperties().put("selected", !selected);
        card.setStyle(!selected ? selectedStyle : normalStyle);
    });
}


// ================= PANEL HOVER AND CLICK EFFECT =================

private void applyPanelInteraction(Region panel) {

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

    String selectedStyle =
            "-fx-background-color: rgba(255,255,255,0.34);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + KrushiNextTheme.FRESH_GREEN + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.8;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 16, 0.16, 0, 5);";

    panel.setStyle(normalStyle);

    panel.setOnMouseEntered(e -> {
        if (!Boolean.TRUE.equals(panel.getProperties().get("selected"))) {
            panel.setStyle(hoverStyle);
        }
        panel.setTranslateY(-3);
    });

    panel.setOnMouseExited(e -> {
        panel.setTranslateY(0);
        if (Boolean.TRUE.equals(panel.getProperties().get("selected"))) {
            panel.setStyle(selectedStyle);
        } else {
            panel.setStyle(normalStyle);
        }
    });

    panel.setOnMouseClicked(e -> {
        boolean selected =
                Boolean.TRUE.equals(panel.getProperties().get("selected"));

        panel.getProperties().put("selected", !selected);
        panel.setStyle(!selected ? selectedStyle : normalStyle);
    });
}

        // ================= MAIN =================


}
