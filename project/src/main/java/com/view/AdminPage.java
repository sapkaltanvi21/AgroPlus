package com.view;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AdminPage extends Application {

        private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
        private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
        private final String BG_COLOR = KrushiNextTheme.BACKGROUND;
        private final String OLIVE_GREEN = KrushiNextTheme.MUTED_TEXT;
        private final String BORDER_COLOR = KrushiNextTheme.BORDER_GREEN;
        private BorderPane root;
        private VBox dashboardContent;
        private VBox mainArea;
        private StackPane pageHost;
        private Label activeNavItem;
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

                show(stage);
        }

        public void show(Stage stage) {

                root = new BorderPane();

                KrushiNextTheme.applyRoot(root);

                // Fixed Sidebar
                VBox sidebar = createSidebar();

                sidebar.setPrefWidth(255);
                sidebar.setMinWidth(255);
                sidebar.setMaxWidth(255);

                root.setLeft(sidebar);

                // Keep the header above the page area, beside the fixed sidebar.
                mainArea = new VBox();
                mainArea.setMinWidth(0);
                KrushiNextTheme.applyDashboardBackground(mainArea);

                HBox header = createHeader();
                pageHost = new StackPane();
                pageHost.setMinSize(0, 0);
                pageHost.setStyle(KrushiNextTheme.SCROLL_CONTENT_STYLE);
                VBox.setVgrow(pageHost, Priority.ALWAYS);
                mainArea.getChildren().addAll(header, pageHost);
                root.setCenter(mainArea);

                // =====================================
                // FIXED BANNER + SCROLLABLE CONTENT
                // =====================================

               dashboardContent = new VBox();

                dashboardContent.setMinWidth(0);
                dashboardContent.setFillWidth(true);

                KrushiNextTheme.applyDashboardBackground(dashboardContent);
                // Farmer Dashboard-style layout: keep the content clean,
                // spacious and directly connected to the shared background.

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
                                ScrollPane.ScrollBarPolicy.NEVER);

                scrollPane.setPannable(true);
                scrollPane.setStyle(KrushiNextTheme.SCROLL_PANE_STYLE);
                scrollPane.setBackground(Background.EMPTY);

                // ScrollPane takes remaining space
                VBox.setVgrow(scrollPane, Priority.ALWAYS);

                // Scrollable dashboard fills the complete content area.
                dashboardContent.getChildren().add(scrollPane);

                showPage(dashboardContent);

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

                VBox sidebar = new VBox(12);

                sidebar.setPrefWidth(255);
                sidebar.setMinWidth(255);
                sidebar.setMaxWidth(255);

                sidebar.setPadding(
                                new Insets(22, 14, 20, 14));

                // Theme Sidebar Background
KrushiNextTheme.applySidebar(sidebar);

                // Match the Farmer Dashboard text logo and portal label.
                VBox logoBox = new VBox(4);
                logoBox.setPadding(new Insets(5, 8, 20, 8));

                Label title = new Label("KrushiNext");
                title.setFont(Font.font("Arial", FontWeight.BOLD, 25));
                title.setTextFill(Color.WHITE);

                Label subtitle = new Label("ADMIN PORTAL");
                subtitle.setStyle(
                                "-fx-text-fill: " + KrushiNextTheme.LIGHT_GREEN + ";" +
                                "-fx-font-size: 11px;" +
                                "-fx-font-weight: bold;");

                logoBox.getChildren().addAll(title, subtitle);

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

    if (i == 0) sidebar.getChildren().add(createSidebarHeading("OVERVIEW"));
    if (i == 1) sidebar.getChildren().add(createSidebarHeading("MANAGEMENT"));
    if (i == 7) sidebar.getChildren().add(createSidebarHeading("ADMIN TOOLS"));

    Label item = new Label(menuItems[i]);

    item.setMaxWidth(Double.MAX_VALUE);

    item.setPadding(new Insets(10, 11, 10, 13));

    item.setFont(Font.font("Arial", 13));

    item.setTextFill(Color.WHITE);
    item.setStyle(KrushiNextTheme.NAV_BUTTON_STYLE);

    if (i == 0) {

      activeNavItem = item;
      item.setStyle(KrushiNextTheme.ACTIVE_NAV_STYLE);

    } else {
        item.setOnMouseEntered(e -> {
    if (item != activeNavItem && !item.getText().contains("Logout")) {
        item.setStyle(KrushiNextTheme.NAV_BUTTON_HOVER_STYLE);
    }
});

      item.setOnMouseExited(e -> {
    if (item != activeNavItem && !item.getText().contains("Logout")) {
        item.setStyle(KrushiNextTheme.NAV_BUTTON_STYLE);
    }
});

    }
    // Navigation Click Event
