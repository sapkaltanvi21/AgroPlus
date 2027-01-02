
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
import javafx.scene.shape.SVGPath;
import javafx.application.Platform;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.List;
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
    private ListenerRegistration linkedNurseryProfileListener;
    private final List<DeliveryAssignmentModel> assignments = new ArrayList<>();
    private final Set<String> processingAssignments = new HashSet<>();
    private DeliveryAssignmentModel activeAssignment;
    private DeliveryAssignmentModel routeAssignment;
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
    private boolean nurseryDriverNotificationUnread;
    private String lastNurseryDriverNotificationAt = "";
    private ListenerRegistration nurseryLocationListener;
    private ListenerRegistration farmerLocationListener;
    private String listeningNurseryLocationId = "";
    private String linkedNurseryProfileId = "";
    private String listeningFarmerLocationId = "";
    private Map<String, Object> nurseryLocationProfile = Map.of();
    private Map<String, Object> farmerLocationProfile = Map.of();
    private String resolvedNurseryCoordinateLocation = "";
    private String resolvedFarmerCoordinateLocation = "";
    private String nurseryCoordinateLookup = "";
    private String farmerCoordinateLookup = "";
    private long nurseryProfileGeneration;
    private long farmerProfileGeneration;
    private Label routeDriverLocationLabel;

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
    private Label headerNotificationBadge;
    private final Map<String, Button> sidebarButtons = new LinkedHashMap<>();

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

        Scene scene = new Scene(root, 1540, 790);

        stage.setTitle("KrushiNext - Delivery Partner Dashboard");
        stage.setScene(scene);
        // ScreenUtil.setScreenSize(primaryStage);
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
        if (linkedNurseryProfileListener == null) {
            try {
                linkedNurseryProfileListener = assignmentController.listenToLinkedNurseryProfile(
                        partnerId, (nurseryId, profile) -> Platform.runLater(() -> {
                            linkedNurseryProfileId = nurseryId == null ? "" : nurseryId;
                            if (!linkedNurseryProfileId.isBlank()
                                    && (activeAssignment == null
                                        || activeAssignment.getNurseryId() == null
                                        || activeAssignment.getNurseryId().isBlank())
                                    && (activeAssignment == null
                                        || activeAssignment.getAssignedByNurseryId() == null
                                        || activeAssignment.getAssignedByNurseryId().isBlank())) {
                                nurseryLocationProfile = profile == null ? Map.of() : profile;
                            }
                            syncActiveRouteProfiles();
                            updateDashboardDetails();
                        }), error -> System.err.println(
                                "Could not load the nursery linked to this delivery partner: "
                                        + error.getMessage()));
            } catch (RuntimeException error) {
                System.err.println("Could not listen for the linked nursery profile: " + error.getMessage());
            }
        }
        if (assignmentListener != null || partnerId == null || partnerId.isBlank()) return;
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


    private void stopListening() {
        if (assignmentListener != null) {
            assignmentListener.remove();
            assignmentListener = null;
        }
        if (partnerProfileListener != null) {
            partnerProfileListener.remove();
            partnerProfileListener = null;
        }
        if (linkedNurseryProfileListener != null) {
            linkedNurseryProfileListener.remove();
            linkedNurseryProfileListener = null;
        }
        stopRouteProfileListeners();
    }

    private void applyPartnerProfile(Map<String, Object> profile) {
        Map<String, Object> nextProfile = profile == null ? Map.of() : new LinkedHashMap<>(profile);
        Object notificationTime = nextProfile.get("nurseryDriverNotificationAt");
        String notificationVersion = notificationTime == null ? "" : notificationTime.toString();
        if (!notificationVersion.isBlank()
                && !notificationVersion.equals(lastNurseryDriverNotificationAt)) {
            nurseryDriverNotificationUnread = true;
            lastNurseryDriverNotificationAt = notificationVersion;
        }
        partnerProfile = nextProfile;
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
        updateHeaderNotificationBadge();
        if ("settings".equals(currentPage) && pageScroll != null) {
            pageScroll.setContent(pageContent(currentPage));
        } else if ("notifications".equals(currentPage) && pageScroll != null) {
            pageScroll.setContent(pageContent(currentPage));
        }
        activeAssignment = selectActiveAssignment();
        routeAssignment = activeAssignment == null ? latestPartnerAssignment() : activeAssignment;
        syncActiveRouteProfiles();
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
            String name = partnerProfileValue("name");
            if ("Not provided".equals(name)) name = "Delivery Partner";
            headerPartnerNameLabel.setText("Welcome, " + name + "!");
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
        updateHeaderNotificationBadge();
        activeAssignment = selectActiveAssignment();
        routeAssignment = activeAssignment == null ? latestPartnerAssignment() : activeAssignment;
        syncActiveRouteProfiles();
        if (todayKpi != null) todayKpi.setText(String.valueOf(stats.getTodayDeliveries()));
        if (pendingKpi != null) pendingKpi.setText(String.valueOf(stats.getPendingAssignments()));
        if (completedKpi != null) completedKpi.setText(String.valueOf(stats.getCompletedDeliveries()));
        if (earningsKpi != null) earningsKpi.setText("INR " + String.format("%,d", stats.getTotalEarnings()));
        updateDashboardDetails();
        if (!"dashboard".equals(currentPage) && pageScroll != null) {
            pageScroll.setContent(pageContent(currentPage));
        }
    }

    private void updateHeaderNotificationBadge() {
        if (headerNotificationBadge == null) return;
        long unreadAssignments = assignments.stream()
                .filter(assignment -> partnerId != null
                        && partnerId.equals(assignment.getDeliveryPartnerId())
                        && "Pending".equalsIgnoreCase(assignment.getAssignmentStatus())
                        && "Pending".equalsIgnoreCase(assignment.getDeliveryStatus()))
                .count();
        long unread = unreadAssignments + (nurseryDriverNotificationUnread ? 1 : 0);
        headerNotificationBadge.setText(Long.toString(unread));
        headerNotificationBadge.setVisible(unread > 0);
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

    private DeliveryAssignmentModel latestPartnerAssignment() {
        if (partnerId == null) return null;
        for (DeliveryAssignmentModel assignment : assignments) {
            if (partnerId.equals(assignment.getDeliveryPartnerId())) return assignment;
        }
        return null;
    }

    private void updateDashboardDetails() {
        if (activeAssignment == null) {
            if (timelineHeading != null) timelineHeading.setText("Active Assignment: No assignment selected");
            if (timelineSubtitle != null) timelineSubtitle.setText("New confirmed orders will appear as delivery assignments");
            if (deliveryBadge != null) deliveryBadge.setText("No active assignment");
            currentStep = 2;
            if (pickupName != null) pickupName.setText(routeNurseryName());
            if (pickupAddress != null) pickupAddress.setText(routePickupLocation());
            if (pickupExtra != null) pickupExtra.setText(routeAssignment == null
                    ? "No active cargo" : "Cargo: " + routeAssignment.getProductName()
                            + " x " + routeAssignment.getQuantity());
            if (deliveryName != null) deliveryName.setText(routeAssignment == null
                    ? "Farmer details unavailable"
                    : blankFallback(routeAssignment.getFarmerName(), "Farmer details unavailable"));
            if (deliveryAddress != null) deliveryAddress.setText(routeDestinationLocation());
            if (deliveryExtra != null) deliveryExtra.setText("Delivery payout: INR 30");
        } else {
            if (timelineHeading != null) timelineHeading.setText("Active Assignment: Order #" + activeAssignment.getOrderId());
            if (timelineSubtitle != null) timelineSubtitle.setText(activeAssignment.getProductName() + " | " + activeAssignment.getFarmerName());
            if (pickupName != null) pickupName.setText(routeNurseryName());
            if (pickupAddress != null) pickupAddress.setText(routePickupLocation());
            if (pickupExtra != null) pickupExtra.setText("Cargo: " + activeAssignment.getProductName() + " x " + activeAssignment.getQuantity());
            if (deliveryName != null) deliveryName.setText(blankFallback(activeAssignment.getFarmerName(), "Farmer details unavailable"));
            if (deliveryAddress != null) deliveryAddress.setText(routeDestinationLocation());
            if (deliveryExtra != null) deliveryExtra.setText("Delivery payout: INR 30");
            String status = activeAssignment.getDeliveryStatus();
            currentStep = activeAssignment.isFarmerNotified() ? 7 : switch (status == null ? "Pending" : status) {
                case "Accepted" -> 3;
                case "Picked Up" -> 4;
                case "In Transit" -> 5;
                case "Delivered" -> 6;
                default -> 2;
            };
            if (deliveryBadge != null) deliveryBadge.setText("Step " + currentStep + ": " + (currentStep == 2 ? "Nursery Confirms" :
                currentStep == 7 ? "Farmer Notified" : status));
        }
        if (timelineCards[0] != null) updateTimeline();
        updateScheduleAndRoute();
    }

    private void updateScheduleAndRoute() {
        if (activeAssignment == null) {
            if (routeAssignment == null) {
                for (int i = 0; i < 3; i++) {
                    if (scheduleLocations[i] != null) scheduleLocations[i].setText("No active delivery assignment");
                    if (scheduleStatuses[i] != null) scheduleStatuses[i].setText("Unavailable");
                }
            } else {
                if (scheduleLocations[0] != null) scheduleLocations[0].setText(routeNurseryName() + " | " + routePickupLocation());
                if (scheduleLocations[1] != null) scheduleLocations[1].setText("Order #" + routeAssignment.getOrderId() + " | " + routeAssignment.getProductName());
                if (scheduleLocations[2] != null) scheduleLocations[2].setText(blankFallback(routeAssignment.getFarmerName(), "Farmer details unavailable") + " | " + routeDestinationLocation());
                for (Label label : scheduleStatuses) if (label != null) label.setText(blankFallback(routeAssignment.getDeliveryStatus(), "Unavailable"));
            }
            if (routePickupLabel != null) routePickupLabel.setText(routePickupLocation());
            if (routeDestinationLabel != null) routeDestinationLabel.setText(routeDestinationLocation());
            if (routeDriverLocationLabel != null) {
                routeDriverLocationLabel.setText("Your location: "
                        + profileLocation(partnerProfile, "Driver location not saved"));
            }
            if (routeDescriptionLabel != null) routeDescriptionLabel.setText("Route and arrival details are not available");
            return;
        }
        String pickup = routePickupLocation();
        String destination = routeDestinationLocation();
        String status = blankFallback(activeAssignment.getDeliveryStatus(), "Pending");
        if (scheduleLocations[0] != null) scheduleLocations[0].setText(blankFallback(activeAssignment.getNurseryName(), "Nursery details unavailable") + " | " + pickup);
        if (scheduleLocations[1] != null) scheduleLocations[1].setText("Order #" + activeAssignment.getOrderId() + " | " + activeAssignment.getProductName());
        if (scheduleLocations[2] != null) scheduleLocations[2].setText(blankFallback(activeAssignment.getFarmerName(), "Farmer details unavailable") + " | " + destination);
        for (Label label : scheduleStatuses) if (label != null) label.setText(status);
        if (routePickupLabel != null) routePickupLabel.setText(pickup);
        if (routeDestinationLabel != null) routeDestinationLabel.setText(destination);
        if (routeDriverLocationLabel != null) {
            routeDriverLocationLabel.setText("Your location: "
                    + profileLocation(partnerProfile, "Driver location not saved"));
        }
        if (routeDescriptionLabel != null) routeDescriptionLabel.setText("Order #" + activeAssignment.getOrderId() + " | Status: " + status);
    }

    private String routePickupLocation() {
        String savedLocation = profileLocation(nurseryLocationProfile, "");
        if (savedLocation.isBlank()) savedLocation = resolvedNurseryCoordinateLocation;
        return savedLocation.isBlank()
                ? blankFallback(routeAssignment == null ? null : routeAssignment.getPickupLocation(),
                        "Pickup location not provided")
                : savedLocation;
    }

    private String routeNurseryName() {
        String savedName = profileText(nurseryLocationProfile,
                "nurseryName", "name", "fullName", "businessName");
        return savedName.isBlank()
                ? blankFallback(routeAssignment == null ? null : routeAssignment.getNurseryName(),
                        "Nursery details unavailable")
                : savedName;
    }

    private String routeDestinationLocation() {
        String savedLocation = profileLocation(farmerLocationProfile, "");
        if (savedLocation.isBlank()) savedLocation = resolvedFarmerCoordinateLocation;
        return savedLocation.isBlank()
                ? blankFallback(routeAssignment == null ? null : routeAssignment.getDeliveryLocation(),
                        "Delivery location not provided")
                : savedLocation;
    }

    private void syncActiveRouteProfiles() {
        String nurseryId = routeAssignment == null ? "" : blankFallback(
                routeAssignment.getNurseryId(), blankFallback(
                        routeAssignment.getAssignedByNurseryId(),
                        blankFallback(profileText(partnerProfile,
                                        "nurseryDriverNotificationNurseryId"),
                                linkedNurseryProfileId)));
        String farmerId = routeAssignment == null ? "" : blankFallback(routeAssignment.getFarmerId(), "");
        if (!nurseryId.equals(listeningNurseryLocationId)) {
            nurseryProfileGeneration++;
            if (nurseryLocationListener != null) nurseryLocationListener.remove();
            nurseryLocationListener = null;
            listeningNurseryLocationId = nurseryId;
            nurseryLocationProfile = Map.of();
            resolvedNurseryCoordinateLocation = "";
            nurseryCoordinateLookup = "";
        }
        if (!farmerId.equals(listeningFarmerLocationId)) {
            farmerProfileGeneration++;
            if (farmerLocationListener != null) farmerLocationListener.remove();
            farmerLocationListener = null;
            listeningFarmerLocationId = farmerId;
            farmerLocationProfile = Map.of();
            resolvedFarmerCoordinateLocation = "";
            farmerCoordinateLookup = "";
        }
        long nurseryGeneration = nurseryProfileGeneration;
        if (!nurseryId.isBlank() && nurseryLocationListener == null) {
            nurseryLocationListener = assignmentController.listenToUserProfile(nurseryId,
                    profile -> Platform.runLater(() -> {
                        if (nurseryGeneration != nurseryProfileGeneration
                                || !nurseryId.equals(listeningNurseryLocationId)) return;
                        nurseryLocationProfile = profile;
                        resolveCoordinateLocation(profile, true, nurseryGeneration);
                        updateDashboardDetails();
                    }), error -> { });
        }
        long farmerGeneration = farmerProfileGeneration;
        if (!farmerId.isBlank() && farmerLocationListener == null) {
            farmerLocationListener = assignmentController.listenToUserProfile(farmerId,
                    profile -> Platform.runLater(() -> {
                        if (farmerGeneration != farmerProfileGeneration
                                || !farmerId.equals(listeningFarmerLocationId)) return;
                        farmerLocationProfile = profile;
                        resolveCoordinateLocation(profile, false, farmerGeneration);
                        updateDashboardDetails();
                    }), error -> { });
        }
    }

    private void stopRouteProfileListeners() {
        nurseryProfileGeneration++;
        farmerProfileGeneration++;
        if (nurseryLocationListener != null) nurseryLocationListener.remove();
        if (farmerLocationListener != null) farmerLocationListener.remove();
        nurseryLocationListener = null;
        farmerLocationListener = null;
        listeningNurseryLocationId = "";
        listeningFarmerLocationId = "";
        nurseryLocationProfile = Map.of();
        farmerLocationProfile = Map.of();
        resolvedNurseryCoordinateLocation = "";
        resolvedFarmerCoordinateLocation = "";
        nurseryCoordinateLookup = "";
        farmerCoordinateLookup = "";
    }

    private static String profileLocation(Map<String, Object> profile, String fallback) {
        if (profile == null) return fallback;
        for (String key : new String[]{"address", "fullAddress", "location", "deliveryLocation"}) {
            Object value = profile.get(key);
            if (value != null && !value.toString().isBlank()) return value.toString().trim();
        }
        List<String> parts = new ArrayList<>();
        for (String key : new String[]{"city", "district", "state", "pincode", "pinCode"}) {
            Object value = profile.get(key);
            if (value != null && !value.toString().isBlank()) parts.add(value.toString().trim());
        }
        return parts.isEmpty() ? fallback : String.join(", ", parts);
    }

    private static String profileText(Map<String, Object> profile, String... keys) {
        if (profile == null) return "";
        for (String key : keys) {
            Object value = profile.get(key);
            if (value != null && !value.toString().isBlank()) return value.toString().trim();
        }
        return "";
    }

    private void resolveCoordinateLocation(Map<String, Object> profile,
            boolean nursery, long generation) {
        if (!profileLocation(profile, "").isBlank()) {
            if (nursery) resolvedNurseryCoordinateLocation = "";
            else resolvedFarmerCoordinateLocation = "";
            return;
        }
        double latitude = profileCoordinate(profile, "latitude");
        double longitude = profileCoordinate(profile, "longitude");
        if (latitude == 0.0 && longitude == 0.0) return;
        String lookup = latitude + "," + longitude;
        String previousLookup = nursery ? nurseryCoordinateLookup : farmerCoordinateLookup;
        if (lookup.equals(previousLookup)) return;
        if (nursery) {
            nurseryCoordinateLookup = lookup;
            resolvedNurseryCoordinateLocation = "";
        } else {
            farmerCoordinateLookup = lookup;
            resolvedFarmerCoordinateLocation = "";
        }

        String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="
                + latitude + "&lon=" + longitude + "&accept-language=en";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "KrushiNext/1.0")
                .GET().build();
        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) return;
                    String place = new org.json.JSONObject(response.body())
                            .optString("display_name", "").trim();
                    if (place.isBlank()) return;
                    Platform.runLater(() -> {
                        boolean stillCurrent = nursery
                                ? generation == nurseryProfileGeneration
                                    && lookup.equals(nurseryCoordinateLookup)
                                : generation == farmerProfileGeneration
                                    && lookup.equals(farmerCoordinateLookup);
                        if (!stillCurrent) return;
                        if (nursery) resolvedNurseryCoordinateLocation = place;
                        else resolvedFarmerCoordinateLocation = place;
                        updateDashboardDetails();
                    });
                }).exceptionally(error -> null);
    }

    private static double profileCoordinate(Map<String, Object> profile, String key) {
        Object value = profile == null ? null : profile.get(key);
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value instanceof String) {
            try {
                return Double.parseDouble(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private static String blankFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    // SIDEBAR

    private VBox createSidebar() {

        VBox sidebar = new VBox(5);
        sidebarButtons.clear();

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
            + "-fx-font-size: 21px;"
        );

        VBox brandText = new VBox(3);

        Label brandName = new Label("KrushiNext");

        brandName.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 22px;"
            + "-fx-font-weight: bold;"
        );

        Label role = new Label("Delivery Partner");

        role.setStyle(
            "-fx-text-fill: " + LIME + ";"
            + "-fx-font-size: 13px;"
        );

        brandText.getChildren().addAll(brandName, role);
        brand.getChildren().addAll(truck, brandText);

        VBox menu = new VBox(6);
        menu.setPadding(new Insets(20, 0, 0, 0));
        addMenuButton(menu, "Dashboard", "dashboard", true);
        addMenuButton(menu, "New Assignments", "assignments", false);
        addMenuButton(menu, "Active Deliveries", "active", false);
        addMenuButton(menu, "Pickup Details", "pickup", false);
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
            + "-fx-font-size: 12px;"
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
        SVGPath icon = new SVGPath();
        icon.setContent(menuIcon(page));
        icon.setFill(javafx.scene.paint.Color.TRANSPARENT);
        icon.setStroke(javafx.scene.paint.Color.WHITE);
        icon.setStrokeWidth(2.2);
        icon.setScaleX(0.72);
        icon.setScaleY(0.72);
        button.setGraphic(icon);
        button.setGraphicTextGap(9);
        sidebarButtons.put(page, button);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12));
        button.setStyle(menuStyle(selected));

        button.setOnAction(e -> {

            sidebarButtons.values().forEach(navButton -> navButton.setStyle(menuStyle(false)));
            button.setStyle(menuStyle(true));
            showPage(page);
        });

        menu.getChildren().add(button);
    }

    private String menuIcon(String page) {
        return switch (page) {
            case "dashboard" -> "M3 11.5 12 4l9 7.5 M5.5 10v10h5v-6h3v6h5V10";
            case "assignments" -> "M4 7h16v13H4z M8 7V4h8v3 M4 11h16 M10 11v3h4v-3";
            case "active" -> "M2 7h12v10H2z M14 10h5l3 3v4h-8z M6 20a2 2 0 1 0 0-4 2 2 0 0 0 0 4 M18 20a2 2 0 1 0 0-4 2 2 0 0 0 0 4";
            case "pickup" -> "M12 22s8-7 8-13a8 8 0 1 0-16 0c0 6 8 13 8 13 M12 12a3 3 0 1 0 0-6 3 3 0 0 0 0 6";
            case "history" -> "M6 3h12v18H6z M9 8h6 M9 12h6 M9 16h6";
            case "earnings" -> "M12 2v20 M17 6H9a3 3 0 0 0 0 6h6a3 3 0 0 1 0 6H7";
            case "notifications" -> "M18 9a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9 M10 21h4";
            case "settings" -> "M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8 M12 2v3 M12 19v3 M4.9 4.9 7 7 M17 17l2.1 2.1 M2 12h3 M19 12h3 M4.9 19.1 7 17 M17 7l2.1-2.1";
            case "logout" -> "M10 3H4v18h6 M14 8l5 4-5 4 M8 12h11";
            default -> "M12 5v14 M5 12h14";
        };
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

        headerPartnerNameLabel = new Label("Welcome!");
        headerPartnerNameLabel.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 23px;"
            + "-fx-font-weight: bold;"
        );

        pageTitleLabel = new Label("Dashboard");

        pageTitleLabel.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 21px;"
            + "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        SVGPath bellIcon = new SVGPath();
        bellIcon.setContent(
            "M12 2C9.24 2 7 4.24 7 7V11.5C7 13.43 6.21 15.17 5 16.5V18H19V16.5C17.79 15.17 17 13.43 17 11.5V7C17 4.24 14.76 2 12 2ZM10 20C10 21.1 10.9 22 12 22C13.1 22 14 21.1 14 20H10Z"
        );
        bellIcon.setFill(javafx.scene.paint.Color.WHITE);
        Button notifications = new Button();
        notifications.setGraphic(bellIcon);
        notifications.setAccessibleText("Notifications");
        notifications.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        notifications.setOnAction(event -> {
            Button sidebarNotification = sidebarButtons.get("notifications");
            if (sidebarNotification != null) sidebarNotification.fire();
            else showPage("notifications");
        });

        headerNotificationBadge = new Label("0");
        headerNotificationBadge.setStyle(
            "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";"
            + "-fx-text-fill: " + KrushiNextTheme.WHITE + ";"
            + "-fx-font-size: 11px; -fx-font-weight: bold;"
            + "-fx-background-radius: 20; -fx-padding: 3 6 3 6;"
        );
        headerNotificationBadge.setVisible(false);
        StackPane notificationBox = new StackPane(notifications, headerNotificationBadge);
        StackPane.setAlignment(headerNotificationBadge, Pos.TOP_RIGHT);
        headerNotificationBadge.setTranslateX(5);
        headerNotificationBadge.setTranslateY(-5);
        notificationBox.setMinSize(40, 40);
        notificationBox.setPrefSize(40, 40);

        Label duty = new Label("On Duty");
        duty.setPadding(new Insets(8, 13, 8, 13));

        duty.setStyle(
            "-fx-background-color: rgba(221,244,217,0.95);"
            + "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-background-radius: 20;"
            + "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
        );

        header.getChildren().addAll(
            headerPartnerNameLabel,
            pageTitleLabel,
            spacer,
            notificationBox,
            duty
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
        VBox todayCard = createKpiCard("Today's Deliveries", "0", GREEN);
        VBox pendingCard = createKpiCard("Pending Assignments", "0", "#904D00");
        VBox completedCard = createKpiCard("Completed Deliveries", "0", GREEN);
        VBox earningsCard = createKpiCard("Total Earnings", "INR 0", GREEN);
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
            + "-fx-font-size: 13px;"
        );

        Label number = new Label(value);

        number.setStyle(
            "-fx-text-fill: " + valueColor + ";"
            + "-fx-font-size: 30px;"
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
            + "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
        );

        timelineSubtitle = new Label("Live 7-stage nursery-to-farm delivery tracking");
        Label subtitle = timelineSubtitle;

        subtitle.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 14px;"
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
            + "-fx-font-size: 13px;"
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
            }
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
        if (acceptButton != null) acceptButton.setDisable(disabled || currentStep != 2);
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
                        + "-fx-font-size: 13px;"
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
        acceptButton.setDisable(currentStep != 2 || !unassigned);
        pickedUpButton.setDisable(currentStep != 3);
        transitButton.setDisable(currentStep != 4);
        deliveredButton.setDisable(currentStep != 5);
        notifyFarmerButton.setDisable(currentStep != 6 || activeAssignment == null || activeAssignment.isFarmerNotified());
    }

    // PICKUP AND DELIVERY CARDS

    private HBox createLocationCards() {
        HBox row = new HBox(18);
        VBox pickup = createLocationCard("PICKUP LOCATION (NURSERY)", "Loading nursery details...", "Pickup location unavailable", "No active cargo", false);
        VBox delivery = createLocationCard("DELIVERY LOCATION (FARMER)", "Loading farmer details...", "Delivery location unavailable", "Delivery payout: INR 30", true);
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
            + "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
        );

        Label nameLabel = new Label(name);
        if (isDelivery) deliveryName = nameLabel; else pickupName = nameLabel;
        nameLabel.setWrapText(true);

        nameLabel.setStyle(
            "-fx-text-fill: " + DARK_GREEN + ";"
            + "-fx-font-size: 19px;"
            + "-fx-font-weight: bold;"
        );

        Label addressLabel = new Label(address);
        if (isDelivery) deliveryAddress = addressLabel; else pickupAddress = addressLabel;
        addressLabel.setWrapText(true);

        addressLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 14px;"
        );

        Label extraLabel = new Label(extra);
        if (isDelivery) deliveryExtra = extraLabel; else pickupExtra = extraLabel;
        extraLabel.setWrapText(true);

        extraLabel.setStyle(
            "-fx-text-fill: " + (isDelivery ? GREEN : TEXT) + ";"
            + "-fx-font-size: 14px;"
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
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14));
        row.setStyle("-fx-background-color: rgba(221,244,217,0.80);-fx-background-radius: 8;");
        Label timeLabel = new Label(time);
        timeLabel.setMinWidth(90);
        timeLabel.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 14px;-fx-font-weight: bold;");
        VBox details = new VBox(4);
        Label taskLabel = new Label(task);
        taskLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 15px;-fx-font-weight: bold;");
        Label locationLabel = new Label(location);
        locationLabel.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 13px;");
        if (index < scheduleLocations.length) scheduleLocations[index] = locationLabel;
        details.getChildren().addAll(taskLabel, locationLabel);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label statusLabel = new Label(status);
        statusLabel.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 13px;-fx-font-weight: bold;");
        if (index < scheduleStatuses.length) scheduleStatuses[index] = statusLabel;
        row.getChildren().addAll(timeLabel, details, spacer, statusLabel);
        return row;
    }

    // ROUTE SUMMARY

    private VBox createRouteSummary() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22));
        applyCardStyle(card);
        card.getChildren().add(pageHeading("Route Summary", "Current nursery-to-farm delivery route"));
        HBox route = new HBox(15);
        route.setAlignment(Pos.CENTER_LEFT);
        VBox pickup = new VBox(5);
        Label pickupTitle = new Label("PICKUP");
        pickupTitle.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 12px;-fx-font-weight: bold;");
        routePickupLabel = new Label("Pickup location not provided");
        routePickupLabel.setWrapText(true);
        routePickupLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 16px;-fx-font-weight: bold;");
        pickup.getChildren().addAll(pickupTitle, routePickupLabel);
        Label routeIcon = new Label("→");
        routeIcon.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 21px;");
        VBox destination = new VBox(5);
        Label destinationTitle = new Label("DESTINATION");
        destinationTitle.setStyle("-fx-text-fill: " + GREEN + ";-fx-font-size: 12px;-fx-font-weight: bold;");
        routeDestinationLabel = new Label("Delivery location not provided");
        routeDestinationLabel.setWrapText(true);
        routeDestinationLabel.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 16px;-fx-font-weight: bold;");
        destination.getChildren().addAll(destinationTitle, routeDestinationLabel);
        route.getChildren().addAll(pickup, routeIcon, destination);
        card.getChildren().add(route);
        routeDriverLocationLabel = new Label("Your location: Driver location not saved");
        routeDriverLocationLabel.setWrapText(true);
        routeDriverLocationLabel.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 13px;");
        card.getChildren().add(routeDriverLocationLabel);
        routeDescriptionLabel = new Label("Route and arrival details are not available");
        routeDescriptionLabel.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 14px;");
        card.getChildren().add(routeDescriptionLabel);
        return card;
    }

    // SIDEBAR PAGE NAVIGATION

    private void showPage(String page) {
        if ("logout".equals(page)) { showLogoutDialog(); return; }
        currentPage = page;
        if ("notifications".equals(page)) {
            nurseryDriverNotificationUnread = false;
            updateHeaderNotificationBadge();
        }
        VBox content = pageContent(page);
        pageTitleLabel.setText(getPageTitle(page));
        pageScroll.setContent(content);
        pageScroll.setVvalue(0);
        updateDashboardDetails();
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
        List<DeliveryAssignmentModel> pendingAssignments = assignments.stream()
                .filter(a -> {
                    boolean assignedToMe = partnerId != null && partnerId.equals(a.getDeliveryPartnerId());
                    return assignedToMe
                            && "Pending".equalsIgnoreCase(a.getAssignmentStatus())
                            && "Pending".equalsIgnoreCase(a.getDeliveryStatus());
                })
                .sorted((left, right) -> Boolean.compare(
                        isNurseryAssignedToMe(right), isNurseryAssignedToMe(left)))
                .toList();
        for (DeliveryAssignmentModel a : pendingAssignments) {
            boolean assignedToMe = partnerId != null && partnerId.equals(a.getDeliveryPartnerId());
            found = true;
            VBox card = new VBox(12); card.setPadding(new Insets(22)); applyCardStyle(card);
            Label order = new Label("Order #" + a.getOrderId()
                    + (isNurseryAssignedToMe(a) ? " · Assigned by Nursery" : ""));
            order.setStyle("-fx-text-fill: " + DARK_GREEN + ";-fx-font-size: 18px;-fx-font-weight: bold;");
            Label nursery = new Label("Pickup: " + blankFallback(a.getNurseryName(), "Nursery details unavailable") + " | " + a.getPickupLocation());
            Label farmer = new Label("Delivery: " + blankFallback(a.getFarmerName(), "Farmer details unavailable") + " | " + a.getDeliveryLocation());
            Label cargo = new Label("Cargo: " + blankFallback(a.getProductName(), "Product details unavailable") + " x " + a.getQuantity());
            Label payout = new Label("Delivery Payout: " + money(a.getDeliveryCharge()));
            Label time = new Label(isNurseryAssignedToMe(a)
                    ? "Assigned by nursery · Waiting for your acceptance"
                    : "Assignment status: " + a.getAssignmentStatus());
            for (Label label : new Label[]{nursery, farmer, cargo, payout, time}) { label.setStyle("-fx-text-fill: " + TEXT + ";-fx-font-size: 13px;"); label.setWrapText(true); }
            Button accept = actionButton("Accept Assignment", true);
            accept.setDisable(!onDuty && !assignedToMe);
            accept.setOnAction(e -> {
                if (!processingAssignments.add(a.getDocumentId())) return;
                accept.setDisable(true);
                assignmentController.accept(a.getDocumentId(), partnerId, (ok, error) -> Platform.runLater(() -> {
                    processingAssignments.remove(a.getDocumentId());
                    if (error != null || !Boolean.TRUE.equals(ok)) { accept.setDisable(false); showInfo("Assignment", error == null ? "Could not accept assignment." : error.getMessage()); }
                    else {
                        showPage("active");
                    }
                }));
            });
            Button reject = actionButton("Reject Assignment", false);
            reject.setDisable(!assignedToMe && !onDuty);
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
                    }
                }));
            });
            HBox actions = new HBox(10, accept, reject);
            card.getChildren().addAll(order, nursery, farmer, cargo, payout, time, actions);
            content.getChildren().add(card);
        }
        if (!found) content.getChildren().add(emptyState("No pending delivery assignments are available."));
        return content;
    }

    private boolean isNurseryAssignedToMe(DeliveryAssignmentModel assignment) {
        return partnerId != null
                && partnerId.equals(assignment.getDeliveryPartnerId())
                && assignment.getAssignedByNurseryId() != null
                && !assignment.getAssignedByNurseryId().isBlank();
    }

    private VBox emptyState(String message) {
        VBox box = new VBox(8); box.setPadding(new Insets(24)); applyCardStyle(box);
        Label label = new Label(message); label.setWrapText(true); label.setStyle("-fx-text-fill: " + MUTED + ";-fx-font-size: 14px;");
        box.getChildren().add(label);
        return box;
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
            if (partnerId == null || !partnerId.equals(a.getDeliveryPartnerId()) || "Delivered".equalsIgnoreCase(a.getDeliveryStatus())) continue;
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
    // PICKUP DETAILS PAGE

    private VBox createPickupPage() {
        VBox content = createPageContainer();
        content.getChildren().add(pageHeading("Pickup & Delivery Details", "Nursery pickup and farmer delivery information"));
        DeliveryAssignmentModel a = routeAssignment;
        if (a == null || partnerId == null || !partnerId.equals(a.getDeliveryPartnerId())) {
            content.getChildren().add(emptyState("No delivery assignment details are available yet."));
            return content;
        }
        VBox pickup = createDetailsCard("PICKUP LOCATION - NURSERY", routeNurseryName(), routePickupLocation(), "Cargo: " + blankFallback(a.getProductName(), "Product details unavailable") + " × " + a.getQuantity(), "Status: " + a.getDeliveryStatus());
        VBox delivery = createDetailsCard("DELIVERY LOCATION - FARMER", blankFallback(a.getFarmerName(), "Farmer details unavailable"), routeDestinationLocation(), "Delivery payout: ₹30", "Status: " + a.getDeliveryStatus());
        content.getChildren().addAll(pickup, delivery);
        return content;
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
            content.getChildren().add(createHistoryCard(a.getOrderId(), a.getPickupLocation() + " to " + a.getDeliveryLocation(), "Delivered", "\u20B930", a.getAssignedAt() == null ? "Date unavailable" : a.getAssignedAt().toDate().toString()));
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
            + "-fx-font-size: 18px;"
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
                + "-fx-font-size: 14px;"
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
        List<DeliveryAssignmentModel> completedRows = assignments.stream()
                .filter(a -> partnerId != null && partnerId.equals(a.getDeliveryPartnerId())
                        && "Delivered".equalsIgnoreCase(a.getDeliveryStatus()))
                .toList();
        long completed = completedRows.size();
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.systemDefault());
        long completedToday = completedRows.stream()
                .filter(a -> a.getDeliveredAt() != null
                        && a.getDeliveredAt().toDate().toInstant()
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDate().equals(today))
                .count();
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
                createKpiCard("Total Earnings", money(completedRows.stream()
                        .mapToLong(DeliveryAssignmentModel::getDeliveryCharge).sum()), GREEN),
                createKpiCard("Today's Earnings", money(completedRows.stream()
                        .filter(a -> a.getDeliveredAt() != null && a.getDeliveredAt().toDate()
                                .toInstant().atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate().equals(today))
                        .mapToLong(DeliveryAssignmentModel::getDeliveryCharge).sum()), GREEN),
                createKpiCard("Completed Deliveries", String.valueOf(completed), GREEN));
        for (Node node : cards.getChildren()) HBox.setHgrow(node, Priority.ALWAYS);
        VBox details = new VBox(14);
        details.setPadding(new Insets(22));
        applyCardStyle(details);
        details.getChildren().add(pageHeading("Recent Delivery Payments",
                "Recorded delivery charges from completed assignments"));
        boolean found = false;
        for (DeliveryAssignmentModel a : completedRows) {
            details.getChildren().add(createEarningRow("Order #" + a.getOrderId(), money(a.getDeliveryCharge())));
            found = true;
        }
        if (!found) details.getChildren().add(new Label("No completed delivery payments yet."));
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
            + "-fx-font-size: 14px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amountLabel = new Label(amount);

        amountLabel.setStyle(
            "-fx-text-fill: " + GREEN + ";"
            + "-fx-font-size: 15px;"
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
            if (mine && a.getPartnerAssignedAt() != null
                    && a.getAssignedByNurseryId() != null
                    && !a.getAssignedByNurseryId().isBlank()) notices.add(new AssignmentNotice(
                    "New delivery order assigned",
                    blankFallback(a.getNurseryName(), "The nursery") + " sent you order #"
                            + a.getOrderId() + ". Review it and accept or reject the assignment.",
                    a.getPartnerAssignedAt()));
        }
        Object nurseryNoticeTime = partnerProfile.get("nurseryDriverNotificationAt");
        String nurseryNoticeMessage = partnerProfileValue("nurseryDriverNotificationMessage");
        if (nurseryNoticeTime instanceof com.google.cloud.Timestamp
                && !nurseryNoticeMessage.isBlank()) {
            notices.add(new AssignmentNotice(
                    partnerProfileValue("nurseryDriverNotificationTitle"),
                    nurseryNoticeMessage,
                    (com.google.cloud.Timestamp) nurseryNoticeTime));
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
            + "-fx-font-size: 16px;"
            + "-fx-font-weight: bold;"
        );

        Label description = new Label(message);
        description.setWrapText(true);

        description.setStyle(
            "-fx-text-fill: " + TEXT + ";"
            + "-fx-font-size: 14px;"
        );

        Label timeLabel = new Label(time);

        timeLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 12px;"
        );

        Button viewAssignments = actionButton("View New Assignments", true);
        viewAssignments.setOnAction(event -> {
            Button assignmentsButton = sidebarButtons.get("assignments");
            if (assignmentsButton != null) assignmentsButton.fire();
            else showPage("assignments");
        });

        card.getChildren().addAll(
            title, description, timeLabel, viewAssignments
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

        VBox locationCard = new VBox(12);
        locationCard.setPadding(new Insets(24));
        applyCardStyle(locationCard);
        locationCard.getChildren().add(pageHeading(
                "Delivery Partner Location",
                "Choose and save your current location on OpenStreetMap"));
        TextField locationField = new TextField(profileLocation(partnerProfile, ""));
        locationField.setPromptText("Select a location on the map or enter an address");
        locationField.setMaxWidth(Double.MAX_VALUE);
        double[] coordinates = {
            profileCoordinate(partnerProfile, "latitude"),
            profileCoordinate(partnerProfile, "longitude")
        };
        Button selectLocation = actionButton("Select on Map", true);
        selectLocation.setOnAction(event -> {
            Dialog<ButtonType> mapDialog = new Dialog<>();
            mapDialog.setTitle("Select Delivery Partner Location");
            mapDialog.setHeaderText("Choose your current location on OpenStreetMap");
            ButtonType confirmLocation = new ButtonType("Use Location", ButtonBar.ButtonData.OK_DONE);
            mapDialog.getDialogPane().getButtonTypes().setAll(confirmLocation, ButtonType.CANCEL);
            MapView map = new MapView(false);
            map.setPrefSize(1000, 680);
            map.setMinSize(0, 0);
            mapDialog.getDialogPane().setContent(map);
            mapDialog.getDialogPane().setPrefSize(1020, 740);
            mapDialog.setResizable(true);
            mapDialog.showAndWait().ifPresent(result -> {
                if (result != confirmLocation) return;
                coordinates[0] = map.getLatitude();
                coordinates[1] = map.getLongitude();
                MyFarmPage.getPlaceName(coordinates[0], coordinates[1], locationField);
            });
        });
        Button saveLocation = actionButton("Save Location", true);
        saveLocation.setOnAction(event -> {
            if (locationField.getText().isBlank()) {
                showInfo("Delivery Partner Location", "Select a location on the map or enter an address first.");
                return;
            }
            saveLocation.setDisable(true);
            assignmentController.updatePartnerLocation(partnerId, locationField.getText().trim(),
                    coordinates[0], coordinates[1], (saved, error) -> Platform.runLater(() -> {
                        saveLocation.setDisable(false);
                        if (error != null || !Boolean.TRUE.equals(saved)) {
                            showInfo("Location Save Failed", error == null
                                    ? "Could not save your location." : error.getMessage());
                            return;
                        }
                        Map<String, Object> updatedProfile = new LinkedHashMap<>(partnerProfile);
                        updatedProfile.put("location", locationField.getText().trim());
                        updatedProfile.put("address", locationField.getText().trim());
                        updatedProfile.put("latitude", coordinates[0]);
                        updatedProfile.put("longitude", coordinates[1]);
                        partnerProfile = updatedProfile;
                        updateDashboardDetails();
                    }));
        });
        HBox locationActions = new HBox(10, selectLocation, saveLocation);
        locationCard.getChildren().addAll(new Label("Current location"), locationField, locationActions);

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
            + "-fx-font-size: 15px;"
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
                routeAssignment = activeAssignment == null ? latestPartnerAssignment() : activeAssignment;
                syncActiveRouteProfiles();
                updateDashboardDetails();
            }));
        });

        preferences.getChildren().addAll(
            dutyStatus, dutyButton
        );

        content.getChildren().addAll(profile, locationCard, preferences);

        return content;
    }

    private HBox createProfileRow(String heading, String value) {

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(heading + ":");
        title.setMinWidth(100);

        title.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
        );

        Label detail = new Label(value);

        detail.setStyle(
            "-fx-text-fill: " + TEXT + ";"
            + "-fx-font-size: 14px;"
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
                + "-fx-font-size: 14px;"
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
                + "-fx-font-size: 15px;"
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
            + "-fx-font-size: 24px;"
            + "-fx-font-weight: bold;"
        );

        Label subtitleLabel = new Label(subtitle);

        subtitleLabel.setWrapText(true);

        subtitleLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";"
            + "-fx-font-size: 14px;"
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
        + "-fx-font-size: 13px;"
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
            + "-fx-font-size: 33px;"
            + "-fx-font-weight: bold;"
        );

        Label heading = new Label("Are you sure?");

        heading.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 29px;"
            + "-fx-font-weight: bold;"
        );

        Label subheading = new Label("Do you want to log out?");

        subheading.setStyle(
            "-fx-text-fill: #A8D96B;"
            + "-fx-font-size: 24px;"
            + "-fx-font-weight: bold;"
        );

        Label message = new Label(
            "Your delivery journey is important to us.\n"
            + "Are you sure you want to leave your dashboard?"
        );

        message.setStyle(
            "-fx-text-fill: white;"
            + "-fx-font-size: 17px;"
            + "-fx-text-alignment: center;"
        );

        Runnable closePopup = () -> {
            dialog.getDialogPane().getScene().getWindow().hide();
        };

        Button closeButton = new Button("X");

        closeButton.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-text-fill: #FF4D4D;"
            + "-fx-font-size: 29px;"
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
            + "-fx-font-size: 15px;"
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
            + "-fx-font-size: 15px;"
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



