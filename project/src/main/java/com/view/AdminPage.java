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
import com.controller.AdminDashboardController;
import com.model.AdminDashboardData;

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
        private String adminIdentifier = "admin";
        private AdminCropProgress cropProgressPage;
        private AdminOrderPayments orderPaymentsPage;
        private AdminNotifications notificationsPage;
        private AdminSettings settingsPage;
        private final java.util.Map<String, Label> dashboardMetricLabels = new java.util.HashMap<>();
        private PieChart userDistributionChart;
        private Label userDistributionStatus;
        private LineChart<String, Number> overallStatisticsChart;
        private Label overallStatisticsStatus;
        private TableView<String[]> recentRegistrationsTable;
        private Label recentRegistrationsStatus;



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

        public void setAdminIdentifier(String adminIdentifier) {
                if (adminIdentifier != null && !adminIdentifier.isBlank()) {
                        this.adminIdentifier = adminIdentifier.trim();
                }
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

                                "Dashboard",
                                "Farmer Management",
                                "Nursery Management",
                                "Account Verification",
                                "Crop Progress",
                                "Orders & Payments",
                                "Notifications",
                                "Settings",
                                "Logout"
                };
                for (int i = 0; i < menuItems.length; i++) {

    if (i == 0) sidebar.getChildren().add(createSidebarHeading("OVERVIEW"));
    if (i == 1) sidebar.getChildren().add(createSidebarHeading("MANAGEMENT"));
    if (i == 6) sidebar.getChildren().add(createSidebarHeading("ADMIN TOOLS"));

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
        loadAdminDashboardData();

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
    else if (item.getText().contains("Crop Progress")) {

    if (cropProgressPage == null) {

        cropProgressPage = new AdminCropProgress();

    }

    showPage(cropProgressPage.getPageContent());

}
else if (item.getText().contains("Account Verification")) {

    if (accountVerificationPage == null) {
        accountVerificationPage = new AdminAccountVerification(adminIdentifier);
    }
    showPage(accountVerificationPage.getPageContent());
    accountVerificationPage.refreshData();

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

    boolean notificationsPageAlreadyCreated = notificationsPage != null;
    if (notificationsPage == null) {

        notificationsPage = new AdminNotifications();

    }

    showPage(notificationsPage.getPageContent());
    if (notificationsPageAlreadyCreated) notificationsPage.refreshNotifications();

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

    Label icon = new Label("↪");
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
                                "Welcome Back, Admin!");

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

                Label notification = new Label("Notifications  ·  3");
                notification.setFont(Font.font(17));
                notification.setTextFill(Color.WHITE);
                notification.setStyle(
                                "-fx-background-color: rgba(255,255,255,0.14);" +
                                "-fx-padding: 9 14;" +
                                "-fx-background-radius: 22;");

                Label admin = new Label("Admin");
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
                                createRecentRegistrations());

                loadAdminDashboardData();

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

        private void loadAdminDashboardData() {
                javafx.concurrent.Task<AdminDashboardData> task = new javafx.concurrent.Task<>() {
                        @Override
                        protected AdminDashboardData call() {
                                return new AdminDashboardController().load();
                        }
                };
                task.setOnSucceeded(event -> showAdminDashboardData(task.getValue()));
                task.setOnFailed(event -> showAdminDashboardError());
                Thread loader = new Thread(task, "admin-dashboard-firestore-loader");
                loader.setDaemon(true);
                loader.start();
        }

        private void showAdminDashboardData(AdminDashboardData data) {
                java.util.Map<String, Long> roles = data.getRoleCounts();
                long totalUsers = roles.values().stream().mapToLong(Long::longValue).sum();
                setDashboardMetric("Total Registered Users", String.valueOf(totalUsers));
                setDashboardMetric("Total Farmers", String.valueOf(roleCount(roles, "farmer")));
                setDashboardMetric("Total Nurseries", String.valueOf(roleCount(roles, "nursery")));
                setDashboardMetric("Total Orders", String.valueOf(data.getTotalOrders()));

                userDistributionChart.getData().clear();
                if (roles.isEmpty()) {
                        userDistributionStatus.setText("No users found.");
                        userDistributionStatus.setVisible(true);
                        userDistributionStatus.setManaged(true);
                } else {
                        String[] palette = { "#E53935", "#FBC02D", "#43A047", "#1E88E5" };
                        String[] colors = new String[roles.size()];
                        int index = 0;
                        for (java.util.Map.Entry<String, Long> entry : roles.entrySet()) {
                                userDistributionChart.getData().add(
                                                new PieChart.Data(entry.getKey(), entry.getValue()));
                                colors[index] = roleColor(entry.getKey(), palette, index);
                                index++;
                        }
                        applyPieChartColors(userDistributionChart, colors);
                        userDistributionStatus.setVisible(false);
                        userDistributionStatus.setManaged(false);
                }

                populateRegistrationChart(data);
                recentRegistrationsTable.getItems().clear();
                for (AdminDashboardData.Registration registration : data.getRecentRegistrations()) {
                        recentRegistrationsTable.getItems().add(new String[] {
                                        registration.getName(), registration.getRole(),
                                        registration.getMobile(),
                                        formatRegistrationDate(registration.getRegisteredAt()),
                                        registration.getRegistrationStatus()
                        });
                }
                if (data.getRecentRegistrations().isEmpty()) {
                        recentRegistrationsTable.setPlaceholder(
                                        new Label("No registrations with valid timestamps."));
                        recentRegistrationsStatus.setVisible(false);
                        recentRegistrationsStatus.setManaged(false);
                } else {
                        recentRegistrationsStatus.setVisible(false);
                        recentRegistrationsStatus.setManaged(false);
                }
        }

        private String formatRegistrationDate(java.time.Instant registeredAt) {
                if (registeredAt == null) return "Not provided";
                return java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")
                                .withZone(java.time.ZoneId.systemDefault())
                                .format(registeredAt);
        }

        private void populateRegistrationChart(AdminDashboardData data) {
                overallStatisticsChart.getData().clear();
                java.time.YearMonth current = java.time.YearMonth.now();
                XYChart.Series<String, Number> users = new XYChart.Series<>();
                users.setName("Registrations");
                XYChart.Series<String, Number> orders = new XYChart.Series<>();
                orders.setName("Orders");
                boolean hasRegistrations = false;
                boolean hasOrders = false;
                java.time.format.DateTimeFormatter monthFormat =
                                java.time.format.DateTimeFormatter.ofPattern("MMM yy");
                for (int offset = 5; offset >= 0; offset--) {
                        java.time.YearMonth month = current.minusMonths(offset);
                        String label = month.format(monthFormat);
                        long registrations = data.getMonthlyRegistrations().getOrDefault(month, 0L);
                        long monthlyOrders = data.getMonthlyOrders().getOrDefault(month, 0L);
                        users.getData().add(new XYChart.Data<>(label, registrations));
                        orders.getData().add(new XYChart.Data<>(label, monthlyOrders));
                        hasRegistrations |= registrations > 0;
                        hasOrders |= monthlyOrders > 0;
                }
                if (hasRegistrations) overallStatisticsChart.getData().add(users);
                if (hasOrders) overallStatisticsChart.getData().add(orders);
                if (hasRegistrations || hasOrders) {
                        overallStatisticsStatus.setVisible(false);
                        overallStatisticsStatus.setManaged(false);
                } else {
                        overallStatisticsStatus.setText(
                                        "No valid registration or order timestamps available.");
                        overallStatisticsStatus.setVisible(true);
                        overallStatisticsStatus.setManaged(true);
                }
        }

        private void showAdminDashboardError() {
                dashboardMetricLabels.values().forEach(label -> label.setText("N/A"));
                userDistributionChart.getData().clear();
                userDistributionStatus.setText("User distribution could not be loaded.");
                userDistributionStatus.setVisible(true);
                userDistributionStatus.setManaged(true);
                overallStatisticsChart.getData().clear();
                overallStatisticsStatus.setText("Dashboard statistics could not be loaded.");
                overallStatisticsStatus.setVisible(true);
                overallStatisticsStatus.setManaged(true);
                recentRegistrationsTable.getItems().clear();
                recentRegistrationsTable.setPlaceholder(
                                new Label("Recent registrations could not be loaded."));
                recentRegistrationsStatus.setVisible(false);
                recentRegistrationsStatus.setManaged(false);
        }

        private void setDashboardMetric(String title, String value) {
                Label label = dashboardMetricLabels.get(title);
                if (label != null) label.setText(value);
        }

        private long roleCount(java.util.Map<String, Long> counts, String role) {
                Long count = findRoleCount(counts, role);
                return count == null ? 0 : count;
        }

        private Long findRoleCount(java.util.Map<String, Long> counts, String role) {
                for (java.util.Map.Entry<String, Long> entry : counts.entrySet()) {
                        if (role.equalsIgnoreCase(entry.getKey())) return entry.getValue();
                }
                return null;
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
                userDistributionChart = chart;
                Label loadStatus = new Label("Loading user distribution...");
                userDistributionStatus = loadStatus;
                loadStatus.setStyle("-fx-text-fill: " + OLIVE_GREEN + "; -fx-font-size: 12px;");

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
                section.getChildren().addAll(
                                title,
                                chartHeading,
                                chart,
                                loadStatus);

                return section;
        }

        private String roleColor(String role, String[] fallbackColors, int index) {
                String normalizedRole = role == null ? "" : role.trim().toLowerCase(java.util.Locale.ROOT);
                switch (normalizedRole) {
                        case "farmer": return "#E53935";
                        case "buyer": return "#FBC02D";
                        case "delivery": return "#FBC02D";
                        case "nursery": return "#43A047";
                        case "admin": return "#1E88E5";
                        default:
                                if (fallbackColors == null || fallbackColors.length == 0) {
                                        return "#1E88E5";
                                }
                                return fallbackColors[Math.floorMod(index, fallbackColors.length)];
                }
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
                                { "👥", "Loading...", "Total Registered Users", "", "#E5F6E5" },
                                { "🌾", "Loading...", "Total Farmers", "", "#E5F6E5" },
                                { "🌱", "Loading...", "Total Nurseries", "", "#E5F6E5" },
                                { "🛒", "Loading...", "Total Orders", "", "#F0E9FC" }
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
                                        i % 2,
                                        i / 2);
                }

                for (int i = 0; i < 2; i++) {

                        ColumnConstraints column = new ColumnConstraints();

                        column.setPercentWidth(50);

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
                dashboardMetricLabels.put(title, count);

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
                Label percentage = new Label(growth);

                percentage.setTextFill(Color.web(GREEN));

                percentage.setFont(
                                Font.font("Arial", FontWeight.BOLD, 11));

                // Text Section
                VBox details = new VBox(3);

                details.setAlignment(Pos.CENTER_LEFT);

                details.getChildren().addAll(count, name);
                if (growth != null && !growth.isBlank()) {
                        details.getChildren().add(percentage);
                }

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
                                "Overall Statistics");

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

                overallStatisticsChart = chart;
                Label status = new Label("Loading registration and order statistics...");
                overallStatisticsStatus = status;
                status.setStyle("-fx-text-fill: " + OLIVE_GREEN + "; -fx-font-size: 12px;");
                box.getChildren().addAll(heading, chart, status);
                box.setMaxWidth(Double.MAX_VALUE);

                box.setMinWidth(0);

                return box;
        }

        // =========================================
        // RECENT REGISTRATIONS
        // =========================================

        private VBox createRecentRegistrations() {

                VBox box = createPanel();
                applyCardInteraction(box);

                Label heading = new Label(
                                "Recent Registrations");

                applySectionHeadingStyle(heading);

                heading.setFont(
                                Font.font("Arial", FontWeight.BOLD, 15));

                TableView<String[]> table = new TableView<>();
                recentRegistrationsTable = table;
                table.setPlaceholder(new Label("Loading recent registrations..."));

                String[] columns = {

                                "Name",
                                "Role",
                                "Mobile Number",
                                "Registration Date",
                                "Registration Status"
                };

                for (int i = 0; i < columns.length; i++) {

                        final int index = i;

                        TableColumn<String[], String> column = new TableColumn<>(columns[i]);

                        column.setCellValueFactory(data ->

                        new javafx.beans.property.SimpleStringProperty(
                                        data.getValue()[index]));

                        table.getColumns().add(column);
                }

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

                Label status = new Label("Loading recent registrations...");
                recentRegistrationsStatus = status;
                status.setStyle("-fx-text-fill: " + OLIVE_GREEN + "; -fx-font-size: 12px;");
                box.getChildren().addAll(heading, table, status);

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
                if (chart == null || sliceColors == null || sliceColors.length == 0) {
                        return;
                }
                for (int i = 0; i < chart.getData().size(); i++) {
                        final String sliceColor = sliceColors[Math.floorMod(i, sliceColors.length)];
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