item.setOnMouseClicked(e -> {

    if (!item.getText().contains("Logout")) {
        if (activeNavItem != null) {
            activeNavItem.setStyle(KrushiNextTheme.NAV_BUTTON_STYLE);
        }
        activeNavItem = item;
        item.setStyle(KrushiNextTheme.ACTIVE_NAV_STYLE);
    }

    if (item.getText().contains("Dashboard")) {

        showPage(dashboardContent);

    }

    else if (item.getText().contains("Farmer Management")) {

        if (farmerManagementPage == null) {

            farmerManagementPage = new FarmerManagementPage();

        }

                showPage(
                farmerManagementPage.getPageContent()
        );

    }

    else if (item.getText().contains("Nursery Management")) {

        if (nurseryManagementPage == null) {

            nurseryManagementPage = new AdminNurseryManagement();

            nurseryManagementPage.setBackAction(() -> {

                showPage(dashboardContent);

            });

        }

        showPage(
                nurseryManagementPage.getPageContent()
        );

    }
    else if (item.getText().contains("Account Verification")) {

    if (accountVerificationPage == null) {
        accountVerificationPage = new AdminAccountVerification();
    }

    showPage(accountVerificationPage.getPageContent());
}
else if (item.getText().contains("Crop Progress")) {

    if (cropProgressPage == null) {

        cropProgressPage = new AdminCropProgress();

    }

    showPage(cropProgressPage.getPageContent());

}
else if (item.getText().contains("Buyback Agreements")) {

    System.out.println("Buyback Clicked!");

    try {


        if (buybackPage == null) {

            buybackPage = new AdminBuybackAgreements();

        }

        showPage(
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

        showPage(orderPaymentsPage.getPageContent());

    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
else if (item.getText().contains("Notifications")) {

    if (notificationsPage == null) {

        notificationsPage = new AdminNotifications();

    }

    showPage(notificationsPage.getPageContent());

}

else if (item.getText().contains("Settings")) {

    if (settingsPage == null) {

        settingsPage = new AdminSettings();

    }

    showPage(settingsPage.getPageContent());

}else if (item.getText().contains("Logout")) {

    Stage currentStage = (Stage) item.getScene().getWindow();
    showLogoutConfirmation(currentStage);
}

});

    item.setStyle(item.getStyle() + "-fx-cursor: hand;");
    sidebar.getChildren().add(item);
}

                // Space before Logout button
                Region spacer = new Region();
                VBox.setVgrow(spacer, Priority.ALWAYS);

                Label logout = (Label) sidebar.getChildren()
                                .remove(sidebar.getChildren().size() - 1);
                sidebar.getChildren().add(spacer);
                sidebar.getChildren().add(logout);

                sidebar.setStyle(
                                sidebar.getStyle() +
                                                "-fx-border-color: transparent " + KrushiNextTheme.BORDER_GREEN + " transparent transparent;" +
                                                "-fx-border-width: 0 2 0 0;");

                return sidebar;
        }

        private void showLogoutConfirmation(Stage currentStage) {
    Stage popupStage = new Stage();
    popupStage.initStyle(StageStyle.TRANSPARENT);
    popupStage.initOwner(currentStage);
    popupStage.initModality(Modality.APPLICATION_MODAL);
    popupStage.setResizable(false);

    VBox content = new VBox(18);
    content.setAlignment(Pos.CENTER);
    content.setPadding(new Insets(30));
    content.setPrefSize(550, 400);
    content.setStyle(
        "-fx-background-color: " + KrushiNextTheme.DARK_GREEN + ";" +
        "-fx-background-radius: 20;" +
        "-fx-background-insets: 0;" +
        "-fx-border-color: transparent;" +
        "-fx-border-width: 0;"
    );

    Label icon = new Label("⇥");
    icon.setStyle(
        "-fx-font-size: 42px;" +
        "-fx-text-fill: " + KrushiNextTheme.LIGHT_GREEN + ";"
    );

    Label title = new Label("Are you sure?");
    title.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";"
    );

    Label question = new Label("Do you want to log out?");
    question.setStyle(
        "-fx-font-size: 24px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.LIGHT_GREEN + ";"
    );

    Label description = new Label(
        "Your work with KrushiNext is important to us.\n" +
        "Are you sure you want to leave your dashboard?"
    );
    description.setAlignment(Pos.CENTER);
    description.setStyle(
        "-fx-font-size: 16px;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-text-alignment: center;"
    );

    Button confirmButton = new Button("Yes, Logout");
    confirmButton.setPrefSize(145, 48);
    confirmButton.setStyle(
        "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 25;"
    );

    Button cancelButton = new Button("Cancel");
    cancelButton.setPrefSize(145, 48);
    cancelButton.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-font-size: 15px;" +
        "-fx-border-color: " + KrushiNextTheme.BORDER_GREEN + ";" +
        "-fx-border-radius: 20;" +
        "-fx-background-radius: 25;"
    );

    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.getChildren().addAll(confirmButton, cancelButton);
    content.getChildren().addAll(icon, title, question, description, buttonBox);

    Scene popupScene = new Scene(content);
    popupScene.setFill(Color.TRANSPARENT);
    popupStage.setScene(popupScene);

    cancelButton.setOnAction(e -> popupStage.close());
    confirmButton.setOnAction(e -> {
        popupStage.close();
        new HomePage().show(currentStage);
    });

    popupStage.showAndWait();
}

        private Label createSidebarHeading(String text) {
                Label heading = new Label(text);
                heading.setPadding(new Insets(8, 10, 2, 12));
                heading.setMaxWidth(Double.MAX_VALUE);
                heading.setStyle(
                                "-fx-text-fill: " + KrushiNextTheme.LIGHT_GREEN + ";" +
                                "-fx-font-size: 10px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-letter-spacing: 1.2px;");
                return heading;
        }

        private void showPage(Node page) {
                if (pageHost == null || page == null) {
                        return;
                }
                if (pageHost.getChildren().size() == 1
                                && pageHost.getChildren().get(0) == page) {
                        return;
                }
                pageHost.getChildren().setAll(page);
                StackPane.setAlignment(page, Pos.TOP_LEFT);
        }

        // =========================================
        // HEADER
        // =========================================

        private HBox createHeader() {

                HBox header = new HBox(20);

                header.setAlignment(Pos.CENTER_LEFT);

                header.setPadding(
                                new Insets(18, 25, 18, 25));

                KrushiNextTheme.applyHeader(header);

                Label menu = new Label("☰");

                menu.setFont(Font.font(25));

                menu.setTextFill(Color.WHITE);

                VBox welcome = new VBox(3);

                Label heading = new Label(
                                "Welcome Back, Admin! 🌱");

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 23));

                heading.setTextFill(Color.WHITE);

                Label description = new Label(
                                "Manage. Monitor. Grow Together.");

                description.setTextFill(Color.web(KrushiNextTheme.LIGHT_GREEN));

                description.setFont(Font.font(12));

                welcome.getChildren().addAll(
                                heading,
                                description);

                Region spacer = new Region();

                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label notification = new Label("🔔  3");
                notification.setFont(Font.font(17));
                notification.setTextFill(Color.WHITE);
                notification.setStyle(
                                "-fx-background-color: rgba(255,255,255,0.14);" +
                                "-fx-padding: 9 14;" +
                                "-fx-background-radius: 22;");

                Label admin = new Label("👤  Admin  ⌄");
                admin.setTextFill(Color.WHITE);
                admin.setStyle(
                                "-fx-background-color: rgba(255,255,255,0.16);" +
                                "-fx-padding: 10 17;" +
                                "-fx-background-radius: 22;" +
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

                VBox dashboard = new VBox(18);

                dashboard.setPadding(
                                new Insets(18, 24, 24, 24));

                dashboard.setFillWidth(true);

                dashboard.setMinWidth(0);

                dashboard.setMaxWidth(Double.MAX_VALUE);
                dashboard.setStyle(KrushiNextTheme.SCROLL_CONTENT_STYLE);

                dashboard.setBackground(Background.EMPTY);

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
                KrushiNextTheme.applyGlassCard(section);
                applyCardInteraction(section);


                Label title = new Label("USER DISTRIBUTION");

                title.setStyle(
                                "-fx-font-size: 17px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #10452F;");
                title.setOpacity(1.0);
                title.setVisible(true);
                title.setManaged(true);

                PieChart chart = new PieChart();

                chart.getData().addAll(
                                new PieChart.Data("Farmers", 650),
                                new PieChart.Data("Buyers", 280),
                                new PieChart.Data("Nurseries", 180),
                                new PieChart.Data("Other Users", 138));

                Label chartHeading = new Label("Registered Users");
                applySectionHeadingStyle(chartHeading);
                chart.setTitle(null);

                chart.setLegendVisible(true);

                chart.setLabelsVisible(true);
                chart.setAnimated(false);

                chart.setPrefHeight(190);

                chart.setMinWidth(0);

                chart.setMaxWidth(Double.MAX_VALUE);
                applyChartTextColor(chart, Color.web(DARK_GREEN));
                applyPieChartColors(chart, new String[] {
                                "#E53935", // Farmers
                                "#FBC02D", // Buyers
                                "#43A047", // Nurseries
                                "#1E88E5"  // Other Users
                });

                section.getChildren().addAll(
                                title,
                                chartHeading,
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

                KrushiNextTheme.applyGlassCard(section);
                applyCardInteraction(section);

                Label title = new Label("UPCOMING FARM VISITS");

                title.setStyle(
                                "-fx-font-size: 17px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #10452F;");
                title.setOpacity(1.0);
                title.setVisible(true);
                title.setManaged(true);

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

table.setPrefHeight(190);
table.setMinHeight(190);
table.setMaxHeight(190);

table.setMinWidth(0);
table.setMaxWidth(Double.MAX_VALUE);

hideTableScrollBars(table);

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

                stats.setHgap(12);

                stats.setVgap(12);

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

                KrushiNextTheme.applyGlassCard(card);
                applyCardInteraction(card);

                // Icon
                Label iconLabel = new Label(icon);

                iconLabel.setFont(Font.font(22));
                iconLabel.setTextFill(Color.BLACK);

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
                applyCardInteraction(box);

                Label heading = new Label(
                                "📊  Overall Statistics");

                applySectionHeadingStyle(heading);

                CategoryAxis xAxis = new CategoryAxis();

                xAxis.setLabel("Months");
                xAxis.setTickLabelFill(Color.BLACK);
                xAxis.setStyle("-fx-text-fill: #000000;");

                NumberAxis yAxis = new NumberAxis();

                yAxis.setLabel("Activity");
                yAxis.setTickLabelFill(Color.BLACK);
                yAxis.setStyle("-fx-text-fill: #000000;");

                LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);

                chart.setLegendVisible(true);

                chart.setMinWidth(0);

                chart.setAnimated(false);
                chart.setStyle("-fx-text-fill: #000000;");
                applyChartTextColor(chart, Color.web(DARK_GREEN));

                chart.setCreateSymbols(true);

                chart.setPrefHeight(175);

                chart.setMinHeight(165);

                chart.setMaxWidth(Double.MAX_VALUE);

                chart.setMinWidth(0);

                chart.setMaxWidth(Double.MAX_VALUE);

                chart.setPrefHeight(175);

                chart.setMinHeight(160);

                chart.setAnimated(false);

                chart.sceneProperty().addListener((obs, oldScene, newScene) -> {
                        if (newScene != null) {
                                javafx.application.Platform.runLater(() -> {
                                        chart.applyCss();
                                        Node baseline = xAxis.lookup(".axis-line");
                                        if (baseline != null) {
                                                baseline.setStyle(
                                                                "-fx-stroke: #000000;" +
                                                                "-fx-stroke-width: 1.5;");
                                        }
                                });
                        }
                });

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
                applyCardInteraction(box);

                Label heading = new Label(
                                "⚡ Quick Actions");

                applySectionHeadingStyle(heading);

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
                        icon.setTextFill(Color.BLACK);

                        Label name = new Label(actions[i][1]);

                        name.setFont(Font.font("Arial", FontWeight.BOLD, 11));
                        name.setTextFill(Color.web(DARK_GREEN));
                        name.setOpacity(1.0);
                        name.setVisible(true);
                        name.setManaged(true);

                        name.setWrapText(true);

                        name.setAlignment(Pos.CENTER);

                        button.getChildren().addAll(
                                        icon,
                                        name);

                        // Farmer Dashboard-style hover + selected click effect.
                        applyCardInteraction(button);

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
                applyCardInteraction(box);

                Label heading = new Label(
                                "👥  Recent Registrations");

                applySectionHeadingStyle(heading);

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

                table.setPrefHeight(190);
table.setMinHeight(190);
table.setMaxHeight(190);

table.setMinWidth(0);
table.setMaxWidth(Double.MAX_VALUE);

table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY);

