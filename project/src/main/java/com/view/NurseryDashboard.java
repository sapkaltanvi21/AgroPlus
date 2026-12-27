

package com.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Set;
import java.time.ZoneId;

import com.controller.OrderController;
import com.controller.CropFeedbackController;
import com.controller.DeliveryAssignmentController;
import com.controller.NurseryProductController;
import com.controller.CropGuideController;
import com.model.CropGuideModel;
import com.model.NurseryProductModel;
import com.model.OrderModel;
import com.model.OrderStatsModel;
import com.model.CropFeedbackModel;
import com.model.DeliveryAssignmentModel;
import com.model.SalesAnalyticsData;
import com.service.CloudinaryService;
import com.service.SalesAnalyticsService;
import com.google.cloud.firestore.ListenerRegistration;

//import java.util.ArrayList;
// import java.util.List;
// import com.view.NurseryDashboard.OrderData;
// import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;
//import com.controller.NurseryProductController;

public class NurseryDashboard {
    private final String nurseryUid;
    private MyNurseryProfile nurseryProfile;

    private final NurseryProductController productController =
        new NurseryProductController();
    private final CropGuideController cropGuideController =
        new CropGuideController();
    private final OrderController orderController = new OrderController();

    // ================= THEME =================

    private final String darkGreen = "#0e3d29";
    private final String natureGreen = "#246B45";
    private final String lightGreen = "#A8D76A";
    
    private final String background = "#E8F5E9";
    private final String cardColor = "#FEFCF7";
    private final String muted = "#626B62";


    // ================= MAIN VARIABLES =================

    private VBox content;
    private InventoryManagement inventoryManagement;
    private ScrollPane scrollPane;
    private VBox mainContent = new VBox();
    private ObservableList<Auction> auctionList =
        FXCollections.observableArrayList();
    // private InventoryManagement inventoryManagement = new InventoryManagement(content);
    private TableView<Auction> auctionTable = new TableView<>();
    private Label dateLabel;
    private Label timeLabel;
    private BorderPane root;
    private Node dashboardContent;
    private Timeline clock;
    private Stage primaryStage;
    private VBox mainArea;
    private Label availableProductsValue;
    private Label totalProductsValue;
    private ListenerRegistration productCountRegistration;
    private long productCountGeneration;
    private long productCountFallbackStartedGeneration = -1;
    private PauseTransition productCountLoadTimeout;
    private ListenerRegistration orderStatsRegistration;
    private ListenerRegistration ordersPageRegistration;
    private boolean orderStatsListenerActive;
    private long orderStatsGeneration;
    private long orderStatsFallbackStartedGeneration = -1;
    private PauseTransition orderStatsLoadTimeout;
    private boolean ordersPageActive;
    private Label totalOrdersValue;
    private Label monthlySalesValue;
    private Label pendingRequestsValue;
    private Label totalRevenueValue;
    private Label ordersPageTotalValue;
    private Label ordersPagePendingValue;
    private Label ordersPageConfirmedValue;
    private Label ordersPageDispatchedValue;
    private Label ordersPageCancelledValue;
    private final SalesAnalyticsService salesAnalyticsService = new SalesAnalyticsService();
    private ListenerRegistration salesAnalyticsRegistration;
    private long salesAnalyticsGeneration;
    private final DeliveryAssignmentController deliveryAssignmentController =
        new DeliveryAssignmentController();
    private final CropFeedbackController cropFeedbackController = new CropFeedbackController();
    private ListenerRegistration transportAssignmentsRegistration;
    private final Map<String, ListenerRegistration> transportPartnerProfileListeners =
        new LinkedHashMap<>();
    private final Map<String, Map<String, Object>> transportPartnerProfiles =
        new LinkedHashMap<>();
    private List<DeliveryAssignmentModel> transportAssignments = new ArrayList<>();
    private ObservableList<String[]> transportDrivers = FXCollections.observableArrayList();
    private Label transportTotalValue;
    private Label transportPendingValue;
    private Label transportCompletedValue;
    private long transportListenerGeneration;
    private ListenerRegistration nurseryFeedbackRegistration;
    private long nurseryFeedbackGeneration;
    private List<CropFeedbackModel> nurseryCropFeedback = new ArrayList<>();
    private Label nurseryAverageRatingValue;
    private Label nurseryReviewCountValue;
    private Label nurseryPositiveReviewValue;
    private Label dashboardAverageRatingValue;
    private Label dashboardReviewCountValue;
    private Label dashboardPositiveReviewValue;
    private TableView<CropFeedbackModel> nurseryFeedbackTable;
    private ListenerRegistration catalogueProductsRegistration;
    private long catalogueProductsGeneration;

    private final ObservableList<Product> products =
        FXCollections.observableArrayList();

    private final ObservableList<BuyerLot> buyerLots =
        FXCollections.observableArrayList();

    // ================= CONSTRUCTOR =================

    public NurseryDashboard() {
        this(null);
    }

    public NurseryDashboard(String nurseryUid) {
        this.nurseryUid = nurseryUid;

        addSampleProducts();
        addSampleBuyerLots();
    }

    // ================= GET SCENE =================

    public Scene getScene() {

        root = new BorderPane();
        KrushiNextTheme.applyDashboardBackground(root);

        // Fixed sidebar and a right-side area containing the header
        // and the scrollable page content.
// Scrollable Sidebar
// FIXED NON-SCROLLABLE SIDEBAR
VBox sidebar = createSidebar();

sidebar.setPrefWidth(255);
sidebar.setMinWidth(255);
sidebar.setMaxWidth(255);

sidebar.setMaxHeight(Double.MAX_VALUE);

root.setLeft(sidebar);
        // Main content
        content = new VBox(12);
        content.setStyle("-fx-background-color: transparent;");
        content.setBackground(Background.EMPTY);
        content.setPadding(new Insets(18));
        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);
        content.setMinHeight(Region.USE_PREF_SIZE);
        content.setMinWidth(0);

        // Apply the common KrushiNext theme to every feature page added
        // inside the dashboard content area, including pages opened by
        // sidebar buttons and dashboard quick actions.
        content.getChildren().addListener((ListChangeListener<Node>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Node addedNode : change.getAddedSubList()) {
                        applyFeatureTheme(addedNode);
                    }
                }
            }
        });

        // Keep the shared background visible even when another feature
        // tries to assign its own solid page background.
        content.styleProperty().addListener((obs, oldStyle, newStyle) -> {
            if (newStyle != null &&
                    newStyle.toLowerCase().contains("-fx-background-color") &&
                    !newStyle.toLowerCase().contains("transparent")) {
                content.setStyle("-fx-background-color: transparent;");
                content.setBackground(Background.EMPTY);
            }
        });

       inventoryManagement = new InventoryManagement(content, this::showDashboard, nurseryUid);
        // IMPORTANT: Only ONE ScrollPane
        scrollPane = new ScrollPane();

        scrollPane.setContent(content);

        scrollPane.setMinHeight(0);
        scrollPane.setMinWidth(0);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setPannable(true);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
        scrollPane.setBackground(Background.EMPTY);

        // Header and page content share the area to the right of the sidebar.
        mainArea = new VBox();
        HBox header = createHeader();
        mainArea.getChildren().addAll(header, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        root.setCenter(mainArea);

        // IMPORTANT: Store the original dashboard ScrollPane.
        dashboardContent = scrollPane;

content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Fixed footer
        //root.setBottom(createFooter());

        // Initial page
        showDashboard();

        // Live clock
        startClock();

        return new Scene(root, 1350, 800);
    }

    public void show(Stage stage) {
    this.primaryStage = stage;
    stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> stopDashboardListeners());
    Scene scene = getScene(); // Use the actual name of your method
    stage.setScene(scene);
    stage.setTitle("AgroPlus - Nursery Dashboard");
    stage.setMaximized(true);
    stage.show();
}

    // ================= CLOCK =================

    private void startClock() {

        DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

        DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("hh:mm:ss a");

        Runnable update = () -> {

            LocalDateTime now = LocalDateTime.now();

            dateLabel.setText(now.format(dateFormat));
            timeLabel.setText(now.format(timeFormat));
        };

        update.run();

        clock = new Timeline(
            new KeyFrame(
                Duration.seconds(1),
                e -> update.run()
            )
        );

        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    // ================= SIDEBAR =================

      private VBox createSidebar() {

      VBox sidebar = new VBox(3);

        sidebar.setPrefWidth(255);
        sidebar.setMinWidth(255);

       sidebar.setPadding(
            new Insets(12, 12, 10, 12)
        );

        // Shared Farmer Dashboard sidebar theme (image with gradient fallback).
        KrushiNextTheme.applySidebar(sidebar);

        Label logo = new Label("🌳 KrushiNext");

        logo.setFont(Font.font("Arial", 23));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("\nNursery & Buyer");

        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web(lightGreen));

        VBox logoBox = new VBox(5, logo, subtitle);

        logoBox.setPadding(
            new Insets(5, 10, 25, 10)
        );

        sidebar.getChildren().add(logoBox);
        addNavButton(sidebar, " ▦  Dashboard",
            this::showDashboard);

        addNavButton(sidebar, "🌿 My Nursery Profile", () -> {
            if (nurseryProfile == null) {
                nurseryProfile = new MyNurseryProfile(root, mainArea, nurseryUid);
            }
            nurseryProfile.showMyNurseryProfile();
        });

        addNavButton(sidebar, "🌱 Product Catalogue",
            this::showCatalogue);

        addNavButton(sidebar, "🌱 Inventory Management",
            () -> inventoryManagement.showInventoryManagement());

        addNavButton(sidebar, "📦 Orders",
                    this::showOrders);



        addNavButton(sidebar,"📈 Sales & Demand Trends",
                    this::showSalesDemandTrends);

        addNavButton(sidebar, "🚚 Transport Management",
                    this::showTransportManagement);

        addNavButton(sidebar, "⭐ Ratings & Feedback",
                    this::showRatingAndReportPage);
        addNavButton(sidebar, "💬 Communication Hub",
                    this::showCommunicationHub);


        Button logout = new Button("↪️ Logout");

        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(2, 10, 8, 14));

        KrushiNextTheme.applyNavButton(logout);
        logout.setOnMouseEntered(e ->
            KrushiNextTheme.applyActiveNavButton(logout)
        );
        logout.setOnMouseExited(e ->
            KrushiNextTheme.applyNavButton(logout)
        );

        logout.setOnAction(e -> showLogoutConfirmation());

        sidebar.getChildren().addAll(
            logout
        );

        return sidebar;
    }
    

    // ================= PRODUCT CATALOGUE =================

    private void showCatalogue() {

    stopCatalogueProductsListener();

    content.getChildren().clear();

    content.setPadding(new Insets(25));
    content.setSpacing(18);

    content.setStyle("-fx-background-color: transparent;");

    // HEADING

    Label heading = new Label("🌱 Product Catalogue");

    heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
    heading.setStyle("-fx-text-fill: #004D20;");

    Label subtitle = new Label(
        "Explore our crops and discover complete cultivation information."
    );

    subtitle.setFont(Font.font("Arial", 14));
    subtitle.setStyle("-fx-text-fill: #777777;");

    // BACK BUTTON

    Button backButton = new Button("← Back to Dashboard");

    backButton.setStyle(
        "-fx-background-color: #004D20;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 7;" +
        "-fx-padding: 10 18;"
    );

    backButton.setOnAction(e -> showDashboard());

    Button addProductButton = new Button("+ Add Product");

addProductButton.setStyle(
    "-fx-background-color: #004D20;" +
    "-fx-text-fill: white;" +
    "-fx-font-size: 13px;" +
    "-fx-font-weight: bold;" +
    "-fx-background-radius: 7;" +
    "-fx-padding: 10 20;" +
    "-fx-cursor: hand;"
);

addProductButton.setOnAction(e -> showAddProductDialog());

Button addCropGuideButton = new Button("Manage Crop Guides");
addCropGuideButton.setStyle(addProductButton.getStyle());
addCropGuideButton.setOnAction(e -> showCropGuideDialog());

HBox buttonBar = new HBox(12);

buttonBar.setAlignment(Pos.CENTER_LEFT);

buttonBar.getChildren().addAll(
    backButton,
    addProductButton,
    addCropGuideButton
);


    // PRODUCT GRID

    GridPane grid = new GridPane();

    grid.setHgap(22);
    grid.setVgap(22);

    grid.setAlignment(Pos.TOP_CENTER);

    grid.setPadding(new Insets(10));

    Label loadMessage = new Label("Loading your Firebase products...");
    loadMessage.setWrapText(true);
    loadMessage.setStyle("-fx-text-fill: #626B62; -fx-font-size: 16px; -fx-padding: 24;");
    grid.add(loadMessage, 0, 0, 3, 1);
    // SCROLL PANE

    VBox catalogueBody = new VBox(14);
    catalogueBody.getChildren().addAll(
        sectionHeading("My Nursery Products"),
        grid
    );

    ScrollPane scrollPane = new ScrollPane(catalogueBody);

    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setPannable(true);

    scrollPane.setStyle(
        "-fx-background: #F4F8E9;" +
        "-fx-background-color: transparent;"
    );

    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    content.getChildren().addAll(
    heading,
    subtitle,
    buttonBar,
    scrollPane
);

    long generation = catalogueProductsGeneration;
    try {
        catalogueProductsRegistration = productController.listenToNurseryProducts(nurseryUid,
            (products, error) -> Platform.runLater(() -> {
                if (generation != catalogueProductsGeneration) return;
                grid.getChildren().clear();
                if (error != null || products == null) {
                    String detail = error == null ? "Firestore returned no product data."
                            : error.getMessage() == null ? error.getClass().getSimpleName()
                            : error.getMessage();
                    loadMessage.setText("Could not load nursery products from Firestore: " + detail);
                    grid.add(loadMessage, 0, 0, 3, 1);
                    return;
                }
                if (products.isEmpty()) {
                    loadMessage.setText("No products added yet. Click + Add Product to add your first product.");
                    grid.add(loadMessage, 0, 0, 3, 1);
                    return;
                }
                for (NurseryProductModel product : products) {
                    String productPrice = String.format(Locale.ROOT, "Market Price: ₹%.2f / unit", product.getPrice());
                    String productImage = product.getImageUrl() == null ? "" : product.getImageUrl();
                    String season = product.isGuideVerified()
                        ? "Suitable season: " + product.getSuitableSeason()
                        : "Growing guidance: Not yet verified";
                    if (product.isGuideVerified() && product.getSowingWindow() != null
                            && !product.getSowingWindow().isBlank()) season += " | Sowing: " + product.getSowingWindow();
                    String temperature = product.isGuideVerified()
                        ? "Temperature: " + product.getTemperatureRange()
                        : "Check a local KVK or agriculture advisory";
                    String conditions = product.isGuideVerified()
                        ? product.getGrowingConditions() : "No verified crop guide selected";
                    String source = product.isGuideVerified()
                        ? "Guide area: " + product.getGuideDistrict() + " | Source: " + product.getGuideSource()
                        : "Add a reviewed guide to show growing advice";
                    VBox card = createCatalogueCard(product.getName(), productImage, season,
                        temperature, productPrice, "Available quantity: " + product.getQuantity(),
                        conditions + "\n" + source);
                    grid.add(card, grid.getChildren().size() % 3, grid.getChildren().size() / 3);
                }
            }));
    } catch (RuntimeException error) {
        grid.getChildren().clear();
        loadMessage.setText("Could not start the Firestore product listener: "
                + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()));
        grid.add(loadMessage, 0, 0, 3, 1);
    }
    }

    private void stopCatalogueProductsListener() {
        catalogueProductsGeneration++;
        if (catalogueProductsRegistration != null) {
            catalogueProductsRegistration.remove();
            catalogueProductsRegistration = null;
        }
    }

    private void showCropGuideDialog() {
        Dialog<CropGuideModel> dialog = new Dialog<>();
        dialog.setTitle("Add Crop Growing Guide");
        dialog.setHeaderText("Enter guidance from a trusted local source");
        dialog.initOwner(root.getScene().getWindow());

        ButtonType saveButton = new ButtonType("Save Guide", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField cropName = new TextField();
        cropName.setPromptText("Crop name");
        TextField variety = new TextField();
        variety.setPromptText("Variety (optional)");
        TextField district = new TextField();
        district.setPromptText("District or region");
        TextField season = new TextField();
        season.setPromptText("Kharif, Rabi, Summer, etc.");
        TextField sowingWindow = new TextField();
        sowingWindow.setPromptText("Months or sowing window");
        TextField temperature = new TextField();
        temperature.setPromptText("Suitable temperature range");
        TextArea conditions = new TextArea();
        conditions.setPromptText("Soil, water and other growing conditions");
        conditions.setPrefRowCount(3);
        TextField source = new TextField();
        source.setPromptText("Official source URL or reference");
        CheckBox verified = new CheckBox("Reviewed by a KVK or agriculture expert");

        ComboBox<CropGuideModel> existingGuideBox = new ComboBox<>();
        existingGuideBox.setMaxWidth(Double.MAX_VALUE);
        existingGuideBox.setPromptText("Select a saved guide to edit or review");
        try {
            existingGuideBox.setItems(
                FXCollections.observableArrayList(cropGuideController.getAll())
            );
        } catch (RuntimeException ex) {
            showMessage("Guides Not Loaded", "Could not load saved crop guides.");
        }
        existingGuideBox.valueProperty().addListener((observable, oldGuide, guide) -> {
            if (guide == null) return;
            cropName.setText(guide.getCropName());
            variety.setText(guide.getVariety());
            district.setText(guide.getDistrict());
            season.setText(guide.getSeason());
            sowingWindow.setText(guide.getSowingWindow());
            temperature.setText(guide.getTemperatureRange());
            conditions.setText(guide.getGrowingConditions());
            source.setText(guide.getSource());
            verified.setSelected(guide.isVerified());
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(12));
        form.addRow(0, new Label("Saved guides:"), existingGuideBox);
        form.addRow(1, new Label("Crop:"), cropName);
        form.addRow(2, new Label("Variety:"), variety);
        form.addRow(3, new Label("District:"), district);
        form.addRow(4, new Label("Season:"), season);
        form.addRow(5, new Label("Sowing window:"), sowingWindow);
        form.addRow(6, new Label("Temperature:"), temperature);
        form.addRow(7, new Label("Growing conditions:"), conditions);
        form.addRow(8, new Label("Source:"), source);
        form.add(verified, 1, 9);
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(110);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelColumn, inputColumn);
        dialog.getDialogPane().setContent(form);

        Button saveGuideButton = (Button) dialog.getDialogPane().lookupButton(saveButton);
        saveGuideButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (cropName.getText().isBlank() || district.getText().isBlank()
                    || season.getText().isBlank() || sowingWindow.getText().isBlank()
                    || temperature.getText().isBlank() || conditions.getText().isBlank()
                    || source.getText().isBlank()) {
                showMessage("Missing Guide Details", "Fill the crop, location, season, conditions and source fields.");
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != saveButton) return null;
            if (cropName.getText().isBlank() || district.getText().isBlank()
                    || season.getText().isBlank() || sowingWindow.getText().isBlank()
                    || temperature.getText().isBlank() || conditions.getText().isBlank()
                    || source.getText().isBlank()) {
                showMessage("Missing Guide Details", "Fill the crop, location, season, conditions and source fields.");
                return null;
            }
            CropGuideModel guide = new CropGuideModel();
            if (existingGuideBox.getValue() != null) {
                guide.setId(existingGuideBox.getValue().getId());
            }
            guide.setCropName(cropName.getText().trim());
            guide.setVariety(variety.getText().trim());
            guide.setDistrict(district.getText().trim());
            guide.setSeason(season.getText().trim());
            guide.setSowingWindow(sowingWindow.getText().trim());
            guide.setTemperatureRange(temperature.getText().trim());
            guide.setGrowingConditions(conditions.getText().trim());
            guide.setSource(source.getText().trim());
            guide.setVerified(verified.isSelected());
            return guide;
        });

        dialog.showAndWait().ifPresent(guide -> {
            try {
                cropGuideController.save(guide);
                showMessage(
                    guide.isVerified() ? "Verified Guide Saved" : "Guide Saved for Review",
                    guide.isVerified()
                        ? "This guide can now be selected while adding a product."
                        : "Farmers will not see this guidance until it has been reviewed."
                );
            } catch (RuntimeException ex) {
                showMessage("Guide Not Saved", "Could not save the crop guide to Firestore.");
            }
        });
    }

    // =============================================
