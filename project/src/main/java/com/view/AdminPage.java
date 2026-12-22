package com.view;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class AdminPage extends Application {

        private final String GREEN = "#176B45";
        private final String DARK_GREEN = "#10452F";
        private final String BG_COLOR = "#F5EBD7";
        private final String OLIVE_GREEN = "#64764B";
        private final String BORDER_COLOR = "#E8DFC8";
        private BorderPane root;
        private VBox dashboardContent;
        private FarmerManagementPage farmerManagementPage;
        private AdminNurseryManagement nurseryManagementPage;
        private AdminAccountVerification accountVerificationPage;
        private AdminCropProgress cropProgressPage;
        private AdminBuybackAgreements buybackPage;
        private AdminOrderPayments orderPaymentsPage;
        private AdminNotifications notificationsPage;
        private AdminSettings settingsPage;



        // =========================================
        // START APPLICATION
        // =========================================
        @Override
        public void start(Stage stage) {

                root = new BorderPane();

                root.setStyle(
                                "-fx-background-color: #F5EBD7;" +
                                                "-fx-border-color: #176B45;" +
                                                "-fx-border-width: 2;");

                // Fixed Sidebar
                VBox sidebar = createSidebar();

                sidebar.setPrefWidth(210);
                sidebar.setMinWidth(190);
                sidebar.setMaxWidth(210);

                root.setLeft(sidebar);

                // Fixed Header
                HBox header = createHeader();

                root.setTop(header);

                // =====================================
                // FIXED BANNER + SCROLLABLE CONTENT
                // =====================================

               dashboardContent = new VBox();

                dashboardContent.setMinWidth(0);
                dashboardContent.setFillWidth(true);

                dashboardContent.setStyle(
                                "-fx-background-color: #F5EBD7;");

                // Fixed Agriculture Banner
                HBox banner = createBanner();

                banner.setAlignment(Pos.CENTER);
                banner.setMaxWidth(Double.MAX_VALUE);
                banner.setMinWidth(0);

                VBox.setVgrow(banner, Priority.NEVER);
                VBox.setMargin(
                                banner,
                                new Insets(12, 15, 0, 15));

                // Scrollable Dashboard
                ScrollPane scrollPane = new ScrollPane();

                VBox dashboard = createDashboard();

                scrollPane.setContent(dashboard);

                scrollPane.setFitToWidth(true);
                scrollPane.setFitToHeight(false);

                scrollPane.setMinWidth(0);

                scrollPane.viewportBoundsProperty().addListener(
                                (obs, oldBounds, newBounds) -> dashboard.setPrefWidth(newBounds.getWidth()));

                scrollPane.setHbarPolicy(
                                ScrollPane.ScrollBarPolicy.NEVER);

                scrollPane.setVbarPolicy(
                                ScrollPane.ScrollBarPolicy.AS_NEEDED);

                scrollPane.setPannable(false);

                scrollPane.setStyle(
                                "-fx-background-color: #F5EBD7;" +
                                                "-fx-background: #F5EBD7;");

                // ScrollPane takes remaining space
                VBox.setVgrow(scrollPane, Priority.ALWAYS);

                // Add Banner outside ScrollPane
                dashboardContent.getChildren().addAll(
                                banner,
                                scrollPane);

                root.setCenter(dashboardContent);

                // =====================================

                Scene scene = new Scene(root, 1366, 768);

                stage.setTitle("KrushiNext - Admin Dashboard");

                stage.setScene(scene);

                stage.setMinWidth(900);
                stage.setMinHeight(600);

                stage.setResizable(true);

                stage.show();

                stage.setMaximized(true);
        }

        // =========================================
        // SIDEBAR
        // =========================================

        private VBox createSidebar() {

                VBox sidebar = new VBox(7);

                sidebar.setPrefWidth(210);
                sidebar.setMinWidth(190);
                sidebar.setMaxWidth(210);

                sidebar.setPadding(
                                new Insets(20, 12, 20, 12));

                // Sidebar Background Image
                ImageView sidebarBackground = loadImage(
                                "/assets/images/sidebar.png",
                                210,
                                900);

                if (sidebarBackground != null) {

                        BackgroundImage bg = new BackgroundImage(
                                        sidebarBackground.getImage(),
                                        BackgroundRepeat.NO_REPEAT,
                                        BackgroundRepeat.NO_REPEAT,
                                        BackgroundPosition.CENTER,
                                        new BackgroundSize(
                                                        210,
                                                        900,
                                                        false,
                                                        false,
                                                        false,
                                                        false));

                        sidebar.setBackground(new Background(bg));

                } else {

                        sidebar.setStyle(
                                        "-fx-background-color: " + DARK_GREEN + ";");
                }

                // Logo Section
                VBox logoBox = new VBox(8);

                logoBox.setAlignment(Pos.CENTER);

                logoBox.setPadding(
                                new Insets(5, 0, 12, 0));

                ImageView logo = loadImage(
                                "/assets/images/logo.png",
                                75,
                                75);

                Label title = new Label("KrushiNext");

                title.setFont(
                                Font.font("Arial", FontWeight.BOLD, 25));

                title.setTextFill(Color.WHITE);

                Label subtitle = new Label(
                                "Grow Smarter, Farm Greener.");

                subtitle.setStyle(
                                "-fx-text-fill: #D5EAD9;");

                if (logo != null) {
                        logoBox.getChildren().add(logo);
                }

                logoBox.getChildren().addAll(
                                title,
                                subtitle);

                sidebar.getChildren().add(logoBox);

                // Sidebar Menu
                String[] menuItems = {

                                "⌂   Dashboard",
                                "🚜   Farmer Management",
                                "🌱   Nursery Management",
                                "✓   Account Verification",
                                "▥   Crop Progress",
                                "🤝   Buyback Agreements",
                                "🛒   Orders & Payments",
                                "♧   Notifications",
                                "⚙   Settings",
                                "⇥   Logout"
                };
                for (int i = 0; i < menuItems.length; i++) {

    Label item = new Label(menuItems[i]);

    item.setMaxWidth(Double.MAX_VALUE);

    item.setPadding(new Insets(9, 8, 9, 10));

    item.setFont(Font.font("Arial", 13));

    item.setTextFill(Color.WHITE);

    item.setStyle("-fx-background-radius: 8;");

    if (i == 0) {

        item.setStyle(
                "-fx-background-color: #278454;" +
                "-fx-background-radius: 8;");

    } else {

        item.setOnMouseEntered(e -> item.setStyle(
                "-fx-background-color: #246B4C;" +
                "-fx-background-radius: 8;"));

        item.setOnMouseExited(e -> item.setStyle(
                "-fx-background-color: transparent;"));
    }
    // Navigation Click Event
item.setOnMouseClicked(e -> {

    if (item.getText().contains("Dashboard")) {

        root.setCenter(dashboardContent);

    }

    else if (item.getText().contains("Farmer Management")) {

        if (farmerManagementPage == null) {

            farmerManagementPage = new FarmerManagementPage();

        }

        root.setCenter(
                farmerManagementPage.getPageContent()
        );

    }

    else if (item.getText().contains("Nursery Management")) {

        if (nurseryManagementPage == null) {

            nurseryManagementPage = new AdminNurseryManagement();

            nurseryManagementPage.setBackAction(() -> {

                root.setCenter(dashboardContent);

            });

        }

        root.setCenter(
                nurseryManagementPage.getPageContent()
        );

    }
    else if (item.getText().contains("Account Verification")) {

    if (accountVerificationPage == null) {
        accountVerificationPage = new AdminAccountVerification();
    }

    root.setCenter(accountVerificationPage.getPageContent());
}
else if (item.getText().contains("Crop Progress")) {

    if (cropProgressPage == null) {

        cropProgressPage = new AdminCropProgress();

    }

    root.setCenter(cropProgressPage.getPageContent());

}
else if (item.getText().contains("Buyback Agreements")) {

    System.out.println("Buyback Clicked!");

    try {


        if (buybackPage == null) {

            buybackPage = new AdminBuybackAgreements();

        }

        root.setCenter(
                buybackPage.getPageContent()
        );

        System.out.println("Buyback Page Opened!");

    } catch (Exception ex) {

        ex.printStackTrace();

    }

}
else if (item.getText().contains("Orders & Payments")) {

    try {

        if (orderPaymentsPage == null) {
            orderPaymentsPage = new AdminOrderPayments();
        }

        root.setCenter(orderPaymentsPage.getPageContent());

    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
else if (item.getText().contains("Notifications")) {

    if (notificationsPage == null) {

        notificationsPage = new AdminNotifications();

    }

    root.setCenter(notificationsPage.getPageContent());

}

else if (item.getText().contains("Settings")) {

    if (settingsPage == null) {

        settingsPage = new AdminSettings();

    }

    root.setCenter(settingsPage.getPageContent());

}
else if (item.getText().contains("Logout")) {

    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

    alert.setTitle("Logout Confirmation");
    alert.setHeaderText("Are you sure you want to logout?");
    alert.setContentText("Do you want to exit KrushiNext Admin Panel?");

    ButtonType yesButton = new ButtonType("Yes");
    ButtonType noButton = new ButtonType("No");

    alert.getButtonTypes().setAll(yesButton, noButton);

    alert.showAndWait().ifPresent(response -> {

        if (response == yesButton) {
            javafx.application.Platform.exit();
        }

    });
}


});

    

    item.setStyle(item.getStyle() + "-fx-cursor: hand;");

    sidebar.getChildren().add(item);
}

               

                // Space before Logout button
                Region spacer = new Region();

                VBox.setVgrow(spacer, Priority.ALWAYS);

                // Remove Logout from its current position
                Label logout = (Label) sidebar.getChildren()
                                .remove(sidebar.getChildren().size() - 1);

                // Add flexible space and Logout
                sidebar.getChildren().add(spacer);
                sidebar.getChildren().add(logout);

                sidebar.setStyle(
                                sidebar.getStyle() +
                                                "-fx-border-color: transparent #E8DFC8 transparent transparent;" +
                                                "-fx-border-width: 0 2 0 0;");

                return sidebar;
        }

        // =========================================
        // HEADER
        // =========================================

        private HBox createHeader() {

                HBox header = new HBox(20);

                header.setAlignment(Pos.CENTER_LEFT);

                header.setPadding(
                                new Insets(12, 25, 12, 25));

                header.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-border-color: #E3EDE4;" +
                                                "-fx-border-width: 0 0 1 0;");

                Label menu = new Label("☰");

                menu.setFont(Font.font(25));

                menu.setTextFill(Color.web(GREEN));

                VBox welcome = new VBox(3);

                Label heading = new Label(
                                "Welcome Back, Admin! 🌱");

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 21));

                heading.setTextFill(Color.web(DARK_GREEN));

                Label description = new Label(
                                "Manage. Monitor. Grow Together.");

                description.setTextFill(Color.GRAY);

                description.setFont(Font.font(12));

                description.setTextFill(Color.web(OLIVE_GREEN));

                welcome.getChildren().addAll(
                                heading,
                                description);

                Region spacer = new Region();

                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label notification = new Label("🔔  3");

                notification.setFont(Font.font(19));

                Label admin = new Label("👤  Admin  ⌄");

                admin.setStyle(
                                "-fx-background-color: #EAF5E9;" +
                                                "-fx-padding: 11 18;" +
                                                "-fx-background-radius: 25;" +
                                                "-fx-font-weight: bold;");

                header.getChildren().addAll(
                                menu,
                                welcome,
                                spacer,
                                notification,
                                admin);

                return header;
        }

        // =========================================
        // MAIN DASHBOARD
        // =========================================

        private VBox createDashboard() {

                VBox dashboard = new VBox(12);

                dashboard.setPadding(
                                new Insets(12, 15, 15, 15));

                dashboard.setFillWidth(true);

                dashboard.setMinWidth(0);

                dashboard.setMaxWidth(Double.MAX_VALUE);

                dashboard.setStyle(
                                "-fx-background-color: " + BG_COLOR + ";");
                dashboard.getChildren().addAll(
                                createStatisticsCards(),
                                createLineChart(),
                                createUserDistribution(),
                                createQuickActions(),
                                createRecentRegistrations(),
                                createUpcomingFarmVisits());

                Label footer = new Label(
                                "© 2026 KrushiNext | Grow Smarter, Farm Greener.");

                footer.setMaxWidth(Double.MAX_VALUE);

                footer.setAlignment(Pos.CENTER);

                footer.setPadding(new Insets(8));

                footer.setStyle(
                                "-fx-text-fill: #647568; -fx-font-size: 11;");

                dashboard.getChildren().add(footer);

                return dashboard;
        }

        // =========================================
        // USER DISTRIBUTION
        // =========================================

        private VBox createUserDistribution() {

                VBox section = new VBox(9);

                section.setPadding(new Insets(12));

                section.setMaxWidth(Double.MAX_VALUE);

                section.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 14;" +
                                                "-fx-border-color: #E8DFC8;" +
                                                "-fx-border-width: 1.2;" +
                                                "-fx-border-radius: 14;" +
                                                "-fx-effect: dropshadow(three-pass-box, rgba(30,80,45,0.07), 8, 0, 0, 3);");

                Label title = new Label("USER DISTRIBUTION");

                title.setStyle(
                                "-fx-font-size: 17px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #10452F;");

                PieChart chart = new PieChart();

                chart.getData().addAll(
                                new PieChart.Data("Farmers", 650),
                                new PieChart.Data("Buyers", 280),
                                new PieChart.Data("Nurseries", 180),
                                new PieChart.Data("Other Users", 138));

                chart.setTitle("Registered Users");

                chart.setLegendVisible(true);

                chart.setLabelsVisible(true);

                chart.setPrefHeight(190);

                chart.setMinWidth(0);

                chart.setMaxWidth(Double.MAX_VALUE);

                section.getChildren().addAll(
                                title,
                                chart);

                return section;
        }

        // =========================================
        // UPCOMING FARM VISITS
        // =========================================

        private VBox createUpcomingFarmVisits() {

                VBox section = new VBox(9);

                section.setPadding(new Insets(12));

                section.setMaxWidth(Double.MAX_VALUE);

                section.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 14;" +
                                                "-fx-border-color: #E8DFC8;" +
                                                "-fx-border-width: 1.2;" +
                                                "-fx-border-radius: 14;" +
                                                "-fx-effect: dropshadow(three-pass-box, rgba(30,80,45,0.07), 8, 0, 0, 3);");

                Label title = new Label("UPCOMING FARM VISITS");

                title.setStyle(
                                "-fx-font-size: 17px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #10452F;");

                TableView<String[]> table = new TableView<>();

                TableColumn<String[], String> farmerColumn = new TableColumn<>("Farmer Name");

                farmerColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                                data.getValue()[0]));

                TableColumn<String[], String> locationColumn = new TableColumn<>("Location");

                locationColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                                data.getValue()[1]));

                TableColumn<String[], String> dateColumn = new TableColumn<>("Visit Date");

                dateColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                                data.getValue()[2]));

                TableColumn<String[], String> purposeColumn = new TableColumn<>("Purpose");

                purposeColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                                data.getValue()[3]));

                TableColumn<String[], String> statusColumn = new TableColumn<>("Status");

                statusColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                                data.getValue()[4]));

                table.getColumns().addAll(
                                farmerColumn,
                                locationColumn,
                                dateColumn,
                                purposeColumn,
                                statusColumn);

                table.setItems(FXCollections.observableArrayList(
                                new String[] {
                                                "Rahul Patil",
                                                "Pune",
                                                "20 Dec 2026",
                                                "Crop Inspection",
                                                "Scheduled"
                                },

                                new String[] {
                                                "Amit Shinde",
                                                "Satara",
                                                "22 Dec 2026",
                                                "Soil Checking",
                                                "Pending"
                                },

                                new String[] {
                                                "Sneha Jadhav",
                                                "Nashik",
                                                "24 Dec 2026",
                                                "Farm Monitoring",
                                                "Scheduled"
                                },

                                new String[] {
                                                "Rohit Pawar",
                                                "Baramati",
                                                "26 Dec 2026",
                                                "Crop Progress",
                                                "Pending"
                                }));

                table.setColumnResizePolicy(
                                TableView.CONSTRAINED_RESIZE_POLICY);

                table.setPrefHeight(150);

                table.setMinWidth(0);

                table.setMaxWidth(Double.MAX_VALUE);

                section.getChildren().addAll(
                                title,
                                table);

                return section;
        }

        // =========================================
        // STATISTICS GRID
        // =========================================

        private GridPane createStatisticsCards() {

                GridPane stats = new GridPane();

                stats.setHgap(9);

                stats.setVgap(9);

                stats.setMaxWidth(Double.MAX_VALUE);

                String[][] cardData = {

                                { "👥", "1,248", "Total Users", "+5%", "#E5F6E5" },

                                { "◷", "124", "Pending Approvals", "+12%", "#FFF5D9" },

                                { "🌱", "36", "Total Crops", "+1%", "#E5F6E5" },

                                { "▦", "42", "Scheduled Visits", "+8%", "#E5F0FF" },

                                { "🛒", "820", "Completed Transactions", "+12%", "#F0E9FC" },

                                { "🤝", "18", "Buyback Agreements", "+3%", "#E5F6EF" }
                };

                for (int i = 0; i < cardData.length; i++) {

                        VBox card = createStatCard(
                                        cardData[i][0],
                                        cardData[i][1],
                                        cardData[i][2],
                                        cardData[i][3],
                                        cardData[i][4]);

                        card.setMaxWidth(Double.MAX_VALUE);

                        card.setMinWidth(0);

                        GridPane.setHgrow(card, Priority.ALWAYS);

                        stats.add(
                                        card,
                                        i % 3,
                                        i / 3);
                }

                for (int i = 0; i < 3; i++) {

                        ColumnConstraints column = new ColumnConstraints();

                        column.setPercentWidth(33.33);

                        column.setHgrow(Priority.ALWAYS);

                        column.setMinWidth(0);

                        stats.getColumnConstraints().add(column);
                }

                return stats;
        }

        // =========================================
        // BANNER
        // =========================================
        private HBox createBanner() {

                HBox banner = new HBox();

                banner.setAlignment(Pos.CENTER);

                // Banner Height
                banner.setPrefHeight(135);
                banner.setMinHeight(135);
                banner.setMaxHeight(135);

                banner.setMaxWidth(Double.MAX_VALUE);

                banner.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 12;");

                ImageView background = loadImage(
                                "/assets/images/agriculturebg.png",
                                1200,
                                135);

                if (background != null) {

                        // Fill complete banner
                        background.setPreserveRatio(false);

                        background.setFitHeight(135);

                        background.fitWidthProperty().bind(
                                        banner.widthProperty());

                        background.setSmooth(true);

                        banner.getChildren().add(background);

                        // Rounded corners
                        Rectangle clip = new Rectangle();

                        clip.widthProperty().bind(
                                        banner.widthProperty());

                        clip.setHeight(135);

                        clip.setArcWidth(20);
                        clip.setArcHeight(20);

                        banner.setClip(clip);

                } else {

                        banner.setStyle(
                                        "-fx-background-color: #DCEED6;" +
                                                        "-fx-background-radius: 12;");
                }

                return banner;
        }

        // =========================================
        // STATISTICS CARD
        // =========================================
        private VBox createStatCard(
                        String icon,
                        String number,
                        String title,
                        String growth,
                        String color) {

                VBox card = new VBox();

                card.setAlignment(Pos.CENTER_LEFT);

                card.setPadding(
                                new Insets(12, 15, 12, 15));

                card.setPrefHeight(100);
                card.setMinHeight(95);
                card.setMaxHeight(105);

                card.setMaxWidth(Double.MAX_VALUE);

                card.setStyle(
                                "-fx-background-color: " + color + ";" +
                                                "-fx-background-radius: 14;" +
                                                "-fx-border-color: #D5E5D7;" +
                                                "-fx-border-width: 1;" +
                                                "-fx-border-radius: 14;" +
                                                "-fx-effect: dropshadow(three-pass-box, rgba(30,80,45,0.08), 7, 0, 0, 2);");

                // Icon
                Label iconLabel = new Label(icon);

                iconLabel.setFont(Font.font(22));

                iconLabel.setAlignment(Pos.CENTER);

                iconLabel.setMinSize(42, 42);
                iconLabel.setPrefSize(42, 42);
                iconLabel.setMaxSize(42, 42);

                iconLabel.setStyle(
                                "-fx-background-color: rgba(255,255,255,0.75);" +
                                                "-fx-background-radius: 12;");

                // Number
                Label count = new Label(number);

                count.setFont(
                                Font.font("Arial", FontWeight.BOLD, 21));

                count.setTextFill(Color.web(DARK_GREEN));

                // Title
                Label name = new Label(title);

                name.setFont(
                                Font.font("Arial", 12));

                name.setTextFill(Color.web("#455447"));

                name.setWrapText(true);

                // Growth
                Label percentage = new Label("↑ " + growth);

                percentage.setTextFill(Color.web(GREEN));

                percentage.setFont(
                                Font.font("Arial", FontWeight.BOLD, 11));

                // Text Section
                VBox details = new VBox(3);

                details.setAlignment(Pos.CENTER_LEFT);

                details.getChildren().addAll(
                                count,
                                name,
                                percentage);

                // Main Card Layout
                HBox content = new HBox(13);

                content.setAlignment(Pos.CENTER_LEFT);

                content.getChildren().addAll(
                                iconLabel,
                                details);

                card.getChildren().add(content);

                return card;
        }

        // =========================================
        // OVERALL STATISTICS CHART
        // =========================================

        private VBox createLineChart() {

                VBox box = createPanel();

                Label heading = new Label(
                                "📊  Overall Statistics");

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 15));

                heading.setTextFill(Color.web(DARK_GREEN));

                CategoryAxis xAxis = new CategoryAxis();

                xAxis.setLabel("Months");

                NumberAxis yAxis = new NumberAxis();

                yAxis.setLabel("Activity");

                LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);

                chart.setLegendVisible(true);

                chart.setMinWidth(0);

                chart.setAnimated(false);

                chart.setCreateSymbols(true);

                chart.setPrefHeight(175);

                chart.setMinHeight(165);

                chart.setMaxWidth(Double.MAX_VALUE);

                chart.setMinWidth(0);

                chart.setMaxWidth(Double.MAX_VALUE);

                chart.setPrefHeight(175);

                chart.setMinHeight(160);

                chart.setAnimated(false);

                XYChart.Series<String, Number> users = new XYChart.Series<>();

                users.setName("Users");

                users.getData().addAll(
                                new XYChart.Data<>("Jul", 420),
                                new XYChart.Data<>("Aug", 650),
                                new XYChart.Data<>("Sep", 750),
                                new XYChart.Data<>("Oct", 790),
                                new XYChart.Data<>("Nov", 830),
                                new XYChart.Data<>("Dec", 950));

                XYChart.Series<String, Number> transactions = new XYChart.Series<>();

                transactions.setName("Transactions");

                transactions.getData().addAll(
                                new XYChart.Data<>("Jul", 250),
                                new XYChart.Data<>("Aug", 430),
                                new XYChart.Data<>("Sep", 510),
                                new XYChart.Data<>("Oct", 570),
                                new XYChart.Data<>("Nov", 610),
                                new XYChart.Data<>("Dec", 720));

                // Only Users and Transactions
                chart.getData().addAll(
                                users,
                                transactions);

                box.getChildren().addAll(
                                heading,
                                chart);

                box.setMaxWidth(Double.MAX_VALUE);

                box.setMinWidth(0);

                return box;
        }

        // =========================================
        // QUICK ACTIONS
        // =========================================

        private VBox createQuickActions() {

                VBox box = createPanel();

                Label heading = new Label(
                                "⚡ Quick Actions");

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 15));

                heading.setTextFill(Color.web(DARK_GREEN));

                GridPane grid = new GridPane();

                grid.setHgap(10);

                grid.setVgap(10);

                grid.setMaxWidth(Double.MAX_VALUE);

                String[][] actions = {

                                { "🌱", "Add Crop" },
                                { "✓", "Verify Users" },
                                { "▦", "Schedule Visit" },
                                { "🛒", "View Orders" },
                                { "🤝", "Manage Buyers" },
                                { "!", "Check Complaints" }
                };

                for (int i = 0; i < actions.length; i++) {

                        VBox button = new VBox(6);

                        button.setAlignment(Pos.CENTER);

                        button.setPadding(
                                        new Insets(7, 5, 7, 5));

                        button.setMinHeight(56);

                        button.setMaxWidth(Double.MAX_VALUE);

                        button.setStyle(
                                        "-fx-background-color: #E6F5E4;" +
                                                        "-fx-background-radius: 10;" +
                                                        "-fx-border-color: #D9EBD7;" +
                                                        "-fx-border-radius: 10;");

                        Label icon = new Label(actions[i][0]);

                        icon.setFont(Font.font(17));

                        Label name = new Label(actions[i][1]);

                        name.setFont(Font.font(10));

                        name.setWrapText(true);

                        name.setAlignment(Pos.CENTER);

                        button.getChildren().addAll(
                                        icon,
                                        name);

                        button.setOnMouseEntered(e -> button.setStyle(
                                        "-fx-background-color: #CBE9CB;" +
                                                        "-fx-background-radius: 10;" +
                                                        "-fx-border-color: #A9D5A7;" +
                                                        "-fx-border-radius: 10;"));

                        button.setOnMouseExited(e -> button.setStyle(
                                        "-fx-background-color: #E6F5E4;" +
                                                        "-fx-background-radius: 10;" +
                                                        "-fx-border-color: #D9EBD7;" +
                                                        "-fx-border-radius: 10;"));

                        button.setMinWidth(0);

                        button.setMaxWidth(Double.MAX_VALUE);

                        GridPane.setHgrow(button, Priority.ALWAYS);

                        grid.add(
                                        button,
                                        i % 2,
                                        i / 2);

                        grid.setMinWidth(0);

                        grid.setMaxWidth(Double.MAX_VALUE);
                }

                for (int i = 0; i < 2; i++) {

                        ColumnConstraints column = new ColumnConstraints();

                        column.setPercentWidth(50);

                        column.setHgrow(Priority.ALWAYS);

                        column.setMinWidth(0);

                        grid.getColumnConstraints().add(column);
                }

                box.getChildren().addAll(
                                heading,
                                grid);

                return box;
        }

        // =========================================
        // RECENT REGISTRATIONS
        // =========================================

        private VBox createRecentRegistrations() {

                VBox box = createPanel();

                Label heading = new Label(
                                "👥  Recent Registrations");

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 15));

                TableView<String[]> table = new TableView<>();

                table.setPlaceholder(
                                new Label("No registrations available"));

                String[] columns = {

                                "Name",
                                "Role",
                                "Location",
                                "Status"
                };

                for (int i = 0; i < columns.length; i++) {

                        final int index = i;

                        TableColumn<String[], String> column = new TableColumn<>(columns[i]);

                        column.setCellValueFactory(data ->

                        new javafx.beans.property.SimpleStringProperty(
                                        data.getValue()[index]));

                        table.getColumns().add(column);
                }

                table.getItems().addAll(

                                new String[] {
                                                "Rohit Patil",
                                                "Farmer",
                                                "Pune",
                                                "Pending"
                                },

                                new String[] {
                                                "Sneha Deshmukh",
                                                "Nursery",
                                                "Satara",
                                                "Pending"
                                },

                                new String[] {
                                                "Ajay Kale",
                                                "Buyer",
                                                "Solapur",
                                                "Approved"
                                },

                                new String[] {
                                                "Priya Pawar",
                                                "Farmer",
                                                "Nashik",
                                                "Approved"
                                });

                table.setPrefHeight(145);

                table.setMinHeight(135);

                table.setMinWidth(0);

                table.setMaxWidth(Double.MAX_VALUE);

                table.setColumnResizePolicy(
                                TableView.CONSTRAINED_RESIZE_POLICY);

                table.setColumnResizePolicy(
                                TableView.CONSTRAINED_RESIZE_POLICY);

                box.getChildren().addAll(
                                heading,
                                table);

                return box;
        }

        // =========================================
        // COMMON PANEL
        // =========================================

        private VBox createPanel() {

                VBox panel = new VBox(9);

                panel.setPadding(new Insets(12));

                panel.setMinWidth(0);

                panel.setMaxWidth(Double.MAX_VALUE);

                panel.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 14;" +
                                                "-fx-border-color: #E8DFC8;" +
                                                "-fx-border-width: 1;" +
                                                "-fx-border-radius: 14;" +
                                                "-fx-effect: dropshadow(three-pass-box, rgba(30,80,45,0.06), 6, 0, 0, 2);");

                return panel;
        }

        // =========================================
        // IMAGE LOADER
        // =========================================

        private ImageView loadImage(
                        String path,
                        double width,
                        double height) {

                try {

                        var resource = getClass().getResource(path);

                        if (resource == null) {

                                System.out.println(
                                                "Image not found: " + path);

                                return null;
                        }

                        Image image = new Image(
                                        resource.toExternalForm());

                        if (image.isError()) {

                                System.out.println(
                                                "Image loading error: " + path);

                                return null;
                        }

                        ImageView imageView = new ImageView(image);

                        imageView.setFitWidth(width);

                        imageView.setFitHeight(height);

                        imageView.setPreserveRatio(true);

                        imageView.setSmooth(true);

                        return imageView;

                } catch (Exception e) {

                        System.out.println(
                                        "Unable to load image: " + path);

                        return null;
                }
        }

}