hideTableScrollBars(table);

                table.setColumnResizePolicy(
                                TableView.CONSTRAINED_RESIZE_POLICY);

                box.getChildren().addAll(
                                heading,
                                table);

                return box;
        }
        // HIDE TABLE SCROLLBARS
private void hideTableScrollBars(TableView<?> table) {
        Runnable hideBars = () -> {
                table.applyCss();
                table.lookupAll(".scroll-bar").forEach(bar -> {
                        bar.setVisible(false);
                        bar.setManaged(false);
                        if (bar instanceof Region) {
                                Region scrollBar = (Region) bar;
                                scrollBar.setPrefWidth(0);
                                scrollBar.setPrefHeight(0);
                        }
                });
        };

        table.skinProperty().addListener((obs, oldSkin, newSkin) ->
                        javafx.application.Platform.runLater(hideBars));
        table.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                        javafx.application.Platform.runLater(hideBars);
                }
        });
        javafx.application.Platform.runLater(hideBars);
}


        // =========================================
        // CONSISTENT, ALWAYS-VISIBLE SECTION HEADINGS
        // =========================================

        private void applySectionHeadingStyle(Label heading) {
                heading.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                heading.setTextFill(Color.web(DARK_GREEN));
                heading.setOpacity(1.0);
                heading.setVisible(true);
                heading.setManaged(true);
        }

        // =========================================
        // COMMON PANEL
        // =========================================

        private VBox createPanel() {

                VBox panel = new VBox(9);

                panel.setPadding(new Insets(12));

                panel.setMinWidth(0);

                panel.setMaxWidth(Double.MAX_VALUE);

               KrushiNextTheme.applyGlassCard(panel);
               applyPanelHover(panel);

                return panel;
        }

        // =========================================
        // FARMER DASHBOARD-STYLE CARD INTERACTIONS
        // =========================================

        private void applyCardInteraction(Region card) {
                final String hoverStyle =
                        "-fx-background-color: rgba(255,255,255,0.34);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.6;" +
                        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.22), 20, 0.18, 0, 6);";

                final String selectedStyle =
                        "-fx-background-color: rgba(255,255,255,0.34);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: " + KrushiNextTheme.FRESH_GREEN + ";" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.8;" +
                        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 16, 0.16, 0, 5);";

                final String normalStyle =
                        "-fx-background-color: rgba(255,255,255,0.34);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: rgba(54,123,80,0.22);" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.2;" +
                        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);";

                card.setStyle(normalStyle);

                card.setCursor(javafx.scene.Cursor.HAND);

                card.setOnMouseEntered(e -> {
                        card.setTranslateY(-3);
                        card.setStyle(Boolean.TRUE.equals(
                                card.getProperties().get("kn-selected"))
                                ? selectedStyle : hoverStyle);
                });

                card.setOnMouseExited(e -> {
                        card.setTranslateY(0);
                        card.setStyle(Boolean.TRUE.equals(
                                card.getProperties().get("kn-selected"))
                                ? selectedStyle : normalStyle);
                });

                card.setOnMouseClicked(e -> {
                        boolean selected = Boolean.TRUE.equals(
                                card.getProperties().get("kn-selected"));
                        card.getProperties().put("kn-selected", !selected);
                        card.setTranslateY(0);
                        card.setStyle(!selected ? selectedStyle : normalStyle);
                });
        }

        // Keep chart labels, legends and values readable in black.
        private void applyChartTextColor(Chart chart, Color textColor) {

        Runnable updateChartText = () -> {
                chart.applyCss();

                chart.lookupAll("*").forEach(node -> {
                        if (node instanceof Labeled) {
                                ((Labeled) node).setTextFill(textColor);

                        } else if (node instanceof javafx.scene.text.Text) {

                                javafx.scene.text.Text text =
                                                (javafx.scene.text.Text) node;

                                if (!text.fillProperty().isBound()) {
                                        text.setFill(textColor);
                                }
                        }
                });
        };

        chart.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                        javafx.application.Platform.runLater(updateChartText);
                }
        });

        javafx.application.Platform.runLater(updateChartText);
}

        private void applyPieChartColors(PieChart chart, String[] sliceColors) {
                for (int i = 0; i < chart.getData().size(); i++) {
                        final String sliceColor = sliceColors[i];
                        PieChart.Data data = chart.getData().get(i);
                        data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                                if (newNode != null) {
                                        newNode.setStyle("-fx-pie-color: " + sliceColor + ";");
                                }
                        });
                        if (data.getNode() != null) {
                                data.getNode().setStyle("-fx-pie-color: " + sliceColor + ";");
                        }
                }

                Runnable updateLegend = () -> {
                        chart.applyCss();
                        Node legend = chart.lookup(".chart-legend");
                        if (legend != null) {
                                legend.setVisible(true);
                                legend.setManaged(true);
                                legend.setOpacity(1.0);
                        }

                        chart.lookupAll(".chart-legend-item").forEach(item -> {
                                if (!(item instanceof Labeled)) {
                                        return;
                                }
                                Labeled legendItem = (Labeled) item;
                                String text = legendItem.getText();
                                int dataIndex = -1;
                                for (int i = 0; i < chart.getData().size(); i++) {
                                        if (chart.getData().get(i).getName().equals(text)) {
                                                dataIndex = i;
                                                break;
                                        }
                                }
                                if (dataIndex >= 0) {
                                        String color = sliceColors[dataIndex];
                                        legendItem.setTextFill(Color.web(color));
                                        legendItem.setVisible(true);
                                        legendItem.setManaged(true);
                                        legendItem.setOpacity(1.0);
                                        Node symbol = legendItem.getGraphic();
                                        if (symbol != null) {
                                                symbol.setStyle(
                                                                "-fx-background-color: " + color + ";" +
                                                                "-fx-background-radius: 2;");
                                        }
                                }
                        });
                };

                chart.sceneProperty().addListener((obs, oldScene, newScene) -> {
                        if (newScene != null) {
                                javafx.application.Platform.runLater(updateLegend);
                        }
                });
                javafx.application.Platform.runLater(updateLegend);
        }

        private void applyPanelHover(Region panel) {

                final String normalStyle =
                        "-fx-background-color: rgba(255,255,255,0.34);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: rgba(54,123,80,0.22);" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.2;" +
                        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.12), 14, 0.14, 0, 4);";
                final String hoverStyle =
                        "-fx-background-color: rgba(255,255,255,0.34);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-width: 1.6;" +
                        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.22), 20, 0.18, 0, 6);";

                panel.setStyle(normalStyle);

                panel.setOnMouseEntered(e -> {
                        panel.setTranslateY(-2);
                        panel.setStyle(hoverStyle);
                });

                panel.setOnMouseExited(e -> {
                        panel.setTranslateY(0);
                        panel.setStyle(normalStyle);
                });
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