// BUYER MARKETPLACE PAGE
// =============================================

private VBox createCatalogueCard(
        String name,
        String imagePath,
        String season,
        String temperature,
        String price,
        String investment,
        String cycle) {

    VBox card = new VBox(10);

    card.setPrefWidth(265);
    card.setMinWidth(265);
    card.setMaxWidth(265);

    card.setPadding(new Insets(15));

    card.setStyle(
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 12;" +
        "-fx-border-radius: 12;" +
        "-fx-border-color: #E5EBDD;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 8, 0, 0, 3);"
    );


    // PRODUCT IMAGE

    ImageView imageView;

    if (imagePath == null || imagePath.isBlank()) {
        imageView = new ImageView();
    } else if (
            (imagePath.startsWith("https://") || imagePath.startsWith("http://"))) {
        imageView = new ImageView(new Image(imagePath, true));
    } else {
        java.net.URL imageURL = getClass().getResource(imagePath);
        if (imageURL != null) {
            imageView = new ImageView(new Image(imageURL.toExternalForm()));
        } else {
            imageView = new ImageView();
            System.out.println("Image not found: " + imagePath);
        }
    }

    imageView.setFitWidth(235);
    imageView.setFitHeight(155);
    imageView.setPreserveRatio(false);

    imageView.setSmooth(true);


    // PRODUCT NAME

    Label productName = new Label(name);

    productName.setFont(
        Font.font("Arial", FontWeight.BOLD, 18)
    );

    productName.setStyle(
        "-fx-text-fill: #222222;"
    );

    productName.setWrapText(true);


    // INFORMATION LABELS

    Label seasonLabel = new Label(season);
    Label temperatureLabel = new Label(temperature);
    Label priceLabel = new Label(price);
    Label investmentLabel = new Label(investment);
    Label cycleLabel = new Label(cycle);


    Label[] details = {
        seasonLabel,
        temperatureLabel,
        priceLabel,
        investmentLabel,
        cycleLabel
    };

    for (Label label : details) {

        label.setFont(Font.font("Arial", 14));

        label.setStyle(
            "-fx-text-fill: #777777;"
        );

        label.setWrapText(true);
    }


    // ADD ALL ELEMENTS

    card.getChildren().addAll(
        imageView,
        productName,
        seasonLabel,
        temperatureLabel,
        priceLabel,
        investmentLabel,
        cycleLabel
    );

    return card;
}

private void showBuyerMarketplace() {

    content.getChildren().clear();

    VBox main = new VBox(20);
    main.setPadding(new Insets(25));
    main.setStyle("-fx-background-color: transparent;");

    // PAGE HEADER

    Label heading = new Label("🛒 Buyer Marketplace");
    heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
    heading.setStyle("-fx-text-fill: #004D20;");

    Label subtitle = new Label(
            "Connect with buyers and grow your nursery business."
    );

    subtitle.setFont(Font.font("Arial", 14));
    subtitle.setStyle("-fx-text-fill: #666666;");

    Button backButton = new Button("⬅ Back to Dashboard");

    backButton.setStyle(
            "-fx-background-color: #004D20;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 18;"
    );

    backButton.setOnAction(e -> showDashboard());

    VBox titleBox = new VBox(7, heading, subtitle, backButton);

    // SEARCH BAR

    TextField searchField = new TextField();

    searchField.setPromptText("Search buyer or plant name...");
    searchField.setPrefWidth(350);

    searchField.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-padding: 12;" +
            "-fx-border-color: #C8E6C9;" +
            "-fx-border-radius: 8;"
    );

    // STATISTICS CARDS

    HBox stats = new HBox(15);

    stats.getChildren().addAll(
            createMarketplaceCard("👥 Total Buyers", "120", "#E8F5E9"),
            createMarketplaceCard("📩 Active Enquiries", "35", "#FFF3E0"),
            createMarketplaceCard("📦 Orders Received", "48", "#E3F2FD"),
            createMarketplaceCard("💰 Total Sales", "₹85,000", "#F3E5F5")
    );

    // PLANT CATEGORIES

    Label categoryTitle = new Label("🌱 Plant Categories");

    categoryTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 20)
    );

    ComboBox<String> categoryBox = new ComboBox<>();

    categoryBox.getItems().addAll(
            "All Categories",
            "Flowering Plants",
            "Fruit Plants",
            "Indoor Plants",
            "Medicinal Plants",
            "Succulents",
            "Vegetable Plants"
    );

    categoryBox.setValue("All Categories");
    categoryBox.setPrefWidth(250);

    // AVAILABLE BUYERS

    Label buyerTitle = new Label("👥 Available Buyers");

    buyerTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 20)
    );

    TableView<String[]> buyerTable = new TableView<>();

    buyerTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    buyerTable.setPrefHeight(260);
    buyerTable.setMinHeight(200);

    TableColumn<String[], String> idCol =
            new TableColumn<>("Buyer ID");

    idCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[0]
            )
    );

    TableColumn<String[], String> nameCol =
            new TableColumn<>("Buyer Name");

    nameCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[1]
            )
    );

    TableColumn<String[], String> plantCol =
            new TableColumn<>("Plant Required");

    plantCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[2]
            )
    );

    TableColumn<String[], String> quantityCol =
            new TableColumn<>("Quantity");

    quantityCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[3]
            )
    );

    TableColumn<String[], String> locationCol =
            new TableColumn<>("Location");

    locationCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[4]
            )
    );

    TableColumn<String[], String> budgetCol =
            new TableColumn<>("Budget");

    budgetCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue()[5]
            )
    );

    buyerTable.getColumns().addAll(
            idCol, nameCol, plantCol,
            quantityCol, locationCol, budgetCol
    );

    ObservableList<String[]> buyers =
            FXCollections.observableArrayList();

    buyers.add(new String[]{
            "B001", "Rahul Patil", "Rose Plants",
            "200", "Pune", "₹10,000"
    });

    buyers.add(new String[]{
            "B002", "Amit Sharma", "Mango Plants",
            "100", "Nashik", "₹15,000"
    });

    buyers.add(new String[]{
            "B003", "Priya Deshmukh", "Indoor Plants",
            "150", "Mumbai", "₹12,000"
    });

    buyers.add(new String[]{
            "B004", "Sneha Kulkarni", "Medicinal Plants",
            "300", "Satara", "₹20,000"
    });

    buyers.add(new String[]{
            "B005", "Rohan Joshi", "Succulents",
            "100", "Kolhapur", "₹8,000"
    });

    buyerTable.setItems(buyers);

    // SEARCH FUNCTIONALITY

    Runnable filterBuyers = () -> {

        String keyword = searchField.getText()
                .toLowerCase()
                .trim();

        String category = categoryBox.getValue();

        ObservableList<String[]> filtered =
                FXCollections.observableArrayList();

        for (String[] buyer : buyers) {

            boolean matchesSearch =
                    buyer[1].toLowerCase().contains(keyword) ||
                    buyer[2].toLowerCase().contains(keyword) ||
                    buyer[4].toLowerCase().contains(keyword);

            boolean matchesCategory =
                    category.equals("All Categories") ||
                    (category.equals("Flowering Plants") &&
                            buyer[2].equals("Rose Plants")) ||
                    (category.equals("Fruit Plants") &&
                            buyer[2].equals("Mango Plants")) ||
                    (category.equals("Indoor Plants") &&
                            buyer[2].equals("Indoor Plants")) ||
                    (category.equals("Medicinal Plants") &&
                            buyer[2].equals("Medicinal Plants")) ||
                    (category.equals("Succulents") &&
                            buyer[2].equals("Succulents"));

            if (matchesSearch && matchesCategory) {
                filtered.add(buyer);
            }
        }

        buyerTable.setItems(filtered);
    };

    searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> filterBuyers.run()
    );

    categoryBox.setOnAction(
            e -> filterBuyers.run()
    );

    // VIEW BUYER DETAILS BUTTON

    Button viewButton = new Button("View Buyer Details");

    viewButton.setStyle(
            "-fx-background-color: #08752E;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10 18;"
    );

    viewButton.setOnAction(e -> {

        String[] selected = buyerTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showMarketplaceAlert(
                    "Please select a buyer first."
            );

        } else {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Buyer Details");
            alert.setHeaderText("Buyer Information");

            alert.setContentText(
                    "Buyer ID: " + selected[0] +
                    "\nBuyer Name: " + selected[1] +
                    "\nPlant Required: " + selected[2] +
                    "\nQuantity: " + selected[3] +
                    "\nLocation: " + selected[4] +
                    "\nBudget: " + selected[5]
            );

            alert.showAndWait();
        }
    });

    HBox searchBox = new HBox(
            12,
            searchField,
            categoryBox,
            viewButton
    );

    searchBox.setAlignment(Pos.CENTER_LEFT);

    // BUYER ENQUIRIES

    Label enquiryTitle = new Label("📩 Buyer Enquiry Management");

    enquiryTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 20)
    );

    TableView<String[]> enquiryTable = new TableView<>();

    enquiryTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    enquiryTable.setPrefHeight(220);
    enquiryTable.setMinHeight(180);

    TableColumn<String[], String> enquiryId =
            new TableColumn<>("Enquiry ID");

    enquiryId.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                    d.getValue()[0]
            )
    );

    TableColumn<String[], String> enquiryBuyer =
            new TableColumn<>("Buyer Name");

    enquiryBuyer.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                    d.getValue()[1]
            )
    );

    TableColumn<String[], String> enquiryPlant =
            new TableColumn<>("Plant");

    enquiryPlant.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                    d.getValue()[2]
            )
    );

    TableColumn<String[], String> enquiryQuantity =
            new TableColumn<>("Quantity");

    enquiryQuantity.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                    d.getValue()[3]
            )
    );

    TableColumn<String[], String> enquiryStatus =
            new TableColumn<>("Status");

    enquiryStatus.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                    d.getValue()[4]
            )
    );

    enquiryTable.getColumns().addAll(
            enquiryId,
            enquiryBuyer,
            enquiryPlant,
            enquiryQuantity,
            enquiryStatus
    );

    ObservableList<String[]> enquiries =
            FXCollections.observableArrayList();

    enquiries.add(new String[]{
            "E001", "Rahul Patil", "Rose Plants",
            "200", "Pending"
    });

    enquiries.add(new String[]{
            "E002", "Amit Sharma", "Mango Plants",
            "100", "Accepted"
    });

    enquiries.add(new String[]{
            "E003", "Priya Deshmukh", "Indoor Plants",
            "150", "Pending"
    });

    enquiryTable.setItems(enquiries);

    // ACCEPT BUTTON

    Button acceptButton = new Button("✓ Accept Enquiry");

    acceptButton.setStyle(
            "-fx-background-color: #08752E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10 18;"
    );

    acceptButton.setOnAction(e -> {

        String[] selected = enquiryTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showMarketplaceAlert(
                    "Please select an enquiry first."
            );

        } else {

            selected[4] = "Accepted";

            enquiryTable.refresh();

            showMarketplaceAlert(
                    "Enquiry accepted successfully!"
            );
        }
    });

    // REJECT BUTTON

    Button rejectButton = new Button("✕ Reject Enquiry");

    rejectButton.setStyle(
            "-fx-background-color: #D32F2F;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10 18;"
    );

    rejectButton.setOnAction(e -> {

        String[] selected = enquiryTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showMarketplaceAlert(
                    "Please select an enquiry first."
            );

        } else {

            selected[4] = "Rejected";

            enquiryTable.refresh();

            showMarketplaceAlert(
                    "Enquiry rejected."
            );
        }
    });

    HBox enquiryButtons = new HBox(
            12, acceptButton, rejectButton
    );

    enquiryButtons.setAlignment(Pos.CENTER_LEFT);

    // RECENT ACTIVITIES

    Label activityTitle = new Label(
            "📊 Recent Marketplace Activities"
    );

    activityTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 20)
    );

    VBox activityBox = new VBox(12);

    activityBox.setPadding(new Insets(18));

    activityBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #D5E8D0;" +
            "-fx-border-radius: 12;"
    );

    activityBox.getChildren().addAll(

            new Label("🟢 New enquiry received from Rahul Patil"),

            new Label("📦 Order accepted from Amit Sharma"),

            new Label("🌱 New buyer interested in Indoor Plants"),

            new Label("💰 Marketplace order completed successfully")
    );

    // ADD ALL COMPONENTS

    main.getChildren().addAll(
            titleBox,
            searchBox,
            stats,
            categoryTitle,
            buyerTitle,
            buyerTable,
            viewButton,
            enquiryTitle,
            enquiryTable,
            enquiryButtons,
            activityTitle,
            activityBox
    );

    // SCROLL PANE

    ScrollPane scrollPane = new ScrollPane(main);

    scrollPane.setFitToWidth(true);
    scrollPane.setPannable(true);

    scrollPane.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
    );

    scrollPane.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
    );

    scrollPane.setStyle(
            "-fx-background: #F7FBF2;" +
            "-fx-background-color: #F7FBF2;"
    );

    content.getChildren().setAll(scrollPane);
}


// =============================================
// MARKETPLACE STATISTICS CARD
// =============================================

private VBox createMarketplaceCard(
        String title,
        String value,
        String color
) {

    VBox card = new VBox(12);

    card.setPadding(new Insets(20));

    card.setPrefWidth(220);
    card.setMinWidth(150);
    card.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(card, Priority.ALWAYS);

    card.setStyle(
            "-fx-background-color: rgba(193,235,190,0.72);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #D5DAD5" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);"
    );

    Label titleLabel = new Label(title);

    titleLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 14)
    );

    titleLabel.setStyle(
            "-fx-text-fill: #555555;"
    );

    Label valueLabel = new Label(value);

    valueLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
    );

    valueLabel.setStyle(
            "-fx-text-fill: #004D20;"
    );

    card.getChildren().addAll(
            titleLabel,
            valueLabel
    );

    return card;
}


// =============================================
// MARKETPLACE ALERT
// =============================================

private void showMarketplaceAlert(String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);

    alert.setTitle("Buyer Marketplace");
    alert.setHeaderText(null);
    alert.setContentText(message);

    alert.showAndWait();
}

            //=======CROP AUCTION ========//

    private void showCropAuctionPage() {

    // Main content container
    VBox page = new VBox(20);

    page.setPadding(new Insets(25));
    page.setStyle("-fx-background-color: transparent;");

    // Heading
    Label heading = new Label("🌾 Crop Auction Management");

    heading.setFont(Font.font("Arial", FontWeight.BOLD, 27));
    heading.setStyle("-fx-text-fill: #004D20;");

    Label subtitle = new Label(
            "Manage crop listings, bidding and auction results"
    );

    subtitle.setStyle(
            "-fx-font-size: 14px; -fx-text-fill: #607D60;"
    );

    // Back to Dashboard Button
Button backButton = new Button("⬅ Back to Dashboard");

backButton.setStyle(
        "-fx-background-color: #004D20;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 10 18;" +
        "-fx-cursor: hand;"
);

backButton.setOnAction(e -> {
    showDashboard();
});

    // Statistics
    HBox statistics = new HBox(15);

    statistics.getChildren().addAll(
            createAuctionCard("🌱 Total Listings", "12"),
            createAuctionCard("🔨 Active Auctions", "08"),
            createAuctionCard("💰 Total Bids", "25"),
            createAuctionCard("🏆 Completed", "04")
    );

    // Add auction form
    VBox form = createAuctionForm();

    // Available auctions
    VBox auctionSection = createAvailableAuctions();

    // Bidding section
    VBox biddingSection = createBiddingSection();

    // Results section
    VBox resultsSection = createAuctionResults();

    page.getChildren().addAll(
            heading,
            subtitle,
            backButton,
            statistics,
            form,
            auctionSection,
            biddingSection,
            resultsSection
    );

    ScrollPane scrollPane = new ScrollPane();

scrollPane.setContent(page);

scrollPane.setFitToWidth(true);
scrollPane.setFitToHeight(false);

scrollPane.setPannable(true);

scrollPane.setVbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
);

scrollPane.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
);

scrollPane.setPrefViewportHeight(600);

VBox.setVgrow(scrollPane, Priority.ALWAYS);

content.getChildren().clear();
content.getChildren().add(scrollPane);}

private VBox createAuctionCard(String title, String value) {

    VBox card = new VBox(12);

    card.setPadding(new Insets(18));
    card.setPrefWidth(230);
    card.setAlignment(Pos.CENTER_LEFT);

    card.setStyle(
            "-fx-background-color: rgba(193,235,190,0.72);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #D5DAD5;" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 1.2;" +
            "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);"
    );

    Label titleLabel = new Label(title);

    titleLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #56745A;"
    );

    Label valueLabel = new Label(value);

    valueLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
    );

    valueLabel.setStyle("-fx-text-fill: #08752E;");

    card.getChildren().addAll(titleLabel, valueLabel);

    HBox.setHgrow(card, Priority.ALWAYS);

    return card;
}

private VBox createAuctionForm() {

    VBox form = new VBox(15);

    form.setPadding(new Insets(20));

    form.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: #D5EACD;" +
            "-fx-border-radius: 15;"
    );

    Label title = new Label("➕ Add New Crop Auction");

    title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    title.setStyle("-fx-text-fill: #004D20;");

    TextField farmer = new TextField();
    farmer.setPromptText("Enter farmer name");

    ComboBox<String> crop = new ComboBox<>();

    crop.getItems().addAll(
            "Tomato", "Onion", "Potato",
            "Wheat", "Rice", "Sugarcane",
            "Maize", "Cotton"
    );

    crop.setPromptText("Select crop");

    ComboBox<String> category = new ComboBox<>();

    category.getItems().addAll(
            "Vegetables", "Fruits", "Grains",
            "Cash Crops", "Other"
    );

    category.setPromptText("Select category");

    TextField quantity = new TextField();
    quantity.setPromptText("Quantity in kg");

    TextField price = new TextField();
    price.setPromptText("Minimum price per kg (₹)");

    DatePicker startDate = new DatePicker(LocalDate.now());

    DatePicker endDate = new DatePicker(LocalDate.now().plusDays(3));

    TextArea description = new TextArea();

    description.setPromptText("Enter crop description");
    description.setPrefRowCount(2);

    GridPane grid = new GridPane();

    grid.setHgap(15);
    grid.setVgap(15);

    Label farmerLabel = new Label("Farmer Name");
    Label cropLabel = new Label("Crop Name");
    Label categoryLabel = new Label("Category");
    Label quantityLabel = new Label("Quantity (kg)");
    Label priceLabel = new Label("Minimum Price (₹/kg)");
    Label startDateLabel = new Label("Starting Date");
    Label endDateLabel = new Label("Ending Date");
    Label descriptionLabel = new Label("Description");

    for (Label fieldLabel : new Label[]{
            farmerLabel, cropLabel, categoryLabel, quantityLabel,
            priceLabel, startDateLabel, endDateLabel, descriptionLabel}) {
        fieldLabel.setStyle(
            "-fx-text-fill: #06452F;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;"
        );
    }

    grid.add(farmerLabel, 0, 0);
    grid.add(farmer, 1, 0);
    grid.add(cropLabel, 2, 0);
    grid.add(crop, 3, 0);
    grid.add(categoryLabel, 0, 1);
    grid.add(category, 1, 1);
    grid.add(quantityLabel, 2, 1);
    grid.add(quantity, 3, 1);
    grid.add(priceLabel, 0, 2);
    grid.add(price, 1, 2);
    grid.add(startDateLabel, 2, 2);
    grid.add(startDate, 3, 2);
    grid.add(endDateLabel, 0, 3);
    grid.add(endDate, 1, 3);
    grid.add(descriptionLabel, 0, 4);
    grid.add(description, 1, 4, 3, 1);

    Button addButton = new Button("➕ Add Auction");

    Button clearButton = new Button("🔄 Clear Form");

    addButton.setStyle(
            "-fx-background-color: #08752E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;"
    );

    clearButton.setStyle(
            "-fx-background-color: #E8F8D9;" +
            "-fx-text-fill: #004D20;" +
            "-fx-padding: 10 20;"
    );

    addButton.setOnAction(e -> {

        try {

            if (farmer.getText().trim().isEmpty()
                    || crop.getValue() == null
                    || category.getValue() == null
                    || quantity.getText().trim().isEmpty()
                    || price.getText().trim().isEmpty()) {

                showAuctionAlert(
                        Alert.AlertType.WARNING,
                        "Please fill all required fields."
                );

                return;
            }

            double qty = Double.parseDouble(quantity.getText());
            double minimumPrice = Double.parseDouble(price.getText());

            if (qty <= 0 || minimumPrice <= 0) {
                throw new NumberFormatException();
            }

            if (startDate.getValue() == null
                    || endDate.getValue() == null
                    || endDate.getValue().isBefore(startDate.getValue())
                    || startDate.getValue().isBefore(LocalDate.now())) {

                showAuctionAlert(
                        Alert.AlertType.WARNING,
                        "Please select valid auction dates."
                );

                return;
            }

            String id = "A" + (1001 + auctionList.size());

            Auction auction = new Auction(
                    id,
                    crop.getValue(),
                    farmer.getText(),
                    qty,
                    minimumPrice,
                    startDate.getValue(),
                    endDate.getValue(),
                    description.getText(),
                    "Upcoming"
            );

            auctionList.add(auction);

            showAuctionAlert(
                    Alert.AlertType.INFORMATION,
                    "Crop auction added successfully!\nAuction ID: " + id
            );

            farmer.clear();
            crop.setValue(null);
            category.setValue(null);
            quantity.clear();
            price.clear();
            description.clear();

        } catch (NumberFormatException ex) {

            showAuctionAlert(
                    Alert.AlertType.ERROR,
                    "Enter valid positive numbers for quantity and price."
            );
        }
    });

    clearButton.setOnAction(e -> {

        farmer.clear();
        crop.setValue(null);
        category.setValue(null);
        quantity.clear();
        price.clear();
        description.clear();

    });

    HBox buttons = new HBox(12, addButton, clearButton);

    buttons.setAlignment(Pos.CENTER_RIGHT);

    form.getChildren().addAll(
            title,
            grid,
            buttons
    );

    return form;
}

