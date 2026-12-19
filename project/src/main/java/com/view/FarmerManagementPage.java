package com.view;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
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
import java.util.function.Consumer;

public class FarmerManagementPage extends Application {

        // ================= COLORS =================

        private final String DARK_GREEN = "#10452F";
        private final String GREEN = "#176B45";
        private final String LIGHT_GREEN = "#E5F2E3";
        private final String CREAM = "#F5EBD7";
        private final String PINK = "#F6E1E7";
        private final String PINK_DARK = "#C97891";
        private final String BLUE = "#2876C7";
        private final String RED = "#D9534F";

        private ObservableList<Farmer> farmers = FXCollections.observableArrayList();

        private FilteredList<Farmer> filteredFarmers;

        private Label totalLabel;
        private Label activeLabel;
        private Label pendingLabel;
        private Label approvedLabel;
        private Label rejectedLabel;

        private TextField searchField;
        private ComboBox<String> statusFilter;
        private ComboBox<String> locationFilter;

        private TableView<Farmer> farmerTable;

        public ScrollPane getPageContent() {
                if (farmers.isEmpty()) {
                        loadDummyData();
                }
                return createMainContent();
        }

        // ================= START =================

        @Override
        public void start(Stage stage) {

                loadDummyData();

                BorderPane root = new BorderPane();

                root.setLeft(createSidebar());
                root.setTop(createHeader());
                root.setCenter(createMainContent());
                Scene scene = new Scene(root, 1450, 900);

                stage.setTitle("KrushiNext - Farmer Management");

                stage.setResizable(true);
                stage.setMaximized(true);

                stage.setMinWidth(1000);
                stage.setMinHeight(650);

                stage.setScene(scene);
                stage.show();

        }

        // ================= SIDEBAR =================

        private VBox createSidebar() {

                VBox sidebar = new VBox(12);

                sidebar.setPrefWidth(235);
                sidebar.setMinWidth(235);
                sidebar.setMaxWidth(235);

                sidebar.setPadding(new Insets(25, 15, 20, 15));

                sidebar.setStyle(
                                "-fx-background-color:" + DARK_GREEN + ";");

                // Logo / Branding

                Label logo = new Label("🌿 KrushiNext");

                logo.setFont(Font.font("Arial", FontWeight.BOLD, 23));
                logo.setTextFill(Color.WHITE);

                Label tagline = new Label("Grow Smarter. Farm Greener.");

                tagline.setFont(Font.font(10));
                tagline.setTextFill(Color.web("#C5DCCB"));

                VBox branding = new VBox(5, logo, tagline);

                branding.setPadding(new Insets(5, 5, 25, 5));

                // Menu

                VBox menu = new VBox(7);
                addMenuButton(menu, "▦", "Dashboard", false);
                addMenuButton(menu, "🌾", "Crop Management", false);
                addMenuButton(menu, "✓", "Account Verification", false);
                addMenuButton(menu, "🚜", "Farmer Management", true);
                addMenuButton(menu, "🧑‍🌾", "Expert Visits", false);
                addMenuButton(menu, "📈", "Crop Progress", false);
                addMenuButton(menu, "🤝", "Buyback Agreements", false);
                addMenuButton(menu, "🛒", "Orders & Payments", false);
                addMenuButton(menu, "🔔", "Notifications", false);
                addMenuButton(menu, "⚙", "Settings", false);

                Region spacer = new Region();

                VBox.setVgrow(spacer, Priority.ALWAYS);

                // Logout

                Button logout = createMenuButton("↪", "Logout", false);

                logout.setOnAction(e -> {

                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

                        alert.setTitle("Logout");
                        alert.setHeaderText("Are you sure?");
                        alert.setContentText("Do you want to logout?");

                        alert.showAndWait().ifPresent(response -> {

                                if (response == ButtonType.OK) {
                                        Stage stage = (Stage) logout.getScene().getWindow();
                                        stage.close();
                                }

                        });
                });

                sidebar.getChildren().addAll(
                                branding,
                                menu,
                                spacer,
                                logout);

                return sidebar;
        }

        private void addMenuButton(
                        VBox menu,
                        String icon,
                        String text,
                        boolean active) {

                Button button = createMenuButton(icon, text, active);

                menu.getChildren().add(button);
        }

