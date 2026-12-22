
package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.shape.Rectangle;
import javafx.application.Platform;

public class DeliveryPartnerDashboard {

    private Stage primaryStage;

    // KRUSHINEXT COMMON THEME
    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;
    private final String GREEN = KrushiNextTheme.PRIMARY_GREEN;
    private final String LIME = KrushiNextTheme.TEXT_LIGHT;
    private final String BACKGROUND = KrushiNextTheme.BACKGROUND;
    private final String MUTED = "#245E3D";
    private final String WHITE = KrushiNextTheme.WHITE;
    private final String SOFT = KrushiNextTheme.LIGHT_GREEN;
    private final String TEXT = KrushiNextTheme.TEXT_DARK;
    private final String BORDER = KrushiNextTheme.MINT_GREEN;

    private BorderPane root;
    private ScrollPane pageScroll;
    private Label pageTitleLabel;
    private Label deliveryBadge;

    private VBox[] timelineCards = new VBox[7];

    private Button acceptButton;
    private Button pickedUpButton;
    private Button transitButton;
    private Button deliveredButton;
    private Button notifyFarmerButton;

    private int currentStep = 0;
    private boolean onDuty = true;

    // MAIN DASHBOARD

    public void show(Stage stage) {

        primaryStage = stage;

        root = new BorderPane();

        VBox rightLayout = new VBox();

        // FIXED BACKGROUND IMAGE
        // Background is applied to the parent, not the scrollable content.
        KrushiNextTheme.applyDashboardBackground(rightLayout);

        pageScroll = createScrollablePage(createDashboardContent());

        rightLayout.getChildren().addAll(
            createHeader(),
            pageScroll
        );

        VBox.setVgrow(pageScroll, Priority.ALWAYS);
        HBox.setHgrow(rightLayout, Priority.ALWAYS);

        HBox mainLayout = new HBox(
            createSidebar(),
            rightLayout
        );

        root.setCenter(mainLayout);

        Scene scene = new Scene(root, 1450, 900);

        stage.setTitle("KrushiNext - Delivery Partner Dashboard");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // SIDEBAR

    private VBox createSidebar() {

        VBox sidebar = new VBox(5);

        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        sidebar.setPadding(new Insets(0, 12, 18, 12));

        KrushiNextTheme.applySidebar(sidebar);

        HBox brand = new HBox(10);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(20, 8, 20, 8));

        Label truck = new Label("🚚");

        truck.setStyle(
            "-fx-background-color: " + GREEN + ";"
            + "-fx-background-radius: 8;"
            + "-fx-padding: 8;"
            + "-fx-font-size: 20px;"
        );

        VBox brandText = new VBox(3);

        Label brandName = new Label("KrushiNext");

        brandName.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 21px;"
            + "-fx-font-weight: bold;"
        );

        Label role = new Label("Delivery Partner");

        role.setStyle(
            "-fx-text-fill: " + LIME + ";"
            + "-fx-font-size: 12px;"
        );

        brandText.getChildren().addAll(brandName, role);
        brand.getChildren().addAll(truck, brandText);

        VBox menu = new VBox(6);
        menu.setPadding(new Insets(20, 0, 0, 0));

        addMenuButton(menu, "▦   Dashboard", "dashboard", true);
        addMenuButton(menu, "▤   New Assignments", "assignments", false);
        addMenuButton(menu, "➤   Active Deliveries", "active", false);
        addMenuButton(menu, "⌖   Pickup Details", "pickup", false);
        addMenuButton(menu, "◷   Delivery History", "history", false);
        addMenuButton(menu, "₹   Earnings", "earnings", false);
        addMenuButton(menu, "♧   Notifications", "notifications", false);
        addMenuButton(menu, "●   Profile & Settings", "settings", false);
        addMenuButton(menu, "↪   Logout", "logout", false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("Grow Smarter. Farm Greener.");
        footer.setPadding(new Insets(12, 8, 4, 8));

        footer.setStyle(
            "-fx-text-fill: " + LIME + ";"
            + "-fx-font-size: 11px;"
        );

        sidebar.getChildren().addAll(
            brand, menu, spacer, footer
        );

        return sidebar;
    }