private VBox createAvailableAuctions() {

    VBox box = new VBox(15);

    box.setPadding(new Insets(18));
    box.setStyle(
        "-fx-background-color: rgba(193,235,190,0.72);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #D5DAD5;" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.2;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);"
    );

    Label title = new Label("🌱 Available Crop Auctions");

    title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    title.setStyle("-fx-text-fill: #004D20;");

    TextField search = new TextField();

    search.setPromptText("Search crop or farmer name...");

    TableColumn<Auction, String> idCol =
            new TableColumn<>("Auction ID");

    idCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("id")
    );

    TableColumn<Auction, String> cropCol =
            new TableColumn<>("Crop");

    cropCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("crop")
    );

    TableColumn<Auction, String> farmerCol =
            new TableColumn<>("Farmer");

    farmerCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("farmer")
    );

    TableColumn<Auction, Double> quantityCol =
            new TableColumn<>("Quantity");

    quantityCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("quantity")
    );

    TableColumn<Auction, Double> priceCol =
            new TableColumn<>("Base Price");

    priceCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("price")
    );

    TableColumn<Auction, String> statusCol =
            new TableColumn<>("Status");

    statusCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("status")
    );

    auctionTable.getColumns().setAll(
            idCol, cropCol, farmerCol,
            quantityCol, priceCol, statusCol
    );

    auctionTable.setItems(auctionList);

    auctionTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    search.textProperty().addListener((obs, oldValue, newValue) -> {

        ObservableList<Auction> filtered =
                FXCollections.observableArrayList();

        for (Auction a : auctionList) {

            if (a.getCrop().toLowerCase().contains(
                    newValue.toLowerCase())
                    || a.getFarmer().toLowerCase().contains(
                    newValue.toLowerCase())) {

                filtered.add(a);
            }
        }

        auctionTable.setItems(filtered);
    });

    Button deleteButton = new Button("🗑 Delete Auction");

    Button closeButton = new Button("🔒 Close Auction");

    deleteButton.setOnAction(e -> {

        Auction selected = auctionTable.getSelectionModel()
                .getSelectedItem();

        if (selected != null) {

            auctionList.remove(selected);
            auctionTable.setItems(auctionList);

        } else {

            showAuctionAlert(
                    Alert.AlertType.WARNING,
                    "Please select an auction first."
            );
        }
    });

    closeButton.setOnAction(e -> {

        Auction selected = auctionTable.getSelectionModel()
                .getSelectedItem();

        if (selected != null) {

            selected.setStatus("Completed");

        } else {

            showAuctionAlert(
                    Alert.AlertType.WARNING,
                    "Please select an auction first."
            );
        }
    });

    HBox actions = new HBox(10, deleteButton, closeButton);

    box.getChildren().addAll(
            title,
            search,
            auctionTable,
            actions
    );

    return box;
}

private VBox createBiddingSection() {

    VBox box = new VBox(12);

    box.setPadding(new Insets(18));
    box.setStyle(
        "-fx-background-color: rgba(193,235,190,0.72);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color:#D5DAD5;" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.2;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);"
    );

    Label title = new Label("🔨 Bidding Management");

    title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    title.setStyle("-fx-text-fill: #004D20;");

    TableView<String[]> table = new TableView<>();

    String[] columns = {
            "Bid ID", "Auction ID",
            "Buyer Name", "Bid Amount"
    };

    for (int i = 0; i < columns.length; i++) {

        final int index = i;

        TableColumn<String[], String> col =
                new TableColumn<>(columns[i]);

        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue()[index]
                )
        );

        table.getColumns().add(col);
    }

    table.getItems().addAll(
            new String[]{"B101", "A1001", "Buyer Rahul", "₹35"},
            new String[]{"B102", "A1002", "Buyer Amit", "₹40"},
            new String[]{"B103", "A1003", "Buyer Sneha", "₹45"}
    );

    table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    Button addBid = new Button("➕ Add Bid");

    addBid.setOnAction(e -> {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Add Bid");
        dialog.setHeaderText("Enter new bid amount");
        dialog.setContentText("Bid Amount (₹):");

        dialog.showAndWait().ifPresent(value -> {

            try {

                double amount = Double.parseDouble(value);

                if (amount <= 0) {
                    throw new NumberFormatException();
                }

                table.getItems().add(
                        new String[]{
                                "B" + (101 + table.getItems().size()),
                                "A1001",
                                "New Buyer",
                                "₹" + amount
                        }
                );

            } catch (NumberFormatException ex) {

                showAuctionAlert(
                        Alert.AlertType.ERROR,
                        "Please enter a valid positive bid amount."
                );
            }
        });
    });

    box.getChildren().addAll(title, table, addBid);

    return box;
}

private VBox createAuctionResults() {

    VBox box = new VBox(12);

    box.setPadding(new Insets(18));
    box.setStyle(
        "-fx-background-color: rgba(193,235,190,0.72);" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #D5DAD5;" +
        "-fx-border-radius: 18;" +
        "-fx-border-width: 1.2;" +
        "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.18), 14, 0, 0, 4);"
    );

    Label title = new Label("🏆 Auction Results");

    title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    title.setStyle("-fx-text-fill: #004D20;");

    TableView<String[]> table = new TableView<>();

    String[] headers = {
            "Auction ID",
            "Crop Name",
            "Winning Buyer",
            "Final Price",
            "Result"
    };

    for (int i = 0; i < headers.length; i++) {

        final int index = i;

        TableColumn<String[], String> col =
                new TableColumn<>(headers[i]);

        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue()[index]
                )
        );

        table.getColumns().add(col);
    }

    table.getItems().addAll(
            new String[]{
                    "A1001", "Tomato",
                    "Rahul", "₹35", "Won"
            },
            new String[]{
                    "A1002", "Onion",
                    "Amit", "₹40", "Won"
            }
    );

    table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    box.getChildren().addAll(title, table);

    return box;
}

private void showAuctionAlert(
        Alert.AlertType type,
        String message) {

    Alert alert = new Alert(type);

    alert.setTitle("Crop Auction");
    alert.setHeaderText(null);
    alert.setContentText(message);

    alert.showAndWait();
}

public static class Auction {

    private String id;
    private String crop;
    private String farmer;
    private double quantity;
    private double price;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String status;

    public Auction(
            String id,
            String crop,
            String farmer,
            double quantity,
            double price,
            LocalDate startDate,
            LocalDate endDate,
            String description,
            String status) {

        this.id = id;
        this.crop = crop;
        this.farmer = farmer;
        this.quantity = quantity;
        this.price = price;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
        this.status = status;
    }

    public String getId() { return id; }

    public String getCrop() { return crop; }

    public String getFarmer() { return farmer; }

    public double getQuantity() { return quantity; }

    public double getPrice() { return price; }

    public LocalDate getStartDate() { return startDate; }

    public LocalDate getEndDate() { return endDate; }

    public String getDescription() { return description; }

    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
    }
}

        //=========SALES AND DEMANDS TRENDS==========//

    private void showSalesDemandTrends() {
        stopCatalogueProductsListener();
        stopSalesAnalyticsListener();
        content.getChildren().clear();
        content.setPadding(new Insets(25));
        content.setSpacing(18);

        Label heading = new Label("Sales & Demand Trends");
        heading.setStyle("-fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: "
                + KrushiNextTheme.DARK_GREEN + ";");
        Label subtitle = new Label("Live analytics from this nursery's products and orders");
        KrushiNextTheme.applyMutedText(subtitle);

        Button backButton = new Button("Back to Dashboard");
        KrushiNextTheme.applyPrimaryButton(backButton);
        backButton.setOnAction(event -> showDashboard());

        ComboBox<SalesAnalyticsData.Range> rangeFilter = new ComboBox<>();
        rangeFilter.getItems().setAll(SalesAnalyticsData.Range.values());
        rangeFilter.setValue(SalesAnalyticsData.Range.LAST_30_DAYS);
        KrushiNextTheme.applyInput(rangeFilter);
        ComboBox<SalesAnalyticsData.Granularity> granularityFilter = new ComboBox<>();
        granularityFilter.getItems().setAll(SalesAnalyticsData.Granularity.values());
        granularityFilter.setValue(SalesAnalyticsData.Granularity.DAILY);
        KrushiNextTheme.applyInput(granularityFilter);
        HBox filterRow = new HBox(12, new Label("Date range"), rangeFilter,
                new Label("Group by"), granularityFilter);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        Label liveStatus = new Label("Loading live Firestore analytics...");
        KrushiNextTheme.applyMutedText(liveStatus);

        Map<String, Label> values = new LinkedHashMap<>();
        GridPane metrics = new GridPane();
        metrics.setHgap(14);
        metrics.setVgap(14);
        metrics.setMaxWidth(Double.MAX_VALUE);
        String[][] cards = {
            {"Total Sales", "totalRevenue"}, {"Plants Sold", "plantsSold"},
            {"Monthly Growth", "growth"}, {"Total Orders", "orders"}
        };
        for (int i = 0; i < cards.length; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(25);
            if (i < 4) metrics.getColumnConstraints().add(column);
            metrics.add(createAnalyticsMetricCard(cards[i][0], cards[i][1], values), i % 4, i / 4);
        }

        CategoryAxis revenueXAxis = new CategoryAxis();
        NumberAxis revenueYAxis = new NumberAxis();
        revenueYAxis.setLabel("Revenue (INR)");
        LineChart<String, Number> revenueChart = new LineChart<>(revenueXAxis, revenueYAxis);
        revenueChart.setTitle("Revenue Trend");
        revenueChart.setLegendVisible(false);
        revenueChart.setAnimated(false);
        revenueChart.setPrefHeight(285);

        CategoryAxis demandXAxis = new CategoryAxis();
        NumberAxis demandYAxis = new NumberAxis();
        demandYAxis.setLabel("Quantity Ordered");
        BarChart<String, Number> demandChart = new BarChart<>(demandXAxis, demandYAxis);
        demandChart.setTitle("Order Demand Trend");
        demandChart.setLegendVisible(false);
        demandChart.setAnimated(false);
        demandChart.setPrefHeight(285);

        HBox charts = new HBox(16,
                createSalesChartContainer("Revenue Trend", revenueChart),
                createSalesChartContainer("Demand Trend", demandChart));
        HBox.setHgrow(charts.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(charts.getChildren().get(1), Priority.ALWAYS);

        TableView<SalesAnalyticsData.ProductMetric> table = createSalesAnalyticsTable();
        VBox tableCard = new VBox(12, sectionHeading("Most Demanded Products & Product-wise Sales"), table);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle(KrushiNextTheme.CARD_STYLE);
        applyCardHover(tableCard);

        content.getChildren().addAll(heading, subtitle, backButton, filterRow,
                liveStatus, metrics, charts, tableCard);

        SalesAnalyticsData[] latestData = new SalesAnalyticsData[1];
        Runnable render = () -> {
            if (latestData[0] == null) return;
            SalesAnalyticsData.Summary summary = latestData[0].summarize(
                    rangeFilter.getValue(), granularityFilter.getValue(), ZoneId.systemDefault());
            renderSalesAnalytics(summary, values, revenueChart, demandChart, table);
        };
        rangeFilter.setOnAction(event -> {
            granularityFilter.setValue(rangeFilter.getValue() == SalesAnalyticsData.Range.LAST_6_MONTHS
                    || rangeFilter.getValue() == SalesAnalyticsData.Range.THIS_YEAR
                    ? SalesAnalyticsData.Granularity.MONTHLY : SalesAnalyticsData.Granularity.DAILY);
            render.run();
        });
        granularityFilter.setOnAction(event -> render.run());

        long generation = salesAnalyticsGeneration;
        try {
            salesAnalyticsRegistration = salesAnalyticsService.listenToNurserySales(nurseryUid,
                    data -> Platform.runLater(() -> {
                        if (generation != salesAnalyticsGeneration) return;
                        latestData[0] = data;
                        liveStatus.setText("Live Firestore data · updated "
                                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")));
                        render.run();
                    }),
                    error -> Platform.runLater(() -> {
                        if (generation != salesAnalyticsGeneration) return;
                        liveStatus.setText("Live analytics update failed: "
                                + (error.getMessage() == null ? "Firestore unavailable" : error.getMessage()));
                    }));
        } catch (RuntimeException error) {
            liveStatus.setText("Live analytics could not start: "
                    + (error.getMessage() == null ? "Firestore unavailable" : error.getMessage()));
        }
    }

    private VBox createAnalyticsMetricCard(String title, String key, Map<String, Label> values) {
        VBox card = new VBox(7);
        card.setPadding(new Insets(15));
        card.setMinHeight(92);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(KrushiNextTheme.CARD_STYLE);
        applyCardHover(card);
        Label label = new Label(title);
        KrushiNextTheme.applyMutedText(label);
        Label value = new Label("—");
        value.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: "
                + KrushiNextTheme.PRIMARY_GREEN + ";");
        values.put(key, value);
        card.getChildren().addAll(label, value);
        return card;
    }

    private void renderSalesAnalytics(SalesAnalyticsData.Summary summary,
            Map<String, Label> values, LineChart<String, Number> revenueChart,
            BarChart<String, Number> demandChart,
            TableView<SalesAnalyticsData.ProductMetric> table) {
        setAnalyticsValue(values, "totalRevenue", formatSalesCurrency(summary.totalRevenue()));
        setAnalyticsValue(values, "plantsSold", Integer.toString(summary.totalQuantitySold()));
        setAnalyticsValue(values, "orders", Integer.toString(summary.totalOrders()));
        setAnalyticsValue(values, "growth", summary.revenueGrowth());

        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue");
        XYChart.Series<String, Number> demandSeries = new XYChart.Series<>();
        demandSeries.setName("Quantity ordered");
        for (SalesAnalyticsData.TrendPoint point : summary.trends()) {
            revenueSeries.getData().add(new XYChart.Data<>(point.label(), point.revenue().doubleValue()));
            demandSeries.getData().add(new XYChart.Data<>(point.label(), point.quantity()));
        }
        revenueChart.getData().setAll(revenueSeries);
        demandChart.getData().setAll(demandSeries);
        table.setItems(FXCollections.observableArrayList(summary.products()));
    }

    private void setAnalyticsValue(Map<String, Label> values, String key, String text) {
        Label label = values.get(key);
        if (label != null) label.setText(text);
    }

    private String formatSalesCurrency(BigDecimal amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return format.format(amount == null ? BigDecimal.ZERO : amount);
    }

    private TableView<SalesAnalyticsData.ProductMetric> createSalesAnalyticsTable() {
        TableView<SalesAnalyticsData.ProductMetric> table = new TableView<>();
        table.setPlaceholder(new Label("No matching product orders yet."));
        table.setPrefHeight(340);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addSalesColumn(table, "Product", metric -> metric.name());
        addSalesColumn(table, "Price", metric -> formatSalesCurrency(metric.price()));
        addSalesColumn(table, "Available Stock", metric -> metric.stock() < 0
                ? "Unknown" : Integer.toString(metric.stock()));
        addSalesColumn(table, "Quantity Sold", metric -> Integer.toString(metric.quantitySold()));
        addSalesColumn(table, "Sales Orders", metric -> Integer.toString(metric.salesOrders()));
        addSalesColumn(table, "Sales Amount", metric -> formatSalesCurrency(metric.revenue()));
        addSalesColumn(table, "Quantity Demanded", metric -> Integer.toString(metric.quantityDemanded()));
        addSalesColumn(table, "Demand Orders", metric -> Integer.toString(metric.demandOrders()));
        addSalesColumn(table, "Demand Growth", metric -> metric.demandGrowth());
        addSalesColumn(table, "Demand Status", metric -> metric.demandStatus());
        addSalesColumn(table, "Sales Performance", metric -> metric.salesPerformance());
        return table;
    }

    private void addSalesColumn(TableView<SalesAnalyticsData.ProductMetric> table,
            String title, java.util.function.Function<SalesAnalyticsData.ProductMetric, String> value) {
        TableColumn<SalesAnalyticsData.ProductMetric, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(value.apply(data.getValue())));
        table.getColumns().add(column);
    }

    private void stopSalesAnalyticsListener() {
        salesAnalyticsGeneration++;
        if (salesAnalyticsRegistration != null) {
            salesAnalyticsRegistration.remove();
            salesAnalyticsRegistration = null;
        }
    }

    private VBox createSalesChartContainer(String title, Node chart) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(17));
        box.setStyle(KrushiNextTheme.CARD_STYLE);
        applyCardHover(box);
        box.getChildren().addAll(sectionHeading(title), chart);
        VBox.setVgrow(chart, Priority.ALWAYS);
        return box;
    }

// TRANSPORT MANAGEMENT
// ================================================

private TableColumn<String[], ?> createColumn(String string, int i) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createColumn'");
    }

private VBox createChartBox(String string, TableView<String[]> stockTable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createChartBox'");
    }

private final ObservableList<TransportDelivery> deliveries =
        FXCollections.observableArrayList();