        private Button createMenuButton(
                        String icon,
                        String text,
                        boolean active) {

                Button button = new Button(icon + "     " + text);

                button.setMaxWidth(Double.MAX_VALUE);
                button.setAlignment(Pos.CENTER_LEFT);

                button.setPadding(new Insets(12, 10, 12, 12));

                button.setFont(Font.font("Arial", 13));

                if (active) {

                        button.setStyle(
                                        "-fx-background-color:#E5F2E3;" +
                                                        "-fx-text-fill:#10452F;" +
                                                        "-fx-background-radius:9;" +
                                                        "-fx-font-weight:bold;");

                } else {

                        button.setStyle(
                                        "-fx-background-color:transparent;" +
                                                        "-fx-text-fill:white;" +
                                                        "-fx-background-radius:9;");

                        button.setOnMouseEntered(e -> button.setStyle(
                                        "-fx-background-color:#246B45;" +
                                                        "-fx-text-fill:white;" +
                                                        "-fx-background-radius:9;"));

                        button.setOnMouseExited(e -> button.setStyle(
                                        "-fx-background-color:transparent;" +
                                                        "-fx-text-fill:white;" +
                                                        "-fx-background-radius:9;"));
                }

                return button;
        }

        // ================= HEADER =================

        private HBox createHeader() {

                HBox header = new HBox();

                header.setAlignment(Pos.CENTER_LEFT);
                header.setPadding(new Insets(15, 25, 15, 25));

                header.setStyle(
                                "-fx-background-color:white;" +
                                                "-fx-border-color:#E5E5E5;" +
                                                "-fx-border-width:0 0 1 0;");

                Label welcome = new Label("Welcome Back, Admin! 🌱");

                welcome.setFont(Font.font("Arial", FontWeight.BOLD, 19));
                welcome.setTextFill(Color.web(DARK_GREEN));

                Region spacer = new Region();

                HBox.setHgrow(spacer, Priority.ALWAYS);

                Button notification = new Button("🔔  3");

                notification.setStyle(
                                "-fx-background-color:#F6E1E7;" +
                                                "-fx-background-radius:20;" +
                                                "-fx-padding:10 15;");

                Label admin = new Label("👤 Admin  ⌄");

                admin.setPadding(new Insets(10, 15, 10, 15));

                admin.setStyle(
                                "-fx-background-color:#E5F2E3;" +
                                                "-fx-background-radius:20;" +
                                                "-fx-text-fill:#10452F;");

                header.getChildren().addAll(
                                welcome,
                                spacer,
                                notification,
                                admin);

                return header;
        }

        // ================= MAIN CONTENT =================

        private ScrollPane createMainContent() {

                VBox content = new VBox(22);

                content.setPadding(new Insets(25));

                content.setStyle(
                                "-fx-background-color:" + CREAM + ";");

                // Heading

                Label heading = new Label("Farmer Management");

                heading.setFont(Font.font("Arial", FontWeight.BOLD, 27));
                heading.setTextFill(Color.web(DARK_GREEN));

                Label subtitle = new Label(
                                "Manage farmer registrations, profiles and account activities.");

                subtitle.setFont(Font.font(13));
                subtitle.setTextFill(Color.web("#6A756A"));

                VBox headingBox = new VBox(7, heading, subtitle);

                // Overview Cards

                HBox cards = createOverviewCards();

                // Farmer Details

                VBox details = createFarmerDetails();

                content.getChildren().addAll(
                                headingBox,
                                cards,
                                details);

                ScrollPane scroll = new ScrollPane(content);

                scroll.setFitToWidth(true);
                scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

                scroll.setStyle(
                                "-fx-background:" + CREAM + ";" +
                                                "-fx-background-color:" + CREAM + ";");

                return scroll;
        }

        // ================= OVERVIEW CARDS =================

        private HBox createOverviewCards() {

                HBox cards = new HBox(15);

                totalLabel = new Label("0");
                activeLabel = new Label("0");
                pendingLabel = new Label("0");
                approvedLabel = new Label("0");
                rejectedLabel = new Label("0");

                cards.getChildren().addAll(

                                createCard("👨‍🌾", "Total Farmers",
                                                totalLabel, "#E5F2E3"),

                                createCard("🌱", "Active Farmers",
                                                activeLabel, "#DCEFE5"),

                                createCard("⏳", "Pending Farmers",
                                                pendingLabel, PINK),

                                createCard("✓", "Approved Farmers",
                                                approvedLabel, "#E4EEDB"),

                                createCard("✕", "Rejected Farmers",
                                                rejectedLabel, "#F8E1DF"));

                updateCards();

                return cards;
        }

