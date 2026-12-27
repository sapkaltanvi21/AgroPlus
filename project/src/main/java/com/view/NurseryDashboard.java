

package com.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import com.view.NurseryManagementPage.Product;
import javafx.stage.FileChooser;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import com.controller.OrderController;
import com.controller.NurseryProductController;
import com.controller.NurseryEnquiryController;
import com.controller.CropGuideController;
import com.model.CropGuideModel;
import com.model.NurseryEnquiryModel;
import com.model.NurseryProductModel;
import com.model.OrderModel;
import com.model.OrderStatsModel;
import com.service.CloudinaryService;
import com.google.cloud.firestore.ListenerRegistration;

//omport javafx insrt farmar

//import java.util.ArrayList;
// import java.util.List;
// import com.view.NurseryDashboard.OrderData;
// import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.scene.paint.Color;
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

    private final NurseryProductController productController =
        new NurseryProductController();
    private final CropGuideController cropGuideController =
        new CropGuideController();
    private final NurseryEnquiryController enquiryController =
        new NurseryEnquiryController();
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
    private File selectedImageFile;
    private InventoryManagement inventoryManagement;
    private ScrollPane scrollPane;
    private final ObservableList<Product> products1 =
    FXCollections.observableArrayList();
    // Newly Added Products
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
    private Label totalProductsValue;
    private Label reportTotalProductsValue;
    private String productCountText = "Loading…";
    private ListenerRegistration productCountRegistration;
    private ListenerRegistration orderStatsRegistration;
    private ListenerRegistration ordersPageRegistration;
    private ListenerRegistration salesPageRegistration;
    private ListenerRegistration marketplaceEnquiryRegistration;
    private boolean orderStatsListenerActive;
    private boolean ordersPageActive;
    private boolean salesPageActive;
    private boolean marketplaceEnquiryActive;
    private boolean marketplaceStatsVisible;
    private Label marketplaceBuyerCountValue;
    private Label marketplaceEnquiryCountValue;
    private Label marketplaceOrdersValue;
    private Label marketplaceSalesValue;
    private Label totalOrdersValue;
    private Label monthlySalesValue;
    private Label pendingRequestsValue;
    private Label totalRevenueValue;
    private Label ordersPageTotalValue;
    private Label ordersPagePendingValue;
    private Label ordersPageConfirmedValue;
    private Label ordersPageDispatchedValue;
    private Label ordersPageCancelledValue;

    private final ObservableList<Product> products =
        FXCollections.observableArrayList();

    private final ObservableList<BuyerLot> buyerLots =
        FXCollections.observableArrayList();

    private final ObservableList<OrderData> orderList =
        FXCollections.observableArrayList();

    // ================= CONSTRUCTOR =================

    public NurseryDashboard() {
        this(null);
    }

    public NurseryDashboard(String nurseryUid) {
        this.nurseryUid = nurseryUid == null ? null : nurseryUid.trim();

        addSampleProducts();
        addSampleBuyerLots();
    }

    // ================= GET SCENE =================

    public Scene getScene() {

        root = new BorderPane();
        KrushiNextTheme.applyDashboardBackground(root);
        root.setMinSize(0, 0);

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
        // Let the single outer ScrollPane calculate the full page height.
        content.setMinHeight(Region.USE_PREF_SIZE);
        content.setMinWidth(0);
        content.setMaxHeight(Double.MAX_VALUE);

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

       inventoryManagement =new InventoryManagement(content, this::showDashboard);
        // IMPORTANT: Only ONE ScrollPane
        // ONE outer ScrollPane is used for every internal dashboard page.
        // Feature pages are placed directly inside content (never wrapped in
        // another ScrollPane), so mouse-wheel scrolling remains predictable.
        scrollPane = new ScrollPane(content);
        scrollPane.setMinHeight(0);
        scrollPane.setMinWidth(0);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        KrushiNextTheme.applyScrollPane(scrollPane);
        scrollPane.setBackground(Background.EMPTY);

        // Header and page content share the area to the right of the sidebar.
        mainArea = new VBox();
        mainArea.setMinSize(0, 0);
        HBox header = createHeader();
        mainArea.getChildren().addAll(header, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        root.setCenter(mainArea);

        // Keep a stable reference to the one shared scroll container.
        dashboardContent = scrollPane;
        content.setMaxWidth(Double.MAX_VALUE);

        // Fixed footer
        //root.setBottom(createFooter());

        // Initial page
        showDashboard();

        // Live clock
        startClock();

        return new Scene(root, 1350, 800);
    }

    private Label createGreenLabel(String text) {
    Label label = new Label(text);
    label.setTextFill(Color.web("#246B45"));
    return label;
    }

    public void show(Stage stage) {
    this.primaryStage = stage;
    stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> stopDashboardListeners());
    Scene scene = getScene(); // Use the actual name of your method
    stage.setScene(scene);
    stage.setTitle("KrushiNext - Nursery Dashboard");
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
        sidebar.setMaxWidth(255);
        sidebar.setFillWidth(true);
        sidebar.setSpacing(2);
        sidebar.setPadding(new Insets(18, 14, 16, 14));

        // Shared Farmer Dashboard sidebar theme (image with gradient fallback).
        KrushiNextTheme.applySidebar(sidebar);

        Label logo = new Label("🌳 KrushiNext");

        logo.setFont(Font.font("Arial", 23));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("Nursery & Buyer");

        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web(lightGreen));

        VBox logoBox = new VBox(7, logo, subtitle);
        logoBox.setPadding(new Insets(8, 10, 24, 10));
        logoBox.setStyle("-fx-border-color: transparent transparent rgba(255,255,255,0.45) transparent; -fx-border-width: 0 0 1 0;");

        sidebar.getChildren().add(logoBox);
        addNavButton(sidebar, " ▦  Dashboard",
            this::showDashboard);

        addNavButton(sidebar, "🌿 My Nursery Profile", () -> {
            MyNurseryProfile profile =
            new MyNurseryProfile(root, dashboardContent);
            profile.showMyNurseryProfile();
        });

        addNavButton(sidebar, "🌱 Product Catalogue",
            this::showCatalogue);

        addNavButton(sidebar, "🌱 Inventory Management",
            () -> inventoryManagement.showInventoryManagement());

        addNavButton(sidebar, "📦 Orders",
                    this::showOrders);

        addNavButton(sidebar, "Buyer Marketplace", this::showBuyerMarketplace);

        addNavButton(sidebar, "Sales & Demand Trends", this::showSalesDemandTrends);

        addNavButton(sidebar, "Transport Management", this::showTransportManagement);

        addNavButton(sidebar, "⭐ Ratings & Reports",
                    this::showRatingAndReportPage);


        Region sidebarSpacer = new Region();
        VBox.setVgrow(sidebarSpacer, Priority.ALWAYS);
        sidebar.getChildren().add(sidebarSpacer);

       // ================= LOGOUT BUTTON =================

        Button logout = new Button("↪  Logout");

        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(8, 10, 8, 14));

        KrushiNextTheme.applyNavButton(logout);

        logout.setOnMouseEntered(e ->
            KrushiNextTheme.applyActiveNavButton(logout)
        );

        logout.setOnMouseExited(e ->
            KrushiNextTheme.applyNavButton(logout)
        );

        logout.setOnAction(e -> showLogoutConfirmation());

        sidebar.getChildren().add(logout);
                return sidebar;
    }
    

    // ================= PRODUCT CATALOGUE =================

    private void showCatalogue() {
        content.getChildren().clear();
        Label heading = sectionHeading("My Nursery Products");
        Label subtitle = new Label("Manage products listed in your nursery catalogue.");
        subtitle.setWrapText(true);

        Button backButton = new Button("← Back to Dashboard");
        backButton.setOnAction(event -> showDashboard());
        Button addProductButton = new Button("+ Add Product");
        addProductButton.setOnAction(event -> showAddProductDialog());
        Button addCropGuideButton = new Button("Manage Crop Guides");
        addCropGuideButton.setOnAction(event -> showCropGuideDialog());
        HBox buttonBar = new HBox(12, backButton, addProductButton, addCropGuideButton);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(22);
        grid.setAlignment(Pos.TOP_CENTER);
        grid.setPadding(new Insets(10));
        content.getChildren().addAll(heading, subtitle, buttonBar, grid);

        javafx.concurrent.Task<List<NurseryProductModel>> loadProductsTask =
                new javafx.concurrent.Task<>() {
                    @Override
                    protected List<NurseryProductModel> call() {
                        return productController.getProductsForNursery(nurseryUid);
                    }
                };
        loadProductsTask.setOnSucceeded(event -> {
            grid.getChildren().clear();
            List<NurseryProductModel> loadedProducts = loadProductsTask.getValue();
            for (NurseryProductModel product : loadedProducts) {
                String season = product.isGuideVerified()
                        ? "Suitable season: " + product.getSuitableSeason()
                        : "Growing guidance: Not yet verified";
                if (product.isGuideVerified() && product.getSowingWindow() != null
                        && !product.getSowingWindow().isBlank()) {
                    season += " | Sowing: " + product.getSowingWindow();
                }
                String temperature = product.isGuideVerified()
                        ? "Temperature: " + product.getTemperatureRange()
                        : "Check a local KVK or agriculture advisory";
                String conditions = product.isGuideVerified()
                        ? product.getGrowingConditions()
                        : "No verified crop guide selected";
                String source = product.isGuideVerified()
                        ? "Guide area: " + product.getGuideDistrict() + " | Source: " + product.getGuideSource()
                        : "Add a reviewed guide to show growing advice";
                VBox card = createCatalogueCard(
                        product.getName(), product.getImageUrl(), season, temperature,
                        String.format("Market Price: \u20B9%.2f / unit", product.getPrice()),
                        "Available quantity: " + product.getQuantity(), conditions + "\n" + source);
                grid.add(card, grid.getChildren().size() % 3, grid.getChildren().size() / 3);
            }
            if (grid.getChildren().isEmpty()) {
                Label empty = new Label("No products added yet. Click + Add Product to add your first product.");
                empty.setWrapText(true);
                empty.setStyle("-fx-text-fill: #626B62;-fx-font-size: 16px;-fx-padding: 24;");
                grid.add(empty, 0, 0, 3, 1);
            }
        });
        loadProductsTask.setOnFailed(event -> showMessage(
                "Catalogue Load Failed",
                "Could not load this nursery's products from Firestore. Please check your Firebase connection."));
        Thread loader = new Thread(loadProductsTask, "nursery-catalogue-loader");
        loader.setDaemon(true);
        loader.start();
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

        javafx.concurrent.Task<List<CropGuideModel>> loadGuidesTask =
                new javafx.concurrent.Task<>() {
                    @Override
                    protected List<CropGuideModel> call() {
                        return cropGuideController.getAll();
                    }
                };
        loadGuidesTask.setOnSucceeded(event -> existingGuideBox.setItems(
                FXCollections.observableArrayList(loadGuidesTask.getValue())));
        loadGuidesTask.setOnFailed(event -> showMessage(
                "Guides Not Loaded", "Could not load saved crop guides."));
        Thread guideLoader = new Thread(loadGuidesTask, "nursery-crop-guides-loader");
        guideLoader.setDaemon(true);
        guideLoader.start();

        dialog.showAndWait().ifPresent(guide -> {
            javafx.concurrent.Task<Void> saveGuideTask = new javafx.concurrent.Task<>() {
                @Override
                protected Void call() {
                    cropGuideController.save(guide);
                    return null;
                }
            };
            saveGuideTask.setOnSucceeded(event -> showMessage(
                    guide.isVerified() ? "Verified Guide Saved" : "Guide Saved for Review",
                    guide.isVerified()
                            ? "This guide can now be selected while adding a product."
                            : "Farmers will not see this guidance until it has been reviewed."));
            saveGuideTask.setOnFailed(event -> showMessage(
                    "Guide Not Saved", "Could not save the crop guide to Firestore."));
            Thread guideSaver = new Thread(saveGuideTask, "nursery-crop-guide-save");
            guideSaver.setDaemon(true);
            guideSaver.start();
        });
    }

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
    stopMarketplaceListeners();
    content.getChildren().clear();

    VBox main = new VBox(20);
    main.setPadding(new Insets(25));
    main.setStyle("-fx-background-color: transparent;");

    Label heading = new Label("\uD83D\uDED2 Buyer Marketplace");
    heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
    heading.setStyle("-fx-text-fill: #004D20;");
    Label subtitle = new Label("Farmer requests for this nursery's products.");
    subtitle.setFont(Font.font("Arial", 14));
    subtitle.setStyle("-fx-text-fill: #666666;");
    Button backButton = new Button("\u2B05 Back to Dashboard");
    backButton.setStyle("-fx-background-color: #004D20;-fx-text-fill: white;-fx-font-weight: bold;-fx-background-radius: 8;-fx-padding: 10 18;");
    backButton.setOnAction(event -> showDashboard());
    VBox titleBox = new VBox(7, heading, subtitle, backButton);

    HBox stats = new HBox(15);
    VBox buyersCard = createMarketplaceCard("\uD83D\uDC65 Total Buyers", "Loading...", "#E8F5E9");
    VBox enquiriesCard = createMarketplaceCard("\uD83D\uDCE9 Active Enquiries", "Loading...", "#FFF3E0");
    VBox ordersCard = createMarketplaceCard("\uD83D\uDCE6 Orders Received", "Loading...", "#E3F2FD");
    VBox salesCard = createMarketplaceCard("\uD83D\uDCB0 Total Sales", "Loading...", "#F3E5F5");
    marketplaceBuyerCountValue = (Label) buyersCard.getChildren().get(1);
    marketplaceEnquiryCountValue = (Label) enquiriesCard.getChildren().get(1);
    marketplaceOrdersValue = (Label) ordersCard.getChildren().get(1);
    marketplaceSalesValue = (Label) salesCard.getChildren().get(1);
    stats.getChildren().addAll(buyersCard, enquiriesCard, ordersCard, salesCard);

    Label categoryTitle = new Label("\uD83C\uDF31 Plant Categories");
    categoryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    ComboBox<String> categoryBox = new ComboBox<>();
    categoryBox.getItems().addAll("All Categories", "Flowering Plants", "Fruit Plants",
            "Indoor Plants", "Medicinal Plants", "Succulents", "Vegetable Plants");
    categoryBox.setValue("All Categories");
    categoryBox.setPrefWidth(250);
    categoryBox.setTooltip(new Tooltip("Category filtering matches the stored product name; no product category field exists yet."));

    Label buyerTitle = new Label("\uD83D\uDC65 Available Buyers");
    buyerTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    TableView<String[]> buyerTable = new TableView<>();
    buyerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    buyerTable.setPrefHeight(260);
    buyerTable.setMinHeight(200);
    String[] buyerColumns = {"Buyer ID", "Buyer Name", "Plant Required", "Quantity", "Buyer Contact", "Request Date"};
    for (int index = 0; index < buyerColumns.length; index++) {
        final int columnIndex = index;
        TableColumn<String[], String> column = new TableColumn<>(buyerColumns[index]);
        column.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[columnIndex]));
        buyerTable.getColumns().add(column);
    }
    ObservableList<String[]> buyerRows = FXCollections.observableArrayList();
    buyerTable.setItems(buyerRows);
    buyerTable.setPlaceholder(new Label("Loading farmer requests..."));

    TextField searchField = new TextField();
    searchField.setPromptText("Search buyer or plant name...");
    searchField.setPrefWidth(350);
    searchField.setStyle("-fx-background-radius: 8;-fx-padding: 12;-fx-border-color: #C8E6C9;-fx-border-radius: 8;");
    Runnable filterBuyers = () -> {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = categoryBox.getValue();
        String categoryTerm = category == null || "All Categories".equals(category)
                ? "" : category.toLowerCase(Locale.ROOT).replace(" plants", "");
        ObservableList<String[]> filtered = FXCollections.observableArrayList();
        for (String[] row : buyerRows) {
            boolean matchesSearch = row[1].toLowerCase(Locale.ROOT).contains(keyword)
                    || row[2].toLowerCase(Locale.ROOT).contains(keyword)
                    || row[4].toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesCategory = categoryTerm.isBlank()
                    || row[2].toLowerCase(Locale.ROOT).contains(categoryTerm);
            if (matchesSearch && matchesCategory) filtered.add(row);
        }
        buyerTable.setItems(filtered);
    };
    searchField.textProperty().addListener((observable, oldValue, newValue) -> filterBuyers.run());
    categoryBox.setOnAction(event -> filterBuyers.run());

    Button viewButton = new Button("View Buyer Details");
    viewButton.setStyle("-fx-background-color: #08752E;-fx-text-fill: white;-fx-background-radius: 7;-fx-padding: 10 18;");
    viewButton.setOnAction(event -> {
        String[] selected = buyerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMarketplaceAlert("Please select a buyer request first.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Buyer Details");
        alert.setHeaderText("Farmer Request");
        alert.setContentText("Buyer UID: " + selected[0]
                + "\nBuyer Name: " + selected[1]
                + "\nBuyer Contact: " + selected[4]
                + "\nProduct: " + selected[2]
                + "\nQuantity: " + selected[3]
                + "\nRequest Date: " + selected[5]
                + "\nEmail: " + selected[6]
                + "\nMessage: " + selected[7]);
        alert.showAndWait();
    });
    HBox searchBox = new HBox(12, searchField, categoryBox, viewButton);
    searchBox.setAlignment(Pos.CENTER_LEFT);

    Label enquiryTitle = new Label("\uD83D\uDCE9 Buyer Enquiry Management");
    enquiryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    TableView<String[]> enquiryTable = new TableView<>();
    enquiryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    enquiryTable.setPrefHeight(220);
    enquiryTable.setMinHeight(180);
    String[] enquiryColumns = {"Enquiry ID", "Buyer Name", "Plant", "Quantity", "Status", "Message"};
    for (int index = 0; index < enquiryColumns.length; index++) {
        final int columnIndex = index;
        TableColumn<String[], String> column = new TableColumn<>(enquiryColumns[index]);
        column.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[columnIndex]));
        enquiryTable.getColumns().add(column);
    }
    ObservableList<String[]> enquiryRows = FXCollections.observableArrayList();
    enquiryTable.setItems(enquiryRows);
    enquiryTable.setPlaceholder(new Label("Loading enquiries..."));

    Button acceptButton = new Button("\u2713 Accept Enquiry");
    acceptButton.setStyle("-fx-background-color: #08752E;-fx-text-fill: white;-fx-font-weight: bold;-fx-background-radius: 7;-fx-padding: 10 18;");
    acceptButton.setOnAction(event -> updateMarketplaceEnquiryStatus(enquiryTable, "Accepted", acceptButton));
    Button rejectButton = new Button("\u2715 Reject Enquiry");
    rejectButton.setStyle("-fx-background-color: #D32F2F;-fx-text-fill: white;-fx-font-weight: bold;-fx-background-radius: 7;-fx-padding: 10 18;");
    rejectButton.setOnAction(event -> updateMarketplaceEnquiryStatus(enquiryTable, "Rejected", rejectButton));
    HBox enquiryButtons = new HBox(12, acceptButton, rejectButton);
    enquiryButtons.setAlignment(Pos.CENTER_LEFT);

    Label activityTitle = new Label("\uD83D\uDCCA Recent Marketplace Activities");
    activityTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    VBox activityBox = new VBox(12);
    activityBox.setPadding(new Insets(18));
    activityBox.setStyle("-fx-background-color: white;-fx-background-radius: 12;-fx-border-color: #D5E8D0;-fx-border-radius: 12;");
    activityBox.getChildren().add(new Label("Loading marketplace activity..."));

    main.getChildren().addAll(titleBox, searchBox, stats, categoryTitle,
            buyerTitle, buyerTable, enquiryTitle, enquiryTable,
            enquiryButtons, activityTitle, activityBox);
    main.setFillWidth(true);
    main.setMinHeight(Region.USE_PREF_SIZE);
    content.getChildren().setAll(main);

    marketplaceStatsVisible = true;
    startOrderStatsListener();
    startMarketplaceEnquiryListener(buyerRows, enquiryRows, buyerTable, enquiryTable,
            activityBox, filterBuyers);
}