private void showTransportManagement() {

    content.getChildren().clear();

    // PAGE HEADING
    addPageHeading(
        "🚚 Transport Management",
        "Manage drivers and plant deliveries."
    );

    // BACK TO DASHBOARD BUTTON

    Button backButton = new Button("← Back to Dashboard");

    backButton.setStyle(
        "-fx-background-color: #246B45;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 18;" +
        "-fx-background-radius: 8;"
    );

    backButton.setOnAction(e -> showDashboard());

    content.getChildren().add(backButton);


    // =================================
    // STATISTICS CARDS
    // =================================

    GridPane statistics = new GridPane();

    statistics.setHgap(15);
    statistics.setVgap(15);

    for (int i = 0; i < 3; i++) {

        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(33.33);

        statistics.getColumnConstraints().add(column);
    }


    transportTotalValue = addTransportStat(
        statistics,
        "📦 Total Deliveries",
        "0",
        0
    );

    transportPendingValue = addTransportStat(
        statistics,
        "🟡 Pending / Active / Rejected",
        "0 / 0 / 0",
        1
    );

    transportCompletedValue = addTransportStat(
        statistics,
        "✅ Completed Deliveries",
        "0",
        2
    );

    content.getChildren().add(statistics);


    // =================================
    // DRIVER MANAGEMENT
    // =================================

    VBox driverCard = new VBox(15);

    driverCard.setPadding(new Insets(20));
    driverCard.setStyle(cardStyle());
        applyCardHover(driverCard);

    Label driverHeading =
        sectionHeading("👨‍✈️ Driver Management");

    TableView<String[]> driverTable =
        new TableView<>();

    driverTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    String[] driverColumns = {
        "Driver ID",
        "Driver Name",
        "Mobile Number",
        "Assigned Vehicle",
        "Status"
    };

    for (int i = 0; i < driverColumns.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(driverColumns[i]);

        column.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()[index]
            )
        );

        driverTable.getColumns().add(column);
    }

    transportDrivers = FXCollections.observableArrayList();
    driverTable.setItems(transportDrivers);

    Button addDriver = new Button("+ Add Driver");

    addDriver.setStyle(buttonStyle());

    addDriver.setOnAction(e -> {

        TextInputDialog dialog =
            new TextInputDialog();

        dialog.setTitle("Add Driver");
        dialog.setHeaderText("Enter Driver Name");

        dialog.showAndWait().ifPresent(name -> {

            if (!name.trim().isEmpty()) {

                transportDrivers.add(new String[]{
                    "LOCAL-" + (transportDrivers.size() + 1),
                    name,
                    "Not Provided",
                    "Not Assigned",
                    "Available"
                });
            }
        });
    });

    driverCard.getChildren().addAll(
        driverHeading,
        driverTable,
        addDriver
    );

    content.getChildren().add(driverCard);


    // =================================
    // DELIVERY MANAGEMENT
    // =================================

    VBox deliveryCard = new VBox(15);

    deliveryCard.setPadding(new Insets(20));
    deliveryCard.setStyle(cardStyle());
        applyCardHover(deliveryCard);

    Label deliveryHeading =
        sectionHeading("📦 Delivery Management");

    TableView<TransportDelivery> deliveryTable =
        new TableView<>();

    deliveryTable.setItems(deliveries);

    deliveryTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    TableColumn<TransportDelivery, String> idColumn =
        new TableColumn<>("Delivery ID");

    idColumn.setCellValueFactory(data ->
        data.getValue().idProperty()
    );

    TableColumn<TransportDelivery, String> customerColumn =
        new TableColumn<>("Customer");

    customerColumn.setCellValueFactory(data ->
        data.getValue().customerProperty()
    );

    TableColumn<TransportDelivery, String> plantColumn =
        new TableColumn<>("Plant");

    plantColumn.setCellValueFactory(data ->
        data.getValue().plantProperty()
    );

    TableColumn<TransportDelivery, String> quantityColumn =
        new TableColumn<>("Quantity");

    quantityColumn.setCellValueFactory(data ->
        data.getValue().quantityProperty()
    );

    TableColumn<TransportDelivery, String> driverColumn =
        new TableColumn<>("Driver");

    driverColumn.setCellValueFactory(data ->
        data.getValue().driverProperty()
    );

    TableColumn<TransportDelivery, String> dateColumn =
        new TableColumn<>("Delivery Date");

    dateColumn.setCellValueFactory(data ->
        data.getValue().dateProperty()
    );

    TableColumn<TransportDelivery, String> statusColumn =
        new TableColumn<>("Status");

    statusColumn.setCellValueFactory(data ->
        data.getValue().statusProperty()
    );

    deliveryTable.getColumns().addAll(
        idColumn,
        customerColumn,
        plantColumn,
        quantityColumn,
        driverColumn,
        dateColumn,
        statusColumn
    );

    deliveryTable.setRowFactory(table -> new TableRow<>() {
        @Override
        protected void updateItem(TransportDelivery delivery, boolean empty) {
            super.updateItem(delivery, empty);
            if (empty || delivery == null || delivery.detailsProperty().get().isBlank()) {
                setTooltip(null);
            } else {
                Tooltip details = new Tooltip(delivery.detailsProperty().get());
                details.setWrapText(true);
                setTooltip(details);
            }
        }
    });


    // ADD DELIVERY BUTTON

    Button addDelivery = new Button("+ Add Delivery");

    addDelivery.setStyle(buttonStyle());

    addDelivery.setOnAction(e -> {

        Dialog<TransportDelivery> dialog =
            new Dialog<>();

        dialog.setTitle("Add New Delivery");
        dialog.setHeaderText("Enter Delivery Information");

        ButtonType saveButton =
            new ButtonType(
                "Save Delivery",
                ButtonBar.ButtonData.OK_DONE
            );

        dialog.getDialogPane().getButtonTypes().addAll(
            saveButton,
            ButtonType.CANCEL
        );

        TextField customer = new TextField();
        customer.setPromptText("Customer Name");

        TextField plant = new TextField();
        plant.setPromptText("Plant Name");

        TextField quantity = new TextField();
        quantity.setPromptText("Quantity");

        TextField driver = new TextField();
        driver.setPromptText("Driver Name");

        DatePicker datePicker = new DatePicker();

        ComboBox<String> status =
            new ComboBox<>();

        status.getItems().addAll(
            "Pending",
            "In Transit",
            "Delivered",
            "Cancelled"
        );

        status.setValue("Pending");

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(12);

        form.add(new Label("Customer:"), 0, 0);
        form.add(customer, 1, 0);

        form.add(new Label("Plant:"), 0, 1);
        form.add(plant, 1, 1);

        form.add(new Label("Quantity:"), 0, 2);
        form.add(quantity, 1, 2);

        form.add(new Label("Driver:"), 0, 3);
        form.add(driver, 1, 3);

        form.add(new Label("Delivery Date:"), 0, 4);
        form.add(datePicker, 1, 4);

        form.add(new Label("Status:"), 0, 5);
        form.add(status, 1, 5);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {

            if (button == saveButton) {

                if (customer.getText().trim().isEmpty()
                    || plant.getText().trim().isEmpty()
                    || quantity.getText().trim().isEmpty()
                    || driver.getText().trim().isEmpty()
                    || datePicker.getValue() == null) {

                    showMessage(
                        "Error",
                        "Please fill all delivery details."
                    );

                    return null;
                }

                try {

                    int qty = Integer.parseInt(
                        quantity.getText().trim()
                    );

                    if (qty <= 0) {
                        showMessage(
                            "Error",
                            "Quantity must be greater than zero."
                        );

                        return null;
                    }

                    return new TransportDelivery(
                        "DEL" + (deliveries.size() + 1),
                        customer.getText(),
                        plant.getText(),
                        String.valueOf(qty),
                        driver.getText(),
                        datePicker.getValue().toString(),
                        status.getValue(),
                        "Manually entered in Transport Management."
                    );

                } catch (NumberFormatException ex) {

                    showMessage(
                        "Error",
                        "Enter a valid quantity."
                    );

                    return null;
                }
            }

            return null;
        });

        dialog.showAndWait().ifPresent(delivery -> {

            deliveries.add(delivery);

            showMessage(
                "Success",
                "Delivery added successfully!"
            );

            showTransportManagement();
        });
    });


    // DELETE DELIVERY BUTTON

    Button deleteDelivery =
        new Button("🗑 Delete Delivery");

    deleteDelivery.setStyle(
        "-fx-background-color: #B83A3A;" +
        "-fx-text-fill: white;" +
        "-fx-padding: 10 18;" +
        "-fx-background-radius: 7;"
    );

    deleteDelivery.setOnAction(e -> {

        TransportDelivery selected =
            deliveryTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showMessage(
                "Delivery",
                "Please select a delivery to delete."
            );

            return;
        }

        deliveries.remove(selected);

        showTransportManagement();
    });


    HBox deliveryButtons = new HBox(
        12,
        addDelivery,
        deleteDelivery
    );

    deliveryCard.getChildren().addAll(
        deliveryHeading,
        deliveryTable,
        deliveryButtons
    );

    content.getChildren().add(deliveryCard);

    applyTransportAssignments(transportAssignments);
    startTransportAssignmentsListener();


    // =================================
}

// TRANSPORT STATISTICS CARD
// ================================================

private Label addTransportStat(
    GridPane grid,
    String title,
    String value,
    int column
) {

    VBox card = new VBox(10);

    card.setPadding(new Insets(20));
    card.setMinHeight(110);

    card.setStyle(cardStyle());
        applyCardHover(card);

    Label heading = new Label(title);

    heading.setTextFill(Color.web(muted));

    Label number = new Label(value);

    number.setFont(Font.font("Arial", 25));

    number.setTextFill(Color.web(natureGreen));

    number.setStyle("-fx-font-weight: bold;");

    card.getChildren().addAll(
        heading,
        number
    );

    grid.add(card, column, 0);
    return number;
}

private void startTransportAssignmentsListener() {
    if (transportAssignmentsRegistration != null) return;
    long generation = ++transportListenerGeneration;
    try {
        transportAssignmentsRegistration = deliveryAssignmentController.listenToAllAssignments(
            records -> Platform.runLater(() -> {
                if (generation == transportListenerGeneration) {
                    applyTransportAssignments(records);
                }
            }),
            error -> Platform.runLater(() -> {
                if (generation == transportListenerGeneration) {
                    showMessage("Transport Management",
                        "Could not load live delivery assignments. "
                        + (error.getMessage() == null ? "" : error.getMessage()));
                }
            })
        );
    } catch (RuntimeException error) {
        if (generation == transportListenerGeneration) {
            showMessage("Transport Management", error.getMessage() == null
                ? "Could not connect to Firestore delivery assignments." : error.getMessage());
        }
    }
}

private void stopTransportAssignmentsListener() {
    transportListenerGeneration++;
    if (transportAssignmentsRegistration != null) {
        transportAssignmentsRegistration.remove();
        transportAssignmentsRegistration = null;
    }
    for (ListenerRegistration listener : transportPartnerProfileListeners.values()) {
        listener.remove();
    }
    transportPartnerProfileListeners.clear();
    transportPartnerProfiles.clear();
    transportAssignments = new ArrayList<>();
    deliveries.clear();
    transportDrivers.clear();
}

private void applyTransportAssignments(List<DeliveryAssignmentModel> records) {
    transportAssignments = records == null ? new ArrayList<>() : new ArrayList<>(records);
    deliveries.setAll(transportAssignments.stream()
        .map(this::toTransportDelivery)
        .toList());

    int pending = 0;
    int active = 0;
    int completed = 0;
    int rejected = 0;
    for (DeliveryAssignmentModel assignment : transportAssignments) {
        String status = transportStatus(assignment);
        if ("Rejected".equalsIgnoreCase(status)) {
            rejected++;
        } else if ("Delivered".equalsIgnoreCase(status)) {
            completed++;
        } else if ("Pending".equalsIgnoreCase(status)) {
            pending++;
        } else if ("Accepted".equalsIgnoreCase(status)
                || "Assigned".equalsIgnoreCase(status)
                || "Picked Up".equalsIgnoreCase(status)
                || "In Transit".equalsIgnoreCase(status)) {
            active++;
        }
    }
    if (transportTotalValue != null) {
        transportTotalValue.setText(String.valueOf(transportAssignments.size()));
    }
    if (transportPendingValue != null) {
        transportPendingValue.setText(pending + " / " + active + " / " + rejected);
        transportPendingValue.setTooltip(new Tooltip(
            "Pending assignments / Active deliveries / Rejected assignments"));
    }
    if (transportCompletedValue != null) {
        transportCompletedValue.setText(String.valueOf(completed));
    }

    syncTransportPartnerProfileListeners();
    refreshTransportDrivers();
}

private TransportDelivery toTransportDelivery(DeliveryAssignmentModel assignment) {
    String orderId = transportText(assignment.getOrderId(), assignment.getDocumentId());
    String partnerId = transportText(assignment.getDeliveryPartnerId(), "Not assigned");
    String partnerName = transportText(assignment.getDeliveryPartnerName(), "");
    String driver = "Not assigned".equals(partnerId) ? "Unassigned"
        : (partnerName.isBlank() ? partnerId : partnerName + " (" + partnerId + ")");
    String status = transportStatus(assignment);
    String date = formatTransportTimestamp(assignment.getDeliveredAt());
    String customer = transportText(assignment.getFarmerName(), "Farmer details unavailable");
    String product = transportText(assignment.getProductName(), "Product details unavailable");
    String details = String.join("\n",
        "Order ID: " + orderId,
        "Assignment ID: " + transportText(assignment.getDocumentId(), "Not provided"),
        "Delivery Partner: " + transportText(assignment.getDeliveryPartnerName(), "Not assigned"),
        "Partner ID: " + partnerId,
        "Farmer: " + customer,
        "Farmer ID: " + transportText(assignment.getFarmerId(), "Not provided"),
        "Farmer phone: " + transportText(assignment.getFarmerPhone(), "Not provided"),
        "Nursery: " + transportText(assignment.getNurseryName(), "Not provided"),
        "Nursery ID: " + transportText(assignment.getNurseryId(), "Not provided"),
        "Nursery phone: " + transportText(assignment.getNurseryPhone(), "Not provided"),
        "Pickup: " + transportText(assignment.getPickupLocation(), "Not provided"),
        "Destination: " + transportText(assignment.getDeliveryLocation(), "Not provided"),
        "Product: " + product,
        "Quantity: " + assignment.getQuantity(),
        "Status: " + status,
        "Assignment date: " + formatTransportTimestamp(assignment.getAssignedAt()),
        "Delivery date: " + formatTransportTimestamp(assignment.getDeliveredAt()),
        "Delivery earnings: " + formatRupees(BigDecimal.valueOf(assignment.getDeliveryCharge())),
        "Payment status: " + transportText(assignment.getPaymentStatus(), "Not provided"),
        "Farmer notified: " + (assignment.isFarmerNotified() ? "Yes" : "No"));
    return new TransportDelivery(orderId, customer, product,
        String.valueOf(assignment.getQuantity()), driver, date, status, details);
}

private void syncTransportPartnerProfileListeners() {
    Set<String> partnerIds = new HashSet<>();
    for (DeliveryAssignmentModel assignment : transportAssignments) {
        String partnerId = assignment.getDeliveryPartnerId();
        if (partnerId != null && !partnerId.isBlank()) partnerIds.add(partnerId);
    }

    for (String existingId : new ArrayList<>(transportPartnerProfileListeners.keySet())) {
        if (!partnerIds.contains(existingId)) {
            transportPartnerProfileListeners.remove(existingId).remove();
            transportPartnerProfiles.remove(existingId);
        }
    }

    long generation = transportListenerGeneration;
    for (String partnerId : partnerIds) {
        if (transportPartnerProfileListeners.containsKey(partnerId)) continue;
        try {
            ListenerRegistration listener = deliveryAssignmentController.listenToPartnerProfile(
                partnerId,
                profile -> Platform.runLater(() -> {
                    if (generation != transportListenerGeneration
                            || !transportPartnerProfileListeners.containsKey(partnerId)) return;
                    transportPartnerProfiles.put(partnerId,
                        profile == null ? Map.of() : new LinkedHashMap<>(profile));
                    refreshTransportDrivers();
                }),
                error -> Platform.runLater(() -> {
                    if (generation == transportListenerGeneration) {
                        showMessage("Delivery Partner", error.getMessage() == null
                            ? "Could not load a delivery partner profile." : error.getMessage());
                    }
                })
            );
            transportPartnerProfileListeners.put(partnerId, listener);
        } catch (RuntimeException error) {
            showMessage("Delivery Partner", error.getMessage() == null
                ? "Could not connect to a delivery partner profile." : error.getMessage());
        }
    }
}

private void refreshTransportDrivers() {
    if (transportDrivers == null) return;
    Map<String, DeliveryAssignmentModel> partners = new LinkedHashMap<>();
    for (DeliveryAssignmentModel assignment : transportAssignments) {
        String partnerId = assignment.getDeliveryPartnerId();
        if (partnerId != null && !partnerId.isBlank()) {
            partners.putIfAbsent(partnerId, assignment);
        }
    }

    List<String[]> rows = new ArrayList<>();
    for (Map.Entry<String, DeliveryAssignmentModel> entry : partners.entrySet()) {
        String partnerId = entry.getKey();
        DeliveryAssignmentModel assignment = entry.getValue();
        Map<String, Object> profile = transportPartnerProfiles.getOrDefault(partnerId, Map.of());
        String name = profileValue(profile, "name");
        if (name.isBlank()) name = transportText(assignment.getDeliveryPartnerName(), "Not provided");
        String mobile = profileValue(profile, "mobile", "phone");
        if (mobile.isBlank()) mobile = "Not provided";
        String vehicle = profileValue(profile, "assignedVehicle", "vehicleNumber", "vehicleNo");
        if (vehicle.isBlank()) vehicle = "Not provided";
        String duty = profileValue(profile, "dutyStatus");
        if (duty.isBlank()) duty = transportStatus(assignment);
        rows.add(new String[]{partnerId, name, mobile, vehicle, duty});
    }
    transportDrivers.setAll(rows);
}

private String profileValue(Map<String, Object> profile, String... keys) {
    for (String key : keys) {
        Object value = profile.get(key);
        if (value instanceof String && !((String) value).isBlank()) {
            return ((String) value).trim();
        }
    }
    return "";
}

private String transportStatus(DeliveryAssignmentModel assignment) {
    String deliveryStatus = assignment.getDeliveryStatus();
    if (deliveryStatus != null && !deliveryStatus.isBlank()) return deliveryStatus;
    return transportText(assignment.getAssignmentStatus(), "Pending");
}

private String transportText(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value.trim();
}

private String formatTransportTimestamp(com.google.cloud.Timestamp timestamp) {
    if (timestamp == null) return "Not recorded";
    return timestamp.toDate().toInstant().atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
}


// ================================================
// COUNT DELIVERY STATUS
// ================================================

private long countDeliveryStatus(String status) {

    return deliveries.stream()
        .filter(d -> d.statusProperty().get().equals(status))
        .count();
}


// ================================================
// TRANSPORT BUTTON STYLE
// ================================================

private String buttonStyle() {

    return
        "-fx-background-color: #246B45;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 18;" +
        "-fx-background-radius: 7;" +
        "-fx-cursor: hand;";
}


// ================================================
// DELIVERY DATA CLASS
// ================================================

private static class TransportDelivery {

    private final SimpleStringProperty id;
    private final SimpleStringProperty customer;
    private final SimpleStringProperty plant;
    private final SimpleStringProperty quantity;
    private final SimpleStringProperty driver;
    private final SimpleStringProperty date;
    private final SimpleStringProperty status;
    private final SimpleStringProperty details;

    TransportDelivery(
        String id,
        String customer,
        String plant,
        String quantity,
        String driver,
        String date,
        String status,
        String details
    ) {

        this.id = new SimpleStringProperty(id);
        this.customer = new SimpleStringProperty(customer);
        this.plant = new SimpleStringProperty(plant);
        this.quantity = new SimpleStringProperty(quantity);
        this.driver = new SimpleStringProperty(driver);
        this.date = new SimpleStringProperty(date);
        this.status = new SimpleStringProperty(status);
        this.details = new SimpleStringProperty(details);
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public SimpleStringProperty customerProperty() {
        return customer;
    }

    public SimpleStringProperty plantProperty() {
        return plant;
    }

    public SimpleStringProperty quantityProperty() {
        return quantity;
    }

    public SimpleStringProperty driverProperty() {
        return driver;
    }

    public SimpleStringProperty dateProperty() {
        return date;
    }

    public SimpleStringProperty statusProperty() {
        return status;
    }

    public SimpleStringProperty detailsProperty() {
        return details;
    }
}


// =============================================
// COMMUNICATION HUB - NURSERY & FARMER
// =============================================

private void showCommunicationHub() {

    content.getChildren().clear();
    content.setSpacing(15);
    content.setPadding(new Insets(18));

    // PAGE HEADING
    addPageHeading(
        "💬 Communication Hub",
        "Connect and communicate with your farmers."
    );

    // MAIN CONTAINER
    HBox mainContainer = new HBox(15);
    mainContainer.setPadding(new Insets(10));
    mainContainer.setMinHeight(570);
    mainContainer.setPrefHeight(650);
    mainContainer.setMaxWidth(Double.MAX_VALUE);

    // =====================================
    // LEFT SIDE - FARMER CONTACTS
    // =====================================

    VBox contactsPanel = new VBox(12);
    contactsPanel.setPadding(new Insets(18));
    contactsPanel.setPrefWidth(300);
    contactsPanel.setMinWidth(260);
    contactsPanel.setMaxWidth(320);
    contactsPanel.setStyle(KrushiNextTheme.CARD_STYLE);

    Label contactsHeading = new Label("Farmers");
    contactsHeading.setFont(
        Font.font("Arial", FontWeight.BOLD, 20)
    );

    TextField searchField = new TextField();
    searchField.setPromptText("Search farmer...");

    VBox farmerList = new VBox(8);

    String[][] farmers = {
        {"Rahul Patil", "Pune", "Online"},
        {"Sneha Kulkarni", "Nashik", "Offline"},
        {"Amit Sharma", "Satara", "Online"},
        {"Priya Deshmukh", "Mumbai", "Offline"},
        {"Rohan Joshi", "Kolhapur", "Online"}
    };

    Label selectedFarmer = new Label("Rahul Patil");

    VBox messagesBox = new VBox(12);
    messagesBox.setPadding(new Insets(15));

    Label chatTitle = new Label("Rahul Patil");
    chatTitle.setFont(
        Font.font("Arial", FontWeight.BOLD, 19)
    );

    Label chatSubtitle = new Label("Farmer • Pune");

    Runnable showDemoMessages = () -> {

        messagesBox.getChildren().clear();

        Label received = new Label(
            "Hello, I want information about your plants."
        );
        received.setWrapText(true);
        received.setMaxWidth(300);
        received.setPadding(new Insets(12));
        received.setStyle(
            "-fx-background-color: #DDF4D9;" +
            "-fx-background-radius: 12;"
        );

        Label sent = new Label(
            "Sure! Please tell me which plant you are interested in."
        );
        sent.setWrapText(true);
        sent.setMaxWidth(300);
        sent.setPadding(new Insets(12));
        sent.setStyle(
            "-fx-background-color: #C8EBCB;" +
            "-fx-background-radius: 12;"
        );

        HBox receivedBox = new HBox(received);
        receivedBox.setAlignment(Pos.CENTER_LEFT);

        HBox sentBox = new HBox(sent);
        sentBox.setAlignment(Pos.CENTER_RIGHT);

        messagesBox.getChildren().addAll(
            receivedBox,
            sentBox
        );
    };

    for (String[] farmer : farmers) {

        Button farmerButton = new Button(
            "👤  " + farmer[0] +
            "\n      " + farmer[1] +
            " • " + farmer[2]
        );

        farmerButton.setMaxWidth(Double.MAX_VALUE);
        farmerButton.setMinHeight(65);
        farmerButton.setAlignment(Pos.CENTER_LEFT);
        farmerButton.setWrapText(true);

        farmerButton.setOnAction(e -> {

            selectedFarmer.setText(farmer[0]);
            chatTitle.setText(farmer[0]);
            chatSubtitle.setText(
                "Farmer • " + farmer[1] +
                " • " + farmer[2]
            );

            showDemoMessages.run();
        });

        searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> {

                boolean matches =
                    farmer[0].toLowerCase().contains(
                        newValue.toLowerCase()
                    );

                farmerButton.setVisible(matches);
                farmerButton.setManaged(matches);
            }
        );

        farmerList.getChildren().add(farmerButton);
    }

