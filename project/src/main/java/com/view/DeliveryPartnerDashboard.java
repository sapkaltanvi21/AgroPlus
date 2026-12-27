
package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import javafx.scene.shape.Rectangle;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.controller.DeliveryAssignmentController;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.DeliveryAssignmentModel;
import com.service.DeliveryAssignmentService.DeliveryDashboardStats;

public class DeliveryPartnerDashboard {

    private final String partnerId;
    private final DeliveryAssignmentController assignmentController = new DeliveryAssignmentController();
    private ListenerRegistration assignmentListener;
    private ListenerRegistration partnerProfileListener;
    private final List<DeliveryAssignmentModel> assignments = new ArrayList<>();
    private final Set<String> processingAssignments = new HashSet<>();
    private DeliveryAssignmentModel activeAssignment;
    private String currentPage = "dashboard";
    private Label todayKpi, pendingKpi, completedKpi, earningsKpi;
    private Label timelineHeading, timelineSubtitle, pickupName, pickupAddress, pickupExtra;
    private Label deliveryName, deliveryAddress, deliveryExtra;
    private final Label[] scheduleLocations = new Label[3];
    private final Label[] scheduleStatuses = new Label[3];
    private Label routePickupLabel, routeDestinationLabel, routeDescriptionLabel;
    private int scheduleRowIndex;
    private Map<String, Object> partnerProfile = Map.of();
    private Label headerDutyLabel;
    private Label headerPartnerNameLabel;
    private String dutyStatusText = "Duty status not set";

    public DeliveryPartnerDashboard() { this(null); }

    public DeliveryPartnerDashboard(String partnerId) {
        this.partnerId = partnerId;
    }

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