private void startMarketplaceEnquiryListener(ObservableList<String[]> buyerRows,
        ObservableList<String[]> enquiryRows, TableView<String[]> buyerTable,
        TableView<String[]> enquiryTable, VBox activityBox, Runnable filterBuyers) {
    marketplaceEnquiryActive = true;
    try {
        marketplaceEnquiryRegistration = enquiryController.listenForNursery(nurseryUid,
                enquiries -> Platform.runLater(() -> {
                    if (!marketplaceEnquiryActive) return;
                    buyerRows.clear();
                    enquiryRows.clear();
                    java.util.Set<String> buyerUids = new java.util.HashSet<>();
                    long active = 0;
                    List<NurseryEnquiryModel> sorted = new ArrayList<>(enquiries);
                    sorted.sort((left, right) -> {
                        if (left.getCreatedAt() == null) return right.getCreatedAt() == null ? 0 : 1;
                        if (right.getCreatedAt() == null) return -1;
                        return right.getCreatedAt().compareTo(left.getCreatedAt());
                    });
                    for (NurseryEnquiryModel enquiry : sorted) {
                        String buyerUid = safeMarketplaceText(enquiry.getBuyerUid());
                        String buyerName = safeMarketplaceText(enquiry.getBuyerName());
                        String productName = safeMarketplaceText(enquiry.getProductName());
                        String quantity = String.valueOf(enquiry.getQuantity());
                        String contact = safeMarketplaceText(enquiry.getBuyerMobile());
                        if (contact.isBlank()) contact = safeMarketplaceText(enquiry.getBuyerEmail());
                        if (contact.isBlank()) contact = "Not provided";
                        String date = formatEnquiryDate(enquiry.getCreatedAt());
                        buyerRows.add(new String[] {buyerUid, buyerName, productName, quantity,
                                contact, date, safeMarketplaceText(enquiry.getBuyerEmail()),
                                safeMarketplaceText(enquiry.getMessage()), enquiry.getDocumentId()});
                        enquiryRows.add(new String[] {enquiry.getDocumentId(), buyerName,
                                productName, quantity, safeMarketplaceText(enquiry.getStatus()),
                                safeMarketplaceText(enquiry.getMessage())});
                        if (!buyerUid.isBlank()) buyerUids.add(buyerUid);
                        if ("Pending".equalsIgnoreCase(enquiry.getStatus())) active++;
                    }
                    marketplaceBuyerCountValue.setText(String.valueOf(buyerUids.size()));
                    marketplaceEnquiryCountValue.setText(String.valueOf(active));
                    filterBuyers.run();
                    buyerTable.setPlaceholder(new Label("No farmer requests yet."));
                    enquiryTable.setPlaceholder(new Label("No enquiries yet."));
                    activityBox.getChildren().clear();
                    if (sorted.isEmpty()) {
                        activityBox.getChildren().add(new Label("No marketplace activity yet."));
                    } else {
                        for (NurseryEnquiryModel enquiry : sorted.stream().limit(5).toList()) {
                            activityBox.getChildren().add(new Label(
                                    safeMarketplaceText(enquiry.getBuyerName()) + " requested "
                                            + safeMarketplaceText(enquiry.getProductName()) + " - "
                                            + safeMarketplaceText(enquiry.getStatus())));
                        }
                    }
                }),
                error -> Platform.runLater(() -> {
                    if (!marketplaceEnquiryActive) return;
                    buyerRows.clear();
                    enquiryRows.clear();
                    filterBuyers.run();
                    buyerTable.setPlaceholder(new Label("Farmer requests could not be loaded from Firestore."));
                    enquiryTable.setPlaceholder(new Label("Enquiries could not be loaded from Firestore."));
                    marketplaceBuyerCountValue.setText("Unavailable");
                    marketplaceEnquiryCountValue.setText("Unavailable");
                    marketplaceBuyerCountValue.setTooltip(new Tooltip(error.getMessage()));
                    marketplaceEnquiryCountValue.setTooltip(new Tooltip(error.getMessage()));
                    activityBox.getChildren().setAll(new Label("Marketplace activity could not be loaded."));
                }));
    } catch (RuntimeException error) {
        marketplaceEnquiryActive = false;
        buyerTable.setPlaceholder(new Label("Farmer requests could not be loaded from Firestore."));
        enquiryTable.setPlaceholder(new Label("Enquiries could not be loaded from Firestore."));
        marketplaceBuyerCountValue.setText("Unavailable");
        marketplaceEnquiryCountValue.setText("Unavailable");
        marketplaceBuyerCountValue.setTooltip(new Tooltip(error.getMessage()));
        marketplaceEnquiryCountValue.setTooltip(new Tooltip(error.getMessage()));
        activityBox.getChildren().setAll(new Label("Marketplace activity could not be loaded."));
    }
}