    private void addMenuButton(
            VBox menu,
            String text,
            String page,
            boolean selected) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12));
        button.setStyle(menuStyle(selected));

        button.setOnAction(e -> {

            for (Node node : menu.getChildren()) {
                if (node instanceof Button) {
                    node.setStyle(menuStyle(false));
                }
            }

            button.setStyle(menuStyle(true));
            showPage(page);
        });

        menu.getChildren().add(button);
    }

    private String menuStyle(boolean selected) {

        return selected
            ? KrushiNextTheme.ACTIVE_NAV_STYLE
            : KrushiNextTheme.NAV_BUTTON_STYLE;
    }

    // HEADER

    private HBox createHeader() {

        HBox header = new HBox(16);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 28, 16, 28));

        KrushiNextTheme.applyHeader(header);

        Label title = new Label("Delivery Partner Operations");

        title.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
        );

        pageTitleLabel = new Label("Dashboard");

        pageTitleLabel.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label duty = new Label("● On Duty  ·  Pune-Nashik Route");
        duty.setPadding(new Insets(8, 13, 8, 13));

        duty.setStyle(
            "-fx-background-color: rgba(221,244,217,0.95);"
            + "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-background-radius: 20;"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
        );

        Label name = new Label("Suresh Jadhav");

        name.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
        );

        header.getChildren().addAll(
            title,
            pageTitleLabel,
            spacer,
            duty,
            name
        );

        return header;
    }

    // DASHBOARD HOME PAGE

    private VBox createDashboardContent() {

        VBox content = new VBox(24);
        content.setPadding(new Insets(26));

        // Transparent content allows the fixed parent background to show.
        content.setStyle("-fx-background-color: transparent;");

        HBox kpiRow = new HBox(16);

        kpiRow.getChildren().addAll(
            createKpiCard("Today's Deliveries", "6", GREEN),
            createKpiCard("Pending Assignments", "2", "#904D00"),
            createKpiCard("Completed Deliveries", "184", GREEN),
            createKpiCard("Total Earnings", "₹48,650", GREEN)
        );

        for (Node node : kpiRow.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        content.getChildren().addAll(
            kpiRow,
            createTimelineSection(),
            createLocationCards(),
            createScheduleSection(),
            createRouteSummary()
        );

        return content;
    }

    // COMMON CARD DESIGN + HOVER EFFECT

    private String cardStyle() {
        return KrushiNextTheme.CARD_STYLE;
    }

    private String cardHoverStyle() {

        return
            "-fx-background-color: rgba(193,235,190,0.88);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.95);"
            + "-fx-border-radius: 18;"
            + "-fx-border-width: 1.2;"
            + "-fx-effect: dropshadow(gaussian,"
            + "rgba(6,69,47,0.30), 20, 0, 0, 7);";
    }

    private void applyCardStyle(Region card) {

        card.setStyle(cardStyle());

        card.setOnMouseEntered(e -> {

            card.setStyle(cardHoverStyle());
            card.setTranslateY(-3);
        });

        card.setOnMouseExited(e -> {

            card.setStyle(cardStyle());
            card.setTranslateY(0);
        });
    }

    // KPI CARDS

    private VBox createKpiCard(
            String heading,
            String value,
            String valueColor) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setMinHeight(115);

        applyCardStyle(card);

        Label title = new Label(heading);

        title.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 12px;"
        );

        Label number = new Label(value);

        number.setStyle(
            "-fx-text-fill: " + valueColor + ";"
            + "-fx-font-size: 29px;"
            + "-fx-font-weight: bold;"
        );

        card.getChildren().addAll(title, number);

        return card;
    }

    // DELIVERY TRACKER

    private VBox createTimelineSection() {

        VBox section = new VBox(20);
        section.setPadding(new Insets(24));

        applyCardStyle(section);

        HBox headingRow = new HBox(12);
        headingRow.setAlignment(Pos.CENTER_LEFT);

        VBox headingText = new VBox(5);

        Label heading = new Label(
            "Active Assignment · Order #KN-4821"
        );

        heading.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 19px;"
            + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Live 7-stage nursery-to-farm delivery tracking"
        );

        subtitle.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
        );

        headingText.getChildren().addAll(heading, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        deliveryBadge = new Label();
        deliveryBadge.setPadding(new Insets(8, 13, 8, 13));

        deliveryBadge.setStyle(
            "-fx-background-color: #BFEDD3;"
            + "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-background-radius: 18;"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
        );

        headingRow.getChildren().addAll(
            headingText, spacer, deliveryBadge
        );

        GridPane stepsGrid = new GridPane();

        stepsGrid.setHgap(10);
        stepsGrid.setVgap(10);

        String[] stepNames = {
            "Farmer Places Order",
            "Nursery Confirms",
            "Partner Assigned",
            "Plants Picked Up",
            "Order In Transit",
            "Plants Delivered",
            "Farmer Notified"
        };

        for (int i = 0; i < 7; i++) {

            VBox stepCard = new VBox(7);
            stepCard.setPadding(new Insets(12, 10, 12, 10));
            stepCard.setMinHeight(86);

            Label stepNumber = new Label("Step " + (i + 1));

            Label stepName = new Label(stepNames[i]);
            stepName.setWrapText(true);

            stepCard.getChildren().addAll(
                stepNumber, stepName
            );

            timelineCards[i] = stepCard;

            final int selectedStep = i + 1;

            stepCard.setOnMouseClicked(e -> {
                confirmDeliveryStep(
                    selectedStep,
                    stepNames[selectedStep - 1]
                );
            });

            // Timeline card hover effect
            stepCard.setOnMouseEntered(e -> {
                stepCard.setStyle(
                    "-fx-background-color: rgba(193,235,190,0.95);"
                    + "-fx-border-color: " + GREEN + ";"
                    + "-fx-border-radius: 10;"
                    + "-fx-background-radius: 10;"
                    + "-fx-border-width: 1.5;"
                    + "-fx-effect: dropshadow(gaussian,"
                    + "rgba(6,69,47,0.30), 15, 0, 0, 5);"
                    + "-fx-cursor: hand;"
                );

                stepCard.setTranslateY(-3);
            });

            stepCard.setOnMouseExited(e -> {
                stepCard.setTranslateY(0);
                updateTimeline();
            });

            stepCard.setStyle("-fx-cursor: hand;");

            stepsGrid.add(stepCard, i, 0);

            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 7.0);
            column.setHgrow(Priority.ALWAYS);

            stepsGrid.getColumnConstraints().add(column);
        }

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(16, 0, 0, 0));

        acceptButton = actionButton("Accept Assignment", false);
        acceptButton.setOnAction(e ->
            confirmDeliveryStep(3, "Assignment Accepted")
        );

        pickedUpButton = actionButton("Picked Up", false);
        pickedUpButton.setOnAction(e ->
            confirmDeliveryStep(4, "Plants Picked Up")
        );

        transitButton = actionButton("In Transit", true);
        transitButton.setOnAction(e ->
            confirmDeliveryStep(5, "Order In Transit")
        );

        deliveredButton = actionButton("Delivered", true);
        deliveredButton.setOnAction(e ->
            confirmDeliveryStep(6, "Plants Delivered")
        );

        notifyFarmerButton = actionButton("Notify Farmer", false);
        notifyFarmerButton.setOnAction(e ->
            confirmDeliveryStep(7, "Farmer Notified")
        );

        actions.getChildren().addAll(
            acceptButton,
            pickedUpButton,
            transitButton,
            deliveredButton,
            notifyFarmerButton
        );

        section.getChildren().addAll(
            headingRow,
            stepsGrid,
            actions
        );

        updateTimeline();

        return section;
    }

    // DELIVERY STATUS CONFIRMATION

    private void confirmDeliveryStep(int step, String message) {

        if (step != currentStep + 1) {
            showInfo(
                "Delivery Status",
                "Please complete the previous delivery stage first."
            );
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirm Delivery Status");
        alert.setHeaderText(message);
        alert.setContentText(
            "Are you sure you want to update this delivery status?"
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            currentStep = step;

            updateTimeline();

            showInfo(
                "Status Updated",
                "Delivery status updated successfully."
            );
        }
    }

    private void updateTimeline() {

        String[] messages = {
            "Farmer Places Order",
            "Nursery Confirms",
            "Partner Assigned",
            "Plants Picked Up",
            "Order In Transit",
            "Plants Delivered",
            "Farmer Notified"
        };

        if (currentStep == 0) {
            deliveryBadge.setText("Step 1: Farmer Places Order");
        } else {
            deliveryBadge.setText(
                "Step " + currentStep + ": " + messages[currentStep - 1]
            );
        }

        for (int i = 0; i < 7; i++) {

            int stepNumber = i + 1;
            VBox card = timelineCards[i];

            String background;
            String border;
            String textColor;

            if (stepNumber < currentStep) {

                background = "#CDFBE1";
                border = GREEN;
                textColor = DARK_GREEN;

            } else if (stepNumber == currentStep ||
                       (currentStep == 0 && stepNumber == 1)) {

                background = GREEN;
                border = GREEN;
                textColor = "white";

            } else {

                background = SOFT;
                border = BORDER;
                textColor = MUTED;
            }

            card.setStyle(
                "-fx-background-color: " + background + ";"
                + "-fx-border-color: " + border + ";"
                + "-fx-border-radius: 8;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
            );

            for (Node node : card.getChildren()) {

                if (node instanceof Label) {

                    ((Label) node).setStyle(
                        "-fx-text-fill: " + textColor + ";"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                    );
                }
            }
        }

        acceptButton.setDisable(currentStep != 2);
        pickedUpButton.setDisable(currentStep != 3);
        transitButton.setDisable(currentStep != 4);
        deliveredButton.setDisable(currentStep != 5);
        notifyFarmerButton.setDisable(currentStep != 6);
    }

    // PICKUP AND DELIVERY CARDS

    private HBox createLocationCards() {

        HBox row = new HBox(18);

        VBox pickup = createLocationCard(
            "PICKUP LOCATION (NURSERY)",
            "Sahyadri Agro Nursery",
            "Plot 14, Manchar Agri Park, Pune",
            "Cargo: 100 Dragon Fruit Cuttings + 10 kg Oyster Spawn",
            false
        );

        VBox delivery = createLocationCard(
            "DELIVERY LOCATION (FARMER)",
            "Rajesh Patil · Patil Agro Estate",
            "Dindori Road, Nashik",
            "Payout: ₹1,450 · ETA: 2:40 PM",
            true
        );

        HBox.setHgrow(pickup, Priority.ALWAYS);
        HBox.setHgrow(delivery, Priority.ALWAYS);

        row.getChildren().addAll(pickup, delivery);

        return row;
    }

    private VBox createLocationCard(
            String tag,
            String name,
            String address,
            String extra,
            boolean isDelivery) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(22));

        applyCardStyle(card);

        Label tagLabel = new Label(tag);

        tagLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 11px;"
            + "-fx-font-weight: bold;"
        );

        Label nameLabel = new Label(name);
        nameLabel.setWrapText(true);

        nameLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 18px;"
            + "-fx-font-weight: bold;"
        );

        Label addressLabel = new Label(address);
        addressLabel.setWrapText(true);

        addressLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
        );

        Label extraLabel = new Label(extra);
        extraLabel.setWrapText(true);

        extraLabel.setStyle(
            "-fx-text-fill: " + (isDelivery ? GREEN : TEXT) + ";"
            + "-fx-font-size: 13px;"
            + (isDelivery ? "-fx-font-weight: bold;" : "")
        );

        Button contactButton = actionButton(
            isDelivery ? "Contact Farmer" : "Contact Nursery",
            false
        );

        contactButton.setOnAction(e -> {

            if (isDelivery) {
                showInfo(
                    "Contact Farmer",
                    "Farmer: Rajesh Patil\n"
                    + "Farm: Patil Agro Estate\n"
                    + "Location: Dindori Road, Nashik\n"
                    + "Phone: Demo contact information"
                );
            } else {
                showInfo(
                    "Contact Nursery",
                    "Nursery: Sahyadri Agro Nursery\n"
                    + "Location: Manchar Agri Park, Pune\n"
                    + "Phone: Demo contact information"
                );
            }
        });

        card.getChildren().addAll(
            tagLabel,
            nameLabel,
            addressLabel,
            extraLabel,
            contactButton
        );

        return card;
    }

    // TODAY'S DELIVERY SCHEDULE

    private VBox createScheduleSection() {

        VBox section = new VBox(16);
        section.setPadding(new Insets(22));

        applyCardStyle(section);

        section.getChildren().add(
            pageHeading(
                "Today's Delivery Schedule",
                "Your planned pickup and delivery activities"
            )
        );

        section.getChildren().addAll(
            createScheduleRow(
                "09:00 AM",
                "Nursery Pickup",
                "Sahyadri Agro Nursery · Manchar, Pune",
                "Completed"
            ),
            createScheduleRow(
                "11:30 AM",
                "Delivery in Progress",
                "Pune-Nashik Route",
                "In Progress"
            ),
            createScheduleRow(
                "02:40 PM",
                "Farmer Delivery",
                "Rajesh Patil · Dindori Road, Nashik",
                "Upcoming"
            )
        );

        return section;
    }

    private HBox createScheduleRow(
            String time,
            String task,
            String location,
            String status) {

        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14));

        row.setStyle(
            "-fx-background-color: rgba(221,244,217,0.80);"
            + "-fx-background-radius: 8;"
        );

        Label timeLabel = new Label(time);
        timeLabel.setMinWidth(90);

        timeLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
        );

        VBox details = new VBox(4);

        Label taskLabel = new Label(task);

        taskLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
        );

        Label locationLabel = new Label(location);

        locationLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 12px;"
        );

        details.getChildren().addAll(taskLabel, locationLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusLabel = new Label(status);
        statusLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
        );

        row.getChildren().addAll(
            timeLabel, details, spacer, statusLabel
        );

        return row;
    }

    // ROUTE SUMMARY

    private VBox createRouteSummary() {

        VBox card = new VBox(14);
        card.setPadding(new Insets(22));

        applyCardStyle(card);

        card.getChildren().add(
            pageHeading(
                "Route Summary",
                "Your current nursery-to-farm delivery route"
            )
        );

        HBox route = new HBox(15);
        route.setAlignment(Pos.CENTER_LEFT);

        VBox pickup = new VBox(5);

        Label pickupTitle = new Label("PICKUP");
        pickupTitle.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 11px;"
            + "-fx-font-weight: bold;"
        );

        Label pickupName = new Label("Manchar, Pune");
        pickupName.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 15px;"
            + "-fx-font-weight: bold;"
        );

        pickup.getChildren().addAll(pickupTitle, pickupName);

        Label routeIcon = new Label("━━━━━━━━━━ ➤");
        routeIcon.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 16px;"
        );

        VBox destination = new VBox(5);

        Label destinationTitle = new Label("DESTINATION");
        destinationTitle.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 11px;"
            + "-fx-font-weight: bold;"
        );

        Label destinationName = new Label("Dindori Road, Nashik");
        destinationName.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 15px;"
            + "-fx-font-weight: bold;"
        );

        destination.getChildren().addAll(
            destinationTitle, destinationName
        );

        route.getChildren().addAll(
            pickup, routeIcon, destination
        );

        card.getChildren().add(route);

        Label distance = new Label(
            "Route: Pune – Nashik     |     Estimated Arrival: 2:40 PM"
        );

        distance.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
        );

        card.getChildren().add(distance);

        return card;
    }

    // SIDEBAR PAGE NAVIGATION

    private void showPage(String page) {

        VBox content;

        switch (page) {

            case "dashboard":
                content = createDashboardContent();
                break;

            case "assignments":
                content = createAssignmentsPage();
                break;

            case "active":
                content = createActiveDeliveriesPage();
                break;

            case "pickup":
                content = createPickupPage();
                break;

            case "history":
                content = createHistoryPage();
                break;

            case "earnings":
                content = createEarningsPage();
                break;

            case "notifications":
                content = createNotificationsPage();
                break;

            case "settings":
                content = createSettingsPage();
                break;

            case "logout":
                showLogoutDialog();
                return;

            default:
                content = createDashboardContent();
        }

        pageTitleLabel.setText(getPageTitle(page));

        pageScroll.setContent(content);
        pageScroll.setVvalue(0);
    }

    private String getPageTitle(String page) {

        switch (page) {

            case "dashboard":
                return "Dashboard";

            case "assignments":
                return "New Assignments";

            case "active":
                return "Active Deliveries";

            case "pickup":
                return "Pickup Details";

            case "history":
                return "Delivery History";

            case "earnings":
                return "Earnings";

            case "notifications":
                return "Notifications";

            case "settings":
                return "Profile & Settings";

            default:
                return "Dashboard";
        }
    }

    // NEW ASSIGNMENTS PAGE

    private VBox createAssignmentsPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "New Assignments",
                "Review available nursery-to-farm delivery requests"
            )
        );

        content.getChildren().add(
            createAssignmentCard(
                "Order #KN-4824",
                "Green Valley Nursery",
                "Pune",
                "Amit Deshmukh · Baramati",
                "Baramati, Pune",
                "50 Mango Plants + 20 Guava Plants",
                "₹1,200",
                "10:30 AM"
            )
        );

        content.getChildren().add(
            createAssignmentCard(
                "Order #KN-4825",
                "Sahyadri Agro Nursery",
                "Manchar, Pune",
                "Neha Patil · Sinnar",
                "Sinnar, Nashik",
                "75 Dragon Fruit Cuttings",
                "₹1,350",
                "12:00 PM"
            )
        );

        return content;
    }

    private VBox createAssignmentCard(
            String order,
            String nursery,
            String pickup,
            String farmer,
            String destination,
            String cargo,
            String payout,
            String time) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(22));

        applyCardStyle(card);

        Label orderLabel = new Label(order);

        orderLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 18px;"
            + "-fx-font-weight: bold;"
        );

        Label nurseryLabel = new Label(
            "Pickup: " + nursery + " · " + pickup
        );

        Label farmerLabel = new Label(
            "Delivery: " + farmer + " · " + destination
        );

        Label cargoLabel = new Label("Cargo: " + cargo);
        Label payoutLabel = new Label("Delivery Payout: " + payout);
        Label timeLabel = new Label("Preferred Pickup: " + time);

        for (Label label : new Label[]{
            nurseryLabel, farmerLabel, cargoLabel,
            payoutLabel, timeLabel
        }) {
            label.setStyle(
                "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-size: 13px;"
            );
            label.setWrapText(true);
        }

        Button accept = actionButton("Accept Assignment", true);

        accept.setOnAction(e -> {

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

            alert.setTitle("Accept Assignment");
            alert.setHeaderText("Accept " + order + "?");
            alert.setContentText(
                "Do you want to accept this delivery request?"
            );

            if (alert.showAndWait().orElse(ButtonType.CANCEL)
                    == ButtonType.OK) {

                accept.setText("Assignment Accepted");
                accept.setDisable(true);

                showInfo(
                    "Assignment Accepted",
                    order + " has been accepted successfully."
                );
            }
        });

        card.getChildren().addAll(
            orderLabel,
            nurseryLabel,
            farmerLabel,
            cargoLabel,
            payoutLabel,
            timeLabel,
            accept
        );

        return card;
    }

    // ACTIVE DELIVERIES PAGE

    private VBox createActiveDeliveriesPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Active Deliveries",
                "Track your currently assigned delivery"
            )
        );

        VBox card = new VBox(14);
        card.setPadding(new Insets(24));

        applyCardStyle(card);

        Label order = new Label("Order #KN-4821");

        order.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
        );

        Label status = new Label(
            "Current Status: " + getCurrentDeliveryStatus()
        );

        Label pickup = new Label(
            "Pickup: Sahyadri Agro Nursery, Manchar, Pune"
        );

        Label destination = new Label(
            "Destination: Patil Agro Estate, Nashik"
        );

        Label cargo = new Label(
            "Cargo: 100 Dragon Fruit Cuttings + 10 kg Oyster Spawn"
        );

        Label payout = new Label("Payout: ₹1,450");
        Label eta = new Label("Estimated Arrival: 2:40 PM");

        for (Label label : new Label[]{
            status, pickup, destination, cargo, payout, eta
        }) {
            label.setStyle(
                "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-size: 14px;"
            );
            label.setWrapText(true);
        }

        Button contact = actionButton("Contact Farmer", false);

        contact.setOnAction(e ->
            showInfo(
                "Contact Farmer",
                "Rajesh Patil\n"
                + "Patil Agro Estate\n"
                + "Dindori Road, Nashik\n"
                + "Phone: Demo contact information"
            )
        );

        card.getChildren().addAll(
            order, status, pickup, destination,
            cargo, payout, eta, contact
        );

        content.getChildren().add(card);

        return content;
    }

    private String getCurrentDeliveryStatus() {

        String[] statuses = {
            "Farmer Places Order",
            "Nursery Confirms",
            "Partner Assigned",
            "Plants Picked Up",
            "Order In Transit",
            "Plants Delivered",
            "Farmer Notified"
        };

        if (currentStep == 0) {
            return "Not Started";
        }

        return statuses[currentStep - 1];
    }

    // PICKUP DETAILS PAGE

    private VBox createPickupPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Pickup & Delivery Details",
                "Nursery pickup and farmer delivery information"
            )
        );

        VBox pickup = createDetailsCard(
            "PICKUP LOCATION - NURSERY",
            "Sahyadri Agro Nursery",
            "Plot 14, Manchar Agri Park, Pune",
            "Cargo: 100 Dragon Fruit Cuttings + 10 kg Oyster Spawn",
            "Pickup Time: 09:00 AM"
        );

        Button contactNursery = actionButton(
            "Contact Nursery", false
        );

        contactNursery.setOnAction(e ->
            showInfo(
                "Contact Nursery",
                "Sahyadri Agro Nursery\n"
                + "Manchar Agri Park, Pune\n"
                + "Phone: Demo contact information"
            )
        );

        pickup.getChildren().add(contactNursery);

        VBox delivery = createDetailsCard(
            "DELIVERY LOCATION - FARMER",
            "Rajesh Patil · Patil Agro Estate",
            "Dindori Road, Nashik",
            "Payout: ₹1,450",
            "Estimated Arrival: 2:40 PM"
        );

        Button contactFarmer = actionButton(
            "Contact Farmer", false
        );

        contactFarmer.setOnAction(e ->
            showInfo(
                "Contact Farmer",
                "Rajesh Patil\n"
                + "Patil Agro Estate\n"
                + "Dindori Road, Nashik\n"
                + "Phone: Demo contact information"
            )
        );

        delivery.getChildren().add(contactFarmer);

        content.getChildren().addAll(pickup, delivery);

        return content;
    }

    // DELIVERY HISTORY PAGE

    private VBox createHistoryPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Delivery History",
                "View your previously completed deliveries"
            )
        );

        content.getChildren().addAll(
            createHistoryCard(
                "KN-4818",
                "Pune to Nashik",
                "Delivered",
                "₹950",
                "16 December 2026"
            ),
            createHistoryCard(
                "KN-4815",
                "Manchar to Sinnar",
                "Delivered",
                "₹1,200",
                "15 December 2026"
            ),
            createHistoryCard(
                "KN-4809",
                "Pune to Baramati",
                "Delivered",
                "₹850",
                "14 December 2026"
            ),
            createHistoryCard(
                "KN-4802",
                "Pune to Nashik",
                "Delivered",
                "₹1,500",
                "12 December 2026"
            )
        );

        return content;
    }

    private VBox createHistoryCard(
            String order,
            String route,
            String status,
            String earning,
            String date) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(20));

        applyCardStyle(card);

        Label orderLabel = new Label("Order #" + order);

        orderLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 17px;"
            + "-fx-font-weight: bold;"
        );

        Label routeLabel = new Label("Route: " + route);
        Label statusLabel = new Label("Status: " + status);
        Label earningLabel = new Label("Earning: " + earning);
        Label dateLabel = new Label("Delivery Date: " + date);

        for (Label label : new Label[]{
            routeLabel, statusLabel, earningLabel, dateLabel
        }) {
            label.setStyle(
                "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-size: 13px;"
            );
        }

        card.getChildren().addAll(
            orderLabel,
            routeLabel,
            statusLabel,
            earningLabel,
            dateLabel
        );

        return card;
    }

    // EARNINGS PAGE

    private VBox createEarningsPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Earnings",
                "Your delivery payment summary"
            )
        );

        HBox cards = new HBox(16);

        cards.getChildren().addAll(
            createKpiCard("Total Earnings", "₹48,650", GREEN),
            createKpiCard("Today's Earnings", "₹3,250", GREEN),
            createKpiCard("Completed Deliveries", "184", GREEN)
        );

        for (Node node : cards.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        VBox details = new VBox(14);
        details.setPadding(new Insets(22));

        applyCardStyle(details);

        details.getChildren().add(
            pageHeading(
                "Recent Delivery Payments",
                "Your recent delivery-wise earnings"
            )
        );

        details.getChildren().addAll(
            createEarningRow("Order #KN-4818", "₹950"),
            createEarningRow("Order #KN-4815", "₹1,200"),
            createEarningRow("Order #KN-4809", "₹850"),
            createEarningRow("Order #KN-4802", "₹1,500"),
            createEarningRow("Current Assignment", "₹1,450")
        );

        content.getChildren().addAll(cards, details);

        return content;
    }

    private HBox createEarningRow(String order, String amount) {

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12));

        Label orderLabel = new Label(order);

        orderLabel.setStyle(
            "-fx-text-fill: " + TEXT + ";"
            + "-fx-font-size: 13px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amountLabel = new Label(amount);

        amountLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
        );

        row.getChildren().addAll(
            orderLabel, spacer, amountLabel
        );

        return row;
    }

    // NOTIFICATIONS PAGE

    private VBox createNotificationsPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Notifications",
                "Stay updated with your delivery activities"
            )
        );

        content.getChildren().addAll(
            createNotificationCard(
                "New Delivery Assignment",
                "You have received a new delivery assignment: Order #KN-4824.",
                "Today · 10:00 AM"
            ),
            createNotificationCard(
                "Nursery Confirmation",
                "Sahyadri Agro Nursery has confirmed the order.",
                "Today · 09:30 AM"
            ),
            createNotificationCard(
                "Route Information",
                "Your assigned delivery route is Pune-Nashik.",
                "Today · 09:00 AM"
            ),
            createNotificationCard(
                "Payment Update",
                "Your previous delivery payment has been recorded.",
                "Yesterday"
            )
        );

        return content;
    }

    private VBox createNotificationCard(
            String heading,
            String message,
            String time) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(18));

        applyCardStyle(card);

        Label title = new Label("●  " + heading);

        title.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 15px;"
            + "-fx-font-weight: bold;"
        );

        Label description = new Label(message);
        description.setWrapText(true);

        description.setStyle(
            "-fx-text-fill: " + TEXT + ";"
            + "-fx-font-size: 13px;"
        );

        Label timeLabel = new Label(time);

        timeLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 11px;"
        );

        card.getChildren().addAll(
            title, description, timeLabel
        );

        return card;
    }

    // PROFILE & SETTINGS PAGE

    private VBox createSettingsPage() {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(
                "Profile & Settings",
                "Manage your delivery partner account"
            )
        );

        VBox profile = new VBox(14);
        profile.setPadding(new Insets(24));

        applyCardStyle(profile);

        profile.getChildren().add(
            pageHeading(
                "Delivery Partner Profile",
                "Your registered account information"
            )
        );

        profile.getChildren().addAll(
            createProfileRow("Name", "Suresh Jadhav"),
            createProfileRow("Role", "Delivery Partner"),
            createProfileRow("Route", "Pune-Nashik"),
            createProfileRow("Email", "suresh@example.com"),
            createProfileRow("Phone", "Demo phone information")
        );

        VBox preferences = new VBox(14);
        preferences.setPadding(new Insets(24));

        applyCardStyle(preferences);

        preferences.getChildren().add(
            pageHeading(
                "Preferences",
                "Manage your availability"
            )
        );

        Label dutyStatus = new Label(
            "Duty Status: " + (onDuty ? "On Duty" : "Off Duty")
        );

        dutyStatus.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
        );

        Button dutyButton = actionButton(
            onDuty ? "Go Off Duty" : "Go On Duty",
            true
        );

        dutyButton.setOnAction(e -> {

            onDuty = !onDuty;

            dutyStatus.setText(
                "Duty Status: " + (onDuty ? "On Duty" : "Off Duty")
            );

            dutyButton.setText(
                onDuty ? "Go Off Duty" : "Go On Duty"
            );

            showInfo(
                "Duty Status Updated",
                "You are now " + (onDuty ? "On Duty." : "Off Duty.")
            );
        });

        preferences.getChildren().addAll(
            dutyStatus, dutyButton
        );

        content.getChildren().addAll(profile, preferences);

        return content;
    }

    private HBox createProfileRow(String heading, String value) {

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(heading + ":");
        title.setMinWidth(100);

        title.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
        );

        Label detail = new Label(value);

        detail.setStyle(
            "-fx-text-fill: " + TEXT + ";"
            + "-fx-font-size: 13px;"
        );

        row.getChildren().addAll(title, detail);

        return row;
    }

    // COMMON PAGE DESIGN

    private VBox createPageContainer() {

        VBox content = new VBox(18);

        content.setPadding(new Insets(26));

        // Keep page transparent so the background on rightLayout stays fixed.
        content.setStyle("-fx-background-color: transparent;");

        return content;
    }

    private VBox createDetailsCard(
            String heading,
            String name,
            String address,
            String cargo,
            String time) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(22));

        applyCardStyle(card);

        card.getChildren().add(
            pageHeading(heading, name)
        );

        Label addressLabel = new Label(address);
        Label cargoLabel = new Label(cargo);
        Label timeLabel = new Label(time);

        for (Label label : new Label[]{
            addressLabel, cargoLabel, timeLabel
        }) {
            label.setWrapText(true);

            label.setStyle(
                "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-size: 13px;"
            );
        }

        card.getChildren().addAll(
            addressLabel, cargoLabel, timeLabel
        );

        return card;
    }

    private VBox simplePage(
            String title,
            String subtitle,
            String... details) {

        VBox content = createPageContainer();

        content.getChildren().add(
            pageHeading(title, subtitle)
        );

        VBox card = new VBox(15);
        card.setPadding(new Insets(24));

        applyCardStyle(card);

        for (String detail : details) {

            Label line = new Label("•  " + detail);
            line.setWrapText(true);

            line.setStyle(
                "-fx-text-fill: " + TEXT + ";"
                + "-fx-font-size: 14px;"
            );

            card.getChildren().add(line);
        }

        content.getChildren().add(card);

        return content;
    }

    private VBox pageHeading(String title, String subtitle) {

        VBox heading = new VBox(6);

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 23px;"
            + "-fx-font-weight: bold;"
        );

        Label subtitleLabel = new Label(subtitle);

        subtitleLabel.setWrapText(true);

        subtitleLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
        );

        heading.getChildren().addAll(
            titleLabel, subtitleLabel
        );

        return heading;
    }

    // SCROLL PANE - FIXED BACKGROUND SUPPORT

    private ScrollPane createScrollablePage(VBox content) {

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setPannable(true);

        // ScrollPane remains transparent.
        // Only its content scrolls; parent background stays in place.
        scroll.setStyle(
            "-fx-background: transparent;"
            + "-fx-background-color: transparent;"
            + "-fx-border-color: transparent;"
        );

        scroll.setBackground(Background.EMPTY);
        content.setBackground(Background.EMPTY);
        content.setStyle("-fx-background-color: transparent;");

        return scroll;
    }

    // BUTTON DESIGN

    private Button actionButton(String text, boolean primary) {

        Button button = new Button(text);

        button.setPadding(new Insets(10, 15, 10, 15));

        if (primary) {

            button.setStyle(
                "-fx-background-color: linear-gradient(to right, "
                + "#075438, #08784F);"
                + "-fx-text-fill: white;"
                + "-fx-border-color: " + GREEN + ";"
                + "-fx-border-radius: 6;"
                + "-fx-background-radius: 6;"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;"
            );

        } else {

            button.setStyle(
                "-fx-background-color: " + SOFT + ";"
                + "-fx-text-fill: " + TEXT + ";"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-border-radius: 6;"
                + "-fx-background-radius: 6;"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;"
            );
        }

        return button;
    }

    // POPUP MESSAGE

    private void showInfo(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // LOGOUT DIALOG

    private void showLogoutDialog() {

        Dialog<Void> dialog = new Dialog<>();

        dialog.initOwner(primaryStage);
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.setHeaderText(null);

        DialogPane pane = dialog.getDialogPane();

        pane.getButtonTypes().clear();
        pane.setHeaderText(null);
        pane.setGraphic(null);

        pane.setStyle(
            "-fx-background-color: #06231D;"
            + "-fx-background-radius: 18;"
            + "-fx-border-radius: 18;"
            + "-fx-padding: 0;"
        );

        pane.setPrefSize(560, 390);

        Label icon = new Label("↪");

        icon.setStyle(
            "-fx-text-fill: #A8D96B;"
            + "-fx-font-size: 32px;"
            + "-fx-font-weight: bold;"
        );

        Label heading = new Label("Are you sure?");

        heading.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 28px;"
            + "-fx-font-weight: bold;"
        );

        Label subheading = new Label("Do you want to log out?");

        subheading.setStyle(
            "-fx-text-fill: #A8D96B;"
            + "-fx-font-size: 23px;"
            + "-fx-font-weight: bold;"
        );

        Label message = new Label(
            "Your delivery journey is important to us.\n"
            + "Are you sure you want to leave your dashboard?"
        );

        message.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 16px;"
            + "-fx-text-alignment: center;"
        );

        Runnable closePopup = () -> {
            dialog.getDialogPane().getScene().getWindow().hide();
        };

        Button closeButton = new Button("×");

        closeButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: #FF4D4D;"
            + "-fx-font-size: 28px;"
            + "-fx-font-weight: bold;"
            + "-fx-cursor: hand;"
        );

        closeButton.setOnAction(e -> closePopup.run());

        HBox topBar = new HBox(closeButton);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        Button logoutButton = new Button("Yes, Logout");

        logoutButton.setPrefWidth(135);

        logoutButton.setStyle(
            "-fx-background-color: #E52525;"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 20;"
            + "-fx-cursor: hand;"
        );

        Button cancelButton = new Button("Cancel");

        cancelButton.setPrefWidth(135);

        cancelButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 14px;"
            + "-fx-border-color: #66877A;"
            + "-fx-border-radius: 25;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 20;"
            + "-fx-cursor: hand;"
        );

        HBox buttonBox = new HBox(
            12,
            logoutButton,
            cancelButton
        );

        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));

        VBox content = new VBox(
            12,
            topBar,
            icon,
            heading,
            subheading,
            message,
            buttonBox
        );

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(15, 20, 20, 20));

        pane.setContent(content);

        Rectangle clip = new Rectangle();

        clip.widthProperty().bind(pane.widthProperty());
        clip.heightProperty().bind(pane.heightProperty());

        clip.setArcWidth(36);
        clip.setArcHeight(36);

        pane.setClip(clip);

        cancelButton.setOnAction(e -> closePopup.run());

        closeButton.setOnAction(e -> closePopup.run());

        logoutButton.setOnAction(e -> {

            closePopup.run();

            Platform.runLater(() -> {
                try {
                    new HomePage().show(primaryStage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        });

        dialog.showAndWait();
    }
}