    ScrollPane contactsScroll = new ScrollPane(farmerList);
    contactsScroll.setFitToWidth(true);
    contactsScroll.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );
    contactsScroll.setVbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );

    VBox.setVgrow(contactsScroll, Priority.ALWAYS);

    contactsPanel.getChildren().addAll(
        contactsHeading,
        searchField,
        contactsScroll
    );

    // =====================================
    // RIGHT SIDE - CHAT WINDOW
    // =====================================

    VBox chatPanel = new VBox(12);
    chatPanel.setPadding(new Insets(18));
    chatPanel.setStyle(KrushiNextTheme.CARD_STYLE);
    HBox.setHgrow(chatPanel, Priority.ALWAYS);

    // CHAT HEADER
    HBox chatHeader = new HBox(12);
    chatHeader.setAlignment(Pos.CENTER_LEFT);

    VBox farmerDetails = new VBox(5);
    farmerDetails.getChildren().addAll(
        chatTitle,
        chatSubtitle
    );

    Region headerSpacer = new Region();
    HBox.setHgrow(headerSpacer, Priority.ALWAYS);

    // AUDIO CALL
    Button audioCallButton = new Button("📞 Audio Call");

    audioCallButton.setOnAction(e -> {
        new Alert(
            Alert.AlertType.INFORMATION,
            "Audio calling will be connected in the next implementation."
        ).showAndWait();
    });

    // VIDEO CALL
    Button videoCallButton = new Button("🎥 Video Call");

    videoCallButton.setOnAction(e -> {
        new Alert(
            Alert.AlertType.INFORMATION,
            "Video calling will be connected in the next implementation."
        ).showAndWait();
    });

    chatHeader.getChildren().addAll(
        farmerDetails,
        headerSpacer,
        audioCallButton,
        videoCallButton
    );

    // MESSAGES AREA
    ScrollPane messageScroll = new ScrollPane(messagesBox);

    messageScroll.setFitToWidth(true);
    messageScroll.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );
    messageScroll.setVbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );
    messageScroll.setPannable(true);
    messageScroll.setStyle(
        "-fx-background: transparent;" +
        "-fx-background-color: transparent;"
    );

    VBox.setVgrow(messageScroll, Priority.ALWAYS);

    showDemoMessages.run();

    // MESSAGE INPUT
    TextField messageInput = new TextField();
    messageInput.setPromptText("Type a message...");
    HBox.setHgrow(messageInput, Priority.ALWAYS);

    Button attachmentButton = new Button("📎");

    attachmentButton.setOnAction(e -> {
        new Alert(
            Alert.AlertType.INFORMATION,
            "File sharing will be added in the next implementation."
        ).showAndWait();
    });

    Button sendButton = new Button("➤ Send");

    Runnable sendMessage = () -> {

        String message = messageInput.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        Label sentMessage = new Label(message);
        sentMessage.setWrapText(true);
        sentMessage.setMaxWidth(350);
        sentMessage.setPadding(new Insets(12));
        sentMessage.setStyle(
            "-fx-background-color: #C8EBCB;" +
            "-fx-background-radius: 12;"
        );

        HBox messageRow = new HBox(sentMessage);
        messageRow.setAlignment(Pos.CENTER_RIGHT);

        messagesBox.getChildren().add(messageRow);

        messageInput.clear();

        messageScroll.setVvalue(1.0);
    };

    sendButton.setOnAction(e -> sendMessage.run());

    messageInput.setOnAction(e -> sendMessage.run());

    HBox messageBar = new HBox(
        10,
        attachmentButton,
        messageInput,
        sendButton
    );

    messageBar.setAlignment(Pos.CENTER);

    chatPanel.getChildren().addAll(
        chatHeader,
        new Separator(),
        messageScroll,
        new Separator(),
        messageBar
    );

    mainContainer.getChildren().addAll(
        contactsPanel,
        chatPanel
    );

    content.getChildren().add(mainContainer);
}


    // ==========================================
// CUSTOMER RATINGS & NURSERY REPORTS
// ==========================================

private void showRatingAndReportPage() {
    content.getChildren().clear();
    addPageHeading("Customer Ratings & Nursery Reports", "Monitor customer feedback, nursery performance and business growth.");
    Button backButton = new Button("Back to Dashboard");
    backButton.setStyle("-fx-background-color: " + natureGreen + ";-fx-text-fill: white;-fx-font-weight: bold;-fx-padding: 10 18;-fx-background-radius: 8;-fx-cursor: hand;");
    backButton.setOnAction(e -> showDashboard());
    content.getChildren().add(backButton);

    Label ratingHeading = sectionHeading("Customer Ratings");
    GridPane ratingGrid = new GridPane();
    ratingGrid.setHgap(15);
    ratingGrid.setVgap(15);
    VBox averageCard = new VBox(10);
    averageCard.setPadding(new Insets(20));
    averageCard.setStyle(cardStyle());
    applyCardHover(averageCard);
    nurseryAverageRatingValue = new Label("No reviews yet");
    nurseryAverageRatingValue.setStyle("-fx-font-size: 27px;-fx-font-weight: bold;-fx-text-fill: " + natureGreen + ";");
    averageCard.getChildren().addAll(new Label("Average Rating"), nurseryAverageRatingValue);
    VBox totalReviewsCard = new VBox(10);
    totalReviewsCard.setPadding(new Insets(20));
    totalReviewsCard.setStyle(cardStyle());
    applyCardHover(totalReviewsCard);
    nurseryReviewCountValue = new Label("0");
    nurseryReviewCountValue.setStyle("-fx-font-size: 27px;-fx-font-weight: bold;-fx-text-fill: " + natureGreen + ";");
    totalReviewsCard.getChildren().addAll(new Label("Total Reviews"), nurseryReviewCountValue);
    VBox positiveCard = new VBox(10);
    positiveCard.setPadding(new Insets(20));
    positiveCard.setStyle(cardStyle());
    applyCardHover(positiveCard);
    nurseryPositiveReviewValue = new Label("0%");
    nurseryPositiveReviewValue.setStyle("-fx-font-size: 27px;-fx-font-weight: bold;-fx-text-fill: " + natureGreen + ";");
    positiveCard.getChildren().addAll(new Label("Positive Reviews"), nurseryPositiveReviewValue);
    ratingGrid.add(averageCard, 0, 0);
    ratingGrid.add(totalReviewsCard, 1, 0);
    ratingGrid.add(positiveCard, 2, 0);

    Label feedbackHeading = sectionHeading("Crop Feedback");
    nurseryFeedbackTable = new TableView<>();
    TableColumn<CropFeedbackModel, String> cropColumn = new TableColumn<>("Crop");
    cropColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCropName()));
    cropColumn.setCellFactory(column -> new TableCell<>() {
        private final ImageView imageView = new ImageView();
        private final Label cropName = new Label();
        private final HBox row = new HBox(8, imageView, cropName);
        {
            imageView.setFitWidth(42);
            imageView.setFitHeight(42);
            imageView.setPreserveRatio(true);
            row.setAlignment(Pos.CENTER_LEFT);
        }
        @Override protected void updateItem(String value, boolean empty) {
            super.updateItem(value, empty);
            if (empty || getIndex() < 0 || getIndex() >= nurseryFeedbackTable.getItems().size()) {
                setGraphic(null);
                return;
            }
            CropFeedbackModel review = nurseryFeedbackTable.getItems().get(getIndex());
            cropName.setText(safeFeedbackText(value));
            String imageUrl = review.getCropImageUrl();
            imageView.setImage(imageUrl == null || imageUrl.isBlank() ? null : new Image(imageUrl, 42, 42, true, true, true));
            setGraphic(row);
        }
    });
    TableColumn<CropFeedbackModel, String> cropSummaryColumn = new TableColumn<>("Crop Average / Reviews");
    cropSummaryColumn.setCellValueFactory(data -> new SimpleStringProperty(String.format(Locale.ROOT, "%.1f / 5 (%d)", averageForCrop(data.getValue().getCropId()), countForCrop(data.getValue().getCropId()))));
    TableColumn<CropFeedbackModel, String> farmerColumn = new TableColumn<>("Farmer");
    farmerColumn.setCellValueFactory(data -> new SimpleStringProperty(safeFeedbackText(data.getValue().getFarmerName())));
    TableColumn<CropFeedbackModel, String> orderColumn = new TableColumn<>("Order ID");
    orderColumn.setCellValueFactory(data -> new SimpleStringProperty(safeFeedbackText(data.getValue().getOrderId())));
    TableColumn<CropFeedbackModel, String> ratingColumn = new TableColumn<>("Rating");
    ratingColumn.setCellValueFactory(data -> new SimpleStringProperty(feedbackStars(data.getValue().getRating())));
    TableColumn<CropFeedbackModel, String> feedbackColumn = new TableColumn<>("Feedback");
    feedbackColumn.setCellValueFactory(data -> new SimpleStringProperty(safeFeedbackText(data.getValue().getFeedback())));
    TableColumn<CropFeedbackModel, String> dateColumn = new TableColumn<>("Date");
    dateColumn.setCellValueFactory(data -> new SimpleStringProperty(formatFeedbackDate(data.getValue())));
    nurseryFeedbackTable.getColumns().addAll(cropColumn, cropSummaryColumn, farmerColumn, orderColumn, ratingColumn, feedbackColumn, dateColumn);
    nurseryFeedbackTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    nurseryFeedbackTable.setPrefHeight(230);
    nurseryFeedbackTable.setPlaceholder(new Label("No farmer crop feedback yet."));
    content.getChildren().addAll(ratingHeading, ratingGrid, feedbackHeading, nurseryFeedbackTable);
    startNurseryFeedbackListener();
}

private double averageForCrop(String cropId) {
    return nurseryCropFeedback.stream().filter(review -> cropId != null && cropId.equals(review.getCropId())).mapToInt(CropFeedbackModel::getRating).average().orElse(0.0);
}
private long countForCrop(String cropId) {
    return nurseryCropFeedback.stream().filter(review -> cropId != null && cropId.equals(review.getCropId())).count();
}
private static String feedbackStars(int rating) {
    return "★".repeat(Math.max(0, Math.min(5, rating))) + "☆".repeat(Math.max(0, 5 - rating));
}
private static String safeFeedbackText(String value) {
    return value == null || value.isBlank() ? "—" : value;
}
private static String formatFeedbackDate(CropFeedbackModel review) {
    if (review.getCreatedAt() == null) return "—";
    return DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()).withZone(ZoneId.systemDefault()).format(review.getCreatedAt().toDate().toInstant());
}
private void startNurseryFeedbackListener() {
    if (nurseryFeedbackRegistration != null) {
        renderNurseryFeedback();
        return;
    }
    if (nurseryUid == null || nurseryUid.isBlank()) {
        setNurseryFeedbackUnavailable("The signed-in nursery ID is unavailable.");
        if (primaryStage != null) showMessage("Ratings unavailable", "The signed-in nursery ID is unavailable.");
        return;
    }
    long generation = ++nurseryFeedbackGeneration;
    nurseryFeedbackRegistration = cropFeedbackController.listenToNurseryFeedback(nurseryUid, reviews -> Platform.runLater(() -> {
        if (generation != nurseryFeedbackGeneration) return;
        nurseryCropFeedback = new ArrayList<>(reviews);
        renderNurseryFeedback();
    }), error -> Platform.runLater(() -> {
        if (generation == nurseryFeedbackGeneration) {
            String message = error.getMessage() == null ? "Could not load crop feedback." : error.getMessage();
            setNurseryFeedbackUnavailable(message);
            if (primaryStage != null) showMessage("Ratings unavailable", message);
        }
    }));
}

private void setNurseryFeedbackUnavailable(String message) {
    for (Label value : new Label[] { dashboardAverageRatingValue, dashboardReviewCountValue,
            dashboardPositiveReviewValue, nurseryAverageRatingValue,
            nurseryReviewCountValue, nurseryPositiveReviewValue }) {
        if (value != null) {
            value.setText("Unavailable");
            value.setTooltip(new Tooltip(message));
        }
    }
}

private void renderNurseryFeedback() {
    int count = nurseryCropFeedback.size();
    double average = nurseryCropFeedback.stream().mapToInt(CropFeedbackModel::getRating).average().orElse(0.0);
    long positive = nurseryCropFeedback.stream().filter(review -> review.getRating() >= 4).count();
    String averageText = count == 0 ? "No reviews yet" : String.format(Locale.ROOT, "%.1f / 5", average);
    String countText = Integer.toString(count);
    String positiveText = count == 0 ? "0%" : String.format(Locale.ROOT, "%.0f%%", positive * 100.0 / count);
    if (nurseryAverageRatingValue != null) nurseryAverageRatingValue.setText(averageText);
    if (nurseryReviewCountValue != null) nurseryReviewCountValue.setText(countText);
    if (nurseryPositiveReviewValue != null) nurseryPositiveReviewValue.setText(positiveText);
    if (dashboardAverageRatingValue != null) dashboardAverageRatingValue.setText(count == 0 ? "No reviews" : "☆  " + averageText);
    if (dashboardReviewCountValue != null) dashboardReviewCountValue.setText(countText);
    if (dashboardPositiveReviewValue != null) dashboardPositiveReviewValue.setText(positiveText);
    if (nurseryFeedbackTable != null) {
        nurseryFeedbackTable.setItems(FXCollections.observableArrayList(nurseryCropFeedback));
        nurseryFeedbackTable.refresh();
    }
}
private void stopNurseryFeedbackListener() {
    nurseryFeedbackGeneration++;
    if (nurseryFeedbackRegistration != null) {
        nurseryFeedbackRegistration.remove();
        nurseryFeedbackRegistration = null;
    }
}
// ================= SETTINGS =================
private void showSettings() {

    content.getChildren().clear();
    

    addPageHeading(
        "⚙ Settings",
        "Manage your account and application preferences."
    );

    // BACK TO DASHBOARD BUTTON

Button backButton = new Button("← Back to Dashboard");

backButton.setStyle(
    "-fx-background-color: #004D20;" +
    "-fx-text-fill: white;" +
    "-fx-font-size: 13px;" +
    "-fx-font-weight: bold;" +
    "-fx-padding: 10 18;" +
    "-fx-background-radius: 8;" +
    "-fx-cursor: hand;"
);

backButton.setOnAction(e -> showDashboard());

HBox backBox = new HBox(backButton);
backBox.setAlignment(Pos.CENTER_LEFT);

content.getChildren().add(backBox);

    VBox settingsContainer = new VBox(22);
    settingsContainer.setPadding(new Insets(10));
    settingsContainer.setMaxWidth(850);

    // ================= PROFILE SETTINGS =================

    VBox profileCard = new VBox(15);
    profileCard.setPadding(new Insets(25));
    profileCard.setStyle(cardStyle());
        applyCardHover(profileCard);

    Label profileHeading = sectionHeading("👤 Profile Settings");

    TextField adminName = new TextField();
    adminName.setPromptText("Enter Admin Name");

    TextField email = new TextField();
    email.setPromptText("Enter Email Address");

    TextField mobile = new TextField();
    mobile.setPromptText("Enter Mobile Number");

    profileCard.getChildren().addAll(
        profileHeading,
        new Label("Admin Name"),
        adminName,
        new Label("Email Address"),
        email,
        new Label("Mobile Number"),
        mobile
    );

    // ================= NURSERY INFORMATION =================

    VBox nurseryCard = new VBox(15);
    nurseryCard.setPadding(new Insets(25));
    nurseryCard.setStyle(cardStyle());
        applyCardHover(nurseryCard);

    Label nurseryHeading =
        sectionHeading("🌱 Nursery Information");

    TextField nurseryName = new TextField();
    nurseryName.setPromptText("Enter Nursery Name");

    TextField address = new TextField();
    address.setPromptText("Enter Nursery Address");

    TextField contact = new TextField();
    contact.setPromptText("Enter Contact Number");

    nurseryCard.getChildren().addAll(
        nurseryHeading,
        new Label("Nursery Name"),
        nurseryName,
        new Label("Nursery Address"),
        address,
        new Label("Contact Number"),
        contact
    );

    // ================= SECURITY SETTINGS =================

    VBox securityCard = new VBox(15);
    securityCard.setPadding(new Insets(25));
    securityCard.setStyle(cardStyle());
        applyCardHover(securityCard);

    Label securityHeading =
        sectionHeading("🔐 Security Settings");

    PasswordField currentPassword = new PasswordField();
    currentPassword.setPromptText("Current Password");

    PasswordField newPassword = new PasswordField();
    newPassword.setPromptText("New Password");

    PasswordField confirmPassword = new PasswordField();
    confirmPassword.setPromptText("Confirm New Password");

    Button changePassword = actionButton(
        "Change Password",
        () -> {

            if (currentPassword.getText().isEmpty()
                || newPassword.getText().isEmpty()
                || confirmPassword.getText().isEmpty()) {

                showMessage("Security", "Please fill all password fields.");

            } else if (!newPassword.getText().equals(
                confirmPassword.getText())) {

                showMessage("Security", "Passwords do not match.");

            } else {

                showMessage(
                    "Security",
                    "Password validation successful!"
                );

                currentPassword.clear();
                newPassword.clear();
                confirmPassword.clear();
            }
        }
    );

    securityCard.getChildren().addAll(
        securityHeading,
        new Label("Current Password"),
        currentPassword,
        new Label("New Password"),
        newPassword,
        new Label("Confirm Password"),
        confirmPassword,
        changePassword
    );

    // ================= NOTIFICATION SETTINGS =================

    VBox notificationCard = new VBox(15);
    notificationCard.setPadding(new Insets(25));
    notificationCard.setStyle(cardStyle());
        applyCardHover(notificationCard);

    Label notificationHeading =
        sectionHeading("🔔 Notification Settings");

    CheckBox customerNotification =
        new CheckBox("New Customer Registration");

    CheckBox orderNotification =
        new CheckBox("New Orders Received");

    CheckBox stockNotification =
        new CheckBox("Low Stock Alerts");

    CheckBox paymentNotification =
        new CheckBox("Payment Notifications");

    CheckBox plantNotification =
        new CheckBox("New Plant Arrivals");

    customerNotification.setSelected(true);
    orderNotification.setSelected(true);
    stockNotification.setSelected(true);
    paymentNotification.setSelected(true);

    notificationCard.getChildren().addAll(
        notificationHeading,
        customerNotification,
        orderNotification,
        stockNotification,
        paymentNotification,
        plantNotification
    );

    // ================= APPEARANCE SETTINGS =================

    VBox appearanceCard = new VBox(15);
    appearanceCard.setPadding(new Insets(25));
    appearanceCard.setStyle(cardStyle());
        applyCardHover(appearanceCard);

    Label appearanceHeading =
        sectionHeading("🎨 Appearance Settings");

    ComboBox<String> theme = new ComboBox<>();

    theme.getItems().addAll(
        "Light Mode",
        "Dark Mode"
    );

    theme.setValue("Light Mode");
    theme.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> language = new ComboBox<>();

    language.getItems().addAll(
        "English",
        "Marathi",
        "Hindi"
    );

    language.setValue("English");
    language.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> fontSize = new ComboBox<>();

    fontSize.getItems().addAll(
        "Small",
        "Medium",
        "Large"
    );

    fontSize.setValue("Medium");
    fontSize.setMaxWidth(Double.MAX_VALUE);

    appearanceCard.getChildren().addAll(
        appearanceHeading,
        new Label("Dashboard Theme"),
        theme,
        new Label("Language"),
        language,
        new Label("Font Size"),
        fontSize
    );

    // ================= ABOUT AGROPLUS =================

    VBox aboutCard = new VBox(12);
    aboutCard.setPadding(new Insets(25));
    aboutCard.setStyle(cardStyle());
        applyCardHover(aboutCard);

    Label aboutHeading =
        sectionHeading("ℹ About AgroPlus");

    aboutCard.getChildren().addAll(
        aboutHeading,
        new Label("Application Name: AgroPlus"),
        new Label("Version: 1.0"),
        new Label("Nursery Management System"),
        new Label("Greenery Today... Prosperity Tomorrow!")
    );

    // ================= SAVE BUTTON =================

    Button save = actionButton(
        "💾 Save Changes",
        () -> showMessage(
            "Settings",
            "Settings saved successfully!"
        )
    );

    HBox saveBox = new HBox(save);
    saveBox.setAlignment(Pos.CENTER_RIGHT);

    // ================= ADD ALL CARDS =================

    settingsContainer.getChildren().addAll(
        profileCard,
        nurseryCard,
        securityCard,
        notificationCard,
        appearanceCard,
        aboutCard,
        saveBox
    );

    content.getChildren().add(settingsContainer);
}

    // ================= NAVIGATION BUTTONS =================