private void updateMarketplaceEnquiryStatus(TableView<String[]> enquiryTable,
        String status, Button actionButton) {
    String[] selected = enquiryTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showMarketplaceAlert("Please select an enquiry first.");
        return;
    }
    actionButton.setDisable(true);
    javafx.concurrent.Task<Void> updateTask = new javafx.concurrent.Task<>() {
        @Override
        protected Void call() {
            enquiryController.updateStatus(nurseryUid, selected[0], status);
            return null;
        }
    };
    updateTask.setOnSucceeded(event -> {
        actionButton.setDisable(false);
        showMarketplaceAlert("Enquiry " + status.toLowerCase(Locale.ROOT) + " successfully.");
    });
    updateTask.setOnFailed(event -> {
        actionButton.setDisable(false);
        Throwable error = updateTask.getException();
        showMarketplaceAlert(error == null || error.getMessage() == null
                ? "Could not update enquiry status in Firestore." : error.getMessage());
    });
    Thread worker = new Thread(updateTask, "nursery-enquiry-status-update");
    worker.setDaemon(true);
    worker.start();
}

private String formatEnquiryDate(com.google.cloud.Timestamp timestamp) {
    if (timestamp == null) return "Pending timestamp";
    return DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH)
            .withZone(java.time.ZoneId.systemDefault()).format(timestamp.toDate().toInstant());
}

private String safeMarketplaceText(String value) {
    return value == null ? "" : value.trim();
}