        private VBox createCard(
                        String icon,
                        String title,
                        Label count,
                        String color) {

                Label iconLabel = new Label(icon);

                iconLabel.setFont(Font.font(23));

                Label titleLabel = new Label(title);

                titleLabel.setFont(Font.font(12));
                titleLabel.setTextFill(Color.web("#5E6D61"));

                count.setFont(Font.font("Arial", FontWeight.BOLD, 25));
                count.setTextFill(Color.web(DARK_GREEN));

                VBox card = new VBox(12);

                card.setPadding(new Insets(18));

                card.setAlignment(Pos.CENTER_LEFT);

                card.setStyle(
                                "-fx-background-color:" + color + ";" +
                                                "-fx-background-radius:14;" +
                                                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.09),10,0,0,3);");

                card.getChildren().addAll(
                                iconLabel,
                                titleLabel,
                                count);

                HBox.setHgrow(card, Priority.ALWAYS);

                card.setMaxWidth(Double.MAX_VALUE);

                return card;
        }

        // ================= FARMER DETAILS =================

        private VBox createFarmerDetails() {

                VBox section = new VBox(18);

                section.setPadding(new Insets(22));

                section.setStyle(
                                "-fx-background-color:white;" +
                                                "-fx-background-radius:15;" +
                                                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),10,0,0,3);");

                Label title = new Label("Farmer Details");

                title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
                title.setTextFill(Color.web(DARK_GREEN));

                Label subtitle = new Label(
                                "View and manage all registered farmers.");

                subtitle.setTextFill(Color.GRAY);

                // Search

                searchField = new TextField();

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

                // Add Farmer Button

                Button addButton = new Button("+ Add New Farmer");

                addButton.setStyle(
                                "-fx-background-color:" + GREEN + ";" +
                                                "-fx-text-fill:white;" +
                                                "-fx-font-weight:bold;" +
                                                "-fx-padding:11 18;" +
                                                "-fx-background-radius:8;");

                addButton.setOnAction(e -> showFarmerForm(null));

                HBox filters = new HBox(12);

                filters.setAlignment(Pos.CENTER_LEFT);

                Region spacer = new Region();

                HBox.setHgrow(spacer, Priority.ALWAYS);

                filters.getChildren().addAll(
                                searchField,
                                statusFilter,
                                locationFilter,
                                spacer,
                                addButton);

                // Table

                createFarmerTable();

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
                                                        color = "#176B45";
                                                        break;

                                                case "Pending":
                                                        color = "#C97891";
                                                        break;

                                                default:
                                                        color = "#D9534F";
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
                                view.setStyle(
                                                "-fx-background-color:#E5F2E3;" +
                                                                "-fx-text-fill:#176B45;");

                                edit.setStyle(
                                                "-fx-background-color:#F6E1E7;" +
                                                                "-fx-text-fill:#A64D70;");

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

                filteredFarmers = new FilteredList<>(farmers, p -> true);

                farmerTable.setItems(filteredFarmers);

                searchField.textProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());

                statusFilter.valueProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());

                locationFilter.valueProperty().addListener(
                                (obs, oldValue, newValue) -> applyFilters());
        }

        // ================= FILTERS =================

        private void applyFilters() {

                String search = searchField.getText()
                                .toLowerCase()
                                .trim();

                String status = statusFilter.getValue();

                String location = locationFilter.getValue();

                filteredFarmers.setPredicate(f -> {

                        boolean matchesSearch = f.getName().toLowerCase().contains(search)
                                        || f.getId().toLowerCase().contains(search)
                                        || f.getMobile().contains(search);

                        boolean matchesStatus = status.equals("All Status")
                                        || f.getStatus().equals(status);

                        boolean matchesLocation = location.equals("All Locations")
                                        || f.getLocation().equals(location);

                        return matchesSearch
                                        && matchesStatus
                                        && matchesLocation;
                });
        }

        // ================= UPDATE CARDS =================

        private void updateCards() {

                totalLabel.setText(String.valueOf(farmers.size()));

                activeLabel.setText(String.valueOf(
                                farmers.stream()
                                                .filter(f -> f.getStatus().equals("Active"))
                                                .count()));

                pendingLabel.setText(String.valueOf(
                                farmers.stream()
                                                .filter(f -> f.getStatus().equals("Pending"))
                                                .count()));

                approvedLabel.setText(String.valueOf(
                                farmers.stream()
                                                .filter(f -> f.getStatus().equals("Approved"))
                                                .count()));

                rejectedLabel.setText(String.valueOf(
                                farmers.stream()
                                                .filter(f -> f.getStatus().equals("Rejected"))
                                                .count()));
        }

        // ================= PROFILE =================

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

        // ================= DUMMY DATA =================

        private void loadDummyData() {

                farmers.addAll(

                                new Farmer("F001", "Rahul Patil",
                                                "9876543210", "rahul@gmail.com",
                                                "Pune", "Kothrud", "3 Acres",
                                                "Wheat", "Male", "Drip",
                                                "2026-12-01", "Active"),

                                new Farmer("F002", "Sneha Jadhav",
                                                "9876543211", "sneha@gmail.com",
                                                "Satara", "Karad", "2 Acres",
                                                "Rice", "Female", "Canal",
                                                "2026-12-02", "Approved"),

                                new Farmer("F003", "Amit Shinde",
                                                "9876543212", "amit@gmail.com",
                                                "Nashik", "Sinnar", "5 Acres",
                                                "Onion", "Male", "Drip",
                                                "2026-12-03", "Pending"),

                                new Farmer("F004", "Priya More",
                                                "9876543213", "priya@gmail.com",
                                                "Kolhapur", "Karveer", "4 Acres",
                                                "Sugarcane", "Female", "Canal",
                                                "2026-12-04", "Active"),

                                new Farmer("F005", "Vikas Pawar",
                                                "9876543214", "vikas@gmail.com",
                                                "Sangli", "Miraj", "6 Acres",
                                                "Grapes", "Male", "Drip",
                                                "2026-12-05", "Rejected"),

                                new Farmer("F006", "Rohit Deshmukh",
                                                "9876543215", "rohit@gmail.com",
                                                "Pune", "Haveli", "3 Acres",
                                                "Tomato", "Male", "Sprinkler",
                                                "2026-12-06", "Approved"),

                                new Farmer("F007", "Pooja Kadam",
                                                "9876543216", "pooja@gmail.com",
                                                "Satara", "Wai", "2 Acres",
                                                "Soybean", "Female", "Rainfed",
                                                "2026-12-07", "Pending"),

                                new Farmer("F008", "Sagar Bhosale",
                                                "9876543217", "sagar@gmail.com",
                                                "Nashik", "Dindori", "5 Acres",
                                                "Grapes", "Male", "Drip",
                                                "2026-12-08", "Active"),

                                new Farmer("F009", "Neha Gaikwad",
                                                "9876543218", "neha@gmail.com",
                                                "Kolhapur", "Ichalkaranji", "3 Acres",
                                                "Rice", "Female", "Canal",
                                                "2026-12-09", "Approved"),

                                new Farmer("F010", "Akash Chavan",
                                                "9876543219", "akash@gmail.com",
                                                "Pune", "Katraj", "4 Acres",
                                                "Wheat", "Male", "Drip",
                                                "2026-12-10", "Pending"),

                                new Farmer("F011", "Kiran Patil",
                                                "9876543220", "kiran@gmail.com",
                                                "Satara", "Phaltan", "7 Acres",
                                                "Sugarcane", "Male", "Canal",
                                                "2026-12-11", "Active"),

                                new Farmer("F012", "Anjali More",
                                                "9876543221", "anjali@gmail.com",
                                                "Sangli", "Tasgaon", "2 Acres",
                                                "Turmeric", "Female", "Drip",
                                                "2026-12-12", "Rejected"),

                                new Farmer("F013", "Nitin Shinde",
                                                "9876543222", "nitin@gmail.com",
                                                "Nashik", "Yeola", "5 Acres",
                                                "Onion", "Male", "Rainfed",
                                                "2026-12-13", "Approved"),

                                new Farmer("F014", "Meena Pawar",
                                                "9876543223", "meena@gmail.com",
                                                "Pune", "Bhor", "3 Acres",
                                                "Vegetables", "Female", "Drip",
                                                "2026-12-14", "Active"),

                                new Farmer("F015", "Ajay Jadhav",
                                                "9876543224", "ajay@gmail.com",
                                                "Kolhapur", "Panhala", "6 Acres",
                                                "Rice", "Male", "Canal",
                                                "2026-12-15", "Pending"));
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

        // ================= MAIN =================

        public static void main(String[] args) {

                launch(args);
        }
}