private void addNavButton(
        VBox sidebar,
        String name,
        Runnable action
) {

    Button button = new Button("   " + name);

    button.setMaxWidth(Double.MAX_VALUE);
    button.setAlignment(Pos.CENTER_LEFT);
    button.setPadding(new Insets(5, 10, 5, 10));

    KrushiNextTheme.applyNavButton(button);

    button.setOnMouseEntered(e ->
        KrushiNextTheme.applyActiveNavButton(button)
    );

    button.setOnMouseExited(e ->
        KrushiNextTheme.applyNavButton(button)
    );

    button.setOnAction(e -> {
        // Every feature returns to the shared header and content host first.
        // Profile pages temporarily replace the root center, so restore it on
        // each navigation click before rendering the selected feature.
        if (mainArea != null) {
            root.setCenter(mainArea);
        }
        if (inventoryManagement != null) {
            inventoryManagement.close();
        }
        if (nurseryProfile != null) {
            nurseryProfile.stopListening();
        }
        stopCatalogueProductsListener();
        stopSalesAnalyticsListener();

        // Execute the selected page
        action.run();
    });

    sidebar.getChildren().add(button);
}
    // ================= HEADER =================

    private String navStyle(boolean active) {

    if (active) {
        return
            "-fx-background-color: " + natureGreen + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 13px;" +
            "-fx-cursor: hand;";
    }

    return
        "-fx-background-color: transparent;" +
        "-fx-text-fill: #E8EDE5;" +
        "-fx-background-radius: 7;" +
        "-fx-font-size: 13px;" +
        "-fx-cursor: hand;";
}

    private HBox createHeader() {

        HBox header = new HBox(15);

        header.setPadding(
            new Insets(15, 25, 15, 25)
        );

        header.setAlignment(Pos.CENTER_LEFT);

        header.setMinHeight(75);
        header.setPrefHeight(75);

        // Shared Farmer Dashboard header gradient.
        KrushiNextTheme.applyHeader(header);

        Label heading = new Label("Nursery Dashboard");

        heading.setFont(Font.font("Arial", 20));
        heading.setTextFill(Color.WHITE);

        dateLabel = new Label();

        dateLabel.setFont(Font.font("Arial", 12));
        dateLabel.setTextFill(Color.WHITE);

        timeLabel = new Label();

        timeLabel.setFont(Font.font("Arial", 14));
        timeLabel.setTextFill(Color.web(lightGreen));

        timeLabel.setStyle("-fx-font-weight: bold;");

        VBox dateTimeBox = new VBox(
            4, dateLabel, timeLabel
        );

        dateTimeBox.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button notificationButton =
            new Button("🔔 3");

        notificationButton.setStyle(
            "-fx-background-color: " + natureGreen + ";" +
            "-fx-text-fill: white;" +
            "-fx-padding: 10 15;"
        );

        notificationButton.setOnAction(e ->
            showMessage("Notifications", "You have 3 notifications.")
        );

        Button addProduct = new Button("+ Add Product");

        addProduct.setStyle(
            "-fx-background-color: " + lightGreen + ";" +
            "-fx-text-fill: " + darkGreen + ";" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 18;" +
            "-fx-cursor: hand;"
        );

        addProduct.setOnAction(e ->
            showAddProductDialog()
        );

        Label nurseryName =
            new Label("Sahyadri Agro Nursery");

        nurseryName.setTextFill(Color.WHITE);
        nurseryName.setFont(Font.font("Arial", 13));

        header.getChildren().addAll(
            heading,
            spacer,
            dateTimeBox,
            notificationButton,
            addProduct
        );

        return header;
    }

    // ================= FOOTER =================

    private HBox createFooter() {

        HBox footer = new HBox();

        footer.setMinHeight(45);
        footer.setPrefHeight(45);
        footer.setMaxHeight(45);

        footer.setAlignment(Pos.CENTER);

        footer.setStyle(
            "-fx-background-color: " + darkGreen + ";"
        );

        Label text = new Label(
            "© 2026 KrushiNext | Grow Smarter. Farm Greener."
        );

        text.setTextFill(Color.WHITE);
        text.setFont(Font.font("Arial", 12));

        footer.getChildren().add(text);

        return footer;
    }

    // ================= PAGE HEADING =================

    private void addPageHeading(
        String title,
        String description
    ) {

        Label heading = new Label(title);

        heading.setFont(Font.font("Arial", 28));
        heading.setTextFill(Color.web(darkGreen));
        heading.setWrapText(true);

        Label sub = new Label(description);

        sub.setFont(Font.font("Arial", 15));
        sub.setTextFill(Color.web(muted));
        sub.setWrapText(true);

        content.getChildren().addAll(heading, sub);
    }

    // ================= DASHBOARD =================

    private void showDashboard() {

        stopCatalogueProductsListener();
        stopTransportAssignmentsListener();
        stopSalesAnalyticsListener();

        content.getChildren().clear();

        addPageHeading(
            "Nursery & Supplier Dashboard",
            "Manage sapling stock, customer orders, market prices and dispatches."
        );

        GridPane stats = new GridPane();

        stats.setHgap(15);
        stats.setVgap(15);
        stats.setMaxHeight(Region.USE_PREF_SIZE);

        for (int i = 0; i < 3; i++) {

            ColumnConstraints column =
                new ColumnConstraints();

            column.setPercentWidth(33.33);

            stats.getColumnConstraints().add(column);
        }

        availableProductsValue = addStatCard(stats, "Available Product",
            "Loading…", 0, 0);
        totalProductsValue = addStatCard(stats, "Total Product",
            "Loading…", 1, 0);
        startProductCountListener();

        totalOrdersValue = addStatCard(stats, "Total Orders", "Loading…", 2, 0);

        monthlySalesValue = addStatCard(stats, "Monthly Sales",
            "Loading…", 0, 1);

        pendingRequestsValue = addStatCard(stats, "Pending Requests", "Loading…", 1, 1);

        totalRevenueValue = addStatCard(stats, "Total Revenue",
            "Loading…", 2, 1);

        startOrderStatsListener();
        content.getChildren().add(stats);

        HBox ratingCards = new HBox(18);
        dashboardAverageRatingValue = new Label("Loading...");
        dashboardReviewCountValue = new Label("0");
        dashboardPositiveReviewValue = new Label("0%");
        ratingCards.getChildren().addAll(
            dashboardRatingCard("Average Rating", dashboardAverageRatingValue, 200),
            dashboardRatingCard("Total Reviews", dashboardReviewCountValue, 155),
            dashboardRatingCard("Positive Reviews", dashboardPositiveReviewValue, 175)
        );
        content.getChildren().add(ratingCards);
        startNurseryFeedbackListener();

// ================= QUICK ACTIONS =================

FlowPane actions = new FlowPane();

actions.setHgap(8);
actions.setVgap(8);
actions.setPrefWrapLength(900);
actions.setMinHeight(Region.USE_PREF_SIZE);
actions.setPrefHeight(Region.USE_COMPUTED_SIZE);

actions.getChildren().addAll(

    actionButton("➕ Add New Product",
        this::showAddProductDialog),

    actionButton("📦 Manage Inventory",
        this::showInventory),

    actionButton("🛒 View Orders",
        this::showOrders),

    actionButton("🌱 Product Catalogue",
        this::showCatalogue),


    actionButton("📊 Sales & Reports",
        this::showSalesDemandTrends)

);

content.getChildren().addAll(
    sectionHeading("Quick Actions"),
    actions
);  
  }

    

    // ================= STATISTICS CARD =================

    private Label addStatCard(
        GridPane grid,
        String title,
        String value,
        int column,
        int row
    ) {

VBox card = new VBox(7);

card.setPadding(new Insets(12));
        card.setMinHeight(90);
        card.setPrefHeight(90);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(cardStyle());
        applyCardHover(card);

        Label name = new Label(title);

        name.setFont(Font.font("Arial", 13));
        name.setTextFill(Color.web(muted));

        Label number = new Label(value);

        number.setFont(Font.font("Arial", 25));
        number.setTextFill(Color.web(natureGreen));

        number.setStyle("-fx-font-weight: bold;");

        card.getChildren().addAll(name, number);

        grid.add(card, column, row);
        return number;
    }

    private VBox dashboardRatingCard(String title, Label number, double width) {
        VBox card = new VBox(7);
        card.setPadding(new Insets(12));
        card.setPrefSize(width, 90);
        card.setMinWidth(width);
        card.setStyle(cardStyle());
        applyCardHover(card);

        Label name = new Label(title);
        name.setFont(Font.font("Arial", 13));
        name.setTextFill(Color.web(muted));

        number.setFont(Font.font("Arial", 25));
        number.setTextFill(Color.web(natureGreen));
        number.setStyle("-fx-font-weight: bold;");

        card.getChildren().addAll(name, number);
        return card;
    }

    private void startProductCountListener() {
        if (productCountRegistration != null) {
            return;
        }

        try {
            long generation = ++productCountGeneration;
            productCountLoadTimeout = new PauseTransition(Duration.seconds(15));
            productCountLoadTimeout.setOnFinished(event -> {
                if (generation == productCountGeneration
                        && availableProductsValue != null
                        && availableProductsValue.getText().startsWith("Loading")) {
                    loadProductCountsOnce(generation);
                }
            });
            productCountLoadTimeout.play();
            productCountRegistration = productController.listenToNurseryProducts(nurseryUid, (products, error) -> {
                Platform.runLater(() -> {
                    if (generation != productCountGeneration
                            || availableProductsValue == null || totalProductsValue == null) {
                        return;
                    }
                    if (productCountLoadTimeout != null) productCountLoadTimeout.stop();
                    if (error != null || products == null) {
                        loadProductCountsOnce(generation);
                    } else {
                        renderProductCounts(products);
                    }
                });
            });
            if (productCountRegistration == null) {
                setProductCountError(new IllegalStateException("The nursery product listener did not start."));
            }
        } catch (RuntimeException error) {
            loadProductCountsOnce(productCountGeneration);
        }
    }

    private void loadProductCountsOnce(long generation) {
        if (generation != productCountGeneration
                || productCountFallbackStartedGeneration == generation) return;
        productCountFallbackStartedGeneration = generation;
        Thread fallback = new Thread(() -> {
            try {
                List<NurseryProductModel> products = productController.getProductsForNursery(nurseryUid);
                Platform.runLater(() -> {
                    if (generation == productCountGeneration) renderProductCounts(products);
                });
            } catch (RuntimeException error) {
                Platform.runLater(() -> {
                    if (generation == productCountGeneration) setProductCountError(error);
                });
            }
        }, "nursery-product-dashboard-load");
        fallback.setDaemon(true);
        fallback.start();
    }

    private void renderProductCounts(List<NurseryProductModel> products) {
        int availableCount = (int) products.stream()
                .filter(product -> product.getQuantity() > 0)
                .count();
        availableProductsValue.setText(String.valueOf(availableCount));
        totalProductsValue.setText(String.valueOf(products.size()));
        availableProductsValue.setTooltip(null);
        totalProductsValue.setTooltip(null);
    }

    private void setProductCountError(Throwable error) {
        String message = "Could not load nursery products from Firebase: "
                + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
        for (Label value : new Label[] { availableProductsValue, totalProductsValue }) {
            if (value != null) {
                value.setText("Unavailable");
                value.setTooltip(new Tooltip(message));
            }
        }
    }

    private void startOrderStatsListener() {
        if (orderStatsRegistration != null || orderStatsListenerActive) return;
        orderStatsListenerActive = true;
        try {
            long generation = ++orderStatsGeneration;
            orderStatsLoadTimeout = new PauseTransition(Duration.seconds(15));
            orderStatsLoadTimeout.setOnFinished(event -> {
                if (generation == orderStatsGeneration && orderStatsListenerActive
                        && totalOrdersValue != null
                        && totalOrdersValue.getText().startsWith("Loading")) {
                    loadOrderStatsOnce(generation);
                }
            });
            orderStatsLoadTimeout.play();
            orderStatsRegistration = orderController.listenToOrderStats(
                stats -> Platform.runLater(() -> {
                    if (!orderStatsListenerActive) return;
                    if (orderStatsLoadTimeout != null) orderStatsLoadTimeout.stop();
                    renderOrderStats(stats);
                }),
                error -> Platform.runLater(() -> {
                    if (orderStatsLoadTimeout != null) orderStatsLoadTimeout.stop();
                    if (orderStatsListenerActive) loadOrderStatsOnce(generation);
                })
            );
        } catch (RuntimeException error) {
            if (orderStatsLoadTimeout != null) orderStatsLoadTimeout.stop();
            loadOrderStatsOnce(orderStatsGeneration);
        }
    }

    private void loadOrderStatsOnce(long generation) {
        if (generation != orderStatsGeneration || !orderStatsListenerActive
                || orderStatsFallbackStartedGeneration == generation) return;
        orderStatsFallbackStartedGeneration = generation;
        orderController.getOrderStats(
                stats -> Platform.runLater(() -> {
                    if (generation == orderStatsGeneration && orderStatsListenerActive) {
                        renderOrderStats(stats);
                    }
                }),
                error -> Platform.runLater(() -> {
                    if (generation == orderStatsGeneration && orderStatsListenerActive) {
                        setOrderStatsUnavailable(error);
                    }
                }));
    }

    private void renderOrderStats(OrderStatsModel stats) {
        totalOrdersValue.setText(String.valueOf(stats.getTotalOrders()));
        pendingRequestsValue.setText(String.valueOf(stats.getPendingOrders()));
        totalRevenueValue.setText(formatRupees(stats.getTotalRevenue()));
        monthlySalesValue.setText(formatRupees(stats.getMonthlySales()));
        clearOrderStatsTooltips();
    }

    private void setOrderStatsUnavailable(Throwable error) {
        String message = "Order statistics could not be loaded from Firebase: " + error.getMessage();
        for (Label value : List.of(totalOrdersValue, pendingRequestsValue,
                totalRevenueValue, monthlySalesValue)) {
            if (value != null) {
                value.setText("Unavailable");
                value.setTooltip(new Tooltip(message));
            }
        }
    }

    private void clearOrderStatsTooltips() {
        totalOrdersValue.setTooltip(null);
        pendingRequestsValue.setTooltip(null);
        totalRevenueValue.setTooltip(null);
        monthlySalesValue.setTooltip(null);
    }

    private String formatRupees(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        BigDecimal abs = value.abs();
        DecimalFormat compact = new DecimalFormat("0.#");
        if (abs.compareTo(new BigDecimal("10000000")) >= 0) {
            return "₹" + compact.format(value.divide(new BigDecimal("10000000"), 1,
                java.math.RoundingMode.HALF_UP)) + "Cr";
        }
        if (abs.compareTo(new BigDecimal("100000")) >= 0) {
            return "₹" + compact.format(value.divide(new BigDecimal("100000"), 1,
                java.math.RoundingMode.HALF_UP)) + "L";
        }
        if (abs.compareTo(new BigDecimal("10000")) >= 0) {
            return "₹" + compact.format(value.divide(new BigDecimal("1000"), 1,
                java.math.RoundingMode.HALF_UP)) + "K";
        }
        NumberFormat rupees = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
        rupees.setMaximumFractionDigits(2);
        rupees.setMinimumFractionDigits(value.stripTrailingZeros().scale() > 0 ? 2 : 0);
        return "₹" + rupees.format(value);
    }

    private void stopDashboardListeners() {
        stopCatalogueProductsListener();
        productCountGeneration++;
        if (productCountLoadTimeout != null) productCountLoadTimeout.stop();
        stopNurseryFeedbackListener();
        stopTransportAssignmentsListener();
        stopSalesAnalyticsListener();
        if (nurseryProfile != null) {
            nurseryProfile.stopListening();
        }
        if (inventoryManagement != null) {
            inventoryManagement.close();
        }
        orderStatsListenerActive = false;
        orderStatsGeneration++;
        if (orderStatsLoadTimeout != null) orderStatsLoadTimeout.stop();
        if (orderStatsRegistration != null) {
            orderStatsRegistration.remove();
            orderStatsRegistration = null;
        }
        if (productCountRegistration != null) {
            productCountRegistration.remove();
            productCountRegistration = null;
        }
        stopOrdersPageListener();
    }

    // ================= PRODUCT CARD =================

    private VBox productCard(Product product) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));
        card.setPrefWidth(260);
        card.setMinWidth(220);

        card.setStyle(cardStyle());
        applyCardHover(card);

        Node image;
        if (product.imageUrl != null && !product.imageUrl.isBlank()) {
            ImageView imageView = new ImageView(new Image(product.imageUrl, true));
            imageView.setFitWidth(100);
            imageView.setFitHeight(80);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            image = imageView;
        } else {
            Label emojiImage = new Label(product.emoji);
            emojiImage.setFont(Font.font("Arial", 38));
            emojiImage.setMaxWidth(Double.MAX_VALUE);
            emojiImage.setAlignment(Pos.CENTER);
            image = emojiImage;
        }

        Label name = new Label(product.name);

        name.setFont(Font.font("Arial", 17));
        name.setStyle("-fx-font-weight: bold;");
        name.setTextFill(Color.web(darkGreen));
        name.setWrapText(true);

        Label variety = new Label(product.variety);

        variety.setTextFill(Color.web(muted));

        Label quantity = new Label(
            product.quantity + " units"
        );

        quantity.setTextFill(Color.web(natureGreen));

        Label price = new Label(
            "₹" + product.price + " / unit"
        );

        price.setTextFill(Color.web(natureGreen));

        Label status = new Label(
            product.quantity < 300 ? "LOW STOCK" : "IN STOCK"
        );

        status.setStyle("-fx-font-weight: bold;");

        status.setTextFill(
            Color.web(
                product.quantity < 300
                    ? "#A66A16" : natureGreen
            )
        );

        card.getChildren().addAll(
            image, name, variety, quantity, price, status
        );

        return card;
    }

    // ================= PRODUCT DATA =================

    private static class Product {

        String emoji;
        String name;
        String variety;
        int quantity;
        double price;
        String imageUrl;

        Product(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl
        ) {

            this.emoji = emoji;
            this.name = name;
            this.variety = variety;
            this.quantity = quantity;
            this.price = price;
            this.imageUrl = imageUrl;
        }

        Product(String emoji, String name, String variety, int quantity, double price) {
            this(emoji, name, variety, quantity, price, null);
        }
    }

    private void addSampleProducts() {

        products.addAll(
            new Product(
                
                "🌵",
                "Dragon Fruit Cuttings",
                "Variety: Siam Red",
                4200,
                65
                
            ),

            new Product(
                "🌿",
                "Vanilla Orchid Vines",
                "Variety: Planifolia",
                1850,
                140
            ),

            new Product(
                "🍄",
                "Oyster Mushroom Spawn",
                "Variety: Pleurotus Florida",
                240,
                125
            )
        );
    }

    
    // ================= INVENTORY =================

    private void showInventory() {

        content.getChildren().clear();

        addPageHeading(
            "Inventory Management",
            "Track available stock and product prices."
        );

        TableView<Product> table =
            new TableView<>(products);

        TableColumn<Product, String> name =
            new TableColumn<>("Product");

        name.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().name
            )
        );

        TableColumn<Product, String> variety =
            new TableColumn<>("Variety");

        variety.setCellValueFactory(
            data -> new SimpleStringProperty(
                data.getValue().variety
            )
        );

        TableColumn<Product, String> quantity =
            new TableColumn<>("Quantity");

        quantity.setCellValueFactory(
            data -> new SimpleStringProperty(
                String.valueOf(data.getValue().quantity)
            )
        );

        TableColumn<Product, String> price =
            new TableColumn<>("Price");

        price.setCellValueFactory(
            data -> new SimpleStringProperty(
                "₹" + data.getValue().price
            )
        );

        table.getColumns().addAll(
            name, variety, quantity, price
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(350);

        content.getChildren().add(table);
    }

