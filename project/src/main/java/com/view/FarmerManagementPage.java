package com.view;

//import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.function.Consumer;
import com.config.FirebaseConfig;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.ListenerRegistration;

import io.grpc.netty.shaded.io.netty.handler.codec.socksx.v5.Socks5PasswordAuthRequestDecoder.State;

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

        private Label totalLabel;
        private Label activeLabel;
        private Label pendingLabel;

        private TableView<Farmer> farmerTable;
        private ListenerRegistration farmersRegistration;
        private ListenerRegistration farmPlansRegistration;
        private final java.util.Map<String, DocumentSnapshot> farmerDocuments = new java.util.concurrent.ConcurrentHashMap<>();
        private final java.util.Map<String, java.util.Map<String, Object>> farmerPlans = new java.util.concurrent.ConcurrentHashMap<>();

        public ScrollPane getPageContent() {
                ScrollPane page = createMainContent();
                loadFarmersFromFirestore();
                return page;
        }

        private void loadFarmersFromFirestore() {
                try {
                        FirebaseConfig.getFirebaseConfig();
                        farmersRegistration = FirebaseConfig.getFirestore().collection("users")
                                        .addSnapshotListener((snapshot, error) -> {
                                                if (error != null || snapshot == null) return;
                                                farmerDocuments.clear();
                                                for (DocumentSnapshot document : snapshot.getDocuments()) {
                                                        String role = text(document, "role", "userType", "accountType");
                                                        if (!"farmer".equalsIgnoreCase(role)) continue;
                                                        farmerDocuments.put(document.getId(), document);
                                                }
                                                publishFarmers();
                                        });
                        farmPlansRegistration = FirebaseConfig.getFirestore().collectionGroup("farmPlans")
                                        .addSnapshotListener((snapshot, error) -> {
                                                if (error != null || snapshot == null) return;
                                                farmerPlans.clear();
                                                for (DocumentSnapshot document : snapshot.getDocuments()) {
                                                        try {
                                                                String farmerId = document.getReference().getParent().getParent().getId();
                                                                java.util.Map<String, Object> data = document.getData();
                                                                if (data != null) farmerPlans.put(farmerId, data);
                                                        } catch (RuntimeException ignored) { }
                                                }
                                                publishFarmers();
                                        });
                } catch (RuntimeException error) {
                        farmers.clear();
                        updateCards();
                }
        }

        private void publishFarmers() {
                ObservableList<Farmer> liveFarmers = FXCollections.observableArrayList();
                for (DocumentSnapshot document : farmerDocuments.values()) {
                        java.util.Map<String, Object> plan = farmerPlans.getOrDefault(document.getId(), java.util.Map.of());
                        String status = text(document, "status", "accountStatus");
                        if (status.isBlank()) status = "Active";
                        String registered = text(document, "registrationDate", "createdAt");
                        if (registered.isBlank()) registered = document.getCreateTime().toDate().toString();
                        String landArea = firstNonBlank(
                                        text(document, "landAreaAcres", "land", "totalLand", "landArea"),
                                        mapText(plan, "landAreaAcres", "land", "totalLand", "landArea"));
                        liveFarmers.add(new Farmer(document.getId(), firstText(document, plan, "name", "fullName", "farmerName"),
                                firstText(document, plan, "mobile", "phone", "mobileNumber"), firstText(document, plan, "email"),
                                firstText(document, plan, "farmLocation", "city", "location", "district"),
                                firstText(document, plan, "village", "address"),
                                landArea,
                                firstText(document, plan, "cropName", "mainCrop", "crop"),
                                firstText(document, plan, "gender"), firstText(document, plan, "irrigation"),
                                registered, status));
                }
                javafx.application.Platform.runLater(() -> {
                        farmers.setAll(liveFarmers);
                        updateCards();
                });
        }

        private static String text(DocumentSnapshot document, String... fields) {
                for (String field : fields) {
                        Object rawValue = document.get(field);
                        if (rawValue != null && !rawValue.toString().isBlank()) return rawValue.toString().trim();
                }
                return "";
        }

        private static String firstNonBlank(String... values) {
                for (String value : values) {
                        if (value != null && !value.isBlank()) return value.trim();
                }
                return "";
        }

        private static String mapText(java.util.Map<String, Object> values, String... fields) {
                for (String field : fields) {
                        Object value = values.get(field);
                        if (value != null && !value.toString().isBlank()) return value.toString().trim();
                }
                return "";
        }

        private static String firstText(DocumentSnapshot document, String... fields) {
                String value = text(document, fields);
                return value.isBlank() ? "—" : value;
        }

        private static String firstText(DocumentSnapshot document, java.util.Map<String, Object> values,
                        String... fields) {
                String fromDocument = text(document, fields);
                if (!fromDocument.isBlank()) return fromDocument;
                for (String field : fields) {
                        Object value = values.get(field);
                        if (value != null && !value.toString().isBlank()) return value.toString().trim();
                }
                return "—";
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

                totalLabel = new Label("0");
                activeLabel = new Label("0");
                pendingLabel = new Label("0");

                cards.getChildren().addAll(

                                createCard("👨‍🌾", "Total Farmers",
                                                totalLabel, "#E5F2E3"),

                                createCard("🌱", "Active Farmers",
                                                activeLabel, "#DCEFE5"),

                                createCard("⏸", "Inactive Farmers",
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

                // Table

                createFarmerTable();

                section.getChildren().addAll(
                                title,
                                subtitle,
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

                nameCol.setCellValueFactory(data -> data.getValue().displayNameProperty());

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

                farmerTable.setItems(farmers);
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

                public javafx.beans.property.SimpleStringProperty displayNameProperty() {
                        String area = land.get() == null ? "" : land.get().trim();
                        if (area.isBlank()) return name;
                        String areaLabel = area.matches("[-+]?\\d+(\\.\\d+)?")
                                ? area + " acres" : area;
                        return new javafx.beans.property.SimpleStringProperty(
                                name.get() + " (" + areaLabel + ")");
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