private void stopMarketplaceListeners() {
    marketplaceEnquiryActive = false;
    marketplaceStatsVisible = false;
    if (marketplaceEnquiryRegistration != null) {
        marketplaceEnquiryRegistration.remove();
        marketplaceEnquiryRegistration = null;
    }
}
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

    // The outer dashboard ScrollPane provides scrolling for this page.
    page.setFillWidth(true);
    page.setMinHeight(Region.USE_PREF_SIZE);
    content.getChildren().setAll(page);
}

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

    content.getChildren().clear();

    content.setPadding(new Insets(25));
    content.setSpacing(20);

    // PAGE HEADING

    Label heading = new Label("📈 Sales & Demand Trends");

    heading.setFont(Font.font("Arial", FontWeight.BOLD, 27));
    heading.setStyle("-fx-text-fill: #004D20;");

    Label subtitle = new Label(
            "Monitor nursery sales, popular plants and customer demand"
    );

    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #666666;"
    );

    // BACK BUTTON

    Button backButton = new Button("⬅ Back to Dashboard");

    backButton.setStyle(
            "-fx-background-color: #08752E;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 9 18;"
    );

    backButton.setOnAction(e -> showDashboard());

    VBox topBar = new VBox(20, heading, subtitle, backButton);
    topBar.setAlignment(Pos.CENTER_LEFT);

    // SALES CARDS

    HBox salesCards = new HBox(15);

    VBox totalSalesCard = createSalesOverviewCard("💰 Total Sales", "Loading...", "Completed and paid orders");
    VBox plantsSoldCard = createSalesOverviewCard("🪴 Plants Sold", "Loading...", "Completed and paid orders");
    VBox monthlyGrowthCard = createSalesOverviewCard("📈 Monthly Growth", "Loading...", "Compared to Last Month");
    VBox totalOrdersCard = createSalesOverviewCard("📦 Total Orders", "Loading...", "Orders Received");
    salesCards.getChildren().addAll(totalSalesCard, plantsSoldCard, monthlyGrowthCard, totalOrdersCard);

    // CHARTS

    LineChart<String, Number> salesChart =
            createSalesMonthlyChart();

    BarChart<String, Number> plantChart =
            createSalesPlantChart();

    PieChart demandChart =
            createSalesDemandPieChart();

    VBox salesChartBox = createSalesChartContainer(
            "📊 Monthly Sales Trends",
            salesChart
    );

    VBox plantChartBox = createSalesChartContainer(
            "🌺 Top-Selling Plants",
            plantChart
    );

    VBox demandChartBox = createSalesChartContainer(
            "📈 Plant Demand Analysis",
            demandChart
    );

    HBox chartsRow = new HBox(15);

    HBox.setHgrow(
            salesChartBox,
            javafx.scene.layout.Priority.ALWAYS
    );

    HBox.setHgrow(
            plantChartBox,
            javafx.scene.layout.Priority.ALWAYS
    );

    salesChartBox.setPrefWidth(500);
    plantChartBox.setPrefWidth(400);

    chartsRow.getChildren().addAll(
            salesChartBox,
            plantChartBox
    );

    // ADD EVERYTHING TO CONTENT

    content.getChildren().addAll(
            topBar,
            salesCards,
            chartsRow,
            demandChartBox
    );
    startSalesTrendListener(totalSalesCard, plantsSoldCard, monthlyGrowthCard,
            totalOrdersCard, salesChart, plantChart, demandChart);

}

private void startSalesTrendListener(VBox totalSalesCard, VBox plantsSoldCard,
        VBox monthlyGrowthCard, VBox totalOrdersCard,
        LineChart<String, Number> salesChart, BarChart<String, Number> plantChart,
        PieChart demandChart) {
    salesPageActive = true;
    try {
        salesPageRegistration = orderController.listenToNurseryOrders(nurseryUid,
                orders -> Platform.runLater(() -> {
                    if (!salesPageActive || !content.getChildren().contains(totalSalesCard)) return;
                    updateSalesTrendView(orders, totalSalesCard, plantsSoldCard,
                            monthlyGrowthCard, totalOrdersCard, salesChart, plantChart, demandChart);
                }),
                error -> Platform.runLater(() -> {
                    if (!salesPageActive || !content.getChildren().contains(totalSalesCard)) return;
                    for (VBox card : List.of(totalSalesCard, plantsSoldCard, monthlyGrowthCard, totalOrdersCard)) {
                        Label value = (Label) card.getChildren().get(1);
                        value.setText("Unavailable");
                        value.setTooltip(new Tooltip("Could not load owner-scoped order data: " + error.getMessage()));
                    }
                    salesChart.getData().clear();
                    plantChart.getData().clear();
                    demandChart.getData().clear();
                }));
    } catch (RuntimeException error) {
        salesPageActive = false;
        for (VBox card : List.of(totalSalesCard, plantsSoldCard, monthlyGrowthCard, totalOrdersCard)) {
            Label value = (Label) card.getChildren().get(1);
            value.setText("Unavailable");
            value.setTooltip(new Tooltip("Could not load owner-scoped order data: " + error.getMessage()));
        }
        salesChart.getData().clear();
        plantChart.getData().clear();
        demandChart.getData().clear();
    }
}

private void updateSalesTrendView(List<OrderModel> orders, VBox totalSalesCard,
        VBox plantsSoldCard, VBox monthlyGrowthCard, VBox totalOrdersCard,
        LineChart<String, Number> salesChart, BarChart<String, Number> plantChart,
        PieChart demandChart) {
    Map<YearMonth, BigDecimal> salesByMonth = new HashMap<>();
    Map<String, Integer> soldByPlant = new HashMap<>();
    Map<String, Integer> demandByPlant = new HashMap<>();
    BigDecimal totalSales = BigDecimal.ZERO;
    int plantsSold = 0;

    for (OrderModel order : orders) {
        int quantity = Math.max(0, order.getQuantity());
        String plant = order.getCropName() == null || order.getCropName().isBlank()
                ? "Unknown plant" : order.getCropName().trim();
        if (quantity > 0) demandByPlant.merge(plant, quantity, Integer::sum);

        if (!isCompletedAndPaidOrder(order) || quantity == 0
                || !Double.isFinite(order.getCropPrice()) || order.getCropPrice() < 0) continue;
        BigDecimal amount = BigDecimal.valueOf(order.getCropPrice()).multiply(BigDecimal.valueOf(quantity));
        totalSales = totalSales.add(amount);
        plantsSold += quantity;
        soldByPlant.merge(plant, quantity, Integer::sum);
        if (order.getCreatedAt() != null) {
            YearMonth month = YearMonth.from(order.getCreatedAt().toDate().toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate());
            salesByMonth.merge(month, amount, BigDecimal::add);
        }
    }

    setSalesCardValue(totalSalesCard, formatRupees(totalSales));
    setSalesCardValue(plantsSoldCard, String.valueOf(plantsSold));
    setSalesCardValue(totalOrdersCard, String.valueOf(orders.size()));

    YearMonth currentMonth = YearMonth.now();
    BigDecimal thisMonth = salesByMonth.getOrDefault(currentMonth, BigDecimal.ZERO);
    BigDecimal previousMonth = salesByMonth.getOrDefault(currentMonth.minusMonths(1), BigDecimal.ZERO);
    String growth;
    if (previousMonth.signum() == 0) {
        growth = thisMonth.signum() == 0 ? "0%" : "New sales";
    } else {
        double percent = thisMonth.subtract(previousMonth).multiply(BigDecimal.valueOf(100))
                .divide(previousMonth, 0, java.math.RoundingMode.HALF_UP).doubleValue();
        growth = String.format(Locale.US, "%+.0f%%", percent);
    }
    setSalesCardValue(monthlyGrowthCard, growth);

    XYChart.Series<String, Number> monthlySeries = salesChart.getData().isEmpty()
            ? new XYChart.Series<>() : salesChart.getData().get(0);
    monthlySeries.getData().clear();
    DateTimeFormatter monthLabel = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    for (int offset = 5; offset >= 0; offset--) {
        YearMonth month = currentMonth.minusMonths(offset);
        monthlySeries.getData().add(new XYChart.Data<>(monthLabel.format(month.atDay(1)),
                salesByMonth.getOrDefault(month, BigDecimal.ZERO).doubleValue()));
    }
    if (salesChart.getData().isEmpty()) salesChart.getData().add(monthlySeries);

    XYChart.Series<String, Number> plantsSeries = plantChart.getData().isEmpty()
            ? new XYChart.Series<>() : plantChart.getData().get(0);
    plantsSeries.getData().clear();
    soldByPlant.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
            .thenComparing(Map.Entry.comparingByKey())).limit(5)
            .forEach(entry -> plantsSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));
    if (plantChart.getData().isEmpty()) plantChart.getData().add(plantsSeries);

    List<Map.Entry<String, Integer>> topDemand = new ArrayList<>(demandByPlant.entrySet());
    topDemand.sort(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
    ObservableList<PieChart.Data> demandSlices = FXCollections.observableArrayList();
    int otherDemand = 0;
    for (int index = 0; index < topDemand.size(); index++) {
        Map.Entry<String, Integer> entry = topDemand.get(index);
        if (index < 5) demandSlices.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        else otherDemand += entry.getValue();
    }
    if (otherDemand > 0) demandSlices.add(new PieChart.Data("Other plants", otherDemand));
    demandChart.setData(demandSlices);
}

private boolean isCompletedAndPaidOrder(OrderModel order) {
    String status = order.getOrderStatus() == null ? "" : order.getOrderStatus().trim();
    String payment = order.getPaymentStatus() == null ? "" : order.getPaymentStatus().trim();
    return ("completed".equalsIgnoreCase(status) || "delivered".equalsIgnoreCase(status))
            && "paid".equalsIgnoreCase(payment);
}

private void setSalesCardValue(VBox card, String value) {
    Label label = (Label) card.getChildren().get(1);
    label.setText(value);
    label.setTooltip(null);
}

private void stopSalesTrendListener() {
    salesPageActive = false;
    if (salesPageRegistration != null) {
        salesPageRegistration.remove();
        salesPageRegistration = null;
    }
}

private VBox createSalesOverviewCard(
        String title,
        String value,
        String description) {

    VBox card = new VBox(10);

    card.setPadding(new Insets(20));

    card.setPrefHeight(125);
    card.setMinWidth(150);

    card.setAlignment(Pos.CENTER_LEFT);

    card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: #D5E8D0;" +
            "-fx-border-radius: 15;"
    );

    Label titleLabel = new Label(title);

    titleLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 14)
    );

    titleLabel.setStyle("-fx-text-fill: #555555;");

    Label valueLabel = new Label(value);

    valueLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
    );

    valueLabel.setStyle("-fx-text-fill: #08752E;");

    Label descLabel = new Label(description);

    descLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #777777;"
    );

    card.getChildren().addAll(
            titleLabel,
            valueLabel,
            descLabel
    );

    HBox.setHgrow(
            card,
            javafx.scene.layout.Priority.ALWAYS
    );

    return card;
}