// ==========================================
// ORDERS PAGE
// ==========================================

private void showOrders() {

    stopOrdersPageListener();
    content.getChildren().clear();

    content.setPadding(new Insets(25));
    content.setSpacing(20);

    content.setStyle("-fx-background-color: transparent;");

    // PAGE HEADING

    Label heading = new Label("📦 Orders");

    heading.setFont(Font.font("Arial",
            FontWeight.BOLD, 28));

    heading.setStyle("-fx-text-fill: #004D20;");

    Label subtitle = new Label(
            "Manage customer orders."
    );

    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #666666;"
    );

    VBox headingBox = new VBox(7, heading, subtitle);

    // SUMMARY CARDS

    HBox summaryCards = new HBox(15);
    VBox totalOrderCard = createOrderCard("📦 Total Orders", "Loading…", "#E8F8D9");
    VBox pendingOrderCard = createOrderCard("⏳ Pending", "Loading…", "#FFF3CD");
    VBox confirmedOrderCard = createOrderCard("✅ Confirmed", "Loading…", "#D4EDDA");
    VBox dispatchedOrderCard = createOrderCard("🚚 Dispatched", "Loading…", "#D1ECF1");
    VBox cancelledOrderCard = createOrderCard("❌ Cancelled", "Loading…", "#F8D7DA");
    ordersPageTotalValue = (Label) totalOrderCard.getChildren().get(1);
    ordersPagePendingValue = (Label) pendingOrderCard.getChildren().get(1);
    ordersPageConfirmedValue = (Label) confirmedOrderCard.getChildren().get(1);
    ordersPageDispatchedValue = (Label) dispatchedOrderCard.getChildren().get(1);
    ordersPageCancelledValue = (Label) cancelledOrderCard.getChildren().get(1);
    summaryCards.getChildren().addAll(totalOrderCard, pendingOrderCard,
        confirmedOrderCard, dispatchedOrderCard, cancelledOrderCard);

    summaryCards.setAlignment(Pos.CENTER);

    // SEARCH BAR

    TextField searchField = new TextField();

    searchField.setPromptText(
            "Search by Order ID, Customer or Plant Name..."
    );

    searchField.setPrefWidth(350);

    ComboBox<String> statusFilter = new ComboBox<>();

    statusFilter.getItems().addAll(
            "All Orders",
            "Pending",
            "Confirmed",
            "Dispatched",
            "Delivered",
            "Cancelled",
            "Rejected"
    );

    statusFilter.setValue("All Orders");

    HBox searchBox = new HBox(15,
            searchField, statusFilter);

    searchBox.setAlignment(Pos.CENTER_LEFT);

    ObservableList<OrderData> orderList = FXCollections.observableArrayList();

    FilteredList<OrderData> filteredOrders =
            new FilteredList<>(orderList, p -> true);

    // SEARCH AND FILTER FUNCTIONALITY

    Runnable applyOrderFilter = () -> {

        String search = searchField.getText()
                .toLowerCase().trim();

        String status = statusFilter.getValue();

        filteredOrders.setPredicate(order -> {

            boolean matchesSearch =
                    order.getOrderId().toLowerCase().contains(search)
                    || order.getCustomer().toLowerCase().contains(search)
                    || order.getPlant().toLowerCase().contains(search);

            boolean matchesStatus =
                    status.equals("All Orders")
                    || order.getStatus().equals(status);

            return matchesSearch && matchesStatus;
        });
    };

    searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> applyOrderFilter.run()
    );

    statusFilter.setOnAction(
            e -> applyOrderFilter.run()
    );

    // CUSTOMER ORDERS TABLE

    Label orderHeading = new Label("📋 Customer Orders");

    orderHeading.setFont(Font.font(
            "Arial", FontWeight.BOLD, 21
    ));

    orderHeading.setStyle("-fx-text-fill: #004D20;");

    TableView<OrderData> orderTable = new TableView<>();

    orderTable.setItems(filteredOrders);

    orderTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    TableColumn<OrderData, String> idCol =
            new TableColumn<>("Order ID");

    idCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("orderId")
    );

    TableColumn<OrderData, String> customerCol =
            new TableColumn<>("Customer");

    customerCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("customer")
    );

    TableColumn<OrderData, String> plantCol =
            new TableColumn<>("Plant");

    plantCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("plant")
    );

    TableColumn<OrderData, String> quantityCol =
            new TableColumn<>("Quantity");

    quantityCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("quantity")
    );

    TableColumn<OrderData, String> amountCol =
            new TableColumn<>("Amount");

    amountCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("amount")
    );

    TableColumn<OrderData, String> statusCol =
            new TableColumn<>("Status");

    statusCol.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("status")
    );

    // ORDER ACTION BUTTONS

    TableColumn<OrderData, Void> actionCol =
            new TableColumn<>("Action");

    actionCol.setCellFactory(col -> new TableCell<>() {

        private final Button acceptBtn =
                new Button("Accept");

        private final Button rejectBtn =
                new Button("Reject");

        private final HBox buttons =
                new HBox(5, acceptBtn, rejectBtn);

        {
            acceptBtn.setStyle(
                    "-fx-background-color: #08752E;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 5;"
            );

            rejectBtn.setStyle(
                    "-fx-background-color: #C62828;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 5;"
            );

            acceptBtn.setOnAction(e -> {

                OrderData order = getTableView()
                        .getItems().get(getIndex());

                if (order.getStatus().equals("Pending")) {
                    persistOrderStatus(order, "Confirmed", orderTable);

                } else {

                    showOrderAlert(
                            "Only pending orders can be accepted."
                    );
                }
            });

            rejectBtn.setOnAction(e -> {

                OrderData order = getTableView()
                        .getItems().get(getIndex());

                if (order.getStatus().equals("Pending")) {
                    persistOrderStatus(order, "Rejected", orderTable);

                } else {

                    showOrderAlert(
                            "Only pending orders can be rejected."
                    );
                }
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {

            super.updateItem(item, empty);

            OrderData order = empty ? null : getTableView().getItems().get(getIndex());
            boolean pending = order != null && "Pending".equalsIgnoreCase(order.getStatus());
            acceptBtn.setDisable(!pending || order.isUpdating());
            rejectBtn.setDisable(!pending || order.isUpdating());

            setGraphic(empty ? null : buttons);
        }
    });

    orderTable.getColumns().addAll(
            idCol,
            customerCol,
            plantCol,
            quantityCol,
            amountCol,
            statusCol,
            actionCol
    );

    orderTable.setPrefHeight(270);
    orderTable.setMinHeight(250);

    // BACK TO DASHBOARD BUTTON

    Button backBtn = new Button("⬅ Back to Dashboard");

    backBtn.setStyle(
            "-fx-background-color: #004D20;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 8;"
    );

    backBtn.setOnAction(e -> showDashboard());

    HBox bottomBox = new HBox(backBtn);

    bottomBox.setAlignment(Pos.CENTER_LEFT);

    // ADD EVERYTHING TO CONTENT

    content.getChildren().addAll(

            headingBox,
            bottomBox,
            summaryCards,
            new Separator(),
            orderHeading,
            searchBox,
            orderTable
    );
    startOrdersPageListener(orderList, orderTable);
}

private void startOrdersPageListener(ObservableList<OrderData> orderList,
        TableView<OrderData> orderTable) {
    ordersPageActive = true;
    orderTable.sceneProperty().addListener((observable, oldScene, newScene) -> {
        if (oldScene != null && newScene == null) stopOrdersPageListener();
    });
    try {
        ordersPageRegistration = orderController.listenToOrders(orders -> Platform.runLater(() -> {
            if (!ordersPageActive) return;
            orderList.setAll(orders.stream().map(this::toOrderData).toList());
            ordersPageTotalValue.setText(String.valueOf(orders.size()));
            ordersPagePendingValue.setText(String.valueOf(countOrders(orders, "Pending")));
            ordersPageConfirmedValue.setText(String.valueOf(countOrders(orders, "Confirmed")));
            ordersPageDispatchedValue.setText(String.valueOf(countOrders(orders, "Dispatched")));
            ordersPageCancelledValue.setText(String.valueOf(countOrders(orders, "Cancelled")));
            clearOrdersPageTooltips();
        }), error -> Platform.runLater(() -> {
            if (!ordersPageActive) return;
            String message = "Orders could not be loaded from Firebase: " + error.getMessage();
            for (Label value : List.of(ordersPageTotalValue, ordersPagePendingValue,
                    ordersPageConfirmedValue, ordersPageDispatchedValue, ordersPageCancelledValue)) {
                value.setText("Unavailable");
                value.setTooltip(new Tooltip(message));
            }
        }));
    } catch (RuntimeException error) {
        ordersPageActive = false;
        String message = "Orders could not be loaded from Firebase: " + error.getMessage();
        for (Label value : List.of(ordersPageTotalValue, ordersPagePendingValue,
                ordersPageConfirmedValue, ordersPageDispatchedValue, ordersPageCancelledValue)) {
            value.setText("Unavailable");
            value.setTooltip(new Tooltip(message));
        }
    }
}

private OrderData toOrderData(OrderModel order) {
    String id = order.getOrderId() == null ? "" : order.getOrderId();
    String customer = order.getBuyerName() == null ? "" : order.getBuyerName();
    String crop = order.getCropName() == null ? "" : order.getCropName();
    String status = order.getOrderStatus() == null ? "Unknown" : order.getOrderStatus();
    double price = order.getCropPrice();
    BigDecimal amount = Double.isFinite(price) && price >= 0 ? BigDecimal.valueOf(price) : BigDecimal.ZERO;
    return new OrderData(order.getDocumentId(), id, customer, crop,
        String.valueOf(order.getQuantity()), formatRupees(amount), status);
}

private long countOrders(List<OrderModel> orders, String status) {
    return orders.stream().filter(order -> order.getOrderStatus() != null
        && status.equalsIgnoreCase(order.getOrderStatus().trim())).count();
}

private void clearOrdersPageTooltips() {
    ordersPageTotalValue.setTooltip(null);
    ordersPagePendingValue.setTooltip(null);
    ordersPageConfirmedValue.setTooltip(null);
    ordersPageDispatchedValue.setTooltip(null);
    ordersPageCancelledValue.setTooltip(null);
}

private void persistOrderStatus(OrderData order, String status, TableView<OrderData> table) {
    if (order.isUpdating()) return;
    if (order.getDocumentId() == null || order.getDocumentId().isBlank()) {
        showOrderAlert("This order has no Firestore document ID and cannot be updated.");
        return;
    }
    order.setUpdating(true);
    table.refresh();
    try {
        orderController.decideOrder(order.getDocumentId(), status, (saved, error) ->
            Platform.runLater(() -> {
                if (error != null || !Boolean.TRUE.equals(saved)) {
                    order.setUpdating(false);
                    table.refresh();
                    showOrderAlert(error == null ? "The order status was not saved." : error.getMessage());
                    return;
                }
                order.setStatus(status);
                order.setUpdating(false);
                table.refresh();
                showOrderAlert("Order " + order.getOrderId() + " was "
                    + ("Confirmed".equals(status) ? "accepted" : "rejected")
                    + " and saved successfully.");
            })
        );
    } catch (RuntimeException error) {
        order.setUpdating(false);
        table.refresh();
        showOrderAlert(error.getMessage());
    }
}

private void stopOrdersPageListener() {
    ordersPageActive = false;
    if (ordersPageRegistration != null) {
        ordersPageRegistration.remove();
        ordersPageRegistration = null;
    }
}


// ==========================================
// SUMMARY CARD METHOD
// ==========================================

private VBox createOrderCard(
        String title,
        String value,
        String color) {

    Label titleLabel = new Label(title);

    titleLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #444444;"
    );

    Label valueLabel = new Label(value);

    valueLabel.setFont(Font.font(
            "Arial", FontWeight.BOLD, 25
    ));

    valueLabel.setStyle(
            "-fx-text-fill: #004D20;"
    );

    VBox card = new VBox(12,
            titleLabel, valueLabel);

    card.setAlignment(Pos.CENTER);

    card.setPadding(new Insets(18));

    card.setPrefWidth(175);

    card.setMinWidth(120);

    card.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(card, Priority.ALWAYS);

    card.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-radius: 12;"
    );

    return card;
}


// ==========================================
// ALERT METHOD
// ==========================================

private void showOrderAlert(String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);

    alert.setTitle("Orders");

    alert.setHeaderText(null);

    alert.setContentText(message);

    alert.showAndWait();
}


// ==========================================
// ORDER DATA CLASS
// ==========================================

public static class OrderData {

    private final String documentId;
    private final javafx.beans.property.SimpleStringProperty orderId;
    private final javafx.beans.property.SimpleStringProperty customer;
    private final javafx.beans.property.SimpleStringProperty plant;
    private final javafx.beans.property.SimpleStringProperty quantity;
    private final javafx.beans.property.SimpleStringProperty amount;
    private final javafx.beans.property.SimpleStringProperty status;
    private boolean updating;

    public OrderData(
            String documentId,
            String orderId,
            String customer,
            String plant,
            String quantity,
            String amount,
            String status) {

        this.documentId = documentId;
        this.orderId = new javafx.beans.property.SimpleStringProperty(orderId);
        this.customer = new javafx.beans.property.SimpleStringProperty(customer);
        this.plant = new javafx.beans.property.SimpleStringProperty(plant);
        this.quantity = new javafx.beans.property.SimpleStringProperty(quantity);
        this.amount = new javafx.beans.property.SimpleStringProperty(amount);
        this.status = new javafx.beans.property.SimpleStringProperty(status);
    }

    public String getOrderId() { return orderId.get(); }
    public String getDocumentId() { return documentId; }

    public String getCustomer() { return customer.get(); }

    public String getPlant() { return plant.get(); }

    public String getQuantity() { return quantity.get(); }

    public String getAmount() { return amount.get(); }

    public String getStatus() { return status.get(); }

    public void setStatus(String value) {
        status.set(value);
    }

    public boolean isUpdating() { return updating; }
    public void setUpdating(boolean updating) { this.updating = updating; }
}


// ==========================================
    // ================= MARKETPLACE =================

    private void showMarketplace() {

        content.getChildren().clear();

        addPageHeading(
            "Buyer Marketplace & Crop Auctions",
            "Inspect farmer harvest lots and place purchase offers."
        );

        TableView<BuyerLot> table =
            new TableView<>(buyerLots);

        TableColumn<BuyerLot, String> farmer =
            new TableColumn<>("Farmer / Lot");

        farmer.setCellValueFactory(
            data -> data.getValue().farmer
        );

        TableColumn<BuyerLot, String> crop =
            new TableColumn<>("Crop & Grade");

        crop.setCellValueFactory(
            data -> data.getValue().crop
        );

        TableColumn<BuyerLot, String> quantity =
            new TableColumn<>("Quantity");

        quantity.setCellValueFactory(
            data -> data.getValue().quantity
        );

        TableColumn<BuyerLot, String> price =
            new TableColumn<>("Ask Price");

        price.setCellValueFactory(
            data -> data.getValue().price
        );

        TableColumn<BuyerLot, String> action =
            new TableColumn<>("Bid Action");

        action.setCellFactory(column ->
            new TableCell<BuyerLot, String>() {

                private final Button offer =
                    new Button("Place Offer");

                {
                    offer.setStyle(
                        "-fx-background-color: " + natureGreen + ";" +
                        "-fx-text-fill: white;"
                    );

                    offer.setOnAction(e -> {

                        offer.setText("Offer Sent");
                        offer.setDisable(true);

                        showMessage(
                            "Offer Submitted",
                            "Your offer has been submitted!"
                        );
                    });
                }

                @Override
                protected void updateItem(
                    String item,
                    boolean empty
                ) {

                    super.updateItem(item, empty);

                    setGraphic(empty ? null : offer);
                }
            }
        );

        table.getColumns().addAll(
            farmer, crop, quantity, price, action
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(350);

        content.getChildren().add(table);
    }

    // ================= BUYER LOT DATA =================

    public static class BuyerLot {

        SimpleStringProperty farmer;
        SimpleStringProperty crop;
        SimpleStringProperty quantity;
        SimpleStringProperty price;

        public BuyerLot(
            String farmer,
            String crop,
            String quantity,
            String price
        ) {

            this.farmer =
                new SimpleStringProperty(farmer);

            this.crop =
                new SimpleStringProperty(crop);

            this.quantity =
                new SimpleStringProperty(quantity);

            this.price =
                new SimpleStringProperty(price);
        }
    }

    private void addSampleBuyerLots() {

        buyerLots.addAll(

            new BuyerLot(
                "Rajesh Patil · Nashik",
                "Fresh Oyster Mushroom (Grade A)",
                "450 kg",
                "₹240 / kg"
            ),

            new BuyerLot(
                "Sunita Shinde · Solapur",
                "Red Dragon Fruit (Export)",
                "1,200 kg",
                "₹180 / kg"
            )
        );
    }

    // ================= OTHER PAGES =================

    private void showSimplePage(String name) {

        content.getChildren().clear();

        addPageHeading(
            name,
            "Manage your " + name.toLowerCase() +
            " details from this section."
        );

        VBox card = new VBox(15);

        card.setPadding(new Insets(25));
        card.setStyle(cardStyle());
        applyCardHover(card);

        Label message = new Label(
            name + " page is ready for further development."
        );

        message.setFont(Font.font("Arial", 16));
        message.setTextFill(Color.web(muted));
        message.setWrapText(true);

        card.getChildren().add(message);

        content.getChildren().add(card);
    }



// ================= ADD PRODUCT CUSTOM POPUP =================

private void showAddProductDialog() {

    Stage popup = new Stage();

    popup.initOwner(root.getScene().getWindow());
    popup.initModality(Modality.APPLICATION_MODAL);
    popup.initStyle(StageStyle.TRANSPARENT);
    popup.setResizable(false);

    // ================= HEADER =================

    Label title = new Label("Add Nursery Product");

    title.setFont(Font.font("Arial", 20));
    title.setStyle("-fx-font-weight: bold;");
    title.setTextFill(Color.WHITE);

    Button closeBtn = new Button("×");

    closeBtn.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 30px;" +
        "-fx-cursor: hand;"
    );

    closeBtn.setOnAction(e -> popup.close());

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    HBox header = new HBox(10, title, spacer, closeBtn);

    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(10, 20, 10, 20));

    header.setStyle(
        "-fx-background-color: " + darkGreen + ";" +
        "-fx-background-radius: 22 22 0 0;"
    );

    header.setPrefHeight(50);
    header.setMinHeight(50);
    header.setMaxHeight(50);