    private int currentStep = 2;
    private boolean onDuty;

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
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> stopListening());
        startListening();
    }

    private void startListening() {
        if (partnerId == null || partnerId.isBlank()) return;
        if (assignmentListener == null) {
            try {
                assignmentListener = assignmentController.listen(partnerId, (records, stats) ->
                    Platform.runLater(() -> applySnapshot(records, stats)), error ->
                    Platform.runLater(() -> showInfo("Firebase connection", error.getMessage() == null
                        ? "Could not load delivery assignments." : error.getMessage())));
            } catch (RuntimeException error) {
                showInfo("Firebase connection", error.getMessage() == null
                    ? "Could not connect to Firestore." : error.getMessage());
            }
        }
        if (partnerProfileListener == null) {
            try {
                partnerProfileListener = assignmentController.listenToPartnerProfile(partnerId,
                        profile -> Platform.runLater(() -> applyPartnerProfile(profile)),
                        error -> Platform.runLater(() -> showInfo("Partner profile", error.getMessage() == null
                                ? "Could not load delivery partner information." : error.getMessage())));
            } catch (RuntimeException error) {
                showInfo("Partner profile", error.getMessage() == null
                        ? "Could not connect to the partner profile." : error.getMessage());
            }
        }
    }

    private void stopListening() {
        if (assignmentListener != null) {
            assignmentListener.remove();
            assignmentListener = null;
        }
        if (partnerProfileListener != null) {
            partnerProfileListener.remove();
            partnerProfileListener = null;
        }
    }

    private void applyPartnerProfile(Map<String, Object> profile) {
        partnerProfile = profile == null ? Map.of() : new LinkedHashMap<>(profile);
        Object duty = partnerProfile.get("dutyStatus");
        if (duty instanceof Boolean) {
            onDuty = (Boolean) duty;
            dutyStatusText = onDuty ? "On Duty" : "Off Duty";
        } else if (duty instanceof String && !((String) duty).isBlank()) {
            dutyStatusText = ((String) duty).trim();
            onDuty = "On Duty".equalsIgnoreCase(dutyStatusText);
        } else {
            onDuty = false;
            dutyStatusText = "Duty status not set";
        }
        updateHeaderProfile();
        if ("settings".equals(currentPage) && pageScroll != null) {
            pageScroll.setContent(pageContent(currentPage));
        }
        activeAssignment = selectActiveAssignment();
        updateDashboardDetails();
    }

    private String partnerProfileValue(String... keys) {
        for (String key : keys) {
            Object value = partnerProfile.get(key);
            if (value instanceof String && !((String) value).isBlank()) return ((String) value).trim();
        }
        return "Not provided";
    }

    private void updateHeaderProfile() {
        if (headerPartnerNameLabel != null) {
            headerPartnerNameLabel.setText(partnerProfileValue("name"));
        }
        if (headerDutyLabel != null) {
            headerDutyLabel.setText(dutyStatusText);
            headerDutyLabel.setStyle(
                "-fx-background-color: " + (onDuty ? "rgba(221,244,217,0.95)" : "rgba(255,232,205,0.96)") + ";"
                + "-fx-text-fill: " + DARK_GREEN + ";"
                + "-fx-background-radius: 20;"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
            );
        }
    }

    private void applySnapshot(List<DeliveryAssignmentModel> records, DeliveryDashboardStats stats) {
        assignments.clear();
        assignments.addAll(records);
        activeAssignment = selectActiveAssignment();
        if (todayKpi != null) todayKpi.setText(String.valueOf(stats.getTodayDeliveries()));
        if (pendingKpi != null) pendingKpi.setText(String.valueOf(stats.getPendingAssignments()));
        if (completedKpi != null) completedKpi.setText(String.valueOf(stats.getCompletedDeliveries()));
        if (earningsKpi != null) earningsKpi.setText("INR " + String.format("%,d", stats.getTotalEarnings()));
        updateDashboardDetails();
        if (!"dashboard".equals(currentPage) && pageScroll != null) {
            pageScroll.setContent(pageContent(currentPage));
        }
    }

    private DeliveryAssignmentModel selectActiveAssignment() {
        if (partnerId == null) return null;
        for (DeliveryAssignmentModel a : assignments) {
            String status = a.getDeliveryStatus();
            boolean closed = "Rejected".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)
                    || "Canceled".equalsIgnoreCase(status);
            if (partnerId.equals(a.getDeliveryPartnerId()) && !closed
                    && !("Delivered".equalsIgnoreCase(status) && a.isFarmerNotified())) return a;
        }
        if (!onDuty) return null;
        for (DeliveryAssignmentModel a : assignments) {
            if ((a.getDeliveryPartnerId() == null || a.getDeliveryPartnerId().isBlank())
                    && "Pending".equalsIgnoreCase(a.getAssignmentStatus())) return a;
        }
        return null;
    }

    private void updateDashboardDetails() {
        if (timelineHeading == null) return;
        if (activeAssignment == null) {
            timelineHeading.setText("Active Assignment: No assignment selected");
            timelineSubtitle.setText("New confirmed orders will appear as delivery assignments");
            deliveryBadge.setText("No active assignment");
            currentStep = 2;
            if (pickupName != null) pickupName.setText("Pickup details unavailable");
            if (pickupAddress != null) pickupAddress.setText("No nursery location provided");
            if (pickupExtra != null) pickupExtra.setText("No active cargo");
            if (deliveryName != null) deliveryName.setText("Farmer details unavailable");
            if (deliveryAddress != null) deliveryAddress.setText("No delivery address provided");
            if (deliveryExtra != null) deliveryExtra.setText("Delivery payout: INR 0");
        } else {
            timelineHeading.setText("Active Assignment: Order #" + activeAssignment.getOrderId());
            timelineSubtitle.setText(activeAssignment.getProductName() + " | " + activeAssignment.getFarmerName());
            if (pickupName != null) pickupName.setText(blankFallback(activeAssignment.getNurseryName(), "Nursery details unavailable"));
            if (pickupAddress != null) pickupAddress.setText(activeAssignment.getPickupLocation());
            if (pickupExtra != null) pickupExtra.setText("Cargo: " + activeAssignment.getProductName() + " x " + activeAssignment.getQuantity());
            if (deliveryName != null) deliveryName.setText(activeAssignment.getFarmerName());
            if (deliveryAddress != null) deliveryAddress.setText(activeAssignment.getDeliveryLocation());
            if (deliveryExtra != null) deliveryExtra.setText("Delivery payout: " + money(activeAssignment.getDeliveryCharge()));
            String status = activeAssignment.getDeliveryStatus();
            currentStep = activeAssignment.isFarmerNotified() ? 7 : switch (status == null ? "Pending" : status) {
                case "Accepted" -> 3;
                case "Picked Up" -> 4;
                case "In Transit" -> 5;
                case "Delivered" -> 6;
                default -> 2;
            };
            deliveryBadge.setText("Step " + currentStep + ": " + (currentStep == 2 ? "Nursery Confirms" :
                currentStep == 7 ? "Farmer Notified" : status));
        }
        if (timelineCards[0] != null) updateTimeline();
        updateScheduleAndRoute();
    }

    private void updateScheduleAndRoute() {
        if (activeAssignment == null) {
            for (int i = 0; i < 3; i++) {
                if (scheduleLocations[i] != null) scheduleLocations[i].setText("No active delivery assignment");
                if (scheduleStatuses[i] != null) scheduleStatuses[i].setText("Unavailable");
            }
            if (routePickupLabel != null) routePickupLabel.setText("Pickup location not provided");
            if (routeDestinationLabel != null) routeDestinationLabel.setText("Delivery location not provided");
            if (routeDescriptionLabel != null) routeDescriptionLabel.setText("Route and arrival details are not available");
            return;
        }
        String pickup = blankFallback(activeAssignment.getPickupLocation(), "Pickup location not provided");
        String destination = blankFallback(activeAssignment.getDeliveryLocation(), "Delivery location not provided");
        String status = blankFallback(activeAssignment.getDeliveryStatus(), "Pending");
        if (scheduleLocations[0] != null) scheduleLocations[0].setText(blankFallback(activeAssignment.getNurseryName(), "Nursery details unavailable") + " | " + pickup);
        if (scheduleLocations[1] != null) scheduleLocations[1].setText("Order #" + activeAssignment.getOrderId() + " | " + activeAssignment.getProductName());
        if (scheduleLocations[2] != null) scheduleLocations[2].setText(blankFallback(activeAssignment.getFarmerName(), "Farmer details unavailable") + " | " + destination);
        for (Label label : scheduleStatuses) if (label != null) label.setText(status);
        if (routePickupLabel != null) routePickupLabel.setText(pickup);
        if (routeDestinationLabel != null) routeDestinationLabel.setText(destination);
        if (routeDescriptionLabel != null) routeDescriptionLabel.setText("Order #" + activeAssignment.getOrderId() + " | Status: " + status);
    }

    private static String blankFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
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
        Label truck = new Label("KN");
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
        addMenuButton(menu, "Dashboard", "dashboard", true);
        addMenuButton(menu, "New Assignments", "assignments", false);
        addMenuButton(menu, "Active Deliveries", "active", false);
        addMenuButton(menu, "Delivery History", "history", false);
        addMenuButton(menu, "Earnings", "earnings", false);
        addMenuButton(menu, "Notifications", "notifications", false);
        addMenuButton(menu, "Profile & Settings", "settings", false);
        addMenuButton(menu, "Logout", "logout", false);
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

        Label duty = new Label(dutyStatusText);
        headerDutyLabel = duty;
        duty.setPadding(new Insets(8, 13, 8, 13));

        duty.setStyle(
            "-fx-background-color: rgba(221,244,217,0.95);"
            + "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-background-radius: 20;"
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
        );

        Label name = new Label(partnerProfileValue("name"));
        headerPartnerNameLabel = name;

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
        updateHeaderProfile();

        return header;
    }

    // DASHBOARD HOME PAGE

    private VBox createDashboardContent() {

        VBox content = new VBox(24);
        content.setPadding(new Insets(26));

        // Transparent content allows the fixed parent background to show.
        content.setStyle("-fx-background-color: transparent;");

        HBox kpiRow = new HBox(16);
        VBox todayCard = createKpiCard("Today's Deliveries", "Loading...", GREEN);
        VBox pendingCard = createKpiCard("Pending Assignments", "Loading...", "#904D00");
        VBox completedCard = createKpiCard("Completed Deliveries", "Loading...", GREEN);
        VBox earningsCard = createKpiCard("Total Earnings", "Loading...", GREEN);
        todayKpi = (Label) todayCard.getChildren().get(1);
        pendingKpi = (Label) pendingCard.getChildren().get(1);
        completedKpi = (Label) completedCard.getChildren().get(1);
        earningsKpi = (Label) earningsCard.getChildren().get(1);
        kpiRow.getChildren().addAll(todayCard, pendingCard, completedCard, earningsCard);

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
        timelineHeading = new Label("Active Assignment: Loading assignments...");
        Label heading = timelineHeading;

        heading.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 19px;"
            + "-fx-font-weight: bold;"
        );

        timelineSubtitle = new Label("Live 7-stage nursery-to-farm delivery tracking");
        Label subtitle = timelineSubtitle;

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
        if (activeAssignment == null) {
            showInfo("Delivery Status", "Select an available assignment first.");
            return;
        }
        if (step != currentStep + 1 || processingAssignments.contains(activeAssignment.getDocumentId())) {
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

        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        String id = activeAssignment.getDocumentId();
        processingAssignments.add(id);
        setActionButtonsDisabled(true);
        java.util.function.BiConsumer<Boolean, Throwable> done = (ok, error) -> Platform.runLater(() -> {
            processingAssignments.remove(id);
            setActionButtonsDisabled(false);
            if (error != null || !Boolean.TRUE.equals(ok)) {
                showInfo("Delivery Status", error == null ? "The update could not be saved." : error.getMessage());
            } else showInfo("Status Updated", "Delivery status updated successfully.");
        });
        if (step == 3) assignmentController.accept(id, partnerId, done);
        else if (step == 4) assignmentController.advance(id, partnerId, "Picked Up", done);
        else if (step == 5) assignmentController.advance(id, partnerId, "In Transit", done);
        else if (step == 6) assignmentController.advance(id, partnerId, "Delivered", done);
        else if (step == 7) assignmentController.notifyFarmer(id, partnerId, done);
    }

    private void setActionButtonsDisabled(boolean disabled) {
        if (acceptButton != null) acceptButton.setDisable(disabled || currentStep != 2 || activeAssignment == null
                || !"Pending".equalsIgnoreCase(activeAssignment.getAssignmentStatus()) || !onDuty
                || !(activeAssignment.getDeliveryPartnerId() == null || activeAssignment.getDeliveryPartnerId().isBlank()
                    || partnerId != null && partnerId.equals(activeAssignment.getDeliveryPartnerId())));
        if (pickedUpButton != null) pickedUpButton.setDisable(disabled || currentStep != 3);
        if (transitButton != null) transitButton.setDisable(disabled || currentStep != 4);
        if (deliveredButton != null) deliveredButton.setDisable(disabled || currentStep != 5);
        if (notifyFarmerButton != null) notifyFarmerButton.setDisable(disabled || currentStep != 6);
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

        boolean unassigned = activeAssignment != null && (activeAssignment.getDeliveryPartnerId() == null
            || activeAssignment.getDeliveryPartnerId().isBlank());
        boolean pendingForThisPartner = activeAssignment != null
            && "Pending".equalsIgnoreCase(activeAssignment.getAssignmentStatus())
            && (unassigned || partnerId != null && partnerId.equals(activeAssignment.getDeliveryPartnerId()));
        acceptButton.setDisable(currentStep != 2 || !pendingForThisPartner || !onDuty);
        pickedUpButton.setDisable(currentStep != 3);
        transitButton.setDisable(currentStep != 4);
        deliveredButton.setDisable(currentStep != 5);
        notifyFarmerButton.setDisable(currentStep != 6 || activeAssignment == null || activeAssignment.isFarmerNotified());
    }

    // PICKUP AND DELIVERY CARDS

    private HBox createLocationCards() {
        HBox row = new HBox(18);
        VBox pickup = createLocationCard("PICKUP LOCATION (NURSERY)", "Loading nursery details...", "Pickup location unavailable", "No active cargo", false);
        VBox delivery = createLocationCard("DELIVERY LOCATION (FARMER)", "Loading farmer details...", "Delivery location unavailable", "Delivery payout: INR 0", true);
        HBox.setHgrow(pickup, Priority.ALWAYS); HBox.setHgrow(delivery, Priority.ALWAYS);
        row.getChildren().addAll(pickup, delivery); return row;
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
        if (isDelivery) deliveryName = nameLabel; else pickupName = nameLabel;
        nameLabel.setWrapText(true);

        nameLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 18px;"
            + "-fx-font-weight: bold;"
        );

        Label addressLabel = new Label(address);
        if (isDelivery) deliveryAddress = addressLabel; else pickupAddress = addressLabel;
        addressLabel.setWrapText(true);

        addressLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 13px;"
        );

        Label extraLabel = new Label(extra);
        if (isDelivery) deliveryExtra = extraLabel; else pickupExtra = extraLabel;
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
                    "Farmer: " + (activeAssignment == null ? "Not provided" : blankFallback(activeAssignment.getFarmerName(), "Not provided")) + "\n"
                    + "Location: " + (activeAssignment == null ? "Not provided" : activeAssignment.getDeliveryLocation()) + "\n"
                    + "Phone: " + (activeAssignment == null ? "Not provided" : blankFallback(activeAssignment.getFarmerPhone(), "Not provided"))
                );
            } else {
                showInfo(
                    "Contact Nursery",
                    "Nursery: " + (activeAssignment == null ? "Not provided" : blankFallback(activeAssignment.getNurseryName(), "Not provided")) + "\n"
                    + "Location: " + (activeAssignment == null ? "Not provided" : activeAssignment.getPickupLocation()) + "\n"
                    + "Phone: " + (activeAssignment == null ? "Not provided" : blankFallback(activeAssignment.getNurseryPhone(), "Not provided"))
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
        VBox section = new VBox(16); section.setPadding(new Insets(22)); applyCardStyle(section);
        section.getChildren().add(pageHeading("Today's Delivery Schedule", "Live assignment stages and locations"));
        scheduleRowIndex = 0;
        section.getChildren().addAll(
            createScheduleRow("—", "Nursery Pickup", "No active delivery assignment", "Unavailable"),
            createScheduleRow("—", "Delivery Progress", "No active delivery assignment", "Unavailable"),
            createScheduleRow("—", "Farmer Delivery", "No active delivery assignment", "Unavailable"));
        return section;
    }

    private HBox createScheduleRow(String time, String task, String location, String status) {
        int index = scheduleRowIndex++;
        HBox row = new HBox(16); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(14));
        row.setStyle("-fx-background-color: rgba(221,244,217,0.80);-fx-background-radius: 8;");
        Label timeLabel = new Label(time); timeLabel.setMinWidth(90);
        timeLabel.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 13px;-fx-font-weight: bold;");
        VBox details = new VBox(4);
        Label taskLabel = new Label(task); taskLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 14px;-fx-font-weight: bold;");
        Label locationLabel = new Label(location); locationLabel.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 12px;");
        if (index < scheduleLocations.length) scheduleLocations[index] = locationLabel;
        details.getChildren().addAll(taskLabel, locationLabel);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label statusLabel = new Label(status); statusLabel.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 12px;-fx-font-weight: bold;");
        if (index < scheduleStatuses.length) scheduleStatuses[index] = statusLabel;
        row.getChildren().addAll(timeLabel, details, spacer, statusLabel); return row;
    }

    // ROUTE SUMMARY

    private VBox createRouteSummary() {
        VBox card = new VBox(14); card.setPadding(new Insets(22)); applyCardStyle(card);
        card.getChildren().add(pageHeading("Route Summary", "Current nursery-to-farm delivery route"));
        HBox route = new HBox(15); route.setAlignment(Pos.CENTER_LEFT);
        VBox pickup = new VBox(5); Label pickupTitle = new Label("PICKUP");
        pickupTitle.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 11px;-fx-font-weight: bold;");
        routePickupLabel = new Label("Pickup location not provided"); routePickupLabel.setWrapText(true);
        routePickupLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 15px;-fx-font-weight: bold;");
        pickup.getChildren().addAll(pickupTitle, routePickupLabel);
        Label routeIcon = new Label("→"); routeIcon.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 20px;");
        VBox destination = new VBox(5); Label destinationTitle = new Label("DESTINATION");
        destinationTitle.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 11px;-fx-font-weight: bold;");
        routeDestinationLabel = new Label("Delivery location not provided"); routeDestinationLabel.setWrapText(true);
        routeDestinationLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 15px;-fx-font-weight: bold;");
        destination.getChildren().addAll(destinationTitle, routeDestinationLabel);
        route.getChildren().addAll(pickup, routeIcon, destination); card.getChildren().add(route);
        routeDescriptionLabel = new Label("Route and arrival details are not available");
        routeDescriptionLabel.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 13px;");
        card.getChildren().add(routeDescriptionLabel); return card;
    }

    // SIDEBAR PAGE NAVIGATION

    private void showPage(String page) {
        if ("logout".equals(page)) { showLogoutDialog(); return; }
        currentPage = page;
        VBox content = pageContent(page);
        pageTitleLabel.setText(getPageTitle(page));
        pageScroll.setContent(content);
        pageScroll.setVvalue(0);
    }

    private VBox pageContent(String page) {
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

            default:
                content = createDashboardContent();
        }
        return content;
    }

    private String getPageTitle(String page) {

        switch (page) {

            case "dashboard":
                return "Dashboard";

            case "assignments":
                return "New Assignments";

            case "active":
                return "Active Deliveries";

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
        content.getChildren().add(pageHeading("New Assignments", "Review available nursery-to-farm delivery requests"));
        boolean found = false;
        for (DeliveryAssignmentModel a : assignments) {
            boolean open = a.getDeliveryPartnerId() == null || a.getDeliveryPartnerId().isBlank();
            boolean assignedToMe = partnerId != null && partnerId.equals(a.getDeliveryPartnerId());
            if ((!open && !assignedToMe) || !"Pending".equalsIgnoreCase(a.getAssignmentStatus())
                    || !"Pending".equalsIgnoreCase(a.getDeliveryStatus())) continue;
            found = true;
            VBox card = new VBox(12); card.setPadding(new Insets(22)); applyCardStyle(card);
            Label order = new Label("Order #" + a.getOrderId());
            order.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 18px;-fx-font-weight: bold;");
            Label nursery = new Label("Pickup: " + blankFallback(a.getNurseryName(), "Nursery details unavailable") + " | " + a.getPickupLocation());
            Label farmer = new Label("Delivery: " + blankFallback(a.getFarmerName(), "Farmer details unavailable") + " | " + a.getDeliveryLocation());
            Label cargo = new Label("Cargo: " + blankFallback(a.getProductName(), "Product details unavailable") + " x " + a.getQuantity());
            Label payout = new Label("Delivery Payout: " + money(a.getDeliveryCharge()));
            Label time = new Label("Assignment status: " + a.getAssignmentStatus());
            for (Label label : new Label[]{nursery, farmer, cargo, payout, time}) { label.setStyle("-fx-text-fill: " + TEXT + ";-fx-font-size: 13px;"); label.setWrapText(true); }
            Button accept = actionButton("Accept Assignment", true);
            accept.setDisable(!onDuty);
            accept.setOnAction(e -> {
                if (!processingAssignments.add(a.getDocumentId())) return;
                accept.setDisable(true);
                assignmentController.accept(a.getDocumentId(), partnerId, (ok, error) -> Platform.runLater(() -> {
                    processingAssignments.remove(a.getDocumentId());
                    if (error != null || !Boolean.TRUE.equals(ok)) { accept.setDisable(false); showInfo("Assignment", error == null ? "Could not accept assignment." : error.getMessage()); }
                    else showInfo("Assignment Accepted", "Order #" + a.getOrderId() + " has been accepted.");
                }));
            });
            Button reject = actionButton("Reject Assignment", false);
            reject.setDisable(!open || !onDuty);
            reject.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Reject order #" + a.getOrderId() + "?", ButtonType.CANCEL, ButtonType.OK);
                confirm.setHeaderText("Reject delivery assignment");
                if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
                if (!processingAssignments.add(a.getDocumentId())) return;
                reject.setDisable(true);
                assignmentController.reject(a.getDocumentId(), partnerId, "Declined by delivery partner", (ok, error) -> Platform.runLater(() -> {
                    processingAssignments.remove(a.getDocumentId());
                    if (error != null || !Boolean.TRUE.equals(ok)) {
                        reject.setDisable(false);
                        showInfo("Assignment", error == null ? "Could not reject assignment." : error.getMessage());
                    } else showInfo("Assignment Rejected", "Order #" + a.getOrderId() + " was rejected.");
                }));
            });
            HBox actions = new HBox(10, accept, reject);
            card.getChildren().addAll(order, nursery, farmer, cargo, payout, time, actions);
            content.getChildren().add(card);
        }
        if (!found) content.getChildren().add(emptyState("No pending delivery assignments are available."));
        return content;
    }

    private VBox emptyState(String message) {
        VBox box = new VBox(8); box.setPadding(new Insets(24)); applyCardStyle(box);
        Label label = new Label(message); label.setWrapText(true); label.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 14px;");
        box.getChildren().add(label); return box;
    }

    // ACTIVE DELIVERIES PAGE

    private VBox createActiveDeliveriesPage() {
        VBox content = createPageContainer();
        content.getChildren().add(pageHeading("Active Deliveries", "Track your currently assigned delivery"));
        boolean found = false;
        for (DeliveryAssignmentModel a : assignments) {
            String status = a.getDeliveryStatus();
            if (partnerId == null || !partnerId.equals(a.getDeliveryPartnerId())
                    || "Delivered".equalsIgnoreCase(status) || "Rejected".equalsIgnoreCase(status)
                    || "Cancelled".equalsIgnoreCase(status) || "Canceled".equalsIgnoreCase(status)) continue;
            found = true; VBox card = new VBox(12); card.setPadding(new Insets(22)); applyCardStyle(card);
            card.getChildren().addAll(
                detailLabel("Order #" + a.getOrderId(), true),
                detailLabel("Current Status: " + a.getDeliveryStatus(), false),
                detailLabel("Pickup: " + blankFallback(a.getNurseryName(), "Nursery details unavailable") + " | " + a.getPickupLocation(), false),
                detailLabel("Destination: " + blankFallback(a.getFarmerName(), "Farmer details unavailable") + " | " + a.getDeliveryLocation(), false),
                detailLabel("Cargo: " + blankFallback(a.getProductName(), "Product details unavailable") + " x " + a.getQuantity(), false),
                detailLabel("Delivery payout: " + money(a.getDeliveryCharge()), false));
            content.getChildren().add(card);
        }
        if (!found) content.getChildren().add(emptyState("You have no active deliveries."));
        return content;
    }

    private Label detailLabel(String text, boolean heading) {
        Label label = new Label(text); label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + (heading ? DARK_GREEN : TEXT) + ";-fx-font-size: " + (heading ? "19px" : "14px") + ";" + (heading ? "-fx-font-weight: bold;" : ""));
        return label;
    }

    // DELIVERY HISTORY PAGE

    private VBox createHistoryPage() {
        VBox content = createPageContainer();
        content.getChildren().add(pageHeading("Delivery History", "View your previously completed deliveries"));
        boolean found = false;
        for (DeliveryAssignmentModel a : assignments) {
            if (partnerId == null || !partnerId.equals(a.getDeliveryPartnerId()) || !"Delivered".equalsIgnoreCase(a.getDeliveryStatus())) continue;
            found = true;
            content.getChildren().add(createHistoryCard(a.getOrderId(), a.getPickupLocation() + " to " + a.getDeliveryLocation(), "Delivered", money(a.getDeliveryCharge()), a.getDeliveredAt() == null ? "Date unavailable" : a.getDeliveredAt().toDate().toString()));
        }
        if (!found) content.getChildren().add(emptyState("No completed deliveries yet."));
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
        content.getChildren().add(pageHeading("Earnings", "Your delivery payment summary"));
        List<DeliveryAssignmentModel> completedRows = assignments.stream().filter(a -> partnerId != null && partnerId.equals(a.getDeliveryPartnerId()) && "Delivered".equalsIgnoreCase(a.getDeliveryStatus())).toList();
        long completed = completedRows.size();
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.systemDefault());
        long completedToday = completedRows.stream().filter(a -> a.getDeliveredAt() != null
            && a.getDeliveredAt().toDate().toInstant().atZone(java.time.ZoneId.systemDefault())
                .toLocalDate().equals(today)).count();
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
            createKpiCard("Total Earnings", money(completedRows.stream().mapToLong(DeliveryAssignmentModel::getDeliveryCharge).sum()), GREEN),
            createKpiCard("Today's Earnings", money(completedRows.stream().filter(a -> a.getDeliveredAt() != null && a.getDeliveredAt().toDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().equals(today)).mapToLong(DeliveryAssignmentModel::getDeliveryCharge).sum()), GREEN),
            createKpiCard("Completed Deliveries", String.valueOf(completed), GREEN));
        for (Node node : cards.getChildren()) HBox.setHgrow(node, Priority.ALWAYS);
        VBox details = new VBox(14); details.setPadding(new Insets(22)); applyCardStyle(details);
        details.getChildren().add(pageHeading("Recent Delivery Payments", "Recorded delivery charges from completed assignments"));
        boolean found = false;
        for (DeliveryAssignmentModel a : assignments) {
            if (partnerId != null && partnerId.equals(a.getDeliveryPartnerId()) && "Delivered".equalsIgnoreCase(a.getDeliveryStatus())) {
                details.getChildren().add(createEarningRow("Order #" + a.getOrderId(), money(a.getDeliveryCharge()))); found = true;
            }
        }
        if (!found) details.getChildren().add(new Label("No completed delivery payments yet."));
        content.getChildren().addAll(cards, details); return content;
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

        List<AssignmentNotice> notices = new ArrayList<>();
        for (DeliveryAssignmentModel a : assignments) {
            boolean mine = partnerId != null && partnerId.equals(a.getDeliveryPartnerId());
            if (a.getAssignedAt() != null && (mine || "Pending".equalsIgnoreCase(a.getAssignmentStatus()))) notices.add(new AssignmentNotice("New Delivery Assignment", "Order #" + a.getOrderId() + " is available for delivery.", a.getAssignedAt()));
            if (mine && a.getAcceptedAt() != null) notices.add(new AssignmentNotice("Assignment Accepted", "You accepted order #" + a.getOrderId() + ".", a.getAcceptedAt()));
            if (mine && a.getPickedUpAt() != null) notices.add(new AssignmentNotice("Order Picked Up", "Order #" + a.getOrderId() + " was picked up.", a.getPickedUpAt()));
            if (mine && a.getInTransitAt() != null) notices.add(new AssignmentNotice("Delivery In Transit", "Order #" + a.getOrderId() + " is in transit.", a.getInTransitAt()));
            if (mine && a.getDeliveredAt() != null) notices.add(new AssignmentNotice("Order Delivered", "Order #" + a.getOrderId() + " was delivered.", a.getDeliveredAt()));
            if (mine && a.getRejectedAt() != null) notices.add(new AssignmentNotice("Assignment Rejected", "Order #" + a.getOrderId() + " was rejected.", a.getRejectedAt()));
            if (mine && a.isFarmerNotified() && a.getFarmerNotifiedAt() != null) notices.add(new AssignmentNotice("Farmer Notified", "The farmer was notified for order #" + a.getOrderId() + ".", a.getFarmerNotifiedAt()));
            if (mine && a.getPaymentStatus() != null && !a.getPaymentStatus().isBlank() && a.getPaymentUpdatedAt() != null) notices.add(new AssignmentNotice("Payment " + a.getPaymentStatus(), "Recorded payment status for order #" + a.getOrderId() + ".", a.getPaymentUpdatedAt()));
        }
        notices.sort((left, right) -> right.timestamp.compareTo(left.timestamp));
        if (notices.isEmpty()) content.getChildren().add(emptyState("No saved delivery activity yet."));
        else for (AssignmentNotice notice : notices) content.getChildren().add(createNotificationCard(notice.title, notice.message, notice.timestamp.toDate().toString()));

        return content;
    }

    private VBox createNotificationCard(
            String heading,
            String message,
            String time) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(18));

        applyCardStyle(card);

        Label title = new Label(heading);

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

    private static final class AssignmentNotice {
        private final String title;
        private final String message;
        private final com.google.cloud.Timestamp timestamp;
        private AssignmentNotice(String title, String message, com.google.cloud.Timestamp timestamp) {
            this.title = title;
            this.message = message;
            this.timestamp = timestamp;
        }
    }

    private String money(long amount) {
        return "INR " + String.format("%,d", amount);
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
            createProfileRow("Name", partnerProfileValue("name")),
            createProfileRow("Role", "Delivery Partner"),
            createProfileRow("Route", partnerProfileValue("assignedRoute", "route")),
            createProfileRow("Email", partnerProfileValue("email")),
            createProfileRow("Phone", partnerProfileValue("mobile", "phone")),
            createProfileRow("Partner ID", partnerId == null ? "Not provided" : partnerId)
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
            "Duty Status: " + dutyStatusText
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

            if (partnerId == null || partnerId.isBlank()) { showInfo("Duty Status", "Partner account ID is unavailable."); return; }
            boolean requestedDuty = !onDuty;
            dutyButton.setDisable(true);
            assignmentController.updateDutyStatus(partnerId, requestedDuty, (ok, error) -> Platform.runLater(() -> {
                dutyButton.setDisable(false);
                if (error != null || !Boolean.TRUE.equals(ok)) {
                    showInfo("Duty Status", error == null ? "Could not save duty status." : error.getMessage());
                    return;
                }
                onDuty = requestedDuty;
                dutyStatusText = onDuty ? "On Duty" : "Off Duty";
                dutyStatus.setText("Duty Status: " + dutyStatusText);
                dutyButton.setText(onDuty ? "Go Off Duty" : "Go On Duty");
                updateHeaderProfile();
                activeAssignment = selectActiveAssignment();
                updateDashboardDetails();
                showInfo("Duty Status Updated", "You are now " + dutyStatusText + ".");
            }));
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

            Label line = new Label("- " + detail);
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

    button.setStyle(
        "-fx-background-color: " + DARK_GREEN + ";"
        + "-fx-text-fill: " + WHITE + ";"
        + "-fx-border-color: " + DARK_GREEN + ";"
        + "-fx-border-radius: 6;"
        + "-fx-background-radius: 6;"
        + "-fx-font-size: 12px;"
        + "-fx-font-weight: bold;"
        + "-fx-cursor: hand;"
    );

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

        Label icon = new Label("->");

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

        Button closeButton = new Button("X");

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
                    stopListening();
                    new HomePage().show(primaryStage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        });

        dialog.showAndWait();
    }
}