private LineChart<String, Number> createSalesMonthlyChart() {

    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    xAxis.setLabel("Month");
    yAxis.setLabel("Sales (₹)");

    LineChart<String, Number> chart =
            new LineChart<>(xAxis, yAxis);

    XYChart.Series<String, Number> series =
            new XYChart.Series<>();

    series.setName("Monthly Sales");

    chart.getData().add(series);

    chart.setLegendVisible(false);
    chart.setAnimated(false);
    chart.setPrefHeight(300);

    return chart;
}

private BarChart<String, Number> createSalesPlantChart() {

    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    xAxis.setLabel("Plant Name");
    yAxis.setLabel("Quantity Sold");

    BarChart<String, Number> chart =
            new BarChart<>(xAxis, yAxis);

    XYChart.Series<String, Number> series =
            new XYChart.Series<>();

    series.setName("Plants Sold");

    chart.getData().add(series);

    chart.setLegendVisible(false);
    chart.setAnimated(false);
    chart.setPrefHeight(300);

    return chart;
}

private PieChart createSalesDemandPieChart() {

    ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

    PieChart chart = new PieChart(data);

    chart.setTitle("Plant Demand Distribution");

    chart.setLabelsVisible(true);
    chart.setLegendVisible(true);

    chart.setPrefHeight(300);

    return chart;
}

private VBox createSalesChartContainer(
        String title,
        javafx.scene.Node component) {

    VBox box = new VBox(15);

    box.setPadding(new Insets(18));

    box.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: #D5E8D0;" +
            "-fx-border-radius: 15;"
    );

    Label heading = new Label(title);

    heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 17)
    );

    heading.setStyle("-fx-text-fill: #004D20;");

    box.getChildren().addAll(
            heading,
            component
    );

    return box;
}

    // ================================================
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
private final ObservableList<String[]> deliveryBoyTasks =
        DeliveryData.deliveryBoyTasks;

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
    statistics.setStyle("-fx-text-fill: #246B45;");

    for (int i = 0; i < 3; i++) {

        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(33.33);

        statistics.getColumnConstraints().add(column);
    }


    addTransportStat(
        statistics,
        "📦 Total Deliveries",
        String.valueOf(deliveries.size()),
        0
    );

    addTransportStat(
        statistics,
        "🟡 Pending Deliveries",
        String.valueOf(countDeliveryStatus("Pending")),
        1
    );

    addTransportStat(
        statistics,
        "✅ Completed Deliveries",
        String.valueOf(countDeliveryStatus("Delivered")),
        2
    );

    content.getChildren().add(statistics);


    // =================================
    // VEHICLE MANAGEMENT
    // =================================

    VBox vehicleCard = new VBox(15);

    vehicleCard.setPadding(new Insets(20));
    vehicleCard.setStyle(cardStyle());
        applyCardHover(vehicleCard);

    Label vehicleHeading =
        sectionHeading("🚚 Vehicle Management");

    Label vehicleInfo = new Label(
        "Manage nursery transportation vehicles."
    );

    vehicleInfo.setStyle(
        "-fx-font-size: 14px;" + "-fx-text-fill: #246B45;"
    );

    TableView<String[]> vehicleTable =
        new TableView<>();

    vehicleTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    String[] vehicleColumns = {
        "Vehicle ID",
        "Vehicle Number",
        "Vehicle Type",
        "Driver",
        "Availability"
    };

    for (int i = 0; i < vehicleColumns.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(vehicleColumns[i]);

        column.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()[index]
            )
        );

        vehicleTable.getColumns().add(column);
    }

    ObservableList<String[]> vehicles =
        FXCollections.observableArrayList();

    vehicles.add(new String[]{
        "V001", "MH12AB1234", "Truck", "Rahul", "Available"
    });

    vehicles.add(new String[]{
        "V002", "MH14CD5678", "Tempo", "Amit", "Busy"
    });

    vehicles.add(new String[]{
        "V003", "MH12EF9012", "Pickup", "Suresh", "Available"
    });

    vehicleTable.setItems(vehicles);

    Button addVehicle = new Button("+ Add Vehicle");

    addVehicle.setStyle(buttonStyle());

    addVehicle.setOnAction(e -> {

        TextInputDialog dialog =
            new TextInputDialog();

        dialog.setTitle("Add Vehicle");
        dialog.setHeaderText("Enter Vehicle Number");

        dialog.showAndWait().ifPresent(number -> {

            if (!number.trim().isEmpty()) {

                vehicles.add(new String[]{
                    "V00" + (vehicles.size() + 1),
                    number,
                    "Pickup",
                    "Not Assigned",
                    "Available"
                });
            }
        });
    });

    vehicleCard.getChildren().addAll(
        vehicleHeading,
        vehicleInfo,
        vehicleTable,
        addVehicle
    );

    content.getChildren().add(vehicleCard);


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

    ObservableList<String[]> drivers =
        FXCollections.observableArrayList();

    drivers.add(new String[]{
        "D001", "Rahul", "9876543210",
        "MH12AB1234", "Available"
    });

    drivers.add(new String[]{
        "D002", "Amit", "9876543211",
        "MH14CD5678", "Busy"
    });

    driverTable.setItems(drivers);

    Button addDriver = new Button("+ Add Driver");

    addDriver.setStyle(buttonStyle());

    addDriver.setOnAction(e -> {

        TextInputDialog dialog =
            new TextInputDialog();

        dialog.setTitle("Add Driver");
        dialog.setHeaderText("Enter Driver Name");

        dialog.showAndWait().ifPresent(name -> {

            if (!name.trim().isEmpty()) {

                drivers.add(new String[]{
                    "D00" + (drivers.size() + 1),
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
    content.getChildren().add(createDeliveryBoySection(drivers));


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
                        status.getValue()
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


    // =================================
    // TRANSPORTATION EXPENSES
    // =================================

    VBox expenseCard = new VBox(15);

    expenseCard.setPadding(new Insets(20));
    expenseCard.setStyle(cardStyle());
        applyCardHover(expenseCard);

    Label expenseHeading =
        sectionHeading("💰 Transportation Expenses");

    TextField fuel = new TextField();
    fuel.setPromptText("Enter Fuel Expenses");

    TextField driverCharges = new TextField();
    driverCharges.setPromptText("Enter Driver Charges");

    TextField otherExpenses = new TextField();
    otherExpenses.setPromptText("Enter Other Expenses");

    Label totalCost = new Label("Total Cost: ₹0.00");

    totalCost.setFont(
        Font.font("Arial", 20)
    );

    totalCost.setTextFill(Color.web(natureGreen));

    Button calculate = new Button("Calculate Total Cost");

    calculate.setStyle(buttonStyle());

    calculate.setOnAction(e -> {

        try {

            double fuelCost =
                Double.parseDouble(fuel.getText());

            double driverCost =
                Double.parseDouble(driverCharges.getText());

            double otherCost =
                Double.parseDouble(otherExpenses.getText());

            if (fuelCost < 0 || driverCost < 0 || otherCost < 0) {
                throw new NumberFormatException();
            }

            double total =
                fuelCost + driverCost + otherCost;

            totalCost.setText(
                String.format("Total Cost: ₹%.2f", total)
            );

        } catch (NumberFormatException ex) {

            showMessage(
                "Invalid Input",
                "Please enter valid non-negative expense amounts."
            );
        }
    });

   expenseCard.getChildren().addAll(
        expenseHeading,
        createGreenLabel("Fuel Expenses"),
        fuel,
        createGreenLabel("Driver Charges"),
        driverCharges,
        createGreenLabel("Other Expenses"),
        otherExpenses,
        calculate,
        totalCost
);
    content.getChildren().add(expenseCard);

}

// ================================================
// DELIVERY BOY ASSIGNMENT AND TRACKING
// ================================================

private VBox createDeliveryBoySection(
        ObservableList<String[]> drivers) {

    VBox card = new VBox(15);

    card.setPadding(new Insets(20));
    card.setStyle(cardStyle());
    applyCardHover(card);

    Label heading = sectionHeading("🚚 Delivery Boy Management");

    Label info = new Label(
        "Assign orders to delivery boys and track delivery progress."
    );

    info.setStyle("-fx-text-fill: #246B45; -fx-font-size: 14px;");

    TableView<String[]> table = new TableView<>();

    // Load confirmed and dispatched orders

for (OrderData order : orderList) {

    if (order.getStatus().equals("Confirmed") ||
        order.getStatus().equals("Dispatched")) {

        boolean alreadyExists = false;

        for (String[] task : deliveryBoyTasks) {

            if (task[0].equals(order.getOrderId())) {
                alreadyExists = true;
                break;
            }
        }

        if (!alreadyExists) {

            deliveryBoyTasks.add(new String[]{

                order.getOrderId(),
                order.getCustomer(),
                order.getPlant(),
                order.getQuantity(),
                "Not Assigned",
                "Pending",
                "Not Updated",
                "Pending",
                "150",
                "Pending"

            });
        }
    }
}

    table.setItems(deliveryBoyTasks);
    table.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    String[] columns = {
        "Order ID",
        "Customer",
        "Product",
        "Quantity",
        "Delivery Boy",
        "Delivery Status",
        "Location",
        "Customer Payment",
        "Driver Payout",
        "Payout Status"
    };

    for (int i = 0; i < columns.length; i++) {

        final int index = i;

        TableColumn<String[], String> column =
            new TableColumn<>(columns[i]);

        column.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[index])
        );

        table.getColumns().add(column);
    }

    // ASSIGN DELIVERY BOY

    Button assignButton = new Button("Assign Delivery Boy");
    assignButton.setStyle(buttonStyle());

    assignButton.setOnAction(e -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Delivery", "Please select an order.");
            return;
        }

        ObservableList<String> availableDrivers =
            FXCollections.observableArrayList();

        for (String[] driver : drivers) {

            if (driver[4].equals("Available")) {
                availableDrivers.add(driver[1]);
            }
        }

        if (availableDrivers.isEmpty()) {
            showMessage("Delivery", "No available delivery boy.");
            return;
        }

        ChoiceDialog<String> dialog =
            new ChoiceDialog<>(
                availableDrivers.get(0),
                availableDrivers
            );

        dialog.setTitle("Assign Delivery Boy");
        dialog.setHeaderText("Select Delivery Boy");

        dialog.showAndWait().ifPresent(name -> {

            selected[4] = name;
            selected[5] = "Assigned";
            // Store assigned order in common DeliveryData
            DeliveryData.deliveryBoyTasks.removeIf(
                task -> task[0].equals(selected[0])
            );

            DeliveryData.deliveryBoyTasks.add(selected.clone());

            for (String[] driver : drivers) {

                if (driver[1].equals(name)) {
                    driver[4] = "Busy";
                }
            }

            table.refresh();
            showMessage("Success", "Delivery Boy Assigned Successfully!");
        });
    });

    // UPDATE DELIVERY STATUS

    Button statusButton = new Button("Update Delivery Status");
    statusButton.setStyle(buttonStyle());

    statusButton.setOnAction(e -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Delivery", "Please select an order.");
            return;
        }

        if (selected[4].equals("Not Assigned")) {
            showMessage("Delivery", "First assign a delivery boy.");
            return;
        }

        ObservableList<String> statuses =
            FXCollections.observableArrayList(
                "Assigned",
                "Picked Up",
                "Out for Delivery",
                "Delivered",
                "Cancelled"
            );

        ChoiceDialog<String> dialog =
            new ChoiceDialog<>(selected[5], statuses);

        dialog.setTitle("Update Status");
        dialog.setHeaderText("Select Delivery Status");

        dialog.showAndWait().ifPresent(status -> {

            selected[5] = status;

            if (status.equals("Delivered") ||
                status.equals("Cancelled")) {

                for (String[] driver : drivers) {

                    if (driver[1].equals(selected[4])) {
                        driver[4] = "Available";
                    }
                }
            }

            table.refresh();
        });
    });

    // UPDATE LOCATION

    Button locationButton = new Button("Update Location");
    locationButton.setStyle(buttonStyle());

    locationButton.setOnAction(e -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Location", "Please select an order.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Update Location");
        dialog.setHeaderText("Enter Current Delivery Location");

        dialog.showAndWait().ifPresent(location -> {

            if (!location.trim().isEmpty()) {
                selected[6] = location;
                table.refresh();
            }
        });
    });

    // CUSTOMER PAYMENT

    Button paymentButton = new Button("Customer Payment");
    paymentButton.setStyle(buttonStyle());

    paymentButton.setOnAction(e -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Payment", "Please select an order.");
            return;
        }

        selected[7] = "Paid";

        table.refresh();

        showMessage("Payment", "Customer Payment Updated!");
    });

    // DRIVER PAYOUT

    Button payoutButton = new Button("Driver Payout");
    payoutButton.setStyle(buttonStyle());

    payoutButton.setOnAction(e -> {

        String[] selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Payout", "Please select an order.");
            return;
        }

        if (!selected[5].equals("Delivered")) {

            showMessage(
                "Payout",
                "Driver payout is available after delivery."
            );

            return;
        }

        selected[9] = "Paid";

        table.refresh();

        showMessage("Payout", "Driver Payout Updated Successfully!");
    });

    HBox buttons = new HBox(
        10,
        assignButton,
        statusButton,
        locationButton,
        paymentButton,
        payoutButton
    );

    card.getChildren().addAll(
        heading,
        info,
        table,
        buttons
    );

    return card;
}