header.setStyle(
    "-fx-background-color: " + darkGreen + ";" +
    "-fx-background-radius: 22 22 0 0;"
);

    // ================= INPUT FIELDS =================

    TextField name = new TextField();
    name.setPromptText("Product Name (e.g. Saffron Corms)");

    TextField variety = new TextField();
    variety.setPromptText("Variety & Grade");

    ComboBox<CropGuideModel> cropGuideBox = new ComboBox<>();
    cropGuideBox.setMaxWidth(Double.MAX_VALUE);
    cropGuideBox.setPromptText("Select an expert-reviewed crop guide (optional)");
    Label guideDetailsLabel = new Label(
        "No guide selected. Growing advice will be marked as unverified."
    );
    guideDetailsLabel.setWrapText(true);
    guideDetailsLabel.setStyle("-fx-text-fill: #626B62; -fx-font-size: 12px;");
    try {
        cropGuideBox.setItems(
            FXCollections.observableArrayList(cropGuideController.getVerified())
        );
        if (cropGuideBox.getItems().isEmpty()) {
            guideDetailsLabel.setText(
                "No reviewed guide is available yet. Add one from Product Catalogue after checking a trusted source."
            );
        }
    } catch (RuntimeException ex) {
        guideDetailsLabel.setText("Crop guides could not be loaded. Check Firebase and try again.");
    }
    cropGuideBox.valueProperty().addListener((observable, oldGuide, guide) -> {
        if (guide == null) {
            guideDetailsLabel.setText("No guide selected. Growing advice will be marked as unverified.");
            return;
        }
        if (name.getText().isBlank()) name.setText(guide.getCropName());
        if (variety.getText().isBlank() && guide.getVariety() != null) {
            variety.setText(guide.getVariety());
        }
        guideDetailsLabel.setText(
            "Season: " + guide.getSeason() + " | Sowing: " + guide.getSowingWindow()
                + " | Temperature: " + guide.getTemperatureRange()
                + " | District: " + guide.getDistrict()
                + "\nConditions: " + guide.getGrowingConditions()
                + "\nSource: " + guide.getSource()
        );
    });
    name.textProperty().addListener((observable, oldName, newName) -> {
        String enteredName = newName == null ? "" : newName.trim().toLowerCase();
        CropGuideModel match = cropGuideBox.getItems().stream()
            .filter(guide -> enteredName.equals(guide.getCropName().toLowerCase())
                || enteredName.startsWith(guide.getCropName().toLowerCase() + " "))
            .findFirst()
            .orElse(null);
        if (match != null && cropGuideBox.getValue() != match) {
            cropGuideBox.setValue(match);
        } else if (match == null && cropGuideBox.getValue() != null) {
            cropGuideBox.setValue(null);
        }
    });

    TextField quantity = new TextField();
    quantity.setPromptText("Available Qty");

    TextField price = new TextField();
    price.setPromptText("Price (₹)");

    TextField emoji = new TextField("🌱");

    ImageView propertyImageView = new ImageView();
    propertyImageView.setFitWidth(90);
    propertyImageView.setFitHeight(75);
    propertyImageView.setPreserveRatio(true);
    Label selectedImageLabel = new Label("No image selected");
    Button chooseFile = new Button("Choose File");
    final String[] imageUrl = {null};
    chooseFile.setOnAction(e -> {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Photo");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(popup);
        if (file == null) return;
        try {
            String uploadedUrl = new CloudinaryService().uploadImage(file);
            imageUrl[0] = uploadedUrl;
            propertyImageView.setImage(new Image(uploadedUrl, true));
            selectedImageLabel.setText(file.getName());
        } catch (Exception ex) {
            showMessage("Image Upload Failed", "Could not upload the selected image. Please try again.");
        }
    });
    HBox imagePicker = new HBox(10, chooseFile, propertyImageView, selectedImageLabel);
    imagePicker.setAlignment(Pos.CENTER_LEFT);

    String inputStyle =
    "-fx-background-color: #FBFDF8;" +
    "-fx-border-color: #CBD4CA;" +
    "-fx-border-radius: 9;" +
    "-fx-background-radius: 9;" +
    "-fx-padding: 10;" +
    "-fx-font-size: 14px;";

    name.setStyle(inputStyle);
    variety.setStyle(inputStyle);
    quantity.setStyle(inputStyle);
    price.setStyle(inputStyle);
    name.setPrefHeight(45);
variety.setPrefHeight(45);
quantity.setPrefHeight(45);
price.setPrefHeight(45);

    name.setMaxWidth(Double.MAX_VALUE);
    variety.setMaxWidth(Double.MAX_VALUE);

    // Quantity and Price side by side

    HBox.setHgrow(quantity, Priority.ALWAYS);
    HBox.setHgrow(price, Priority.ALWAYS);

    HBox inputRow = new HBox(15, quantity, price);

    inputRow.setAlignment(Pos.CENTER);

    // ================= SAVE BUTTON =================

    Button saveBtn = new Button("Save Product");

    saveBtn.setMaxWidth(Double.MAX_VALUE);

    saveBtn.setPrefHeight(35);
    saveBtn.setMinHeight(35);
    saveBtn.setMaxHeight(35);
saveBtn.setStyle(
    "-fx-background-color: #21734d;" +
    "-fx-text-fill: white;" +
    "-fx-font-size: 14px;" +
    "-fx-font-weight: bold;" +
    "-fx-background-radius: 8;" +
    "-fx-padding:6 10;" +
    "-fx-cursor: hand;"
);
    saveBtn.setOnMouseEntered(e ->
        saveBtn.setStyle(
            "-fx-background-color: #155D3B;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding:6 10;" +
            "-fx-cursor: hand;"
        )
    );

    saveBtn.setOnMouseExited(e ->
        saveBtn.setStyle(
            "-fx-background-color: " + natureGreen + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 6 10;" +
            "-fx-cursor: hand;"
        )
    );

    // ================= SAVE ACTION =================

    saveBtn.setOnAction(e -> {

        if (
            name.getText().isBlank() ||
            variety.getText().isBlank() ||
            quantity.getText().isBlank() ||
            price.getText().isBlank()
        ) {

            showMessage(
                "Missing Details",
                "Please fill all product details."
            );

            return;
        }

        try {

            int qty = Integer.parseInt(quantity.getText());

            double rate = Double.parseDouble(price.getText());

            if (qty < 0 || rate < 0) {

                showMessage(
                    "Invalid Details",
                    "Quantity and price cannot be negative."
                );

                return;
            }
             productController.addProduct(
        emoji.getText().isBlank() ? "🌱" : emoji.getText().trim(),
        name.getText().trim(),
        "Variety: " + variety.getText().trim(),
        qty,
        rate,
        imageUrl[0],
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getId(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getDistrict(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getSeason(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getSowingWindow(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getTemperatureRange(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getGrowingConditions(),
        cropGuideBox.getValue() == null ? null : cropGuideBox.getValue().getSource(),
        cropGuideBox.getValue() != null && cropGuideBox.getValue().isVerified(),
        nurseryUid
);
            // Add product to existing product list

            products.add(
                new Product(
                    emoji.getText().isBlank()
                        ? "🌱" : emoji.getText(),
                    name.getText().trim(),
                    "Variety: " + variety.getText().trim(),
                    qty,
                    rate,
                    imageUrl[0]
                )
            );

            popup.close();

            showDashboard();

            showMessage(
                "Product Added",
                name.getText() +
                " has been added successfully!"
            );

        } catch (NumberFormatException ex) {

            showMessage(
                "Invalid Input",
                "Enter valid numbers for quantity and price."
            );
        } catch (RuntimeException ex) {
            showMessage(
                "Product Not Saved",
                "Firestore save failed. Check the Firebase service account and connection, then try again."
            );
        }
    });

    // ================= FORM BODY =================

VBox body = new VBox(15);

body.setPadding(new Insets(15, 15, 25, 15));
body.setSpacing(10);

body.setAlignment(Pos.CENTER);

body.getChildren().addAll(
    name,
    variety,
    cropGuideBox,
    guideDetailsLabel,
    imagePicker,
    inputRow,
    saveBtn
);

body.setStyle(
    "-fx-background-color: " + cardColor + ";" +
    "-fx-background-radius: 0 0 22 22;"
);
    // ================= COMPLETE POPUP =================

    VBox popupLayout = new VBox(header, body);

    popupLayout.setPrefWidth(350);

   popupLayout.setStyle(
    "-fx-background-color: " + cardColor + ";" +
    "-fx-background-radius: 20;" +
    "-fx-border-color: #D8DED5;" +
    "-fx-border-radius: 20;" +
    "-fx-border-width: 1;"
);
// Rounded clipping to remove transparent corner areas
javafx.scene.shape.Rectangle clip =
    new javafx.scene.shape.Rectangle();

clip.widthProperty().bind(popupLayout.widthProperty());
clip.heightProperty().bind(popupLayout.heightProperty());

clip.setArcWidth(40);
clip.setArcHeight(40);

popupLayout.setClip(clip);
    Scene scene = new Scene(popupLayout);

    scene.setFill(Color.TRANSPARENT);
    popupLayout.setPrefWidth(400);      //responsible for prompt box width
    popup.setScene(scene);
    popup.sizeToScene();
    popup.centerOnScreen();
    popup.showAndWait();
}


    // ================= LOGOUT =================

    

private void showLogoutConfirmation() {

    Stage popup = new Stage();
    popup.initModality(Modality.APPLICATION_MODAL);
    // popup.initOwner(dashboardRoot.getScene().getWindow());
    popup.initStyle(StageStyle.TRANSPARENT);

    // Main popup container
    VBox mainBox = new VBox(18);
    mainBox.setAlignment(Pos.CENTER);
    mainBox.setPadding(new Insets(15, 15, 20, 15));
    mainBox.setPrefWidth(400);
    mainBox.setMaxWidth(400);

    mainBox.setStyle(
        "-fx-background-color: #124B35;" +
        "-fx-background-radius: 25;" +
        "-fx-border-color: #267653;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 25;"
    );

    // Logout icon
    Label icon = new Label("⇥");
    icon.setStyle(
        "-fx-font-size: 48px;" +
        "-fx-text-fill: #A5E66B;"
    );

    // Heading
    Label heading = new Label("Are you sure?");
    heading.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;"
    );

    Label subheading = new Label("Do you want to log out?");
    subheading.setStyle(
        "-fx-font-size: 23px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #A5E66B;"
    );

    // Description
    Label message = new Label(
        "Your farming journey is important to us. " +
        "Are you sure you want to leave your dashboard?"
    );

    message.setWrapText(true);
    message.setMaxWidth(420);
    message.setAlignment(Pos.CENTER);
    message.setTextAlignment(TextAlignment.CENTER);
    message.setStyle(
        "-fx-font-size: 17px;" +
        "-fx-text-fill: white;"
    );

    // Buttons
    Button cancel = new Button("Cancel");
    cancel.setPrefSize(190, 50);
    cancel.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-border-color: #8CA99A;" +
        "-fx-border-radius: 25;" +
        "-fx-background-radius: 25;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 17px;"
    );

    Button logout = new Button("Yes, Logout");
    logout.setPrefSize(190, 50);
    logout.setStyle(
        "-fx-background-color: #E52D2D;" +
        "-fx-background-radius: 25;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 17px;" +
        "-fx-font-weight: bold;"
    );

    HBox buttons = new HBox(12, cancel, logout);
    buttons.setAlignment(Pos.CENTER);
    buttons.setMaxWidth(Double.MAX_VALUE);

    mainBox.getChildren().addAll(
        icon, heading, subheading, message, buttons
    );

    Scene scene = new Scene(mainBox);
    scene.setFill(Color.TRANSPARENT);

    popup.setScene(scene);

    // Cancel action
    cancel.setOnAction(e -> popup.close());

    // Logout action: return to the main HomePage using the same Stage.
    logout.setOnAction(e -> {
        stopDashboardListeners();
        popup.close();
        try {
            Stage currentStage = primaryStage;
            if (currentStage == null && root != null && root.getScene() != null
                    && root.getScene().getWindow() instanceof Stage) {
                currentStage = (Stage) root.getScene().getWindow();
            }
            if (currentStage != null) {
                new HomePage().show(currentStage);
            } else {
                showMessage("Navigation Error", "Dashboard window was not found.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Navigation Error", "Unable to open the Home Page.");
        }
    });

    popup.showAndWait();
}



    // ================= COMMON COMPONENTS =================

    private Label sectionHeading(String text) {

        Label heading = new Label(text);

        heading.setFont(Font.font("Arial", 22));
        heading.setTextFill(Color.web(darkGreen));

        return heading;
    }

    private Button actionButton(
        String text,
        Runnable action
    ) {

        Button button = new Button(text);

        button.setPadding(
            new Insets(12, 18, 12, 18)
        );

        button.setStyle(
            "-fx-background-color: " + natureGreen + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        button.setOnAction(e -> action.run());

        return button;
    }

    private String cardStyle() {
        // Use the exact shared card styling from KrushiNextTheme.
        return KrushiNextTheme.CARD_STYLE;
    }

    private void applyCardHover(Region card) {

        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + KrushiNextTheme.MINT_GREEN + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(255,255,255,0.95);" +
                "-fx-border-radius: 18;" +
                "-fx-border-width: 1.2;" +
                "-fx-effect: dropshadow(gaussian, rgba(6,69,47,0.30), 20, 0, 0, 7);"
            );
            card.setTranslateY(-3);
        });

        card.setOnMouseExited(e -> {
            card.setStyle(cardStyle());
            card.setTranslateY(0);
        });
    }

    /**
     * Applies the same green glass table appearance used by Inventory Management.
     * This changes table visuals only; columns, data and event handlers remain intact.
     */
    private <T> void applyGreenTableTheme(TableView<T> table) {

        table.setStyle(
            "-fx-background-color: rgba(193,235,190,0.75);" +
            "-fx-control-inner-background: rgba(221,244,217,0.92);" +
            "-fx-control-inner-background-alt: rgba(200,235,203,0.92);" +
            "-fx-table-cell-border-color: rgba(6,69,47,0.16);" +
            "-fx-selection-bar: #32A86B;" +
            "-fx-selection-bar-non-focused: #C8EBCB;" +
            "-fx-table-header-border-color: #08784F;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: rgba(255,255,255,0.85);" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 14;"
        );

        table.setFixedCellSize(45);

        // Give every table row the same soft green glass appearance.
        table.setRowFactory(tv -> new TableRow<T>() {
            {
                setStyle(
                    "-fx-background-color: rgba(221,244,217,0.92);" +
                    "-fx-border-color: transparent transparent rgba(6,69,47,0.12) transparent;"
                );

                setOnMouseEntered(e -> {
                    if (!isEmpty() && !isSelected()) {
                        setStyle(
                            "-fx-background-color: rgba(200,235,203,0.98);" +
                            "-fx-border-color: transparent transparent rgba(6,69,47,0.12) transparent;"
                        );
                    }
                });

                setOnMouseExited(e -> {
                    if (!isEmpty() && !isSelected()) {
                        setStyle(
                            "-fx-background-color: rgba(221,244,217,0.92);" +
                            "-fx-border-color: transparent transparent rgba(6,69,47,0.12) transparent;"
                        );
                    }
                });
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setStyle("-fx-background-color: transparent;");
                } else if (!isHover()) {
                    setStyle(
                        "-fx-background-color: rgba(221,244,217,0.92);" +
                        "-fx-border-color: transparent transparent rgba(6,69,47,0.12) transparent;"
                    );
                }
            }
        });

        // Style the table header and hide its internal scrollbars after
        // JavaFX creates the table skin. Mouse-wheel scrolling remains enabled.
        Runnable styleTableSkin = () -> javafx.application.Platform.runLater(() -> {
                    for (Node header : table.lookupAll(".column-header-background")) {
                        header.setStyle(
                            "-fx-background-color: linear-gradient(to right, #06452F, #08784F);"
                        );
                    }

                    for (Node header : table.lookupAll(".column-header")) {
                        header.setStyle(
                            "-fx-background-color: transparent;" +
                            "-fx-border-color: transparent rgba(255,255,255,0.18) rgba(255,255,255,0.18) transparent;"
                        );
                    }

                    for (Node filler : table.lookupAll(".filler")) {
                        filler.setStyle(
                            "-fx-background-color: #075438;" +
                            "-fx-border-color: transparent;"
                        );
                    }

                    for (Node label : table.lookupAll(".column-header .label")) {
                        if (label instanceof Label) {
                            ((Label) label).setTextFill(Color.WHITE);
                            ((Label) label).setFont(
                                Font.font("Arial", FontWeight.BOLD, 13)
                            );
                        }
                    }

                    // TableView owns separate internal ScrollBar controls.
                    // Make them invisible without disabling table scrolling.
                    for (Node scrollBar : table.lookupAll(".scroll-bar")) {
                        scrollBar.setOpacity(0);
                        scrollBar.setMouseTransparent(true);
                    }
                });

        table.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                styleTableSkin.run();
            }
        });

        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                styleTableSkin.run();
            }
        });

        // Also apply immediately when the skin already exists.
        if (table.getSkin() != null) {
            styleTableSkin.run();
        }
    }

    /**
     * Applies the shared KrushiNext visual theme to a feature page.
     * Existing page content and event handlers are preserved.
     */
    private void applyFeatureTheme(Node node) {

        if (node == null) {
            return;
        }

        if (node instanceof ScrollPane) {
            ScrollPane pane = (ScrollPane) node;
            pane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            pane.setPannable(true);
            pane.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
            );
            pane.setBackground(Background.EMPTY);

            // ScrollPane content is not always exposed through
            // getChildrenUnmodifiable() before its skin is created.
            // Theme it directly so cards and tables inside every page
            // receive the shared design.
            Node scrollContent = pane.getContent();
            if (scrollContent != null) {
                applyFeatureTheme(scrollContent);
            }
        }

        if (node instanceof TextInputControl) {
            ((TextInputControl) node).setStyle(
                "-fx-background-color: rgba(255,255,255,0.92);" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #B7D9B5;" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 9 12;" +
                "-fx-text-fill: #173F2A;" +
                "-fx-prompt-text-fill: #7A8C7D;"
            );
        }

        if (node instanceof ComboBoxBase<?>) {
            ((ComboBoxBase<?>) node).setStyle(
                "-fx-background-color: rgba(255,255,255,0.92);" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #B7D9B5;" +
                "-fx-border-radius: 10;"
            );
        }

        if (node instanceof TableView<?>) {
            applyGreenTableTheme((TableView<?>) node);
        }

        if (node instanceof Button) {
            Button button = (Button) node;
            String existingStyle = button.getStyle() == null
                ? "" : button.getStyle().toLowerCase();

            // Keep destructive actions visibly distinct.
            boolean dangerButton =
                existingStyle.contains("#d32f2f") ||
                existingStyle.contains("#f44336") ||
                existingStyle.contains("#b71c1c") ||
                existingStyle.contains("#c62828");

            if (!dangerButton) {
                KrushiNextTheme.applyPrimaryButton(button);
            }
        }

        if (node instanceof Region) {
            Region region = (Region) node;

            if (!(node instanceof ScrollPane) &&
                    !(node instanceof TableView<?>)) {
                String existingStyle = region.getStyle() == null
                    ? "" : region.getStyle().toLowerCase();

                boolean hasBackground =
                    existingStyle.contains("-fx-background-color") &&
                    !existingStyle.contains("transparent");

                boolean cardLike =
                    existingStyle.contains("-fx-background-radius") ||
                    existingStyle.contains("-fx-border-radius") ||
                    existingStyle.contains("dropshadow");

                boolean explicitlyTransparent =
                    existingStyle.contains("transparent");

                boolean paddedPanel =
                    node instanceof Pane &&
                    !explicitlyTransparent &&
                    !Insets.EMPTY.equals(((Pane) node).getPadding());

                if ((hasBackground && cardLike) || paddedPanel) {
                    KrushiNextTheme.applyCard(region);
                    applyCardHover(region);
                } else if (hasBackground) {
                    // Remove old full-page solid fills so the common
                    // dashboard background remains visible.
                    region.setStyle("-fx-background-color: transparent;");
                    region.setBackground(Background.EMPTY);
                }
            }
        }

        if (node instanceof javafx.scene.Parent) {
            for (Node child :
                    ((javafx.scene.Parent) node).getChildrenUnmodifiable()) {
                applyFeatureTheme(child);
            }
        }
    }

    private void showMessage(
        String title,
        String message
    ) {

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
    
}