// TRANSPORT STATISTICS CARD
// ================================================

private void addTransportStat(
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

    TransportDelivery(
        String id,
        String customer,
        String plant,
        String quantity,
        String driver,
        String date,
        String status
    ) {

        this.id = new SimpleStringProperty(id);
        this.customer = new SimpleStringProperty(customer);
        this.plant = new SimpleStringProperty(plant);
        this.quantity = new SimpleStringProperty(quantity);
        this.driver = new SimpleStringProperty(driver);
        this.date = new SimpleStringProperty(date);
        this.status = new SimpleStringProperty(status);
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
}

    // ==========================================
// CUSTOMER RATINGS & NURSERY REPORTS
// ==========================================

private void showRatingAndReportPage() {

    content.getChildren().clear();

    // PAGE HEADING
    addPageHeading(
        "⭐ Customer Ratings & Nursery Reports",
        "Monitor customer feedback, nursery performance and business growth."
    );

    // BACK TO DASHBOARD BUTTON
    Button backButton = new Button("← Back to Dashboard");

    backButton.setStyle(
        "-fx-background-color: " + natureGreen + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 18;" +
        "-fx-background-radius: 8;" +
        "-fx-cursor: hand;"
    );

    backButton.setOnAction(e -> showDashboard());

    content.getChildren().add(backButton);


    // ======================================
    // CUSTOMER RATINGS SECTION
    // ======================================

    Label ratingHeading =
        sectionHeading("⭐ Customer Ratings");

    GridPane ratingGrid = new GridPane();

    ratingGrid.setHgap(15);
    ratingGrid.setVgap(15);

    // Rating Card 1
    VBox averageCard = new VBox(10);

    averageCard.setPadding(new Insets(20));
    averageCard.setStyle(cardStyle());
        applyCardHover(averageCard);

    Label averageTitle = new Label("Average Rating");

    Label averageValue = new Label("⭐ 4.5 / 5");

    averageValue.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + natureGreen + ";"
    );

    averageCard.getChildren().addAll(
        averageTitle,
        averageValue
    );


    // Rating Card 2
    VBox totalReviewsCard = new VBox(10);

    totalReviewsCard.setPadding(new Insets(20));
    totalReviewsCard.setStyle(cardStyle());
        applyCardHover(totalReviewsCard);

    Label reviewsTitle = new Label("Total Reviews");

    Label reviewsValue = new Label("120");

    reviewsValue.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + natureGreen + ";"
    );

    totalReviewsCard.getChildren().addAll(
        reviewsTitle,
        reviewsValue
    );


    // Rating Card 3
    VBox positiveCard = new VBox(10);

    positiveCard.setPadding(new Insets(20));
    positiveCard.setStyle(cardStyle());
        applyCardHover(positiveCard);

    Label positiveTitle = new Label("Positive Reviews");

    Label positiveValue = new Label("95%");

    positiveValue.setStyle(
        "-fx-font-size: 27px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + natureGreen + ";"
    );

    positiveCard.getChildren().addAll(
        positiveTitle,
        positiveValue
    );
    averageTitle.setTextFill(Color.web("#246B45"));
    reviewsTitle.setTextFill(Color.web("#246B45"));
    positiveTitle.setTextFill(Color.web("#246B45"));


    ratingGrid.add(averageCard, 0, 0);
    ratingGrid.add(totalReviewsCard, 1, 0);
    ratingGrid.add(positiveCard, 2, 0);


    // ======================================
    // CUSTOMER FEEDBACK TABLE
    // ======================================

    Label feedbackHeading =
        sectionHeading("Customer Feedback");

    TableView<String[]> feedbackTable =
        new TableView<>();

    TableColumn<String[], String> customerColumn =
        new TableColumn<>("Customer Name");

    customerColumn.setCellValueFactory(data ->
        new SimpleStringProperty(data.getValue()[0])
    );

    TableColumn<String[], String> ratingColumn =
        new TableColumn<>("Rating");

    ratingColumn.setCellValueFactory(data ->
        new SimpleStringProperty(data.getValue()[1])
    );

    TableColumn<String[], String> feedbackColumn =
        new TableColumn<>("Feedback");

    feedbackColumn.setCellValueFactory(data ->
        new SimpleStringProperty(data.getValue()[2])
    );

    feedbackTable.getColumns().addAll(
                customerColumn,
        ratingColumn,
        feedbackColumn
    );

    feedbackTable.getItems().addAll(

        new String[]{
            "Rajesh Patil",
            "⭐⭐⭐⭐⭐",
            "Excellent plant quality!"
        },

        new String[]{
            "Sunita Shinde",
            "⭐⭐⭐⭐",
            "Good service and delivery."
        },

        new String[]{
            "Amit Deshmukh",
            "⭐⭐⭐⭐⭐",
            "Healthy plants and reasonable prices."
        },

        new String[]{
            "Priya More",
            "⭐⭐⭐",
            "Delivery could be improved."
        }
    );

    feedbackTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY
    );

    feedbackTable.setPrefHeight(230);


    // ======================================
    // ADD EVERYTHING TO CONTENT
    // ======================================

    content.getChildren().addAll(

        ratingHeading,
        ratingGrid,

        feedbackHeading,
        feedbackTable


    );
}
private VBox createReportCard(
    String title,
    String value,
    String description
) {

    VBox card = new VBox(10);

    card.setPadding(new Insets(20));

    card.setMinWidth(0);
    card.setMaxWidth(Double.MAX_VALUE);

    card.setStyle(cardStyle());
        applyCardHover(card);

    Label titleLabel = new Label(title);

    titleLabel.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-text-fill: " + muted + ";"
    );

    Label valueLabel = new Label(value);

    valueLabel.setStyle(
        "-fx-font-size: 25px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + natureGreen + ";"
    );

    Label descriptionLabel = new Label(description);

    descriptionLabel.setStyle(
        "-fx-font-size: 12px;" +
        "-fx-text-fill: " + muted + ";"
    );

    card.getChildren().addAll(
        titleLabel,
        valueLabel,
        descriptionLabel
    );

    return card;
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
        settingsLabel("Admin Name"),
        adminName,
        settingsLabel("Email Address"),
        email,
        settingsLabel("Mobile Number"),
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
        settingsLabel("Nursery Name"),
        nurseryName,
        settingsLabel("Nursery Address"),
        address,
        settingsLabel("Contact Number"),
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
        settingsLabel("Current Password"),
        currentPassword,
        settingsLabel("New Password"),
        newPassword,
        settingsLabel("Confirm Password"),
        confirmPassword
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
    // Dark Green Notification Text

        customerNotification.setTextFill(Color.web("#06452F"));
        orderNotification.setTextFill(Color.web("#06452F"));
        stockNotification.setTextFill(Color.web("#06452F"));
        paymentNotification.setTextFill(Color.web("#06452F"));
        plantNotification.setTextFill(Color.web("#06452F"));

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
            settingsLabel("Dashboard Theme"),
            theme,
            settingsLabel("Language"),
            language,
            settingsLabel("Font Size"),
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
            settingsLabel("Application Name: AgroPlus"),
            settingsLabel("Version: 1.0"),
            settingsLabel("Nursery Management System"),
            settingsLabel("Greenery Today... Prosperity Tomorrow!")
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

    Button button = new Button(name);
    button.setMaxWidth(Double.MAX_VALUE);
    button.setMinHeight(42);
    button.setAlignment(Pos.CENTER_LEFT);
    button.setPadding(new Insets(10, 13, 10, 13));
    button.setFocusTraversable(false);
    KrushiNextTheme.applyNavButton(button);

    button.setOnMouseEntered(e ->
        KrushiNextTheme.applyActiveNavButton(button)
    );
    button.setOnMouseExited(e ->
        KrushiNextTheme.applyNavButton(button)
    );

    // Keep the center layout stable. Reattach it only if an external page
    // temporarily replaced the dashboard center.
    button.setOnAction(e -> {
        stopSalesTrendListener();
        stopMarketplaceListeners();
        if (mainArea != null && root.getCenter() != mainArea) {
            root.setCenter(mainArea);
        }
        if (mainArea != null && !mainArea.getChildren().contains(scrollPane)) {
            mainArea.getChildren().setAll(createHeader(), scrollPane);
        }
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

        Label heading = new Label("🌿  Welcome to KrushiNext Nursery");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 20));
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

        heading.setFont(Font.font("Arial", 25));
        KrushiNextTheme.applyHeading(heading);
        heading.setWrapText(true);

        Label sub = new Label(description);

        sub.setFont(Font.font("Arial", 13));
        KrushiNextTheme.applyMutedText(sub);
        sub.setWrapText(true);

        content.getChildren().addAll(heading, sub);
    }

    // ================= DASHBOARD =================

    private void showDashboard() {

        stopSalesTrendListener();
        stopMarketplaceListeners();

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

        totalProductsValue = addStatCard(stats, "Available Product",
            productCountText, 0, 0);
        startProductCountListener();

        addStatCard(stats, "Total Product",
            "5000", 1, 0);

        totalOrdersValue = addStatCard(stats, "Total Orders", "Loading…", 2, 0);

        monthlySalesValue = addStatCard(stats, "Monthly Sales",
            "Loading…", 0, 1);

        pendingRequestsValue = addStatCard(stats, "Pending Requests", "Loading…", 1, 1);

        totalRevenueValue = addStatCard(stats, "Total Revenue",
            "Loading…", 2, 1);

        startOrderStatsListener();
        content.getChildren().add(stats);

        HBox ratingCards = new HBox(18);
        ratingCards.getChildren().addAll(
            dashboardRatingCard("Average Rating", "☆  4.5 / 5", 200),
            dashboardRatingCard("Total Reviews", "120", 155),
            dashboardRatingCard("Positive Reviews", "95%", 175)
        );
        Label productHeading =
            sectionHeading("Featured Products");

        FlowPane productCards = new FlowPane(16, 16);

        productCards.setPrefWrapLength(900);
        

        for (int i = 0; i < Math.min(3, products1.size()); i++) {

            productCards.getChildren().add(
                productCard(products1.get(i))
            );
        }

        content.getChildren().addAll(
            productHeading,
            productCards
        );

        content.getChildren().add(ratingCards);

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
        () -> showSimplePage("Sales & Reports"))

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

        KrushiNextTheme.applyGlassCard(card);
        applyCardHover(card);

        Label name = new Label(title);

        name.setFont(Font.font("Arial", 13));
        KrushiNextTheme.applyMutedText(name);

        Label number = new Label(value);

        number.setFont(Font.font("Arial", 25));
        number.setTextFill(Color.web(KrushiNextTheme.PRIMARY_GREEN));

        number.setStyle("-fx-font-weight: bold;");

        card.getChildren().addAll(name, number);

        grid.add(card, column, row);
        return number;
    }

    private VBox dashboardRatingCard(String title, String value, double width) {
        VBox card = new VBox(7);
        card.setPadding(new Insets(12));
        card.setPrefSize(width, 90);
        card.setMinWidth(width);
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
        return card;
    }

    private void startProductCountListener() {
        if (productCountRegistration != null) {
            return;
        }

        try {
            productCountRegistration = productController.listenToProductCount(nurseryUid, (count, error) -> {
                Platform.runLater(() -> {
                    if (totalProductsValue == null) {
                        return;
                    }
                    if (error != null) {
                        setProductCountError(error);
                    } else if (count != null) {
                        productCountText = String.valueOf(count);
                        updateProductCountLabels();
                    }
                });
            });
        } catch (RuntimeException error) {
            setProductCountError(error);
        }
    }

    private void setProductCountError(Throwable error) {
        productCountText = "Unavailable";
        updateProductCountLabels();
        Tooltip tooltip = new Tooltip("Could not load product count from Firebase: " + error.getMessage());
        if (totalProductsValue != null) totalProductsValue.setTooltip(tooltip);
        if (reportTotalProductsValue != null) reportTotalProductsValue.setTooltip(tooltip);
    }

    private void updateProductCountLabels() {
        if (totalProductsValue != null) {
            totalProductsValue.setText(productCountText);
            totalProductsValue.setTooltip(null);
        }
        if (reportTotalProductsValue != null) {
            reportTotalProductsValue.setText(productCountText);
            reportTotalProductsValue.setTooltip(null);
        }
    }

    private void startOrderStatsListener() {
        if (orderStatsRegistration != null || orderStatsListenerActive) return;
        orderStatsListenerActive = true;
        try {
            orderStatsRegistration = orderController.listenToNurseryOrderStats(nurseryUid,
                stats -> Platform.runLater(() -> {
                    if (!orderStatsListenerActive) return;
                    totalOrdersValue.setText(String.valueOf(stats.getTotalOrders()));
                    pendingRequestsValue.setText(String.valueOf(stats.getPendingOrders()));
                    totalRevenueValue.setText(formatRupees(stats.getTotalRevenue()));
                    monthlySalesValue.setText(formatRupees(stats.getMonthlySales()));
                    if (marketplaceStatsVisible) {
                        marketplaceOrdersValue.setText(String.valueOf(stats.getTotalOrders()));
                        marketplaceSalesValue.setText(formatRupees(stats.getTotalRevenue()));
                    }
                    clearOrderStatsTooltips();
                }),
                error -> Platform.runLater(() -> {
                    if (orderStatsListenerActive) {
                        setOrderStatsUnavailable(error);
                        if (marketplaceStatsVisible) {
                            marketplaceOrdersValue.setText("Unavailable");
                            marketplaceSalesValue.setText("Unavailable");
                            marketplaceOrdersValue.setTooltip(new Tooltip(error.getMessage()));
                            marketplaceSalesValue.setTooltip(new Tooltip(error.getMessage()));
                        }
                    }
                })
            );
        } catch (RuntimeException error) {
            orderStatsListenerActive = false;
            setOrderStatsUnavailable(error);
        }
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
        stopSalesTrendListener();
        stopMarketplaceListeners();
        orderStatsListenerActive = false;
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

    private static class Product {

    String emoji;
    String name;
    String variety;
    int quantity;
    double price;
    String imagePath;
    private String imageUrl;

    // Constructor
    Product(String emoji, String name, String variety,
            int quantity, double price, String imagePath) {

        this.emoji = emoji;
        this.name = name;
        this.variety = variety;
        this.quantity = quantity;
        this.price = price;
        this.imagePath = imagePath;
        this.imageUrl = imagePath;
    }

    // Constructor without image
    Product(String emoji, String name, String variety,
            int quantity, double price) {

        this(emoji, name, variety, quantity, price, null);
    }
}

    private void addSampleProducts() {

        products1.addAll(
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
            new TableView<>(products1);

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

    // SAMPLE ORDER DATA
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
        ordersPageRegistration = orderController.listenToNurseryOrders(nurseryUid,
            orders -> Platform.runLater(() -> {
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
                if (!Boolean.TRUE.equals(saved)) {
                    order.setUpdating(false);
                    table.refresh();
                    showOrderAlert(error == null ? "The order status was not saved." : error.getMessage());
                    return;
                }
                order.setStatus(status);
                order.setUpdating(false);
                table.refresh();
                String resultMessage = "Order " + order.getOrderId() + " was "
                    + ("Confirmed".equals(status) ? "accepted" : "rejected")
                    + " and saved successfully.";
                if (error != null) resultMessage += " The Admin notification could not be saved.";
                showOrderAlert(resultMessage);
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
// RESERVATION DATA CLASS
// ==========================================

public static class ReservationData {
    private boolean updating;

    private final javafx.beans.property.SimpleStringProperty reservationId;
    private final javafx.beans.property.SimpleStringProperty customer;
    private final javafx.beans.property.SimpleStringProperty plant;
    private final javafx.beans.property.SimpleStringProperty quantity;
    private final javafx.beans.property.SimpleStringProperty pickupDate;
    private final javafx.beans.property.SimpleStringProperty status;

    public ReservationData(
            String reservationId,
            String customer,
            String plant,
            String quantity,
            String pickupDate,
            String status) {

        this.reservationId =
                new javafx.beans.property.SimpleStringProperty(reservationId);

        this.customer =
                new javafx.beans.property.SimpleStringProperty(customer);

        this.plant =
                new javafx.beans.property.SimpleStringProperty(plant);

        this.quantity =
                new javafx.beans.property.SimpleStringProperty(quantity);

        this.pickupDate =
                new javafx.beans.property.SimpleStringProperty(pickupDate);

        this.status =
                new javafx.beans.property.SimpleStringProperty(status);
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
    javafx.concurrent.Task<List<CropGuideModel>> loadVerifiedGuidesTask =
            new javafx.concurrent.Task<>() {
                @Override
                protected List<CropGuideModel> call() {
                    return cropGuideController.getVerified();
                }
            };
    loadVerifiedGuidesTask.setOnSucceeded(event -> {
        List<CropGuideModel> guides = loadVerifiedGuidesTask.getValue();
        cropGuideBox.setItems(FXCollections.observableArrayList(guides));
        if (guides.isEmpty()) {
            guideDetailsLabel.setText(
                    "No reviewed guide is available yet. Add one from Product Catalogue after checking a trusted source.");
        }
    });
    loadVerifiedGuidesTask.setOnFailed(event -> guideDetailsLabel.setText(
            "Crop guides could not be loaded. Check Firebase and try again."));
    Thread verifiedGuideLoader = new Thread(loadVerifiedGuidesTask, "nursery-verified-guides-loader");
    verifiedGuideLoader.setDaemon(true);
    verifiedGuideLoader.start();

    TextField quantity = new TextField();
    quantity.setPromptText("Available Qty");

    TextField price = new TextField();
    price.setPromptText("Price (₹)");

    ImageView productImage = new ImageView();

        productImage.setFitWidth(120);
        productImage.setFitHeight(100);
        productImage.setPreserveRatio(true);

        Label imageLabel = new Label("Click to Upload Image");

        VBox imageBox = new VBox(10, productImage, imageLabel);

        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPrefHeight(140);

        imageBox.setStyle(
            "-fx-border-color: #246B45;" +
            "-fx-border-style: dashed;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );

        imageBox.setOnMouseClicked(e -> {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Select Product Image");

        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Image Files", "*.png", "*.jpg", "*.jpeg"
            )
        );

        File file = chooser.showOpenDialog(SplashScreen.primaryStage);

        if (file != null) {
            selectedImageFile = file;

            Image img = new Image(file.toURI().toString());

            productImage.setImage(img);
        }
    });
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
        if (name.getText().isBlank() || variety.getText().isBlank()
                || quantity.getText().isBlank() || price.getText().isBlank()) {
            showMessage("Missing Details", "Please fill all product details.");
            return;
        }

        final int qty;
        final double rate;
        try {
            qty = Integer.parseInt(quantity.getText());
            rate = Double.parseDouble(price.getText());
        } catch (NumberFormatException ex) {
            showMessage("Invalid Input", "Enter valid numbers for quantity and price.");
            return;
        }
        if (qty < 0 || rate < 0) {
            showMessage("Invalid Details", "Quantity and price cannot be negative.");
            return;
        }

        String productEmoji = emoji.getText().isBlank() ? "\uD83C\uDF31" : emoji.getText().trim();
        String productName = name.getText().trim();
        String productVariety = "Variety: " + variety.getText().trim();
        String productImageUrl = imageUrl[0];
        CropGuideModel selectedGuide = cropGuideBox.getValue();

        saveBtn.setDisable(true);
        javafx.concurrent.Task<Void> saveTask = new javafx.concurrent.Task<>() {
            @Override
            protected Void call() {
                productController.addProduct(
                        productEmoji,
                        productName,
                        productVariety,
                        qty,
                        rate,
                        productImageUrl,
                        selectedGuide == null ? null : selectedGuide.getId(),
                        selectedGuide == null ? null : selectedGuide.getDistrict(),
                        selectedGuide == null ? null : selectedGuide.getSeason(),
                        selectedGuide == null ? null : selectedGuide.getSowingWindow(),
                        selectedGuide == null ? null : selectedGuide.getTemperatureRange(),
                        selectedGuide == null ? null : selectedGuide.getGrowingConditions(),
                        selectedGuide == null ? null : selectedGuide.getSource(),
                        selectedGuide != null && selectedGuide.isVerified(),
                        nurseryUid);
                return null;
            }
        };
        saveTask.setOnSucceeded(event -> {
            products.add(new Product(productEmoji, productName, productVariety,
                    qty, rate, productImageUrl));
            popup.close();
            showDashboard();
            showMessage("Product Added", productName + " has been added successfully!");
        });
        saveTask.setOnFailed(event -> {
            saveBtn.setDisable(false);
            Throwable failure = saveTask.getException();
            showMessage("Product Not Saved", failure == null || failure.getMessage() == null
                    ? "Could not save the product to Firestore."
                    : failure.getMessage());
        });
        Thread saver = new Thread(saveTask, "nursery-product-save");
        saver.setDaemon(true);
        saver.start();
    });

    // ================= FORM BODY =================

VBox body = new VBox(15);

body.setPadding(new Insets(15, 15, 25, 15));
body.setSpacing(10);

body.setAlignment(Pos.CENTER);

body.getChildren().addAll(
    name,
    variety,
    quantity,
    price,
    imageBox,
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
    popup.initStyle(StageStyle.TRANSPARENT);

    VBox mainBox = new VBox(18);
    mainBox.setAlignment(Pos.CENTER);
    mainBox.setPadding(new Insets(15, 15, 20, 15));
    mainBox.setPrefWidth(400);
    mainBox.setMaxWidth(400);
    mainBox.setStyle("-fx-background-color: #124B35;-fx-background-radius: 25;-fx-border-color: #267653;-fx-border-width: 1.5;-fx-border-radius: 25;");

    Label icon = new Label("⇥");
    icon.setStyle("-fx-font-size: 48px;-fx-text-fill: #A5E66B;");
    Label heading = new Label("Are you sure?");
    heading.setStyle("-fx-font-size: 28px;-fx-font-weight: bold;-fx-text-fill: white;");
    Label subheading = new Label("Do you want to log out?");
    subheading.setStyle("-fx-font-size: 23px;-fx-font-weight: bold;-fx-text-fill: #A5E66B;");
    Label message = new Label("Your nursery dashboard session will end.");
    message.setWrapText(true);
    message.setMaxWidth(420);
    message.setAlignment(Pos.CENTER);
    message.setTextAlignment(TextAlignment.CENTER);
    message.setStyle("-fx-font-size: 17px;-fx-text-fill: white;");

    Button cancel = new Button("Cancel");
    cancel.setPrefSize(190, 50);
    Button logout = new Button("Yes, Logout");
    logout.setPrefSize(190, 50);
    HBox buttons = new HBox(12, cancel, logout);
    buttons.setAlignment(Pos.CENTER);
    mainBox.getChildren().addAll(icon, heading, subheading, message, buttons);

    Scene scene = new Scene(mainBox);
    scene.setFill(Color.TRANSPARENT);
    popup.setScene(scene);
    cancel.setOnAction(event -> popup.close());
    logout.setOnAction(event -> {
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
            showMessage("Navigation Error", "Unable to open the home page.");
        }
    });
    popup.showAndWait();
}

private Label settingsLabel(String text) {

            Label label = new Label(text);

            label.setStyle(
                "-fx-text-fill: #06452F;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;"
            );

            return label;
        }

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
        card.setOnMouseEntered(e ->
            KrushiNextTheme.applyCardHover(card, true)
        );
        card.setOnMouseExited(e ->
            KrushiNextTheme.applyCardHover(card, false)
        );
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
