
package com.view;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import com.controller.AuthController;
import com.controller.GrowthController;
import com.controller.FarmerDataController;
import javafx.concurrent.Task;
//import com.view.KrushiNextTheme;
//import org.threeten.bp.LocalDate;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
//import javafx.scene.control.ButtonBar;
//import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
//import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
//import javafx.scene.control.Labeled;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.scene.shape.SVGPath;
import com.controller.WeatherController;
import com.controller.NurseryProductController;
import com.controller.OrderController;
import com.controller.CropFeedbackController;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.CropFeedbackModel;
import com.model.OrderModel;
import com.model.NurseryProductModel;
import com.model.WeatherModel;
import javafx.application.Platform;

public class FarmerDashboard {

// Common KrushiNext Theme
    private final String darkGreen = KrushiNextTheme.DARK_GREEN;
    private final String green = KrushiNextTheme.PRIMARY_GREEN;
    private final String lightGreen = KrushiNextTheme.LIGHT_GREEN;
    private final String muted = KrushiNextTheme.MUTED_TEXT;


    private BorderPane root;
    private VBox contentArea;
    private boolean centralAIBackNavigation = false;
    private Stage primaryStage;
    private final WeatherController weatherController = new WeatherController();
    private final NurseryProductController nurseryProductController =
        new NurseryProductController();
    private final OrderController orderController = new OrderController();
    private final CropFeedbackController cropFeedbackController = new CropFeedbackController();
    private final String farmerId;
    private boolean confirmingOrder;
    private Label notificationBadge;
    private AuthController authController;
    private GrowthController growthController;
    private FarmerDataController farmerDataController;
    private final List<OrderInfo> myOrders = new ArrayList<>();
    private ListenerRegistration myOrdersListener;
    private ListenerRegistration deliveryStatusesListener;
    private ListenerRegistration farmerFeedbackListener;
    private final Map<String, String> deliveryStatusesByOrderId = new HashMap<>();
    private final Map<String, CropFeedbackModel> reviewsByOrderId = new HashMap<>();
    private final Map<String, CropFeedbackModel.NurseryIdentity> nurseryByProductId = new HashMap<>();
    private final Set<String> nurseryLookupInFlight = new HashSet<>();
    private long myOrdersListenerGeneration;
    private boolean myOrdersPageVisible;
    private boolean cropReviewFormOpen;

    public FarmerDashboard() {
        this(null);
    }

    public FarmerDashboard(AuthController authController) {
        this.authController = authController;
        farmerId = authController == null ? null : authController.getLocalId();
        if (authController != null
                && authController.getIdToken() != null
                && authController.getLocalId() != null) {
            growthController = new GrowthController(
                    authController.getIdToken(),
                    authController.getLocalId());
            farmerDataController = new FarmerDataController(
                    authController.getIdToken(),
                    authController.getLocalId());
        }
    }

    // CROP INFORMATION
    private static class CropInfo {

        String name;
        String season;
        String temperature;
        String price;
        String investment;
        String duration;
        String image;
        String soil;
        String water;
        String sunlight;
        String cultivation;
        String harvesting;
        String description;
        String productId;
        String nurseryUid;
        String variety;
        int stock;
        double numericPrice;

        CropInfo(String name, String season, String temperature,
                 String price, String investment, String duration,
                 String image, String soil, String water,
                 String sunlight, String cultivation,
                 String harvesting, String description) {

            this.name = name;
            this.season = season;
            this.temperature = temperature;
            this.price = price;
            this.investment = investment;
            this.duration = duration;
            this.image = image;
            this.soil = soil;
            this.water = water;
            this.sunlight = sunlight;
            this.cultivation = cultivation;
            this.harvesting = harvesting;
            this.description = description;
        }

        CropInfo(String productId, NurseryProductModel product) {
            this.productId = productId;
            this.nurseryUid = product.getNurseryUid();
            this.name = product.getName() == null ? "Unnamed Crop" : product.getName();
            this.variety = product.getVariety() == null ? "" : product.getVariety();
            this.stock = product.getQuantity();
            this.numericPrice = product.getPrice();
            this.price = "₹" + String.format("%.2f", product.getPrice());
            this.image = product.getImageUrl();
            this.season = product.getSuitableSeason() == null || product.getSuitableSeason().isBlank()
                    ? "Not provided" : product.getSuitableSeason();
            this.temperature = product.getTemperatureRange() == null || product.getTemperatureRange().isBlank()
                    ? "Not provided" : product.getTemperatureRange();
            this.investment = "See nursery details";
            this.duration = "Varies";
            this.soil = product.getGrowingConditions();
            this.water = "Follow nursery guidance";
            this.sunlight = "Follow nursery guidance";
            this.cultivation = product.getGrowingConditions();
            this.harvesting = "Follow nursery guidance";
            this.description = product.getName() + " is available from the connected nursery catalogue.";
        }
    }

    private static class OrderInfo {
        final String documentId;
        final String productId;
        final String orderId;
        final String cropName;
        final String image;
        final String price;
        final String orderDate;
        final String buyerName;
        final String mobile;
        final String address;
        final String city;
        final String payment;
        final String paymentStatus;
        String nurseryId;
        String nurseryName;
        String status;
        final int quantity;

        OrderInfo(String orderId, CropInfo crop, String buyerName, String mobile,
                  String address, String city, String payment) {
            this.documentId = "";
            this.productId = crop.productId;
            this.orderId = orderId;
            this.cropName = crop.name;
            this.image = crop.image;
            this.price = crop.price;
            this.orderDate = java.time.LocalDate.now().toString();
            this.buyerName = buyerName;
            this.mobile = mobile;
            this.address = address;
            this.city = city;
            this.payment = payment;
            this.paymentStatus = "Pending";
            this.status = "Pending";
            this.quantity = 1;
            this.nurseryId = "";
            this.nurseryName = "Loading nursery...";
        }

        OrderInfo(OrderModel order) {
            this.documentId = order.getDocumentId();
            this.productId = order.getProductId();
            this.orderId = order.getOrderId();
            this.cropName = order.getCropName();
            this.image = order.getCropImageUrl();
            this.price = "₹" + String.format("%.2f", order.getCropPrice());
            this.orderDate = "Saved order";
            this.buyerName = order.getBuyerName();
            this.mobile = order.getMobileNumber();
            this.address = order.getDeliveryAddress();
            this.city = order.getCity();
            this.payment = order.getPaymentMethod();
            this.paymentStatus = order.getPaymentStatus();
            this.status = order.getOrderStatus();
            this.quantity = order.getQuantity();
            this.nurseryId = order.getNurseryId();
            this.nurseryName = order.getNurseryName();
        }
    }

   
    private record LandListing(
            String name,
            String location,
            String deal,
            double area,
            String soil,
            String water,
            double price,
            String description,
            String sourceName,
            String verifiedAt) {
    }

    private record LandRecommendation(LandListing listing, double score) {
    }

    private final List<CropInfo> crops = Arrays.asList(

        new CropInfo(
            "Oyster Mushroom", "All Season", "18°C–26°C",
            "₹240/kg", "₹45,000", "45 Days",
            "mashroom2.jpg",
            "Clean agricultural straw or suitable organic substrate.",
            "Maintain high humidity and avoid waterlogging.",
            "Does not require direct sunlight.",
            "Prepare substrate, pasteurize it, add mushroom spawn and maintain a clean growing room.",
            "Harvest when the caps are developed but before they flatten completely.",
            "Oyster mushrooms are fast-growing edible mushrooms suitable for indoor cultivation."
        ),

        new CropInfo(
            "Aeroponic Saffron", "October – December", "15°C–22°C",
            "₹2.4L/kg", "₹2.2L", "90 Days",
            "Saffron.jpeg",
            "Well-drained growing medium or a controlled aeroponic system.",
            "Carefully controlled moisture; avoid excess water.",
            "Controlled light and temperature conditions.",
            "Use healthy saffron corms and maintain suitable temperature and humidity.",
            "Collect the flowers and carefully separate the red stigmas.",
            "Saffron is a high-value spice obtained from the red stigmas of its flowers. Aeroponic cultivation requires specialised management."
        ),

        new CropInfo(
            "Bourbon Vanilla", "Warm and humid season", "21°C–30°C",
            "₹28,000/kg", "₹1.6L", "Perennial",
            "vanilla.jpeg",
            "Rich, loose, organic matter-rich and well-drained soil.",
            "Regular moisture with good drainage.",
            "Partial shade; avoid harsh direct sunlight.",
            "Plant healthy vanilla cuttings with support trees or suitable support structures.",
            "Harvest mature green pods and cure them using proper post-harvest methods.",
            "Vanilla is a climbing orchid. It requires support, suitable humidity and careful pollination."
        ),

        new CropInfo(
            "Dragon Fruit", "June – November", "20°C–35°C",
            "₹180/kg", "₹1.8L/acre", "15 Years",
            "DragonFruit.png",
            "Well-drained sandy loam or loamy soil.",
            "Moderate irrigation; avoid waterlogging.",
            "Good sunlight for healthy growth.",
            "Plant healthy stem cuttings near strong support posts and train the branches.",
            "Harvest when the fruit develops full colour and reaches maturity.",
            "Dragon fruit is a climbing cactus crop suitable for warm climates and well-drained fields."
        ),

        new CropInfo(
            "Ashwagandha & Tulsi", "Kharif / Rabi", "20°C–32°C",
            "₹320/kg", "₹35,000", "150 Days",
            "tulsi.jpg",
            "Well-drained sandy loam soil with suitable organic matter.",
            "Moderate watering; avoid excess moisture.",
            "Open sunlight is suitable for healthy growth.",
            "Ashwagandha is generally grown from seeds. Tulsi is grown using seeds or cuttings.",
            "Ashwagandha roots are harvested at maturity. Tulsi leaves can be collected periodically.",
            "Ashwagandha and Tulsi are medicinal plants with different cultivation and harvesting requirements."
        ),

        new CropInfo(
            "Hydroponic Microgreens", "All Season with controlled conditions", "18°C–24°C",
            "₹1,100/kg", "₹28,000", "14 Days",
            "Microorgan.jpg",
            "No field soil required; use a suitable growing mat or hydroponic medium.",
            "Keep the growing medium evenly moist without waterlogging.",
            "Provide suitable light for healthy growth.",
            "Spread suitable seeds on a clean growing tray and maintain moisture and hygiene.",
            "Cut the young shoots when they reach the required size, usually within 7–14 days.",
            "Microgreens are young edible seedlings grown in trays. They are suitable for indoor and controlled-environment farming."
        )
    );

    // ================= MAIN WINDOW =================

    public void show(Stage stage) {

        primaryStage = stage;

        // root = new BorderPane();
        // root.setStyle("-fx-background-color: " + background + ";");
        root = new BorderPane();

    KrushiNextTheme.applyDashboardBackground(root);

        root.setLeft(createSidebar());

        // VBox mainShell = new VBox();
        // mainShell.setStyle("-fx-background-color: " + background + ";");

        VBox mainShell = new VBox();

    KrushiNextTheme.applyDashboardBackground(mainShell);

       /* HBox header = createHeader();
        HBox welcomeBanner = createWelcomeBanner();*/
        VBox combinedHeader = createCombinedHeader();

        //VBox.setMargin(welcomeBanner, new Insets(18, 24, 0, 24));

        contentArea = new VBox(22);
        contentArea.setPadding(new Insets(24));
        contentArea.setStyle("-fx-background-color: transparent;");

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);

        // Hide both scrollbars
        scrollPane.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        // Keep scrolling functional
        scrollPane.setPannable(true);

        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );

        // Background image is placed only behind the dashboard content area.
        // The existing sidebar, header, cards, controls and page logic remain unchanged.
        StackPane dashboardContent = createDashboardBackground(scrollPane);
        VBox.setVgrow(dashboardContent, Priority.ALWAYS);

        mainShell.setStyle("-fx-background-color: transparent;");
        mainShell.getChildren().addAll(
            combinedHeader, dashboardContent
        );

        root.setCenter(mainShell);

        showHome();

        Scene scene = new Scene(root, 1250, 800);

        stage.setTitle("KrushiNext - Farmer Dashboard");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> stopMyOrdersListeners());
        stage.show();
}

    // Adds the farm landscape image behind the existing dashboard content.
    // Place dashboard_farm_background.png in src/main/resources/.
    private StackPane createDashboardBackground(ScrollPane scrollPane) {

        StackPane backgroundPane = new StackPane();

        java.net.URL imageUrl = getClass().getResource("/dashboard_farm_background.png");
        if (imageUrl != null) {
            Image backgroundImage = new Image(imageUrl.toExternalForm());
            ImageView backgroundView = new ImageView(backgroundImage);
            backgroundView.setPreserveRatio(false);
            backgroundView.fitWidthProperty().bind(backgroundPane.widthProperty());
            backgroundView.fitHeightProperty().bind(backgroundPane.heightProperty());
            backgroundView.setMouseTransparent(true);
            backgroundPane.getChildren().add(backgroundView);
        }

        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
        backgroundPane.getChildren().add(scrollPane);

        return backgroundPane;
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(255);
        sidebar.setPadding(new Insets(22, 14, 20, 14));
        //sidebar.setStyle("-fx-background-color: " + darkGreen + ";");
        KrushiNextTheme.applySidebar(sidebar);

        Label logo = new Label("🌱 KrushiNext");
        logo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + KrushiNextTheme.WHITE + ";"
        );

        Label portal = new Label("FARMER PORTAL");
        portal.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + lightGreen + ";"
        );

        VBox logoBox = new VBox(4, logo, portal);
        logoBox.setPadding(new Insets(5, 8, 20, 8));

        Separator separator = new Separator();

        VBox menu = new VBox(7);
        menu.setPadding(new Insets(8, 0, 8, 0));

        addMenuHeading(menu, "OVERVIEW");
        addMenuButton(menu, "▦  Dashboard", "home");
        addMenuButton(menu, "🌼  Explore Crops", "crops");
        addMenuButton(menu, "🤖  Central AI Farming Assistant", "centralAI");

        addMenuHeading(menu, "LAND & PLANNING");
        addMenuButton(menu, "⌖  Smart Land Finder", "land");
        addMenuButton(menu, "🚜  My Farm", "farm");
        //addMenuButton(menu, "⇄  Land-to-Crop Matching", "land");
        //addMenuButton(menu, "➜  Farming Journey Planner", "planning");
        addMenuButton(menu, "⌂  Farm Setup Planner", "planning");

        addMenuHeading(menu, "MONITORING & CARE");
        addMenuButton(menu, "☀  Climate & Weather", "weather");
        addMenuButton(menu, "◉  Environment Monitoring", "monitoring");
        addMenuButton(menu, "↗  Growth Management", "growth");
        addMenuButton(menu, "▦  Crop Calendar", "calendar");
        addMenuButton(menu, "💧  Irrigation Management", "irrigation");
        addMenuHeading(menu, "GUIDANCE & LEARNING");
        addMenuButton(menu, "🎙  AI Farming Assistant", "voice");
        addMenuButton(menu, "🏛  Government Schemes", "schemes");

        addMenuHeading(menu, "ACCOUNT");
        addMenuButton(menu, "📦  My Orders", "orders");
        addMenuButton(menu, "🔔  Notifications", "notifications");
        addMenuButton(menu, "⭐  Rating & Feedback", "feedback");
        //addMenuButton(menu, "❔  Help & Support", "settings");
        addMenuButton(menu, "⚙  Settings", "settings");

       ScrollPane menuScroll = new ScrollPane(menu);

        menuScroll.setFitToWidth(true);

        // Hide both scrollbars
        menuScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        menuScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Keep scrolling functional
        menuScroll.setPannable(true);

        menuScroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;" +
            "-fx-border-color: transparent;"
        );

        VBox.setVgrow(menuScroll, Priority.ALWAYS);
      
Button logout = actionButton("↪  Logout", () -> {

    Stage popupStage = new Stage();

popupStage.initStyle(StageStyle.TRANSPARENT);
popupStage.initOwner(primaryStage);
popupStage.initModality(Modality.APPLICATION_MODAL);
popupStage.setResizable(false);
    // Main popup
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
        "Your farming journey is important to us.\n" +
        "Are you sure you want to leave your dashboard?"
    );

    description.setAlignment(Pos.CENTER);
    description.setStyle(
        "-fx-font-size: 16px;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-text-alignment: center;"
    );

    // Yes Logout button
    Button confirmButton = new Button("Yes, Logout");

    confirmButton.setPrefSize(145, 48);
    confirmButton.setStyle(
        "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 25;"
    );

    // Cancel button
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

    // Both buttons in the center
    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.getChildren().addAll(
        confirmButton, cancelButton
    );

    content.getChildren().addAll(
        icon,
        title,
        question,
        description,
        buttonBox
    );

Scene popupScene = new Scene(content);
popupScene.setFill(Color.TRANSPARENT);
popupStage.setScene(popupScene);
    // Cancel action
    cancelButton.setOnAction(e -> {
        popupStage.close();
    });

    // Logout action
    confirmButton.setOnAction(e -> {
        stopMyOrdersListeners();
        popupStage.close();
        new FarmerAccessPage().show(primaryStage);
    });

    popupStage.showAndWait();
});

logout.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(
            logoBox, separator, menuScroll, logout
        );

        return sidebar;
    }
    private void addMenuHeading(VBox menu, String name) {

        Label label = new Label(name);
        label.setStyle(
            "-fx-text-fill: " + lightGreen + ";" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        label.setPadding(new Insets(13, 10, 4, 10));
        menu.getChildren().add(label);
    }

    private void addMenuButton(VBox menu, String name, String page) {

        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 11, 10, 11));

        button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + KrushiNextTheme.TEXT_LIGHT + ";" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: " + green + ";" +
            "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + KrushiNextTheme.TEXT_LIGHT + ";" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;"
        ));

        button.setOnAction(e -> switchView(page));
        menu.getChildren().add(button);
    }

    // ================= HEADER =================

    private HBox createHeader() {

    HBox header = new HBox(18);
    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(18, 25, 18, 25));
    KrushiNextTheme.applyHeader(header);

    // Good Morning Text
    Label welcome = new Label("Good Morning, Farmer! 👋");
    welcome.setStyle(
        "-fx-font-size: 23px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";"
    );

    // Search Bar
    TextField search = new TextField();
    applyInputStyle(search);
    search.setPromptText("Search crops, soil reports, schemes, or experts...");
    search.setPrefWidth(330);
    search.setMaxWidth(380);
    search.setStyle(
        "-fx-background-color: " + KrushiNextTheme.CARD_GREEN + ";" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 11;"
    );

    Region space = new Region();
    HBox.setHgrow(space, Priority.ALWAYS);

    // Voice Assistant
    Button voice = actionButton(
        "🤖 AI Assistant",
        () -> switchView("centralAI")
    );

    // Notification
    StackPane notificationBox = new StackPane();

    SVGPath bellIcon = new SVGPath();
    bellIcon.setContent(
        "M12 2C9.24 2 7 4.24 7 7V11.5C7 13.43 6.21 15.17 5 16.5V18H19V16.5C17.79 15.17 17 13.43 17 11.5V7C17 4.24 14.76 2 12 2ZM10 20C10 21.1 10.9 22 12 22C13.1 22 14 21.1 14 20H10Z"
    );
    bellIcon.setFill(Color.WHITE);

    Button notification = new Button();
    notification.setGraphic(bellIcon);
    notification.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-cursor: hand;"
    );
    notification.setOnAction(e -> switchView("notifications"));

    notificationBadge = new Label("6");
    notificationBadge.setStyle(
        "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-font-size: 10px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 20;" +
        "-fx-padding: 3 6 3 6;"
    );

    notificationBox.getChildren().addAll(
        notification,
        notificationBadge
    );

    StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
    notificationBadge.setTranslateX(5);
    notificationBadge.setTranslateY(-5);

    notificationBox.setMinSize(40, 40);
    notificationBox.setPrefSize(40, 40);

    // Farmer Profile
    Label profile = new Label("👨‍🌾 Farmer");
    profile.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";"
    );

    // All components in one horizontal row
    header.getChildren().addAll(
        welcome,
        search,
        space,
        voice,
        notificationBox,
        profile
    );

    return header;
}
        private VBox createCombinedHeader() {

    VBox combinedHeader = new VBox(0);
    combinedHeader.setPadding(new Insets(0, 0, 10, 0));

    HBox topRow = createHeader();

    combinedHeader.getChildren().add(topRow);

    KrushiNextTheme.applyHeader(combinedHeader);

    return combinedHeader;
}

    // ================= PAGE SWITCHING =================

    private void switchView(String page) {

        if (!"orders".equals(page)) {
            myOrdersPageVisible = false;
            cropReviewFormOpen = false;
            stopMyOrdersListeners();
        }

        contentArea.getChildren().clear();

        switch (page) {

            case "home":
                showHome();
                break;

            case "crops":
                showCrops();
                break;
            case "centralAI":
                centralAIBackNavigation = false;
                showCentralAIAssistant();
                break;

            case "ai":
                Button backButton = actionButton(
                        centralAIBackNavigation ? "← Back to AI Assistant" : "← Back to Dashboard",
                        () -> {
                            if (centralAIBackNavigation) {
                                switchView("centralAI");
                            } else {
                                switchView("dashboard");
                            }
                        });

                AICropRecommendationPage aiPage =
                        new AICropRecommendationPage();

                VBox aiLayout = new VBox(15);
                aiLayout.getChildren().addAll(
                        backButton,
                        aiPage.getView()
                );

                contentArea.getChildren().add(aiLayout);
                break;

            case "weather":
                showWeatherDetails();
                break;
            case "planning":
                showPlanning();
                break;

            case "land":
                showLand();
                break;
            case "farm":
                Button farmBackButton = actionButton("← Back to Dashboard",
                        () -> switchView("dashboard"));

                VBox farmLayout = new VBox(15);
                farmLayout.getChildren().addAll(
                        farmBackButton,
                        new MyFarmPage(authController).getView()
                );

                contentArea.getChildren().add(farmLayout);
                break;

            case "monitoring":
                showMonitoring();
                break;

            case "growth":
                showGrowthManagement();
                break;

            case "calendar":
                 showCropCalendar();
                 break;
            case "irrigation":
                 showIrrigationManagement();
                 break;     

            case "finance":
                showFinance();
                break;

            case "marketplace":
                showMarketplace();
                break;

            case "experts":
                showExperts();
                break;

            case "voice":
                showVoiceAssistant();
                break;
                
            case "schemes":
                showSchemes();
                break;

            case "reports":
                showReports();
                break;

            case "settings":
                showSettings();
                break;

            case "orders":
                showMyOrders();
                break;

            case "notifications":
               showNotifications();
               break;

            case "feedback":
                showRatingFeedback();
                break;

            default:
                showHome();
        }
    }

private void showNotifications() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Farm Notifications & Alerts"),
        subheading("Stay updated with important farming activities.")
    );

    addBackButton();

    java.util.List<Label> statuses = new java.util.ArrayList<>();
    java.util.List<Button> readButtons = new java.util.ArrayList<>();

    Label unreadCount = subheading("Unread Notifications: 6");

    Button markAll = actionButton("✓  Mark All as Read", () -> {

        for (Label status : statuses) {
            status.setText("✓ Read");
        }

        for (Button button : readButtons) {
            button.setDisable(true);
        }

        unreadCount.setText("Unread Notifications: 0");
        notificationBadge.setText("0");
        notificationBadge.setVisible(false);
            });

    contentArea.getChildren().addAll(unreadCount, markAll);

    // WEATHER
    contentArea.getChildren().add(
        createNotification(
            "🌦 Weather Alerts",
            "Temperature Alert",
            "Monitor night temperatures to protect sensitive crops.",
            "Check the weather forecast before irrigation.",
            statuses, readButtons, unreadCount
        )
    );

    // CROP HEALTH
    contentArea.getChildren().add(
        createNotification(
            "🌱 Crop Health Alerts",
            "Crop Inspection Reminder",
            "Inspect leaves and stems regularly for pest or disease symptoms.",
            "Record unusual crop observations.",
            statuses, readButtons, unreadCount
        )
    );

    // IRRIGATION
    contentArea.getChildren().add(
        createNotification(
            "💧 Irrigation Reminders",
            "Water Management",
            "Check soil moisture before the next irrigation cycle.",
            "Adjust watering according to crop requirements.",
            statuses, readButtons, unreadCount
        )
    );

    // MARKETPLACE
    contentArea.getChildren().add(
        createNotification(
            "🛒 Marketplace Updates",
            "Order Update",
            "Your marketplace order has been picked up by the delivery partner.",
            "Check the order status in Marketplace.",
            statuses, readButtons, unreadCount
        )
    );

    // GOVERNMENT SCHEMES
    contentArea.getChildren().add(
        createNotification(
            "🏛 Government Scheme Updates",
            "Scheme Information Available",
            "New government scheme information is available for farmers.",
            "Check eligibility and application deadlines.",
            statuses, readButtons, unreadCount
        )
    );

    // FARM REMINDERS
    contentArea.getChildren().add(
        createNotification(
            "📅 Farm Activity Reminders",
            "Daily Farm Activities",
            "Update crop growth records, check irrigation equipment and maintain fertilizer records.",
            "Schedule regular crop inspections.",
            statuses, readButtons, unreadCount
        )
    );
}


// Individual notification card
private VBox createNotification(
        String category,
        String title,
        String message,
        String action,
        java.util.List<Label> statuses,
        java.util.List<Button> readButtons,
        Label unreadCount) {

    VBox card = panel(category);

    Label status = new Label("● Unread");
    status.setStyle(
        "-fx-text-fill: " + KrushiNextTheme.WARNING_AMBER + "; -fx-font-weight: bold;"
    );

    Button readButton = actionButton("✓ Mark as Read", () -> {

    status.setText("✓ Read");
    status.setStyle(
        "-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + "; -fx-font-weight: bold;"
    );

    long unread = statuses.stream()
    .filter(s -> s.getText().equals("● Unread"))
    .count();

        unreadCount.setText("Unread Notifications: " + unread);

        notificationBadge.setText(String.valueOf(unread));
        notificationBadge.setVisible(unread > 0);
        });

    statuses.add(status);
    readButtons.add(readButton);

    card.getChildren().addAll(
        status,
        subheading(title),
        subheading(message),
        subheading("Action: " + action),
        readButton
    );

    return card;
}
 // ================= HOME PAGE =================

    private void showHome() {

        contentArea.getChildren().clear();
        contentArea.setSpacing(18);
        contentArea.setPadding(new Insets(18, 24, 24, 24));

        // TOP ROW: WEATHER, FARM SUMMARY AND MY CROPS
        HBox topCards = new HBox(16);
        topCards.setAlignment(Pos.CENTER);
        topCards.setFillHeight(true);

        VBox weather = panel("☀  Live Farm Weather");
        weather.setPrefWidth(225);
        weather.setMinHeight(145);
        weather.getChildren().addAll(
            heading("28°C"),
            subheading("Partly Cloudy"),
            subheading("Pune, Maharashtra")
        );
        weather.setOnMouseClicked(e -> switchView("weather"));
        weather.setCursor(javafx.scene.Cursor.HAND);

        VBox farm = panel("🚜  My Farm");
        farm.setPrefWidth(225);
        farm.setMinHeight(145);
        farm.getChildren().addAll(
            heading("6.4 Acres"),
            subheading("Patil Agro Estate"),
            subheading("4 Crops · Active"),
            actionButton("View Farm Details  →", () -> switchView("farm"))
        );

        VBox myCrops = panel("🌱  My Crops");
        myCrops.setPrefWidth(330);
        myCrops.setMinHeight(145);

        HBox cropTiles = new HBox(10);
        cropTiles.setAlignment(Pos.CENTER_LEFT);
        cropTiles.getChildren().addAll(
            createMiniCropTile(crops.get(0)),
            createMiniCropTile(crops.get(3)),
            createMiniCropTile(crops.get(1))
        );
        myCrops.getChildren().add(cropTiles);
        myCrops.setOnMouseClicked(e -> switchView("crops"));
        myCrops.setCursor(javafx.scene.Cursor.HAND);

        HBox.setHgrow(weather, Priority.ALWAYS);
        HBox.setHgrow(farm, Priority.ALWAYS);
        HBox.setHgrow(myCrops, Priority.ALWAYS);
        topCards.getChildren().addAll(weather, farm, myCrops);

        // MIDDLE ROW: CROP HEALTH, GROWTH TRACKER AND AI ASSISTANT
        HBox middleCards = new HBox(16);
        middleCards.setAlignment(Pos.CENTER);

        VBox health = panel("🌿  Crop Health");
        health.setPrefWidth(235);
        health.setMinHeight(190);

        Label healthValue = heading("92%  Healthy");
        healthValue.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + green + ";"
        );
        ProgressBar healthProgress = new ProgressBar(0.92);
        healthProgress.setMaxWidth(Double.MAX_VALUE);
        healthProgress.setPrefHeight(16);
        health.getChildren().addAll(
            healthValue,
            healthProgress,
            subheading("Your crops are in good condition.")
        );
        health.setOnMouseClicked(e -> switchView("monitoring"));
        health.setCursor(javafx.scene.Cursor.HAND);

        VBox growth = panel("📈  Growth Tracker");
        growth.setPrefWidth(330);
        growth.setMinHeight(190);
        growth.getChildren().addAll(
            subheading("Live crop growth progress"),
            subheading("Loading crops...")
        );
        loadGrowthForHome(growth);
        growth.setOnMouseClicked(e -> switchView("growth"));
        growth.setCursor(javafx.scene.Cursor.HAND);

        VBox assistant = panel("🤖  Central AI Farming Assistant");
        assistant.setPrefWidth(235);
        assistant.setMinHeight(190);
        assistant.getChildren().addAll(
            heading("Your Complete Farming Support"),
            subheading("Get crop advice, recommendations and farming support in one place."),
            actionButton("Explore AI Help  →", () -> switchView("centralAI"))
        );

        HBox.setHgrow(health, Priority.ALWAYS);
        HBox.setHgrow(growth, Priority.ALWAYS);
        HBox.setHgrow(assistant, Priority.ALWAYS);
        middleCards.getChildren().addAll(health, growth, assistant);

        // BOTTOM ROW: QUICK ACTIONS AND RECENT TASKS
        HBox bottomCards = new HBox(16);
        bottomCards.setAlignment(Pos.CENTER);

        VBox quickActions = panel("⚡  Quick Actions");
        quickActions.setPrefWidth(460);
        quickActions.setMinHeight(165);

        GridPane actionsGrid = new GridPane();
        actionsGrid.setHgap(10);
        actionsGrid.setVgap(10);
        actionsGrid.setAlignment(Pos.CENTER);
        actionsGrid.add(createQuickAction(
            "M7 20h10 M10 20c5.5-2.5 8-7 8-12-5 0-9.5 2.5-11 7-1.5-2-3.5-3-6-3 0 4 2.5 7 7 8",
            "Plan Cultivation", () -> switchView("planning")), 0, 0);
        actionsGrid.add(createQuickAction(
            "M6 7h12l1 13H5L6 7Z M9 7a3 3 0 0 1 6 0",
            "Marketplace", () -> switchView("marketplace")), 1, 0);
        actionsGrid.add(createQuickAction(
            "M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M10 11a4 4 0 1 0 0-8 M20 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75",
            "Find Experts", () -> switchView("experts")), 2, 0);
        actionsGrid.add(createQuickAction(
            "M3 3v18h18 M18 17V9 M13 17V5 M8 17v-3",
            "Track Growth", () -> switchView("growth")), 3, 0);
        quickActions.getChildren().add(actionsGrid);

        VBox recentTasks = panel("📋  Recent Tasks");
        recentTasks.setPrefWidth(350);
        recentTasks.setMinHeight(165);
        recentTasks.getChildren().addAll(
            subheading("○  Check crop health for Dragon Fruit"),
            subheading("○  Review market prices"),
            subheading("○  Watering reminder - Mushroom Farm"),
            actionButton("View All Notifications  →",
                () -> switchView("notifications"))
        );

        HBox.setHgrow(quickActions, Priority.ALWAYS);
        HBox.setHgrow(recentTasks, Priority.ALWAYS);
        bottomCards.getChildren().addAll(quickActions, recentTasks);

        contentArea.getChildren().addAll(
            topCards,
            middleCards,
            bottomCards
        );
    }

    private VBox createMiniCropTile(CropInfo crop) {

        VBox tile = new VBox(6);
        tile.setAlignment(Pos.CENTER);
        tile.setPadding(new Insets(7));
        tile.setPrefWidth(88);
        tile.setCursor(javafx.scene.Cursor.HAND);
        tile.setStyle(KrushiNextTheme.CROP_TILE_STYLE);

        Image image = loadCropImage(crop.image);
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(66);
            imageView.setFitHeight(58);
            imageView.setPreserveRatio(false);
            tile.getChildren().add(imageView);
        } else {
            Label placeholder = new Label("🌱");
            placeholder.setStyle("-fx-font-size: 28px;");
            tile.getChildren().add(placeholder);
        }

        Label name = new Label(crop.name);
        name.setWrapText(true);
        name.setMaxWidth(72);
        name.setAlignment(Pos.CENTER);
        name.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        tile.getChildren().add(name);
        tile.setOnMouseClicked(e -> showCropDetails(crop));

        tile.setOnMouseEntered(e ->
            tile.setStyle(KrushiNextTheme.CROP_TILE_HOVER_STYLE)
        );
        tile.setOnMouseExited(e ->
            tile.setStyle(KrushiNextTheme.CROP_TILE_STYLE)
        );

        return tile;
    }

    private VBox createGrowthRow(String cropName, double progress) {

        VBox row = new VBox(5);
        HBox labels = new HBox();
        labels.setAlignment(Pos.CENTER_LEFT);

        Label name = subheading(cropName);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label percent = new Label((int) (progress * 100) + "%");
        percent.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        labels.getChildren().addAll(name, spacer, percent);

        ProgressBar bar = new ProgressBar(progress);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(9);

        row.getChildren().addAll(labels, bar);
        return row;
    }

    private void loadGrowthForHome(VBox growthPanel) {
        if (growthController == null) {
            growthPanel.getChildren().setAll(
                subheading("Please login again to load growth records.")
            );
            return;
        }

        Task<List<GrowthController.CropGrowth>> task = new Task<>() {
            @Override
            protected List<GrowthController.CropGrowth> call() {
                return growthController.loadCrops();
            }
        };

        task.setOnSucceeded(event -> {
            List<GrowthController.CropGrowth> crops = task.getValue();
            growthPanel.getChildren().removeIf(
                    node -> node instanceof Label
                            && ((Label) node).getText().equals("Loading crops...")
            );

            if (crops.isEmpty()) {
                String error = growthController.getErrorMessage();
                growthPanel.getChildren().add(
                        subheading(error == null
                                ? "No crop records yet."
                                : "Could not load crop records: " + error)
                );
                return;
            }

            growthPanel.getChildren().addAll(
                    crops.stream()
                            .limit(3)
                            .map(crop -> createGrowthRow(
                                    crop.getCropName(),
                                    crop.getProgress()))
                            .toList()
            );
        });

        task.setOnFailed(event -> {
            Throwable failure = task.getException();
            String message = failure == null || failure.getMessage() == null
                    ? "Unable to load growth records."
                    : "Unable to load growth records: " + failure.getMessage();
            growthPanel.getChildren().setAll(subheading(message));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadGrowthRecords(
            VBox cropsPanel,
            HBox overviewCards) {
        if (growthController == null) {
            cropsPanel.getChildren().add(
                    subheading("Please login again to load growth records.")
            );
            return;
        }

        Task<List<GrowthController.CropGrowth>> task = new Task<>() {
            @Override
            protected List<GrowthController.CropGrowth> call() {
                return growthController.loadCrops();
            }
        };

        task.setOnSucceeded(event -> {
            List<GrowthController.CropGrowth> crops = task.getValue();

            if (crops.isEmpty()) {
                String error = growthController.getErrorMessage();
                cropsPanel.getChildren().add(
                        subheading(error == null
                                ? "No saved crop progress records."
                                : "Could not load crop records: " + error)
                );
                return;
            }

            int healthy = 0;
            int attention = 0;

            for (GrowthController.CropGrowth crop : crops) {
                VBox cropCard = new VBox(8);
                cropCard.getChildren().addAll(
                        heading(crop.getCropName()),
                        subheading("Stage: "
                                + (crop.getStage().isBlank()
                                        ? "Not specified"
                                        : crop.getStage())),
                        subheading("Health: "
                                + (crop.getHealth().isBlank()
                                        ? "Growing Normally"
                                        : crop.getHealth())),
                        subheading("Growth Progress: "
                                + (int) (crop.getProgress() * 100) + "%")
                );

                ProgressBar progressBar =
                        new ProgressBar(crop.getProgress());
                progressBar.setMaxWidth(Double.MAX_VALUE);
                cropCard.getChildren().add(progressBar);
                cropsPanel.getChildren().add(cropCard);

                if ("Need Attention".equals(crop.getHealth())
                        || "Critical".equals(crop.getHealth())) {
                    attention++;
                } else {
                    healthy++;
                }
            }

            if (overviewCards.getChildren().size() == 3) {
                VBox active = (VBox) overviewCards.getChildren().get(0);
                VBox healthyCard = (VBox) overviewCards.getChildren().get(1);
                VBox attentionCard = (VBox) overviewCards.getChildren().get(2);

                active.getChildren().set(0, heading(
                        String.format("%02d", crops.size())));
                healthyCard.getChildren().set(0, heading(
                        String.format("%02d", healthy)));
                attentionCard.getChildren().set(0, heading(
                        String.format("%02d", attention)));
            }
        });

        task.setOnFailed(event -> {
            Throwable failure = task.getException();
            String message = failure == null || failure.getMessage() == null
                    ? "Unable to load growth records."
                    : "Unable to load growth records: " + failure.getMessage();
            cropsPanel.getChildren().add(subheading(message));
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private VBox createQuickAction(String icon, String title, Runnable callback) {

        VBox actionCard = new VBox(7);
        actionCard.setAlignment(Pos.CENTER);
        actionCard.setPadding(new Insets(12, 8, 12, 8));
        actionCard.setPrefWidth(105);
        actionCard.setMinHeight(78);
        actionCard.setCursor(javafx.scene.Cursor.HAND);
        actionCard.setStyle(KrushiNextTheme.QUICK_ACTION_STYLE);

        SVGPath iconGraphic = new SVGPath();
        iconGraphic.setContent(icon);
        iconGraphic.setFill(Color.TRANSPARENT);
        iconGraphic.setStroke(Color.web(darkGreen));
        iconGraphic.setStrokeWidth(1.8);
        iconGraphic.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        iconGraphic.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        iconGraphic.setScaleX(0.9);
        iconGraphic.setScaleY(0.9);

        StackPane iconContainer = new StackPane(iconGraphic);
        iconContainer.setMinSize(42, 42);
        iconContainer.setPrefSize(42, 42);
        iconContainer.setMaxSize(42, 42);
        iconContainer.setStyle(
            "-fx-background-color: " + lightGreen + ";" +
            "-fx-background-radius: 50;" +
            "-fx-border-color: " + KrushiNextTheme.BORDER_GREEN + ";" +
            "-fx-border-radius: 50;" +
            "-fx-border-width: 1;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        actionCard.getChildren().addAll(iconContainer, titleLabel);
        actionCard.setOnMouseClicked(e -> callback.run());

        actionCard.setOnMouseEntered(e -> {
            actionCard.setStyle(KrushiNextTheme.QUICK_ACTION_HOVER_STYLE);
            actionCard.setTranslateY(-3);
        });

        actionCard.setOnMouseExited(e -> {
            actionCard.setStyle(KrushiNextTheme.QUICK_ACTION_STYLE);
            actionCard.setTranslateY(0);
        });

        return actionCard;
    }

    // ================= CROP CARDS =================

    // private VBox createCropCard(CropInfo crop) {

    //     VBox box = new VBox(9);
    //     box.setPadding(new Insets(14));
    //     box.setPrefWidth(230);
    //     box.setMaxWidth(250);

    //     box.setStyle(
    //         "-fx-background-color: " + KrushiNextTheme.WHITE + ";" +
    //         "-fx-background-radius: 10;" +
    //         "-fx-border-color: " + KrushiNextTheme.BORDER_GREEN + ";" +
    //         "-fx-border-radius: 10;" +
    //         "-fx-cursor: hand;"
    //     );

    //     Image image = loadCropImage(crop.image);

    //     if (image != null) {

    //         ImageView imageView = new ImageView(image);
    //         imageView.setFitWidth(200);
    //         imageView.setFitHeight(130);
    //         imageView.setPreserveRatio(false);

    //         box.getChildren().add(imageView);

    //     } else {

    //         Label missing = new Label("Image not found");
    //         missing.setPrefHeight(130);
    //         box.getChildren().add(missing);
    //     }

    //     Label name = new Label(crop.name);
    //     name.setWrapText(true);
    //     name.setStyle(
    //         "-fx-font-size: 15px;" +
    //         "-fx-font-weight: bold;" +
    //         "-fx-text-fill: " + darkGreen + ";"
    //     );

    //     box.getChildren().addAll(
    //         name,
    //         subheading(crop.season),
    //         subheading("Temperature: " + crop.temperature),
    //         subheading("Market Price: " + crop.price),
    //         subheading("Investment: " + crop.investment),
    //         subheading("Cycle: " + crop.duration)
    //     );

    //     box.setOnMouseClicked(e -> showCropDetails(crop));

    //     return box;
    // }

    // private VBox createCropCard(CropInfo crop) {

    //     VBox box = new VBox(9);
    //     box.setPadding(new Insets(14));

    //     // Compact card size
    //     box.setPrefWidth(230);
    //     box.setMinWidth(230);
    //     box.setMaxWidth(230);

    //     box.setPrefHeight(340);
    //     box.setMinHeight(340);
    //     box.setMaxHeight(340);

    //     // Apply common KrushiNext card theme
    //     KrushiNextTheme.applyCard(box);

    //     box.setStyle(
    //         KrushiNextTheme.CARD_STYLE +
    //         "-fx-cursor: hand;"
    //     );

    //     Image image = loadCropImage(crop.image);

    //     if (image != null) {

    //         ImageView imageView = new ImageView(image);
    //         imageView.setFitWidth(200);
    //         imageView.setFitHeight(130);
    //         imageView.setPreserveRatio(false);

    //         box.getChildren().add(imageView);

    //     } else {

    //         Label missing = new Label("Image not found");
    //         missing.setPrefHeight(130);
    //         box.getChildren().add(missing);
    //     }

    //     Label name = new Label(crop.name);
    //     name.setWrapText(true);
    //     name.setStyle(
    //         "-fx-font-size: 15px;" +
    //         "-fx-font-weight: bold;" +
    //         "-fx-text-fill: " + darkGreen + ";"
    //     );

    //     box.getChildren().addAll(
    //         name,
    //         subheading(crop.season),
    //         subheading("Temperature: " + crop.temperature),
    //         subheading("Market Price: " + crop.price),
    //         subheading("Investment: " + crop.investment),
    //         subheading("Cycle: " + crop.duration)
    //     );

    //     box.setOnMouseClicked(e -> showCropDetails(crop));

    //     return box;
    // }

    private VBox createCropCard(CropInfo crop) {

        VBox box = new VBox(9);
        box.setPadding(new Insets(14));

        // Fixed compact card dimensions
        box.setPrefSize(230, 340);
        box.setMinSize(230, 340);
        box.setMaxSize(230, 340);

        // Shared KrushiNext card style
        applyGlassCard(box);

        box.setCursor(javafx.scene.Cursor.HAND);

        Image image = loadCropImage(crop.image);

        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(200);
            imageView.setFitHeight(130);
            imageView.setPreserveRatio(false);

            box.getChildren().add(imageView);
        } else {
            Label missing = new Label("Image not found");
            missing.setPrefHeight(130);
            box.getChildren().add(missing);
        }

        Label name = new Label(crop.name);
        name.setWrapText(true);
        name.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        box.getChildren().addAll(
            name,
            subheading("Variety: " + crop.variety),
            subheading("Available Stock: " + crop.stock),
            subheading("Market Price: " + crop.price),
            subheading(crop.season),
            subheading("Growing Duration: " + crop.duration)
        );

        box.setOnMouseClicked(e -> showCropDetails(crop));

        return box;
    }



        // ================= SHOW ALL CROPS =================

        
    private void showCrops() {

        contentArea.getChildren().clear();

        contentArea.getChildren().addAll(
            heading("Explore All Crops"),
            subheading("Select any crop to view its complete cultivation information.")
        );

        Button back = actionButton(
            "← Back to Dashboard",
            () -> switchView("home")
        );

        contentArea.getChildren().add(back);

        // GridPane grid = new GridPane();

        // grid.setHgap(15);
        // grid.setVgap(15);

        // // Center all crop cards
        // grid.setAlignment(Pos.CENTER);
        GridPane grid = new GridPane();

            grid.setHgap(18);
            grid.setVgap(18);

            // Keep crop cards compact and aligned to the left
           // grid.setAlignment(Pos.TOP_LEFT);
           // grid.setMaxWidth(760);
           grid.setAlignment(Pos.CENTER);
          grid.setMaxWidth(Double.MAX_VALUE);
            grid.setMinWidth(0);

        grid.add(subheading("Loading crops from nursery catalogue…"), 0, 0);
        contentArea.getChildren().add(grid);

        nurseryProductController.fetchProducts(products -> Platform.runLater(() -> {
            grid.getChildren().clear();
            if (products.isEmpty()) {
                grid.add(subheading("No nursery products are available right now."), 0, 0);
                return;
            }
            int index = 0;
            for (var entry : products.entrySet()) {
                CropInfo crop = new CropInfo(entry.getKey(), entry.getValue());
                grid.add(createCropCard(crop), index % 3, index / 3);
                index++;
            }
        }), error -> Platform.runLater(() -> {
            grid.getChildren().clear();
            String message = error == null || error.getMessage() == null
                    ? "Crops could not be loaded from Firebase. Please check your connection and try again."
                    : "Crops could not be loaded from Firebase: " + error.getMessage();
            grid.add(subheading(message), 0, 0);
        }));
    }


    // ================= CROP DETAILS PAGE =================

    private void showCropDetails(CropInfo crop) {

        contentArea.getChildren().clear();

        contentArea.getChildren().add(
            actionButton("← Back to Crops", () -> showCrops())
        );

        contentArea.getChildren().addAll(
            heading(crop.name),
            subheading("Complete Crop Cultivation Guide")
        );

        Image image = loadCropImage(crop.image);

        if (image != null) {

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(650);
            imageView.setFitHeight(280);
            imageView.setPreserveRatio(false);

            contentArea.getChildren().add(imageView);
        }

        VBox overview = panel("🌱 Crop Overview");

        overview.getChildren().addAll(
            subheading(crop.description),
            subheading("Variety: " + crop.variety),
            subheading("Available Stock: " + crop.stock),
            subheading("Growing Season: " + crop.season),
            subheading("Temperature: " + crop.temperature),
            subheading("Market Price: " + crop.price),
            subheading("Growing Duration: " + crop.duration)
        );

        VBox requirements = panel("🌍 Soil & Climate Requirements");

        requirements.getChildren().addAll(
            subheading("Soil: " + crop.soil),
            subheading("Water: " + crop.water),
            subheading("Sunlight: " + crop.sunlight),
            subheading("Temperature: " + crop.temperature)
        );

        VBox growing = panel("🚜 Cultivation Method");

        growing.getChildren().add(
            subheading(crop.cultivation)
        );

        VBox harvest = panel("🌾 Harvesting Information");

        harvest.getChildren().add(
            subheading(crop.harvesting)
        );

        VBox note = panel("💡 Important Note");

        note.getChildren().add(
            subheading("Growing results depend on location, crop variety, soil conditions, management and market demand. Check local agricultural guidance before investing.")
        );

        contentArea.getChildren().addAll(
            overview, requirements, growing, harvest, note
        );

                Button buyNowButton = actionButton(
            "Buy Now",
            () -> showCheckout(crop)
        );

        contentArea.getChildren().add(buyNowButton);
    }

    // ================= IMAGE LOADING =================

    private Image loadCropImage(String fileName) {

        if (fileName == null || fileName.isBlank()) return null;
        if (fileName.startsWith("https://") || fileName.startsWith("http://")) {
            return new Image(fileName, true);
        }

        try (InputStream stream =
            getClass().getResourceAsStream("/assets/" + fileName)) {

            if (stream == null) {
                System.out.println("Image not found: " + fileName);
                return null;
            }

            return new Image(stream);

        } catch (Exception e) {

            System.out.println("Unable to load image: " + fileName);
            return null;
        }
    }

    // ================= CHECKOUT FLOW =================

// STEP 1 - ORDER SUMMARY

private void showCheckout(CropInfo crop) {

    contentArea.getChildren().setAll(
        createCheckoutTracker(1),
        heading("Order Summary"),
        subheading("Loading selected crop from Firestore…")
    );
    if (crop.productId == null || crop.productId.isBlank()) {
        showMessage("Product Unavailable", "Select a crop from Explore Crops to place an order.");
        showCrops();
        return;
    }

    orderController.loadSelectedProduct(crop.productId, (product, error) -> Platform.runLater(() -> {
        if (error != null || product == null) {
            showMessage("Product Unavailable", "This crop could not be loaded from Firebase. It may have been removed.");
            showCrops();
            return;
        }
        showCheckoutSummary(new CropInfo(crop.productId, product));
    }));
}

private void showCheckoutSummary(CropInfo crop) {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        createCheckoutTracker(1),
        heading("Order Summary"),
        subheading("Review your selected crop before continuing.")
    );

    Image image = loadCropImage(crop.image);

    if (image != null) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(300);
        imageView.setFitHeight(200);
        imageView.setPreserveRatio(true);

        contentArea.getChildren().add(imageView);
    }

    VBox summary = panel("🛒 Selected Crop");

    summary.getChildren().addAll(
        subheading("Crop Name: " + crop.name),
        subheading("Variety: " + crop.variety),
        subheading("Price: " + crop.price),
        subheading("Available Stock: " + crop.stock),
        subheading("Growing Duration: " + crop.duration)
    );

    contentArea.getChildren().add(summary);

    Button cancelButton = actionButton(
        "Cancel",
        () -> showCropDetails(crop)
    );

    Button continueButton = actionButton(
        "Continue →",
        () -> showCheckoutAddress(crop)
    );

    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.getChildren().addAll(cancelButton, continueButton);

    contentArea.getChildren().add(buttonBox);
}


// STEP 2 - BUYER DETAILS

private void showCheckoutAddress(CropInfo crop) {

    showCheckoutAddress(crop, "", "", "", "");
}

private void showCheckoutAddress(
    CropInfo crop,
    String name,
    String mobile,
    String address,
    String city
) {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        createCheckoutTracker(2),
        heading("Delivery Details"),
        subheading("Confirm your buyer and delivery information.")
    );

    VBox details = panel("👤 Buyer Information");

    TextField buyerName = new TextField(name);
    buyerName.setPromptText("Buyer Name");
    buyerName.setEditable(true);

    TextField buyerMobile = new TextField(mobile);
    buyerMobile.setPromptText("Mobile Number");
    buyerMobile.setEditable(true);

    TextField buyerAddress = new TextField(address);
    buyerAddress.setPromptText("Delivery Address");
    buyerAddress.setEditable(true);

    TextField buyerCity = new TextField(city);
    buyerCity.setPromptText("City");
    buyerCity.setEditable(true);
    // Use the same input styling as the other dashboard fields.
    applyInputStyle(buyerName);
    applyInputStyle(buyerMobile);
    applyInputStyle(buyerAddress);
    applyInputStyle(buyerCity);

    Button editButton = new Button("✎ Change Details");

        KrushiNextTheme.applyPrimaryButton(editButton);

        editButton.setOnAction(e -> {

            boolean editable = buyerName.isEditable();

            buyerName.setEditable(!editable);
            buyerMobile.setEditable(!editable);
            buyerAddress.setEditable(!editable);
            buyerCity.setEditable(!editable);

            editButton.setText(
                editable ? "✎ Change Details" : "✓ Save Details"
            );
        });

    details.getChildren().addAll(
        subheading("Full Name"),
        buyerName,
        subheading("Mobile Number"),
        buyerMobile,
        subheading("Delivery Address"),
        buyerAddress,
        subheading("City"),
        buyerCity,
        editButton
    );

    contentArea.getChildren().add(details);

    Button cancelButton = actionButton(
    "Cancel",
    () -> showCropDetails(crop)
);

    Button continueButton = actionButton(
        "Continue →",
        () -> showCheckoutPayment(
            crop,
            buyerName.getText(),
            buyerMobile.getText(),
            buyerAddress.getText(),
            buyerCity.getText()
        )
    );

    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);

    continueButton.setOnAction(e -> {
        String enteredName = buyerName.getText().trim();
        String enteredMobile = buyerMobile.getText().trim();
        String enteredAddress = buyerAddress.getText().trim();
        String enteredCity = buyerCity.getText().trim();
        String digits = enteredMobile.replaceAll("\\D", "");
        if (enteredName.isBlank() || enteredMobile.isBlank()
                || enteredAddress.isBlank() || enteredCity.isBlank()) {
            showMessage("Missing Delivery Details", "Enter your full name, mobile number, delivery address and city.");
            return;
        }
        if (digits.length() < 10 || digits.length() > 15) {
            showMessage("Invalid Mobile Number", "Enter a valid mobile number with 10 to 15 digits.");
            return;
        }
        showCheckoutPayment(crop, enteredName, enteredMobile, enteredAddress, enteredCity);
    });
    buttonBox.getChildren().addAll(
        cancelButton,
        continueButton
    );

    contentArea.getChildren().add(buttonBox);
}


// STEP 3 - PAYMENT METHOD

private void showCheckoutPayment(
    CropInfo crop,
    String name,
    String mobile,
    String address,
    String city
) {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        createCheckoutTracker(3),
        heading("Payment Method"),
        subheading("Select your preferred payment method.")
    );

    VBox paymentBox = panel("💳 Choose Payment Method");

    ComboBox<String> paymentChoice = new ComboBox<>();

    paymentChoice.getItems().addAll(
        "UPI",
        "Debit / Credit Card",
        "Cash on Delivery"
    );

    paymentChoice.setValue("UPI");
    paymentChoice.setMaxWidth(Double.MAX_VALUE);
    applyInputStyle(paymentChoice);

    paymentBox.getChildren().addAll(
        subheading("Available Payment Options"),
        paymentChoice
    );

    contentArea.getChildren().add(paymentBox);

    Button backButton = actionButton(
        "← Back",
        () -> showCheckoutAddress(crop, name, mobile, address, city)
    );

    Button continueButton = actionButton(
        "Continue →",
        () -> showCheckoutConfirm(
            crop,
            name,
            mobile,
            address,
            city,
            paymentChoice.getValue()
        )
    );

    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.getChildren().addAll(backButton, continueButton);

    contentArea.getChildren().add(buttonBox);
}


// STEP 4 - CONFIRM ORDER

private void showCheckoutConfirm(
    CropInfo crop,
    String name,
    String mobile,
    String address,
    String city,
    String payment
) {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        createCheckoutTracker(4),
        heading("Confirm Your Order"),
        subheading("Review all details before placing your order.")
    );

    VBox order = panel("📦 Order Details");

    order.getChildren().addAll(
        subheading("Crop: " + crop.name),
        subheading("Variety: " + crop.variety),
        subheading("Price: " + crop.price),
        subheading("Growing Duration: " + crop.duration),
        subheading("Buyer Name: " + name),
        subheading("Mobile: " + mobile),
        subheading("Address: " + address),
        subheading("City: " + city),
        subheading("Payment Method: " + payment),
        subheading("Payment Status: Pending until payment is verified")
    );

    contentArea.getChildren().add(order);

    Button backButton = actionButton(
        "← Back",
        () -> showCheckoutPayment(
            crop, name, mobile, address, city
        )
    );

    Button confirmButton = actionButton("Confirm Order", () -> { });

    confirmButton.setOnAction(e -> {
        if (confirmingOrder) return;
        confirmingOrder = true;
        confirmButton.setDisable(true);
        confirmButton.setText("Saving Order…");

        OrderModel newOrder = new OrderModel();
        newOrder.setProductId(crop.productId);
        newOrder.setNurseryId(crop.nurseryUid);
        newOrder.setFarmerId(farmerId);
        newOrder.setCropName(crop.name);
        newOrder.setCropImageUrl(crop.image);
        newOrder.setCropPrice(crop.numericPrice);
        newOrder.setCropVariety(crop.variety);
        newOrder.setGrowingDuration(crop.duration);
        newOrder.setBuyerName(name);
        newOrder.setMobileNumber(mobile);
        newOrder.setDeliveryAddress(address);
        newOrder.setCity(city);
        newOrder.setPaymentMethod(payment);
        newOrder.setPaymentStatus("Pending");
        newOrder.setOrderStatus("Pending");

        try {
            orderController.confirmOrder(newOrder, (savedOrder, error) -> Platform.runLater(() -> {
                confirmingOrder = false;
                if (error != null || savedOrder == null) {
                    confirmButton.setDisable(false);
                    confirmButton.setText("Confirm Order");
                    showMessage("Order Not Saved", error == null ? "Firebase did not confirm the order." : error.getMessage());
                    return;
                }
                myOrders.add(new OrderInfo(savedOrder.getOrderId(), crop, name, mobile,
                    address, city, payment));
                showMessage("Order Confirmed", "Your order was saved to Firebase.\nOrder ID: " + savedOrder.getOrderId());
                showMyOrders();
            }));
        } catch (RuntimeException error) {
            confirmingOrder = false;
            confirmButton.setDisable(false);
            confirmButton.setText("Confirm Order");
            showMessage("Order Not Saved", error.getMessage());
        }
    });

    HBox buttonBox = new HBox(15);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.getChildren().addAll(backButton, confirmButton);

    contentArea.getChildren().add(buttonBox);
}


// ================= MY ORDERS =================

private void showMyOrders() {
    myOrdersPageVisible = true;
    cropReviewFormOpen = false;
    contentArea.getChildren().setAll(
        heading("My Orders"),
        subheading("Loading your Firebase orders…")
    );
    if (farmerId == null || farmerId.isBlank()) {
        contentArea.getChildren().setAll(
            heading("My Orders"),
            subheading("Sign in again to view orders associated with your farmer account.")
        );
        addBackButton();
        return;
    }
    startMyOrdersListeners();
    renderMyOrders();
}

private void startMyOrdersListeners() {
    boolean startingFromClosed = myOrdersListener == null
        && deliveryStatusesListener == null && farmerFeedbackListener == null;
    long generation = startingFromClosed
        ? ++myOrdersListenerGeneration : myOrdersListenerGeneration;
    if (myOrdersListener == null) {
        try {
            myOrdersListener = orderController.listenToFarmerOrders(farmerId,
                orders -> Platform.runLater(() -> {
                    if (generation != myOrdersListenerGeneration || !myOrdersPageVisible) return;
                    myOrders.clear();
                    if (orders != null) {
                        for (OrderModel order : orders) {
                            OrderInfo info = new OrderInfo(order);
                            String deliveryStatus = deliveryStatusesByOrderId.get(info.orderId);
                            if (deliveryStatus != null) info.status = deliveryStatus;
                            myOrders.add(info);
                            resolveOrderNursery(info, generation);
                        }
                    }
                    if (!cropReviewFormOpen) renderMyOrders();
                }),
                error -> Platform.runLater(() -> {
                    if (generation != myOrdersListenerGeneration || !myOrdersPageVisible) return;
                    contentArea.getChildren().setAll(
                        heading("My Orders"),
                        subheading("Orders could not be loaded from Firebase. "
                            + (error.getMessage() == null ? "Please try again." : error.getMessage()))
                    );
                    addBackButton();
                }));
        } catch (RuntimeException error) {
            contentArea.getChildren().setAll(
                heading("My Orders"),
                subheading("Orders could not be loaded from Firebase. "
                    + (error.getMessage() == null ? "Please try again." : error.getMessage()))
            );
            addBackButton();
        }
    }

    if (deliveryStatusesListener == null) {
        try {
            deliveryStatusesListener = cropFeedbackController.listenToFarmerDeliveryStatuses(farmerId,
                statuses -> Platform.runLater(() -> {
                    if (generation != myOrdersListenerGeneration || !myOrdersPageVisible) return;
                    deliveryStatusesByOrderId.clear();
                    deliveryStatusesByOrderId.putAll(statuses);
                    for (OrderInfo order : myOrders) {
                        String status = deliveryStatusesByOrderId.get(order.orderId);
                        if (status != null) order.status = status;
                    }
                    if (!cropReviewFormOpen) renderMyOrders();
                }),
                error -> Platform.runLater(() -> {
                    if (generation == myOrdersListenerGeneration && myOrdersPageVisible) {
                        showMessage("Delivery updates", error.getMessage() == null
                            ? "Could not load live delivery status." : error.getMessage());
                    }
                }));
        } catch (RuntimeException error) {
            showMessage("Delivery updates", error.getMessage() == null
                ? "Could not connect to live delivery status." : error.getMessage());
        }
    }

    if (farmerFeedbackListener == null) {
        try {
            farmerFeedbackListener = cropFeedbackController.listenToFarmerFeedback(farmerId,
                feedback -> Platform.runLater(() -> {
                    if (generation != myOrdersListenerGeneration || !myOrdersPageVisible) return;
                    reviewsByOrderId.clear();
                    for (CropFeedbackModel review : feedback) {
                        reviewsByOrderId.put(review.getOrderId(), review);
                    }
                    if (!cropReviewFormOpen) renderMyOrders();
                }),
                error -> Platform.runLater(() -> {
                    if (generation == myOrdersListenerGeneration && myOrdersPageVisible) {
                        showMessage("Crop feedback", error.getMessage() == null
                            ? "Could not load submitted feedback." : error.getMessage());
                    }
                }));
        } catch (RuntimeException error) {
            showMessage("Crop feedback", error.getMessage() == null
                ? "Could not connect to crop feedback." : error.getMessage());
        }
    }
}

private void stopMyOrdersListeners() {
    myOrdersListenerGeneration++;
    if (myOrdersListener != null) {
        myOrdersListener.remove();
        myOrdersListener = null;
    }
    if (deliveryStatusesListener != null) {
        deliveryStatusesListener.remove();
        deliveryStatusesListener = null;
    }
    if (farmerFeedbackListener != null) {
        farmerFeedbackListener.remove();
        farmerFeedbackListener = null;
    }
    deliveryStatusesByOrderId.clear();
    reviewsByOrderId.clear();
    nurseryLookupInFlight.clear();
    myOrdersPageVisible = false;
    cropReviewFormOpen = false;
}

private void resolveOrderNursery(OrderInfo order, long generation) {
    if (order.productId == null || order.productId.isBlank()
            || order.nurseryId != null && !order.nurseryId.isBlank()
                && order.nurseryName != null && !order.nurseryName.isBlank()) return;
    CropFeedbackModel.NurseryIdentity cached = nurseryByProductId.get(order.productId);
    if (cached != null) {
        order.nurseryId = cached.nurseryId();
        order.nurseryName = cached.nurseryName();
        return;
    }
    if (!nurseryLookupInFlight.add(order.productId)) return;
    cropFeedbackController.resolveNurseryForProduct(order.productId, (identity, error) ->
        Platform.runLater(() -> {
            nurseryLookupInFlight.remove(order.productId);
            if (generation != myOrdersListenerGeneration || !myOrdersPageVisible) return;
            if (error != null || identity == null) {
                order.nurseryName = "Nursery details unavailable";
                if (!cropReviewFormOpen) renderMyOrders();
                return;
            }
            nurseryByProductId.put(order.productId, identity);
            for (OrderInfo current : myOrders) {
                if (order.productId.equals(current.productId)) {
                    current.nurseryId = identity.nurseryId();
                    current.nurseryName = identity.nurseryName();
                }
            }
            if (!cropReviewFormOpen) renderMyOrders();
        }));
}

private void renderMyOrders() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("My Orders"),
        subheading("View and track all the crops you have ordered.")
    );

    addBackButton();

    if (myOrders.isEmpty()) {
        VBox emptyCard = panel("📦 No Orders Yet");
        emptyCard.getChildren().addAll(
            heading("Your orders will appear here."),
            subheading("When you place an order from Explore Crops, it will be listed in this section.")
        );
        contentArea.getChildren().add(emptyCard);
        return;
    }

    contentArea.getChildren().add(
        subheading("Total Orders: " + myOrders.size())
    );

    for (int i = myOrders.size() - 1; i >= 0; i--) {

        OrderInfo order = myOrders.get(i);

        VBox orderCard = new VBox(12);
        orderCard.setPadding(new Insets(18));
        applyGlassCard(orderCard);

        HBox orderHeader = new HBox(10);
        orderHeader.setAlignment(Pos.CENTER_LEFT);

        Label orderId = subheading("Order ID: " + order.orderId);
        Region headerSpace = new Region();
        HBox.setHgrow(headerSpace, Priority.ALWAYS);

        Label status = new Label("● " + order.status);
        status.setStyle(
            "-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;"
        );

        orderHeader.getChildren().addAll(orderId, headerSpace, status);

        HBox productRow = new HBox(18);
        productRow.setAlignment(Pos.CENTER_LEFT);

        Image productImage = loadCropImage(order.image);
        if (productImage != null) {
            ImageView imageView = new ImageView(productImage);
            imageView.setFitWidth(125);
            imageView.setFitHeight(105);
            imageView.setPreserveRatio(true);
            productRow.getChildren().add(imageView);
        } else {
            productRow.getChildren().add(subheading("Crop image unavailable"));
        }

        VBox productDetails = new VBox(7);
        Label productName = heading(order.cropName);
        productName.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        productDetails.getChildren().addAll(
            productName,
            subheading("Price: " + order.price),
            subheading("Quantity: " + order.quantity),
            subheading("Order Date: " + order.orderDate),
            subheading("Nursery: " + (order.nurseryName == null || order.nurseryName.isBlank()
                ? "Loading nursery..." : order.nurseryName)),
            subheading("Payment Method: " + order.payment),
            subheading("Payment Status: " + order.paymentStatus)
        );

        HBox.setHgrow(productDetails, Priority.ALWAYS);
        productRow.getChildren().add(productDetails);

        Button trackButton = actionButton(
            "Track Order  →",
            () -> showOrderTracking(order)
        );

        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);
        buttonRow.getChildren().add(trackButton);

        if ("Delivered".equalsIgnoreCase(order.status)) {
            CropFeedbackModel review = reviewsByOrderId.get(order.orderId);
            if (review == null) {
                buttonRow.getChildren().add(actionButton("Rate This Crop",
                    () -> showCropRatingForm(order)));
            } else {
                Label submitted = subheading("Feedback Submitted");
                submitted.setStyle("-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN
                    + "; -fx-font-weight: bold;");
                productDetails.getChildren().addAll(
                    submitted,
                    subheading("Your rating: " + starText(review.getRating())),
                    subheading("Your feedback: " + review.getFeedback())
                );
            }
        }

        orderCard.getChildren().addAll(
            orderHeader,
            new Separator(),
            productRow,
            subheading("Delivery Address: " + order.address + ", " + order.city),
            buttonRow
        );

        contentArea.getChildren().add(orderCard);
    }
}

private void showCropRatingForm(OrderInfo order) {
    if (!"Delivered".equalsIgnoreCase(order.status)) {
        showMessage("Crop Feedback", "You can rate this crop after the order is Delivered.");
        return;
    }
    if (reviewsByOrderId.containsKey(order.orderId)) {
        showMyOrders();
        return;
    }
    cropReviewFormOpen = true;
    contentArea.getChildren().clear();
    contentArea.getChildren().addAll(
        heading("Rate This Crop"),
        subheading("Order ID: " + order.orderId),
        actionButton("← Back to My Orders", this::showMyOrders)
    );

    VBox reviewCard = panel("Crop Feedback");
    HBox cropHeading = new HBox(14);
    cropHeading.setAlignment(Pos.CENTER_LEFT);
    Image image = loadCropImage(order.image);
    if (image != null) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(105);
        imageView.setFitHeight(90);
        imageView.setPreserveRatio(true);
        cropHeading.getChildren().add(imageView);
    }
    VBox cropDetails = new VBox(6);
    cropDetails.getChildren().addAll(
        heading(order.cropName),
        subheading("Nursery: " + (order.nurseryName == null || order.nurseryName.isBlank()
            ? "Loading nursery..." : order.nurseryName)),
        subheading("Nursery ID: " + (order.nurseryId == null || order.nurseryId.isBlank()
            ? "Resolving from crop product..." : order.nurseryId)),
        subheading("Order ID: " + order.orderId)
    );
    HBox.setHgrow(cropDetails, Priority.ALWAYS);
    cropHeading.getChildren().add(cropDetails);

    final int[] selectedRating = {0};
    HBox stars = new HBox(8);
    Label[] starLabels = new Label[5];
    for (int i = 0; i < 5; i++) {
        final int rating = i + 1;
        Label star = new Label("☆");
        star.setStyle("-fx-font-size: 32px; -fx-text-fill: #D4A017; -fx-cursor: hand;");
        star.setOnMouseClicked(event -> {
            selectedRating[0] = rating;
            for (int j = 0; j < starLabels.length; j++) {
                starLabels[j].setText(j < rating ? "★" : "☆");
            }
        });
        starLabels[i] = star;
        stars.getChildren().add(star);
    }

    TextArea writtenFeedback = new TextArea();
    writtenFeedback.setPromptText("Write feedback about this crop (up to 2000 characters)...");
    writtenFeedback.setWrapText(true);
    writtenFeedback.setPrefRowCount(4);
    Label validation = subheading("Select 1–5 stars and write your feedback.");
    Button submit = actionButton("Submit Feedback", () -> { });
    submit.setOnAction(event -> {
        if (selectedRating[0] < 1 || selectedRating[0] > 5) {
            validation.setText("Please select a rating from 1 to 5 stars.");
            return;
        }
        String text = writtenFeedback.getText() == null ? "" : writtenFeedback.getText().trim();
        if (text.isBlank() || text.length() > 2000) {
            validation.setText("Feedback must contain 1 to 2000 characters.");
            return;
        }
        if (order.documentId == null || order.documentId.isBlank()) {
            validation.setText("This order is missing its Firestore document ID. Please reload My Orders.");
            return;
        }
        submit.setDisable(true);
        submit.setText("Submitting...");
        cropFeedbackController.submitFeedback(order.documentId, farmerId, selectedRating[0], text,
            (saved, error) -> Platform.runLater(() -> {
                if (error != null || !Boolean.TRUE.equals(saved)) {
                    submit.setDisable(false);
                    submit.setText("Submit Feedback");
                    validation.setText(error == null ? "Feedback could not be saved."
                        : error.getMessage());
                    return;
                }
                CropFeedbackModel submittedReview = new CropFeedbackModel();
                submittedReview.setFeedbackId(order.documentId);
                submittedReview.setOrderId(order.orderId);
                submittedReview.setFarmerId(farmerId);
                submittedReview.setFarmerName(order.buyerName);
                submittedReview.setNurseryId(order.nurseryId);
                submittedReview.setNurseryName(order.nurseryName);
                submittedReview.setCropId(order.productId);
                submittedReview.setCropName(order.cropName);
                submittedReview.setCropImageUrl(order.image);
                submittedReview.setRating(selectedRating[0]);
                submittedReview.setFeedback(text);
                submittedReview.setOrderStatus("Delivered");
                reviewsByOrderId.put(order.orderId, submittedReview);
                showMessage("Feedback Submitted", "Your crop rating and feedback were saved.");
                showMyOrders();
            }));
    });
    reviewCard.getChildren().addAll(
        cropHeading,
        subheading("Rate this crop:"),
        stars,
        subheading("Your feedback:"),
        writtenFeedback,
        validation,
        submit
    );
    contentArea.getChildren().add(reviewCard);
}

private String starText(int rating) {
    int safeRating = Math.max(0, Math.min(5, rating));
    return "★".repeat(safeRating) + "☆".repeat(5 - safeRating)
        + " (" + safeRating + "/5)";
}

private void showOrderTracking(OrderInfo order) {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Track Order"),
        subheading("Order ID: " + order.orderId)
    );

    contentArea.getChildren().add(
        actionButton("← Back to My Orders", () -> showMyOrders())
    );

    VBox orderDetails = panel("📦 Order Details");
    orderDetails.getChildren().addAll(
        heading(order.cropName),
        subheading("Price: " + order.price),
        subheading("Quantity: 1"),
        subheading("Order Date: " + order.orderDate),
        subheading("Buyer: " + order.buyerName),
        subheading("Mobile: " + order.mobile),
        subheading("Delivery Address: " + order.address + ", " + order.city),
        subheading("Payment Method: " + order.payment),
        subheading("Current Status: " + order.status)
    );

    VBox tracking = panel("🚚 Delivery Updates");
    tracking.getChildren().addAll(
        subheading("✓  Order Placed  —  " + order.orderDate),
        subheading("○  Order Confirmed  —  Pending"),
        subheading("○  Shipped  —  Pending"),
        subheading("○  Out for Delivery  —  Pending"),
        subheading("○  Delivered  —  Pending"),
        subheading("Your order status will remain at Order Placed until delivery updates are connected.")
    );

    contentArea.getChildren().addAll(orderDetails, tracking);
}

private void showRatingFeedback() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("⭐ Rating & Feedback"),
        subheading("Share your experience with the Nursery.")
    );

    addBackButton();

    VBox feedbackCard = panel("🌱 Nursery Feedback");

    Label nurseryName = heading("Green Valley Nursery");
    Label nurseryId = subheading("Nursery ID: NURSERY001");

    Label ratingLabel = subheading("Rate this Nursery:");

    final int[] selectedRating = {0};

    HBox stars = new HBox(10);
    stars.setAlignment(Pos.CENTER_LEFT);

    Label[] starLabels = new Label[5];

    for (int i = 0; i < 5; i++) {

        final int rating = i + 1;

        Label star = new Label("☆");
        star.setStyle("-fx-font-size: 30px; -fx-text-fill: #D4A017;");

        star.setOnMouseClicked(e -> {
            selectedRating[0] = rating;

            for (int j = 0; j < 5; j++) {
                starLabels[j].setText(j < rating ? "★" : "☆");
            }
        });

        starLabels[i] = star;
        stars.getChildren().add(star);
    }

    TextArea feedbackArea = new TextArea();
    feedbackArea.setPromptText("Write your feedback about this Nursery...");
    feedbackArea.setWrapText(true);
    feedbackArea.setPrefRowCount(4);

    Button submitButton = actionButton("Submit Feedback", () -> {

        if (selectedRating[0] == 0) {
            new Alert(Alert.AlertType.WARNING, "Please select a star rating.").showAndWait();
            return;
        }

        if (feedbackArea.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Please write your feedback.").showAndWait();
            return;
        }

        new Alert(Alert.AlertType.INFORMATION,
    "Thank you! Your feedback has been submitted successfully."
).showAndWait();
        selectedRating[0] = 0;
        feedbackArea.clear();

        for (Label star : starLabels) {
            star.setText("☆");
        }
    });

    feedbackCard.getChildren().addAll(
        nurseryName,
        nurseryId,
        ratingLabel,
        stars,
        subheading("Your Feedback:"),
        feedbackArea,
        submitButton
    );

    contentArea.getChildren().add(feedbackCard);
}


// TOP CHECKOUT PROGRESS TRACKER

private HBox createCheckoutTracker(int currentStep) {

    HBox tracker = new HBox(12);
    tracker.setAlignment(Pos.CENTER);
    tracker.setPadding(new Insets(15));

    String[] steps = {
        "Summary",
        "Address",
        "Payment",
        "Confirm"
    };

    for (int i = 0; i < steps.length; i++) {

        VBox stepBox = new VBox(5);
        stepBox.setAlignment(Pos.CENTER);

        Label number = new Label(
            i + 1 <= currentStep ? "✓" : String.valueOf(i + 1)
        );

        number.setMinSize(30, 30);
        number.setAlignment(Pos.CENTER);

        number.setStyle(
            "-fx-background-color: " +
            (i + 1 <= currentStep ? "#245C40" : "#DCE9D8") + ";" +
            "-fx-text-fill: " +
            (i + 1 <= currentStep ? "white" : "#555555") + ";" +
            "-fx-background-radius: 50%;" +
            "-fx-font-weight: bold;"
        );

        Label stepName = new Label(steps[i]);

        stepName.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " +
            (i + 1 <= currentStep ? "#245C40" : "#777777") + ";"
        );

        stepBox.getChildren().addAll(number, stepName);
        tracker.getChildren().add(stepBox);

        if (i < steps.length - 1) {

            Region line = new Region();

                line.setPrefSize(30, 2);
                line.setMinSize(30, 2);
                line.setMaxSize(30, 2);

                line.setStyle(
                    "-fx-background-color: " +
                    (i + 1 < currentStep ? "#367B50" : "#DCE9D8") + ";"
                );

                tracker.getChildren().add(line);
        }
    }

    return tracker;
}


    // ================= WEATHER PAGE =================

    private void showWeatherDetails() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Weather & Climate Details"),
        subheading("Search any city to get live weather information.")
    );

    addBackButton();

    TextField cityField = new TextField();
    cityField.setPromptText("Enter city name (e.g. Pune, Nashik, Mumbai)");
    cityField.setPrefWidth(300);

    Button searchButton = new Button("Search Weather");

    Label statusLabel = new Label("Enter a city to view live weather.");

    VBox current = panel("Current Weather");
    VBox measurements = panel("Weather Measurements");

    current.getChildren().add(
        subheading("Search for a city to view current weather.")
    );

    measurements.getChildren().add(
        subheading("Weather details will appear here.")
    );

    searchButton.setOnAction(event -> {

        String city = cityField.getText().trim();

        if (city.isEmpty()) {
            statusLabel.setText("Please enter a city name.");
            return;
        }

        searchButton.setDisable(true);
        statusLabel.setText("Fetching live weather...");

        Thread weatherThread = new Thread(() -> {

            try {

                WeatherModel weather =
                    weatherController.getWeatherByCity(city);

                Platform.runLater(() -> {

                    current.getChildren().clear();
                    measurements.getChildren().clear();

                    current.getChildren().addAll(
                        heading(weather.getTemperature() + "°C"),
                        subheading("Location: " + weather.getCity()
                            + ", " + weather.getCountry()),
                        subheading("Feels Like: " + weather.getFeelsLike() + "°C")
                    );

                    measurements.getChildren().addAll(
                        subheading("Humidity: " + weather.getHumidity() + "%"),
                        subheading("Wind Speed: " + weather.getWindSpeed() + " km/h"),
                        subheading("Weather: " + getWeatherDescription(weather.getWeatherCode()))
                    );

                    statusLabel.setText("Live weather updated successfully.");
                    searchButton.setDisable(false);
                });

            } catch (Exception ex) {

                Platform.runLater(() -> {

                    statusLabel.setText(
                        "Unable to fetch weather. Check city name or internet connection."
                    );

                    searchButton.setDisable(false);
                });
            }

        });

        weatherThread.setDaemon(true);
        weatherThread.start();
    });

    HBox searchBox = new HBox(10, cityField, searchButton);
    searchBox.setAlignment(Pos.CENTER_LEFT);

    contentArea.getChildren().addAll(
        searchBox,
        statusLabel,
        current,
        measurements
    );
}

    private String getWeatherDescription(int code) {

    switch (code) {

        case 0:
            return "Clear Sky ☀";

        case 1:
        case 2:
            return "Mainly Clear / Partly Cloudy 🌤";

        case 3:
            return "Overcast ☁";

        case 45:
        case 48:
            return "Foggy 🌫";

        case 51:
        case 53:
        case 55:
            return "Drizzle 🌦";

        case 61:
        case 63:
        case 65:
            return "Rainy 🌧";

        case 71:
        case 73:
        case 75:
            return "Snowfall ❄";

        case 80:
        case 81:
        case 82:
            return "Rain Showers 🌧";

        case 95:
        case 96:
        case 99:
            return "Thunderstorm ⛈";

        default:
            return "Weather Information Unavailable";
    }
}

    // ================= OTHER PAGES =================

    

private void showLand() {

    contentArea.getChildren().clear();

    VBox page = new VBox(18);
    page.setPadding(new Insets(20));
    //page.setStyle("-fx-background-color: " + KrushiNextTheme.CARD_GREEN + ";");
    page.setStyle("-fx-background-color: transparent;");

    Label title = heading("Smart Land Finder");
    Label subtitle = subheading(
        "Find and compare land options that fit your budget and farm needs."
    );

    Button back = actionButton(
        "← Back to Dashboard",
        () -> switchView("home")
    );

    // SEARCH FILTERS
    VBox searchPanel = panel("🔎 Search Your Suitable Land");
    applyLandSearchPanelStyle(searchPanel);

    ComboBox<String> dealBox = new ComboBox<>();
    applyInputStyle(dealBox);
    dealBox.getItems().addAll("Any", "Buy", "Rent");
    dealBox.setValue("Any");
    dealBox.setPromptText("Buy or Rent");
    dealBox.setMaxWidth(Double.MAX_VALUE);

    TextField locationField = new TextField();
    applyInputStyle(locationField);
    locationField.setPromptText("Enter village, city or district");

    TextField areaField = new TextField();
    applyInputStyle(areaField);
    areaField.setPromptText("Required area in acres");

    ComboBox<String> soilBox = new ComboBox<>();
    applyInputStyle(soilBox);
    soilBox.getItems().addAll(
        "Any", "Black Soil", "Red Soil",
        "Sandy Soil", "Clayey Soil", "Loamy Soil"
    );
    soilBox.setValue("Any");
    soilBox.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> waterBox = new ComboBox<>();
    applyInputStyle(waterBox);
    waterBox.getItems().addAll(
        "Any", "Low", "Moderate", "High"
    );
    waterBox.setValue("Any");
    waterBox.setMaxWidth(Double.MAX_VALUE);

    TextField budgetField = new TextField();
    applyInputStyle(budgetField);
    budgetField.setPromptText("Maximum budget in lakhs");

    searchPanel.getChildren().addAll(
        landFieldLabel("Buy or Rent"),
        dealBox,
        landFieldLabel("Location"),
        locationField,
        landFieldLabel("Required Land Area (Acres)"),
        areaField,
        landFieldLabel("Soil Type"),
        soilBox,
        landFieldLabel("Water Availability"),
        waterBox,
        landFieldLabel("Maximum Budget (₹ Lakhs)"),
        budgetField
    );

    Label resultHeading = heading("Smart Land Suggestions");
    Label resultSummary = subheading(
        "Search to load verified, available listings from Firestore."
    );

    GridPane resultsGrid = new GridPane();
    resultsGrid.setHgap(18);
    resultsGrid.setVgap(18);
    resultsGrid.setAlignment(Pos.CENTER);
    resultsGrid.setMaxWidth(Double.MAX_VALUE);

    Label initialResults = new Label(
        "Your search will show matching verified listings from Firestore."
    );
    initialResults.setStyle(
        "-fx-font-size: 15px;" +
        "-fx-text-fill: " + KrushiNextTheme.MUTED_TEXT + ";"
    );
    resultsGrid.add(initialResults, 0, 0);

    // SEARCH BUTTON
    Button searchButton = new Button("🔍 Search Land");

    searchButton.setStyle(
        "-fx-background-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 25;" +
        "-fx-background-radius: 8;"
    );

    searchButton.setOnAction(e -> {

        String location = locationField.getText()
                .trim().toLowerCase();

        String deal = dealBox.getValue();
        String soil = soilBox.getValue();
        String water = waterBox.getValue();

        double requiredArea = 0;
        double maxBudget;

        try {

            if (!areaField.getText().trim().isEmpty()) {
                requiredArea = Double.parseDouble(
                    areaField.getText().trim()
                );
            }

            if (budgetField.getText().trim().isEmpty()) {
                throw new NumberFormatException();
            }

            maxBudget = Double.parseDouble(
                budgetField.getText().trim()
            );

            if (!Double.isFinite(requiredArea)
                    || !Double.isFinite(maxBudget)
                    || requiredArea < 0
                    || maxBudget <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid Input");
            alert.setHeaderText("Enter a valid land area and budget.");
            alert.setContentText(
                "Maximum budget is required and must be greater than zero. " +
                "Land area, when provided, must be zero or greater."
            );
            alert.showAndWait();
            return;
        }

        if (farmerDataController == null) {
            resultSummary.setText(
                "Sign in to search verified land listings."
            );
            showWarning("Please login again to search land listings.");
            return;
        }

        resultsGrid.getChildren().clear();
        resultSummary.setText("Loading verified land listings from Firestore...");
        searchButton.setDisable(true);

        String selectedLocation = location;
        String selectedDeal = deal;
        String selectedSoil = soil;
        String selectedWater = water;
        double selectedArea = requiredArea;
        double selectedBudget = maxBudget;

        Task<List<Map<String, Object>>> task = new Task<>() {
            @Override
            protected List<Map<String, Object>> call() {
                return farmerDataController.loadPublicLandListings();
            }
        };

        task.setOnSucceeded(event -> {
            searchButton.setDisable(false);
            String loadError = farmerDataController.getErrorMessage();
            if (loadError != null) {
                resultSummary.setText("Unable to load land listings.");
                resultsGrid.getChildren().setAll(
                    landResultsMessage("Firestore error: " + loadError)
                );
                return;
            }

            List<Map<String, Object>> records = task.getValue();
            List<LandListing> availableListings = records.stream()
                .map(this::toVerifiedLandListing)
                .filter(java.util.Objects::nonNull)
                .toList();
            int excludedCount = records.size() - availableListings.size();

            if (availableListings.isEmpty()) {
                resultSummary.setText("No verified, available listings found.");
                String message = records.isEmpty()
                    ? "No land listings have been published yet. " +
                        "Ask an administrator to add verified listings."
                    : excludedCount + " Firestore listing record(s) were " +
                        "excluded because they are unavailable, unverified, " +
                        "or missing required details.";
                resultsGrid.getChildren().setAll(
                    landResultsMessage(message)
                );
                return;
            }

            List<LandRecommendation> recommendations = new ArrayList<>();
            for (LandListing listing : availableListings) {
                boolean matches =
                    (selectedDeal.equals("Any")
                        || selectedDeal.equals(listing.deal()))
                    && (selectedLocation.isEmpty()
                        || listing.location().toLowerCase()
                            .contains(selectedLocation))
                    && (selectedSoil.equals("Any")
                        || selectedSoil.equals(listing.soil()))
                    && (selectedWater.equals("Any")
                        || selectedWater.equals(listing.water()))
                    && listing.area() >= selectedArea
                    && listing.price() <= selectedBudget;

                if (matches) {
                    double budgetFit =
                        1 - listing.price() / selectedBudget;
                    double areaFit = selectedArea == 0
                        ? 1
                        : Math.min(listing.area() / selectedArea, 1);
                    double score = budgetFit * 60 + areaFit * 40;
                    recommendations.add(
                        new LandRecommendation(listing, score)
                    );
                }
            }

            recommendations.sort(
                (first, second) ->
                    Double.compare(second.score(), first.score())
            );

            if (recommendations.isEmpty()) {
                resultSummary.setText(
                    "No verified listings match your budget and filters."
                );
                resultsGrid.getChildren().setAll(
                    landResultsMessage(
                        "No verified, available listings match this search. " +
                        "Try changing your location, filters, or budget."
                    )
                );
                return;
            }

            for (int i = 0; i < recommendations.size(); i++) {
                LandRecommendation recommendation = recommendations.get(i);
                resultsGrid.add(
                    createLandCard(
                        recommendation.listing(),
                        String.format(
                            "%.0f%% budget and area fit",
                            recommendation.score()
                        )
                    ),
                    i % 3,
                    i / 3
                );
            }

            resultSummary.setText(
                recommendations.size() + " verified listing" +
                (recommendations.size() == 1 ? "" : "s") +
                " matched your ₹" + selectedBudget +
                " lakh budget, ranked by fit." +
                (excludedCount > 0
                    ? " " + excludedCount +
                        " unavailable, unverified, or incomplete record(s) omitted."
                    : "")
            );
        });

        task.setOnFailed(event -> {
            searchButton.setDisable(false);
            resultSummary.setText("Unable to load land listings.");
            resultsGrid.getChildren().setAll(
                landResultsMessage(
                    "Unable to load land listings: " +
                    task.getException().getMessage()
                )
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    });

    searchPanel.getChildren().add(searchButton);

    page.getChildren().addAll(
        title,
        subtitle,
        back,
        searchPanel,
        resultHeading,
        resultSummary,
        resultsGrid
    );

    contentArea.getChildren().add(page);
}

private LandListing toVerifiedLandListing(Map<String, Object> record) {
    if (!Boolean.TRUE.equals(record.get("verified"))
            || !"available".equalsIgnoreCase(recordValue(record, "status"))) {
        return null;
    }

    String name = recordValue(record, "name").trim();
    String location = recordValue(record, "location").trim();
    String deal = recordValue(record, "deal").trim();
    String soil = recordValue(record, "soilType").trim();
    String water = recordValue(record, "waterAvailability").trim();
    String sourceName = recordValue(record, "sourceName").trim();
    String verifiedAt = recordValue(record, "verifiedAt").trim();
    Object areaValue = record.get("areaAcres");
    Object priceValue = record.get("priceLakhs");

    if (!(areaValue instanceof Number areaNumber)
            || !(priceValue instanceof Number priceNumber)) {
        return null;
    }

    double area = areaNumber.doubleValue();
    double price = priceNumber.doubleValue();
    if (name.isEmpty()
            || location.isEmpty()
            || !(deal.equalsIgnoreCase("buy")
                    || deal.equalsIgnoreCase("rent"))
            || soil.isEmpty()
            || water.isEmpty()
            || sourceName.isEmpty()
            || verifiedAt.isEmpty()
            || !Double.isFinite(area)
            || area <= 0
            || !Double.isFinite(price)
            || price <= 0) {
        return null;
    }

    return new LandListing(
        name,
        location,
        deal.substring(0, 1).toUpperCase()
            + deal.substring(1).toLowerCase(),
        area,
        soil,
        water,
        price,
        recordValue(record, "description"),
        sourceName,
        verifiedAt
    );
}

private Label landResultsMessage(String text) {
    Label message = new Label(text);
    message.setWrapText(true);
    message.setStyle(
        "-fx-font-size: 15px;" +
        "-fx-text-fill: " + KrushiNextTheme.MUTED_TEXT + ";"
    );
    return message;
}


// METHOD TO CREATE EACH LAND CARD
private VBox createLandCard(
        LandListing listing,
        String recommendation) {

    String name = listing.name();
    String location = listing.location();
    String deal = listing.deal();
    double area = listing.area();
    String soil = listing.soil();
    String water = listing.water();
    double price = listing.price();
    String description = listing.description();

    VBox card = new VBox(10);

    card.setPadding(new Insets(18));
    card.setPrefWidth(280);
    card.setMinWidth(250);
    applyGlassCard(card);
    card.setCursor(javafx.scene.Cursor.HAND);

    Label nameLabel = new Label(name);
    nameLabel.setStyle(
        "-fx-font-size: 17px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";"
    );
    nameLabel.setWrapText(true);

    Label locationLabel = new Label("📍 " + location);
    Label dealLabel = new Label("Available for: " + deal);
    Label areaLabel = new Label("Land Area: " + area + " Acres");
    Label soilLabel = new Label("Soil Type: " + soil);
    Label waterLabel = new Label("Water: " + water);

    for (Label detailLabel : List.of(
            locationLabel, dealLabel, areaLabel, soilLabel, waterLabel)) {
        detailLabel.setStyle(
            "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";"
        );
    }

    Label priceLabel = new Label(
        "Price: ₹" + price + " Lakhs" +
        (deal.equals("Rent") ? " / year" : "")
    );

    priceLabel.setStyle(
        "-fx-font-size: 16px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";"
    );

    Label recommendationLabel = new Label(recommendation == null
        ? "Verified land listing"
        : "✨ " + recommendation);
    recommendationLabel.setWrapText(true);
    recommendationLabel.setStyle(
        "-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
        "-fx-font-weight: bold;"
    );

    Label sourceLabel = new Label(
        "Source: " + listing.sourceName() +
        "\nVerified: " + listing.verifiedAt()
    );
    sourceLabel.setWrapText(true);
    sourceLabel.setStyle(
        "-fx-font-size: 12px;" +
        "-fx-text-fill: " + KrushiNextTheme.MUTED_TEXT + ";"
    );

    Button detailsButton = new Button("View Details");

    detailsButton.setMaxWidth(Double.MAX_VALUE);

    detailsButton.setStyle(
        "-fx-background-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
        "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
        "-fx-padding: 9;" +
        "-fx-background-radius: 7;"
    );

    detailsButton.setOnAction(e -> {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Land Details");
        alert.setHeaderText(name);

        alert.setContentText(
            "Location: " + location +
            "\nAvailable For: " + deal +
            "\nLand Area: " + area + " Acres" +
            "\nSoil Type: " + soil +
            "\nWater Availability: " + water +
            "\nPrice: ₹" + price + " Lakhs" +
            (deal.equals("Rent") ? " / year" : "") +
            "\n\nDescription: " + description +
            "\n\nListing source: " + listing.sourceName() +
            "\nVerified on: " + listing.verifiedAt()
        );

        alert.showAndWait();
    });

    card.getChildren().addAll(
        nameLabel,
        recommendationLabel,
        sourceLabel,
        locationLabel,
        dealLabel,
        areaLabel,
        soilLabel,
        waterLabel,
        priceLabel,
        detailsButton
    );

    return card;
}


    
private void showMonitoring() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Environment Monitoring"),
        subheading("Monitor your farm environment and sensor readings.")
    );

    addBackButton();

    // SENSOR STATUS
    VBox status = panel("📡 Sensor Connection Status");

    status.getChildren().addAll(
        subheading("Temperature Sensor: Connected (Demo)"),
        subheading("Humidity Sensor: Connected (Demo)"),
        subheading("Soil Moisture Sensor: Connected (Demo)"),
        subheading("Last Updated: Sample Reading")
    );

    // TEMPERATURE
    VBox temperature = panel("🌡 Temperature Monitoring");

    temperature.getChildren().addAll(
        heading("21.4°C"),
        subheading("Current Polyhouse Temperature"),
        subheading("Status: Normal (Illustrative)")
    );

    // HUMIDITY
    VBox humidity = panel("💧 Humidity Monitoring");

    humidity.getChildren().addAll(
        heading("82%"),
        subheading("Relative Humidity"),
        subheading("Status: Monitor Regularly")
    );

    // SOIL MOISTURE
    VBox moisture = panel("🌱 Soil Moisture Monitoring");

    moisture.getChildren().addAll(
        heading("64%"),
        subheading("Current Soil Moisture"),
        subheading("Status: Moderate (Illustrative)")
    );

    // IRRIGATION
    VBox irrigation = panel("🚿 Irrigation System");

    irrigation.getChildren().addAll(
        subheading("Drip Valve: Active (Demo)"),
        subheading("Irrigation Mode: Automatic (Demo)"),
        subheading("Water Supply: Available (Demo)")
    );

    // ENVIRONMENT ALERTS
    VBox alerts = panel("⚠ Environment Alerts");

    alerts.getChildren().addAll(
        subheading("No active critical alerts in sample data."),
        subheading("Monitor humidity regularly in mushroom growing rooms."),
        subheading("Check soil moisture before irrigation.")
    );

    // MONITORING HISTORY
    VBox history = panel("📊 Monitoring History");

    history.getChildren().addAll(
        subheading("09:00 AM  | Temperature: 20.8°C | Humidity: 78%"),
        subheading("11:00 AM  | Temperature: 21.1°C | Humidity: 80%"),
        subheading("01:00 PM  | Temperature: 21.4°C | Humidity: 82%"),
        subheading("Soil Moisture: 64% (Latest sample reading)")
    );

    contentArea.getChildren().addAll(
        status,
        temperature,
        humidity,
        moisture,
        irrigation,
        alerts,
        history
    );
}


    
private void showPlanning() {

    contentArea.getChildren().clear();
   // contentArea.setStyle("-fx-text-fill: #06452F;");

    contentArea.getChildren().addAll(
        heading("Farm Setup Planner"),
        subheading("Plan your farm setup, resources and cultivation activities.")
    );

    addBackButton();

    // FARM DETAILS
    VBox farmDetails = panel("🌱 Farm Details");

    TextField farmLocation = new TextField();
    applyInputStyle(farmLocation);
    farmLocation.setPromptText("Enter farm location");

    TextField landArea = new TextField();
    applyInputStyle(landArea);
    landArea.setPromptText("Enter land area in acres");

    ComboBox<String> soilType = new ComboBox<>();
    applyInputStyle(soilType);
    soilType.getItems().addAll(
        "Black Soil", "Red Soil", "Alluvial Soil",
        "Laterite Soil", "Sandy Soil"
    );
    soilType.setPromptText("Select soil type");

    farmDetails.getChildren().addAll(
        new Label("Farm Location"), farmLocation,
        new Label("Available Land Area"), landArea,
        new Label("Soil Type"), soilType
    );

    // CROP SELECTION
    VBox cropDetails = panel("🌾 Crop Selection");

    ComboBox<String> crop = new ComboBox<>();
    applyInputStyle(crop);
    crop.getItems().addAll(
        "Oyster Mushroom",
        "Saffron",
        "Vanilla",
        "Dragon Fruit",
        "Stevia",
        "Blueberry",
        "Kiwi",
        "Lavender"
    );
    crop.setPromptText("Select crop");

    TextField cultivationArea = new TextField();
    applyInputStyle(cultivationArea);
    cultivationArea.setPromptText("Enter cultivation area in acres");

    cropDetails.getChildren().addAll(
        new Label("Choose Crop"), crop,
        new Label("Cultivation Area"), cultivationArea
    );

    // LAND PREPARATION
    VBox preparation = panel("🚜 Land Preparation");

    CheckBox ploughing = new CheckBox("Land ploughing");
    CheckBox soilTesting = new CheckBox("Soil testing");
    CheckBox bedPreparation = new CheckBox("Bed preparation");
    CheckBox irrigationSetup = new CheckBox("Irrigation setup");
    CheckBox fencing = new CheckBox("Farm fencing");

    preparation.getChildren().addAll(
        ploughing, soilTesting, bedPreparation,
        irrigationSetup, fencing
    );

    // REQUIRED RESOURCES
    VBox resources = panel("🧰 Required Resources");

    CheckBox seeds = new CheckBox("Seeds / Planting material");
    CheckBox fertilizers = new CheckBox("Fertilizers");
    CheckBox equipment = new CheckBox("Farm equipment");
    CheckBox water = new CheckBox("Water supply");
    CheckBox labour = new CheckBox("Labour");

    resources.getChildren().addAll(
        seeds, fertilizers, equipment, water, labour
    );

    // INVESTMENT
    VBox investment = panel("💰 Estimated Investment");

    TextField seedCost = new TextField();
    applyInputStyle(seedCost);
    seedCost.setPromptText("Enter seed cost (₹)");

    TextField preparationCost = new TextField();
    applyInputStyle(preparationCost);
    preparationCost.setPromptText("Enter land preparation cost (₹)");

    TextField equipmentCost = new TextField();
    applyInputStyle(equipmentCost);
    equipmentCost.setPromptText("Enter equipment cost (₹)");

    TextField otherCost = new TextField();
    applyInputStyle(otherCost);
    otherCost.setPromptText("Enter other expenses (₹)");

    Label totalCost = new Label("Estimated Total: ₹0");

    Button calculate = actionButton("Calculate Total", () -> {
        try {
            double total =
                Double.parseDouble(seedCost.getText().isEmpty() ? "0" : seedCost.getText()) +
                Double.parseDouble(preparationCost.getText().isEmpty() ? "0" : preparationCost.getText()) +
                Double.parseDouble(equipmentCost.getText().isEmpty() ? "0" : equipmentCost.getText()) +
                Double.parseDouble(otherCost.getText().isEmpty() ? "0" : otherCost.getText());

            totalCost.setText(
                "Estimated Total: ₹" + String.format("%.2f", total)
            );

        } catch (NumberFormatException ex) {
            showWarning("Please enter valid numbers for all costs.");
        }
    });

    investment.getChildren().addAll(
        new Label("Seed / Planting Material Cost"), seedCost,
        new Label("Land Preparation Cost"), preparationCost,
        new Label("Equipment Cost"), equipmentCost,
        new Label("Other Expenses"), otherCost,
        calculate, totalCost
    );

    // SETUP TIMELINE
    VBox timeline = panel("📅 Farm Setup Timeline");

    TextField startDate = new TextField();
    applyInputStyle(startDate);
    startDate.setPromptText("Enter planned start date");

    TextArea activities = new TextArea();
    applyInputStyle(activities);
    activities.setPromptText(
        "Enter planned activities and their dates..."
    );
    activities.setPrefRowCount(4);

    timeline.getChildren().addAll(
        new Label("Planned Start Date"), startDate,
        new Label("Activity Schedule"), activities
    );


    // SAVE PLAN
    Button savePlan = actionButton("Save Farm Plan", () -> {});
    savePlan.setOnAction(event -> {

        if (farmLocation.getText().trim().isEmpty()
                || landArea.getText().trim().isEmpty()
                || soilType.getValue() == null
                || crop.getValue() == null
                || cultivationArea.getText().trim().isEmpty()) {

            showWarning("Please complete the farm details and crop selection.");
            return;
        }

        List<String> preparationTasks = new ArrayList<>();
        if (ploughing.isSelected()) preparationTasks.add("Land ploughing");
        if (soilTesting.isSelected()) preparationTasks.add("Soil testing");
        if (bedPreparation.isSelected()) preparationTasks.add("Bed preparation");
        if (irrigationSetup.isSelected()) preparationTasks.add("Irrigation setup");
        if (fencing.isSelected()) preparationTasks.add("Farm fencing");

        List<String> requiredResources = new ArrayList<>();
        if (seeds.isSelected()) requiredResources.add("Seeds / Planting material");
        if (fertilizers.isSelected()) requiredResources.add("Fertilizers");
        if (equipment.isSelected()) requiredResources.add("Farm equipment");
        if (water.isSelected()) requiredResources.add("Water supply");
        if (labour.isSelected()) requiredResources.add("Labour");

        Map<String, Object> record = new HashMap<>();
        record.put("farmLocation", farmLocation.getText().trim());
        record.put("landAreaAcres", landArea.getText().trim());
        record.put("soilType", soilType.getValue());
        record.put("cropName", crop.getValue());
        record.put("cultivationAreaAcres", cultivationArea.getText().trim());
        record.put("preparationTasks", preparationTasks);
        record.put("requiredResources", requiredResources);
        record.put("seedCost", seedCost.getText().trim());
        record.put("preparationCost", preparationCost.getText().trim());
        record.put("equipmentCost", equipmentCost.getText().trim());
        record.put("otherCost", otherCost.getText().trim());
        record.put("plannedStartDate", startDate.getText().trim());
        record.put("activitySchedule", activities.getText().trim());
        record.put("updatedAt", java.time.Instant.now().toString());
        saveFarmerData(savePlan, () ->
                farmerDataController.save("farmPlans", "active", record),
                () -> {});
    });

    loadFarmerRecord("farmPlans", "active", record -> {
        farmLocation.setText(recordValue(record, "farmLocation"));
        landArea.setText(recordValue(record, "landAreaAcres"));
        soilType.setValue(recordValue(record, "soilType"));
        crop.setValue(recordValue(record, "cropName"));
        cultivationArea.setText(recordValue(record, "cultivationAreaAcres"));
        seedCost.setText(recordValue(record, "seedCost"));
        preparationCost.setText(recordValue(record, "preparationCost"));
        equipmentCost.setText(recordValue(record, "equipmentCost"));
        otherCost.setText(recordValue(record, "otherCost"));
        startDate.setText(recordValue(record, "plannedStartDate"));
        activities.setText(recordValue(record, "activitySchedule"));

        Object preparationValue = record.get("preparationTasks");
        if (preparationValue instanceof List<?> selected) {
            ploughing.setSelected(selected.contains("Land ploughing"));
            soilTesting.setSelected(selected.contains("Soil testing"));
            bedPreparation.setSelected(selected.contains("Bed preparation"));
            irrigationSetup.setSelected(selected.contains("Irrigation setup"));
            fencing.setSelected(selected.contains("Farm fencing"));
        }
        Object resourcesValue = record.get("requiredResources");
        if (resourcesValue instanceof List<?> selected) {
            seeds.setSelected(selected.contains("Seeds / Planting material"));
            fertilizers.setSelected(selected.contains("Fertilizers"));
            equipment.setSelected(selected.contains("Farm equipment"));
            water.setSelected(selected.contains("Water supply"));
            labour.setSelected(selected.contains("Labour"));
        }
    });

    contentArea.getChildren().addAll(
        farmDetails,
        cropDetails,
        preparation,
        resources,
        investment,
        timeline,
        savePlan
    );

    javafx.scene.paint.Color darkGreen =
        javafx.scene.paint.Color.web(KrushiNextTheme.DARK_GREEN);

java.util.function.Consumer<javafx.scene.Node> applyTextColor = node -> {
    if (node instanceof Label) {
        ((Label) node).setTextFill(darkGreen);
    } else if (node instanceof CheckBox) {
        ((CheckBox) node).setTextFill(darkGreen);
    }
};

java.util.function.Consumer<javafx.scene.Parent> applyToChildren = new java.util.function.Consumer<javafx.scene.Parent>() {
    @Override
    public void accept(javafx.scene.Parent parent) {
        for (javafx.scene.Node node : parent.getChildrenUnmodifiable()) {
            applyTextColor.accept(node);

            if (node instanceof javafx.scene.Parent) {
                accept((javafx.scene.Parent) node);
            }
        }
    }
};

applyToChildren.accept(contentArea);
}
    private void showWarning(String message) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle("KrushiNext");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

    private void saveFarmerData(
            Button button,
            java.util.function.Supplier<Boolean> saveOperation,
            Runnable onSuccess) {
        if (farmerDataController == null) {
            showWarning("Please login again to save your data.");
            return;
        }

        button.setDisable(true);
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return saveOperation.get();
            }
        };
        task.setOnSucceeded(event -> {
            button.setDisable(false);
            if (Boolean.TRUE.equals(task.getValue())) {
                onSuccess.run();
                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Data saved to Firebase."
                ).showAndWait();
            } else {
                showWarning(farmerDataController.getErrorMessage());
            }
        });
        task.setOnFailed(event -> {
            button.setDisable(false);
            showWarning("Unable to save data.");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadFarmerRecord(
            String collection,
            String documentId,
            java.util.function.Consumer<Map<String, Object>> onLoaded) {
        if (farmerDataController == null) {
            return;
        }

        Task<Map<String, Object>> task = new Task<>() {
            @Override
            protected Map<String, Object> call() {
                return farmerDataController.load(collection, documentId);
            }
        };
        task.setOnSucceeded(event -> {
            if (task.getValue() != null) {
                onLoaded.accept(task.getValue());
            } else if (farmerDataController.getErrorMessage() != null) {
                showWarning(farmerDataController.getErrorMessage());
            }
        });
        task.setOnFailed(event ->
            showWarning("Unable to load saved data.")
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadFarmerUser(
            java.util.function.Consumer<Map<String, Object>> onLoaded) {
        if (farmerDataController == null) {
            return;
        }

        Task<Map<String, Object>> task = new Task<>() {
            @Override
            protected Map<String, Object> call() {
                return farmerDataController.loadUser();
            }
        };
        task.setOnSucceeded(event -> {
            if (task.getValue() != null) {
                onLoaded.accept(task.getValue());
            } else if (farmerDataController.getErrorMessage() != null) {
                showWarning(farmerDataController.getErrorMessage());
            }
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadFarmerRecords(
            String collection,
            java.util.function.Consumer<List<Map<String, Object>>> onLoaded) {
        if (farmerDataController == null) {
            return;
        }

        Task<List<Map<String, Object>>> task = new Task<>() {
            @Override
            protected List<Map<String, Object>> call() {
                return farmerDataController.loadAll(collection);
            }
        };
        task.setOnSucceeded(event -> onLoaded.accept(task.getValue()));
        task.setOnFailed(event ->
            showWarning("Unable to load saved records.")
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private String recordValue(Map<String, Object> record, String key) {
        Object value = record.get(key);
        return value == null ? "" : value.toString();
    }

    private void setCheckBoxValue(
            Map<String, Object> record,
            String key,
            CheckBox checkBox) {
        Object value = record.get(key);
        if (value instanceof Boolean selected) {
            checkBox.setSelected(selected);
        }
    }

    private void showFinance() {
        showSimplePage("Expense, Profit & Investment Planner",
            "Total Spend: ₹4,85,000",
            "Projected Revenue: ₹14,25,000",
            "Estimated Profit: ₹9,40,000",
            "Note: Values are sample estimates.");
    }

    private void showMarketplace() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(16);
        contentArea.getChildren().addAll(
            heading("KrushiNext Marketplace"),
            subheading("Browse nursery products and check verified growing guidance."),
            actionButton("← Back to Dashboard", () -> switchView("home"))
        );

        GridPane productsGrid = new GridPane();
        productsGrid.setHgap(16);
        productsGrid.setVgap(16);
        productsGrid.setPadding(new Insets(10, 0, 10, 0));

        try {
            List<NurseryProductModel> products = nurseryProductController.getAllProducts();
            if (products.isEmpty()) {
                productsGrid.add(subheading("No nursery products are available yet."), 0, 0);
            }

            for (int i = 0; i < products.size(); i++) {
                NurseryProductModel product = products.get(i);
                VBox card = panel(product.getName());
                card.setPrefWidth(300);

                String imageUrl = product.getImageUrl();
                if (imageUrl != null && !imageUrl.isBlank()) {
                    ImageView photo = new ImageView(new Image(imageUrl, true));
                    photo.setFitWidth(260);
                    photo.setFitHeight(160);
                    photo.setPreserveRatio(true);
                    card.getChildren().add(photo);
                }

                card.getChildren().addAll(
                    subheading(product.getVariety()),
                    subheading("Available: " + product.getQuantity()),
                    subheading("Price: ₹" + product.getPrice() + " / unit")
                );

                if (product.isGuideVerified()) {
                    card.getChildren().addAll(
                        subheading("Suitable season: " + product.getSuitableSeason()),
                        subheading("Sowing window: " + product.getSowingWindow()),
                        subheading("Temperature: " + product.getTemperatureRange()),
                        subheading("Growing conditions: " + product.getGrowingConditions()),
                        subheading("Guide area: " + product.getGuideDistrict()),
                        subheading("Source: " + product.getGuideSource())
                    );
                } else {
                    Label unverified = subheading(
                        "Growing guidance is not verified for this crop yet."
                    );
                    unverified.setWrapText(true);
                    card.getChildren().add(unverified);
                }

                productsGrid.add(card, i % 3, i / 3);
            }
        } catch (RuntimeException ex) {
            showMessage(
                "Marketplace Unavailable",
                "Could not load nursery products. Check the Firebase connection and try again."
            );
        }

        ScrollPane scrollPane = new ScrollPane(productsGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        contentArea.getChildren().add(scrollPane);
    }

    private void showExperts() {
        showSimplePage("Expert Consultation",
            "Dr. Anjali Deshmukh",
            "Senior Agronomist",
            "Specialisation: Mushrooms, Saffron & Polyhouse",
            "Book an expert consultation.");
    }

    
    private void openCentralAIAssistantSection(String page) {
        centralAIBackNavigation = true;
        switchView(page);
    }

    private void showCentralAIAssistant() {

        contentArea.getChildren().clear();

        contentArea.getChildren().addAll(
            heading("🤖  Central AI Farming Assistant"),
            subheading("Your one-stop place for crop advice, recommendations and farming support.")
        );

        addBackButton();

        GridPane helpGrid = new GridPane();
        helpGrid.setHgap(16);
        helpGrid.setVgap(16);
        helpGrid.setMaxWidth(Double.MAX_VALUE);

        VBox chatCard = panel("💬  AI Farming Chat");
        chatCard.getChildren().addAll(
            subheading("Ask farming questions in Marathi, Hindi or English."),
            actionButton("Ask AI  →", () -> openCentralAIAssistantSection("voice"))
        );

        VBox recommendationCard = panel("🌱  AI Crop Recommendation");
        recommendationCard.getChildren().addAll(
            subheading("Get crop suggestions based on your farming requirements."),
            actionButton("Get Recommendations  →", () -> openCentralAIAssistantSection("ai"))
        );

        VBox weatherCard = panel("☀  Weather & Irrigation Advice");
        weatherCard.getChildren().addAll(
            subheading("Check weather information and open your irrigation guidance."),
            actionButton("View Weather Help  →", () -> openCentralAIAssistantSection("weather"))
        );

        VBox cropHealthCard = panel("🌿  Crop Health Support");
        cropHealthCard.getChildren().addAll(
            subheading("Review crop health and available monitoring information."),
            actionButton("Check Crop Health  →", () -> openCentralAIAssistantSection("monitoring"))
        );

        VBox schemesCard = panel("🏛  Government Scheme Help");
        schemesCard.getChildren().addAll(
            subheading("Explore farmer schemes, eligibility information and application guidance."),
            actionButton("Explore Schemes  →", () -> openCentralAIAssistantSection("schemes"))
        );

        VBox expertCard = panel("👨‍🌾  Expert Consultation");
        expertCard.getChildren().addAll(
            subheading("Find information about agricultural expert consultation."),
            actionButton("Connect with Experts  →", () -> openCentralAIAssistantSection("experts"))
        );

        helpGrid.add(chatCard, 0, 0);
        helpGrid.add(recommendationCard, 1, 0);
        helpGrid.add(weatherCard, 0, 1);
        helpGrid.add(cropHealthCard, 1, 1);
        helpGrid.add(schemesCard, 0, 2);
        helpGrid.add(expertCard, 1, 2);

        javafx.scene.layout.ColumnConstraints firstColumn =
            new javafx.scene.layout.ColumnConstraints();
        firstColumn.setPercentWidth(50);

        javafx.scene.layout.ColumnConstraints secondColumn =
            new javafx.scene.layout.ColumnConstraints();
        secondColumn.setPercentWidth(50);

        helpGrid.getColumnConstraints().addAll(firstColumn, secondColumn);

        contentArea.getChildren().add(helpGrid);
    }

    private void showVoiceAssistant() {

        contentArea.getChildren().clear();

        contentArea.getChildren().addAll(
            heading("AI Farming & Voice Assistant"),
            subheading("Speak naturally in Marathi, Hindi, or English for instant crop, weather, and disease help.")
        );

        addBackButton();

        VBox voice = panel("Voice Assistant");

        Label language = subheading("Selected Language: English");

        Button english = actionButton("English", () ->
            language.setText("Selected Language: English")
        );

        Button marathi = actionButton("मराठी (Marathi)", () ->
            language.setText("Selected Language: Marathi")
        );

        Button hindi = actionButton("हिंदी (Hindi)", () ->
            language.setText("Selected Language: Hindi")
        );

        Button microphone = actionButton("🎙  Tap to Speak", () ->
            showMessage(
                "Voice Assistant",
                "Microphone interface selected. Speech recognition needs to be connected."
            )
        );

        TextField question = new TextField();
        applyInputStyle(question);
        question.setPromptText("Type your farming question here...");

        Button send = actionButton("Send", () -> {
            if (question.getText().trim().isEmpty()) {
                showMessage("Message", "Please type your question first.");
            } else {
                showMessage(
                    "Your Question",
                    question.getText()
                );
            }
        });

        voice.getChildren().addAll(
            language, english, marathi, hindi, microphone,
            new Separator(),
            subheading("Example question: My Oyster mushroom bags show slight yellow spots near the ventilation holes. What should I adjust?"),
            question, send
        );

        VBox conversation = panel("Voice & Chat Conversation");

        conversation.getChildren().addAll(
            subheading("Rajesh (Voice · 10:14 AM)"),
            subheading("My Oyster mushroom bags show slight yellow spots near the ventilation holes. What should I adjust?"),
            subheading("KrushiNext AI Agronomist"),
            subheading("Yellowing near vent holes usually indicates slight moisture loss from direct airflow. Increase shed humidity to 82–85% using a 4-minute misting cycle and angle the exhaust fan away from the racks.")
        );

        contentArea.getChildren().addAll(voice, conversation);
    }

    
private void showSchemes() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Government Schemes & Training Centre"),
        subheading("Explore government support, agricultural subsidies, crop insurance and farmer training opportunities.")
    );

    addBackButton();

    // PM-KISAN
    VBox pmKisan = schemeCard(
        "PM-KISAN Samman Nidhi",
        "Provides eligible farmer families with income support through direct benefit transfer.",
        "Eligibility depends on official scheme rules and exclusion criteria.",
        "Aadhaar, bank details and land records may be required.",
        "https://pmkisan.gov.in/",
        "PM-KISAN"
    );

    // Crop Insurance
    VBox insurance = schemeCard(
        "Pradhan Mantri Fasal Bima Yojana",
        "Crop insurance support against specified crop losses and natural risks.",
        "Eligibility depends on notified crops, areas and current scheme guidelines.",
        "Crop details, land records and bank information may be required.",
        "https://pmfby.gov.in/",
        "PMFBY"
    );

    // MIDH
    VBox midh = schemeCard(
        "Mission for Integrated Development of Horticulture",
        "Supports horticulture development, protected cultivation and related infrastructure.",
        "Project type, area and applicant eligibility must be checked under current guidelines.",
        "Project proposal, land documents and cost estimates may be required.",
        "https://www.nhb.gov.in/online_application_nhb_scheme_2020_21.aspx",
        "MIDH / NHB"
    );

    // Maharashtra DBT
    VBox mahaDBT = schemeCard(
        "Maharashtra MahaDBT Farmer Schemes",
        "Explore Maharashtra agriculture subsidies for irrigation, farm machinery, horticulture and other activities.",
        "Eligibility varies according to the selected scheme and farmer category.",
        "Aadhaar, bank details, land records and other scheme-specific documents.",
        "https://mahadbt.maharashtra.gov.in/",
        "MahaDBT"
    );

    VBox schemesSection = panel("Available Government Schemes");

    schemesSection.getChildren().addAll(
        pmKisan,
        insurance,
        midh,
        mahaDBT
    );

    // Kisan Credit Card
    VBox kcc = panel("Kisan Credit Card (KCC)");

    kcc.getChildren().addAll(
        subheading("Farmers can approach participating banks for agricultural credit under the KCC scheme."),
        subheading("Purpose: Support for eligible farming and related expenses."),
        subheading("Eligibility and credit limits are decided according to applicable bank and scheme rules."),
        actionButton("View KCC Information", () ->
            showMessage(
                "Kisan Credit Card",
                "Visit your bank to learn about KCC eligibility, documents, credit limits and application procedures."
            )
        )
    );

    // Farmer Training
    VBox training = panel("Agricultural Training Centre");

    training.getChildren().addAll(
        subheading("Learn modern and scientific farming techniques."),
        subheading("• Commercial Mushroom Cultivation"),
        subheading("• Protected Cultivation and Polyhouse Farming"),
        subheading("• Organic Farming and Soil Management"),
        subheading("• Drip Irrigation and Water Management"),
        subheading("• Horticulture and High-Value Crop Production"),
        subheading("Farmers can contact their nearest Krishi Vigyan Kendra (KVK), agricultural university or district agriculture office for available training programmes.")
    );

    contentArea.getChildren().addAll(
        schemesSection,
        kcc,
        training
    );
}


// Creates an individual government scheme card
private VBox schemeCard(
        String title,
        String description,
        String eligibility,
        String documents,
        String website,
        String schemeName) {

    VBox card = panel(title);

    Button applyButton = actionButton("Visit Official Website", () ->
        openSchemeWebsite(website)
    );

    Button detailsButton = actionButton("View Details", () ->
        showMessage(
            schemeName + " - Information",
            description + "\n\nEligibility:\n" + eligibility
            + "\n\nDocuments:\n" + documents
            + "\n\nPlease verify the latest guidelines on the official website."
        )
    );

    HBox buttons = new HBox(10, detailsButton, applyButton);

    card.getChildren().addAll(
        subheading(description),
        subheading("Eligibility: " + eligibility),
        subheading("Documents: " + documents),
        buttons
    );

    return card;
}


// Opens the official government website
private void openSchemeWebsite(String website) {

    try {

        if (java.awt.Desktop.isDesktopSupported()) {

            java.awt.Desktop.getDesktop().browse(
                new java.net.URI(website)
            );

        } else {

            showMessage(
                "Website",
                "Your system does not support opening websites directly."
            );
        }

    } catch (Exception e) {

        showMessage(
            "Error",
            "Unable to open the website. Please try again."
        );
    }
}


    private void showReports() {
        showSimplePage("Farming Project Reports",
            "Farm Information",
            "Soil Health Report",
            "Expense and Profit Report",
            "PDF generation can be connected later.");
    }

    
private void showSettings() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Profile & Settings"),
        subheading("Manage your KrushiNext account and application preferences.")
    );

    addBackButton();

    // FARMER PROFILE
    VBox profile = panel("👤 Farmer Profile");

    TextField farmerName = new TextField();
    applyInputStyle(farmerName);
    farmerName.setPromptText("Enter farmer name");

    TextField mobile = new TextField();
    applyInputStyle(mobile);
    mobile.setPromptText("Enter mobile number");

    TextField email = new TextField();
    applyInputStyle(email);
    email.setPromptText("Enter email address");
    if (authController != null) {
        email.setText(authController.getUserEmail());
    }

    Button saveProfile = actionButton("Save Profile", () -> {});
    saveProfile.setOnAction(event -> {
        if (farmerName.getText().trim().isEmpty()) {
            showWarning("Enter your full name.");
            return;
        }
        Map<String, Object> values = new HashMap<>();
        values.put("name", farmerName.getText().trim());
        values.put("mobile", mobile.getText().trim());
        values.put("email", email.getText().trim());
        saveFarmerData(
                saveProfile,
                () -> farmerDataController.saveUser(values),
                () -> {});
    });

    profile.getChildren().addAll(
        subheading("Full Name"),
        farmerName,
        subheading("Mobile Number"),
        mobile,
        subheading("Email Address"),
        email,
        saveProfile
    );

    // LANGUAGE SETTINGS
    VBox language = panel("🌐 Language Preferences");

    ComboBox<String> languageChoice = new ComboBox<>();
    applyInputStyle(languageChoice);

    languageChoice.getItems().addAll(
        "English",
        "Marathi",
        "Hindi"
    );

    languageChoice.setValue("English");

    Button saveLanguage = actionButton("Save Language", () -> {});
    saveLanguage.setOnAction(event -> {
        Map<String, Object> values = new HashMap<>();
        values.put("language", languageChoice.getValue());
        saveFarmerData(
                saveLanguage,
                () -> farmerDataController.saveUser(values),
                () -> {});
    });

    language.getChildren().addAll(
        subheading("Select your preferred language"),
        languageChoice,
        saveLanguage
    );

    // NOTIFICATION SETTINGS
    VBox notifications = panel("🔔 Notification Preferences");

    CheckBox weather = new CheckBox("Weather Alerts");
    CheckBox crop = new CheckBox("Crop Health Reminders");
    CheckBox irrigation = new CheckBox("Irrigation Reminders");
    CheckBox marketplace = new CheckBox("Marketplace Updates");
    CheckBox schemes = new CheckBox("Government Scheme Updates");
    weather.setStyle("-fx-text-fill: #06452F;");
    crop.setStyle("-fx-text-fill: #06452F;");
    irrigation.setStyle("-fx-text-fill: #06452F;");
    marketplace.setStyle("-fx-text-fill: #06452F;");
    schemes.setStyle("-fx-text-fill: #06452F;");
    
    weather.setSelected(true);
    crop.setSelected(true);
    irrigation.setSelected(true);
    marketplace.setSelected(true);
    schemes.setSelected(true);

    Button saveNotifications =
            actionButton("Save Notification Preferences", () -> {});
    saveNotifications.setOnAction(event -> {
        Map<String, Object> values = new HashMap<>();
        values.put("weatherAlerts", weather.isSelected());
        values.put("cropHealthReminders", crop.isSelected());
        values.put("irrigationReminders", irrigation.isSelected());
        values.put("marketplaceUpdates", marketplace.isSelected());
        values.put("schemeUpdates", schemes.isSelected());
        saveFarmerData(
                saveNotifications,
                () -> farmerDataController.saveUser(values),
                () -> {});
    });

    notifications.getChildren().addAll(
        subheading("Choose which notifications you want to receive"),
        weather,
        crop,
        irrigation,
        marketplace,
        schemes,
        saveNotifications
    );

    // PRIVACY AND SECURITY
    VBox security = panel("🔐 Privacy & Security");

    security.getChildren().addAll(
        subheading("Manage your account security."),
        actionButton("Change Password", () ->
            showMessage(
                "Change Password",
                "Password changing will be available after backend authentication is connected."
            )
        ),
        actionButton("Privacy Information", () ->
            showMessage(
                "Privacy",
                "Your account information should be handled securely. "
                + "Connect backend authentication and data protection before storing real farmer information."
            )
        )
    );

    // APPEARANCE
    VBox appearance = panel("🎨 Appearance Settings");

    ComboBox<String> themeChoice = new ComboBox<>();
    applyInputStyle(themeChoice);

    themeChoice.getItems().addAll(
        "Light Green Theme",
        "Dark Green Theme"
    );

    themeChoice.setValue("Light Green Theme");

    Button saveAppearance = actionButton("Save Appearance", () -> {});
    saveAppearance.setOnAction(event -> {
        Map<String, Object> values = new HashMap<>();
        values.put("theme", themeChoice.getValue());
        saveFarmerData(
                saveAppearance,
                () -> farmerDataController.saveUser(values),
                () -> {});
    });

    appearance.getChildren().addAll(
        subheading("Select dashboard appearance"),
        themeChoice,
        saveAppearance
    );

    loadFarmerUser(record -> {
        farmerName.setText(recordValue(record, "name"));
        mobile.setText(recordValue(record, "mobile"));
        String savedEmail = recordValue(record, "email");
        if (!savedEmail.isBlank()) {
            email.setText(savedEmail);
        }
        if (!recordValue(record, "language").isBlank()) {
            languageChoice.setValue(recordValue(record, "language"));
        }
        if (!recordValue(record, "theme").isBlank()) {
            themeChoice.setValue(recordValue(record, "theme"));
        }
        setCheckBoxValue(record, "weatherAlerts", weather);
        setCheckBoxValue(record, "cropHealthReminders", crop);
        setCheckBoxValue(record, "irrigationReminders", irrigation);
        setCheckBoxValue(record, "marketplaceUpdates", marketplace);
        setCheckBoxValue(record, "schemeUpdates", schemes);
    });

    contentArea.getChildren().addAll(
        profile,
        language,
        notifications,
        security,
        appearance
    );
}


    private void showSimplePage(String title, String... information) {

        contentArea.getChildren().clear();

        contentArea.getChildren().addAll(
            heading(title),
            actionButton(
                centralAIBackNavigation ? "← Back to AI Assistant" : "← Back to Dashboard",
                () -> {
                    if (centralAIBackNavigation) {
                        switchView("centralAI");
                    } else {
                        switchView("home");
                    }
                }
            )
        );

        VBox box = panel(title);

        for (String item : information) {
            box.getChildren().add(subheading(item));
        }

        contentArea.getChildren().add(box);
    }

private void showMessage(String title, String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}


    // ================= COMMON COMPONENTS =================

    private Label heading(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        return label;
    }

    private Label subheading(String text) {

        Label label = new Label(text);
        label.setWrapText(true);

        label.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + muted + ";"
        );

        return label;
    }

    // Shared glass-card styling matching the My Farm information cards.
    // Hover changes only the border and shadow; the card background stays the same.
    private void applyGlassCard(VBox card) {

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

        card.setStyle(normalStyle);

        card.setOnMouseEntered(e -> {
            card.setStyle(hoverStyle);
            card.setTranslateY(-3);
        });

        card.setOnMouseExited(e -> {
            card.setStyle(normalStyle);
            card.setTranslateY(0);
        });
    }

    // Smart Land Finder search card: green-tinted background with unchanged hover color.
    private void applyLandSearchPanelStyle(VBox card) {

        String normalStyle =
            "-fx-background-color: rgba(255,255,255,0.34);" + 
            "-fx-background-radius: 18;" +
            "-fx-border-color: rgba(54,123,80,0.30);" +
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

        card.setStyle(normalStyle);
        card.setOnMouseEntered(e -> {
            card.setStyle(hoverStyle);
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(normalStyle);
            card.setTranslateY(0);
        });
    }

    // Green text for Smart Land Finder field labels only.
    private Label landFieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-text-fill: #073F2B;" +
            "-fx-font-size: 13px;"
        );
        return label;
    }

    // Common input color for TextFields, TextAreas, ComboBoxes and DatePickers.
    private void applyInputStyle(Control input) {

        input.setStyle(
            "-fx-background-color: #D6F4D6;" +
            "-fx-control-inner-background: #D6F4D6;" +
            "-fx-text-fill: #073F2B;" +
            "-fx-prompt-text-fill: #52745E;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: rgba(54,123,80,0.35);" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;"
        );
    }

    private VBox panel(String title) {

        VBox box = new VBox(14);
        box.setPadding(new Insets(20));

       /*   box.setStyle(
            "-fx-background-color: " + KrushiNextTheme.WHITE + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + KrushiNextTheme.BORDER_GREEN + ";" +
            "-fx-border-radius: 12;"
        );*/
       // box.setStyle(KrushiNextTheme.glassCardStyle());
      //  KrushiNextTheme.addCardHover(box);
      applyGlassCard(box);

        Label label = new Label(title);

        label.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + darkGreen + ";"
        );

        box.getChildren().add(label);

        return box;
    }

   /* private Button actionButton(String text, Runnable action) {

        Button button = new Button(text);

        button.setStyle(
            "-fx-background-color: " + green + ";" +
            "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 16 10 16;" +
            "-fx-background-radius: 8;"
        );

        button.setOnAction(e -> action.run());

        return button;
    }*/
        private Button actionButton(String text, Runnable action) {

        Button button = new Button(text);

        KrushiNextTheme.applyPrimaryButton(button);

        button.setOnAction(e -> action.run());

        return button;
    }

    private void addBackButton() {

        contentArea.getChildren().add(
            actionButton(
                centralAIBackNavigation ? "← Back to AI Assistant" : "← Back to Dashboard",
                () -> {
                    if (centralAIBackNavigation) {
                        switchView("centralAI");
                    } else {
                        switchView("home");
                    }
                }
            )
        );
    }

private void showGrowthManagement() {

    contentArea.getChildren().clear();

    // Page heading
    contentArea.getChildren().addAll(
        heading("Growth Management"),
        subheading("Monitor crop development and manage crop care activities.")
    );
    addBackButton();

    // Overview section
    VBox overview = panel("Growth Overview");

    HBox overviewCards = new HBox(15);

    VBox active = panel("Active Crops");
    active.getChildren().add(heading("04"));

    VBox healthy = panel("Growing Normally");
    healthy.getChildren().add(heading("03"));

    VBox attention = panel("Need Attention");
    attention.getChildren().add(heading("01"));

    overviewCards.getChildren().addAll(active, healthy, attention);
    overview.getChildren().add(overviewCards);

    // Crop growth progress
    VBox crops = panel("My Growing Crops");

    ComboBox<String> existingCropChoice = new ComboBox<>();
    existingCropChoice.setPromptText("Select a saved crop to update (optional)");
    Map<String, GrowthController.CropGrowth> existingCropRecords =
            new HashMap<>();

    TextField cropNameField = new TextField();
    applyInputStyle(cropNameField);
    cropNameField.setPromptText("Crop name");

    ComboBox<String> stageField = new ComboBox<>();
    stageField.getItems().addAll(
        "Planning",
        "Sowing",
        "Vegetative Growth",
        "Flowering",
        "Fruiting",
        "Leaf Development",
        "Harvest Ready",
        "Completed"
    );

    TextField progressField = new TextField();
    applyInputStyle(progressField);
    progressField.setPromptText("Progress (0-100)");

    ComboBox<String> healthField = new ComboBox<>();
    healthField.getItems().addAll(
        "Growing Normally",
        "Need Attention",
        "Critical"
    );

    existingCropChoice.setOnAction(event -> {
        GrowthController.CropGrowth selected =
                existingCropRecords.get(existingCropChoice.getValue());
        if (selected != null) {
            cropNameField.setText(selected.getCropName());
            stageField.setValue(selected.getStage());
            progressField.setText(
                    Integer.toString((int) (selected.getProgress() * 100)));
            healthField.setValue(selected.getHealth());
        }
    });

    if (growthController != null) {
        Task<List<GrowthController.CropGrowth>> existingTask = new Task<>() {
            @Override
            protected List<GrowthController.CropGrowth> call() {
                return growthController.loadCrops();
            }
        };
        existingTask.setOnSucceeded(event -> {
            for (GrowthController.CropGrowth cropRecord
                    : existingTask.getValue()) {
                String label = cropRecord.getCropName()
                        + " (" + cropRecord.getDocumentId() + ")";
                existingCropChoice.getItems().add(label);
                existingCropRecords.put(label, cropRecord);
            }
        });
        Thread existingThread = new Thread(existingTask);
        existingThread.setDaemon(true);
        existingThread.start();
    }

    Button saveCrop = actionButton("Save Crop Progress", () -> {});

    saveCrop.setOnAction(event -> {
        String cropName = cropNameField.getText().trim();
        String stage = stageField.getValue();
        String health = healthField.getValue();
        String progressText = progressField.getText().trim();

        if (cropName.isEmpty()
                || stage == null
                || health == null
                || progressText.isEmpty()) {
            new Alert(
                Alert.AlertType.WARNING,
                "Enter crop name, stage, health and progress."
            ).showAndWait();
            return;
        }

        final double progress;
        try {
            progress = Double.parseDouble(progressText) / 100.0;
        } catch (NumberFormatException exception) {
            new Alert(
                Alert.AlertType.WARNING,
                "Progress must be a number from 0 to 100."
            ).showAndWait();
            return;
        }

        if (progress < 0.0 || progress > 1.0) {
            new Alert(
                Alert.AlertType.WARNING,
                "Progress must be from 0 to 100."
            ).showAndWait();
            return;
        }

        if (growthController == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please login again to save growth records."
            ).showAndWait();
            return;
        }

        saveCrop.setDisable(true);
        GrowthController.CropGrowth existingCrop =
                existingCropRecords.get(existingCropChoice.getValue());
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                if (existingCrop != null) {
                    return growthController.updateCrop(
                            existingCrop.getDocumentId(),
                            cropName,
                            stage,
                            progress,
                            health);
                }
                return growthController.saveCrop(
                        cropName, stage, progress, health);
            }
        };

        task.setOnSucceeded(successEvent -> {
            saveCrop.setDisable(false);
            if (task.getValue()) {
                cropNameField.clear();
                progressField.clear();
                stageField.setValue(null);
                healthField.setValue(null);
                existingCropChoice.setValue(null);
                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Crop growth record saved."
                ).showAndWait();
                showGrowthManagement();
            } else {
                new Alert(
                    Alert.AlertType.ERROR,
                    growthController.getErrorMessage()
                ).showAndWait();
            }
        });

        task.setOnFailed(failureEvent -> {
            saveCrop.setDisable(false);
            new Alert(
                Alert.AlertType.ERROR,
                "Unable to save crop growth record."
            ).showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    });

    crops.getChildren().addAll(
        subheading("Add or update a crop progress record"),
        existingCropChoice,
        cropNameField,
        stageField,
        progressField,
        healthField,
        saveCrop
    );

    loadGrowthRecords(crops, overviewCards);

    // Crop care activities
    VBox care = panel("Crop Care Activities");

    care.getChildren().addAll(
        subheading("Watering: Check soil moisture regularly."),
        subheading("Fertilization: Follow the crop-specific nutrient schedule."),
        subheading("Maintenance: Remove unwanted weeds and damaged plant parts."),
        subheading("Inspection: Check crops regularly for pests and diseases.")
    );

    // Growth observations
    VBox observations = panel("Growth Observations");

    ComboBox<String> observationCrop = new ComboBox<>();
    observationCrop.setPromptText("Select crop");
    Map<String, GrowthController.CropGrowth> observationCrops =
            new HashMap<>();
    if (growthController != null) {
        Task<List<GrowthController.CropGrowth>> cropTask = new Task<>() {
            @Override
            protected List<GrowthController.CropGrowth> call() {
                return growthController.loadCrops();
            }
        };
        cropTask.setOnSucceeded(event -> {
            for (GrowthController.CropGrowth cropRecord : cropTask.getValue()) {
                observationCrop.getItems().add(cropRecord.getCropName());
                observationCrops.put(cropRecord.getCropName(), cropRecord);
            }
        });
        Thread cropThread = new Thread(cropTask);
        cropThread.setDaemon(true);
        cropThread.start();
    }

    TextArea observationInput = new TextArea();
    applyInputStyle(observationInput);
    observationInput.setPromptText(
        "Enter your crop growth observations here..."
    );
    observationInput.setPrefRowCount(3);

    Button saveObservation = new Button("Save Observation");
    saveObservation.setStyle("-fx-background-color: #D6F4D6;");
    VBox observationHistory = new VBox(7);

    saveObservation.setOnAction(e -> {
        String note = observationInput.getText().trim();
        String cropName = observationCrop.getValue();

        if (cropName == null || note.isEmpty()) {
            new Alert(
                Alert.AlertType.WARNING,
                "Select a crop and enter an observation."
            ).showAndWait();
            return;
        }

        if (growthController == null) {
            new Alert(
                Alert.AlertType.WARNING,
                "Please login again to save observations."
            ).showAndWait();
            return;
        }

        saveObservation.setDisable(true);
        GrowthController.CropGrowth selectedCrop =
                observationCrops.get(cropName);
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return growthController.saveObservation(
                        selectedCrop == null
                                ? ""
                                : selectedCrop.getDocumentId(),
                        cropName,
                        note);
            }
        };

        task.setOnSucceeded(successEvent -> {
            saveObservation.setDisable(false);
            if (task.getValue()) {
                observationCrop.setValue(null);
                observationInput.clear();
                observationHistory.getChildren().add(
                        subheading(cropName + " | " + note));
                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Observation saved to Firebase."
                ).showAndWait();
            } else {
                new Alert(
                    Alert.AlertType.ERROR,
                    growthController.getErrorMessage()
                ).showAndWait();
            }
        });

        task.setOnFailed(failureEvent -> {
            saveObservation.setDisable(false);
            new Alert(
                Alert.AlertType.ERROR,
                "Unable to save observation."
            ).showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    });

    observations.getChildren().addAll(
        subheading("Record changes noticed during crop growth."),
        observationCrop,
        observationInput,
        saveObservation,
        heading("Saved Observations"),
        observationHistory
    );

    loadFarmerRecords("observations", records -> {
        observationHistory.getChildren().clear();
        for (Map<String, Object> record : records) {
            observationHistory.getChildren().add(subheading(
                    recordValue(record, "cropName")
                    + " | " + recordValue(record, "observation")
                    + " | " + recordValue(record, "recordedAt")));
        }
    });

    // Harvest readiness
    VBox harvest = panel("Harvest Readiness");

    harvest.getChildren().addAll(
        subheading("Oyster Mushroom: Harvest monitoring required."),
        subheading("Dragon Fruit: Continue vegetative growth monitoring."),
        subheading("Saffron: Monitor upcoming flowering stage.")
    );

    // Add all sections to dashboard
    contentArea.getChildren().addAll(
        overview,
        crops,
        care,
        observations,
        harvest
    );
}



private void showCropCalendar() {

    contentArea.getChildren().clear();

    // Page heading
    contentArea.getChildren().addAll(
        heading("Crop Calendar"),
        subheading("Plan and track important farming activities according to dates.")
    );
    addBackButton();

    // Calendar overview
    VBox overview = panel("Calendar Overview");

    HBox overviewCards = new HBox(15);

    VBox upcoming = panel("Upcoming Activities");
    Label upcomingCount = heading("00");
    upcoming.getChildren().add(upcomingCount);

    VBox completed = panel("Completed Activities");
    Label completedCount = heading("00");
    completed.getChildren().add(completedCount);

    VBox pending = panel("Pending Activities");
    Label pendingCount = heading("00");
    pending.getChildren().add(pendingCount);

    overviewCards.getChildren().addAll(
        upcoming, completed, pending
    );

    overview.getChildren().add(overviewCards);

    // Monthly schedule
    VBox schedule = panel("Farming Activity Schedule");

    schedule.getChildren().add(heading("Saved farming activities"));

    // Add new activity
    VBox addActivity = panel("Add Farming Activity");

    TextField activityName = new TextField();
    applyInputStyle(activityName);
    activityName.setPromptText("Enter activity name");

    ComboBox<String> cropSelection = new ComboBox<>();
    applyInputStyle(cropSelection);
    cropSelection.getItems().addAll(
        "Oyster Mushroom",
        "Dragon Fruit",
        "Saffron",
        "Vanilla"
    );
    cropSelection.setPromptText("Select crop");

    DatePicker activityDate = new DatePicker();
    applyInputStyle(activityDate);
    activityDate.setPromptText("Select activity date");
    activityDate.skinProperty().addListener((obs, oldSkin, newSkin) -> {
    javafx.scene.Node calendarButton =
            activityDate.lookup(".arrow-button");

    if (calendarButton != null) {
        calendarButton.setStyle(
            "-fx-background-color: #D6F4D6;"
        );
    }
});

    ComboBox<String> activityType = new ComboBox<>();
    applyInputStyle(activityType);
    activityType.getItems().addAll(
        "Planting",
        "Irrigation",
        "Fertilization",
        "Crop Inspection",
        "Maintenance",
        "Harvesting"
    );
    activityType.setPromptText("Select activity type");

    Button addButton = new Button("Add Activity");
    addButton.setStyle("-fx-background-color: #D6F4D6;");

    addButton.setOnAction(e -> {

        String name = activityName.getText().trim();
        String crop = cropSelection.getValue();
        String type = activityType.getValue();
        java.time.LocalDate date = activityDate.getValue();

        if (name.isEmpty() || crop == null ||
            type == null || date == null) {

            new Alert(
                Alert.AlertType.WARNING,
                "Please fill all activity details."
            ).showAndWait();

        } else {

            Map<String, Object> record = new HashMap<>();
            record.put("activityDate", date.toString());
            record.put("cropName", crop);
            record.put("activityType", type);
            record.put("title", name);
            record.put("status", "Pending");
            record.put("createdAt", java.time.Instant.now().toString());
            saveFarmerData(
                    addButton,
                    () -> farmerDataController.save(
                            "activities",
                            java.util.UUID.randomUUID().toString(),
                            record),
                    () -> {
                        schedule.getChildren().add(subheading(
                                date + "  |  " + crop + "  |  "
                                + type + ": " + name));
                        activityName.clear();
                        cropSelection.setValue(null);
                        activityType.setValue(null);
                        activityDate.setValue(null);
                    });
        }
    });

    addActivity.getChildren().addAll(
        activityName,
        cropSelection,
        activityDate,
        activityType,
        addButton
    );

    loadFarmerRecords("activities", records -> {
        int pendingActivities = 0;
        int completedActivities = 0;
        int upcomingActivities = 0;
        schedule.getChildren().removeIf(node -> node instanceof Label
                && "No saved activities yet.".equals(
                        ((Label) node).getText()));

        if (records.isEmpty()) {
            schedule.getChildren().add(
                    subheading("No saved activities yet."));
        }

        for (Map<String, Object> record : records) {
            String date = recordValue(record, "activityDate");
            String cropName = recordValue(record, "cropName");
            String type = recordValue(record, "activityType");
            String title = recordValue(record, "title");
            String statusValue = recordValue(record, "status");

            if ("Completed".equalsIgnoreCase(statusValue)) {
                completedActivities++;
            } else {
                pendingActivities++;
                upcomingActivities++;
            }

            String line = date + "  |  "
                    + (cropName.isBlank() ? "Farm" : cropName)
                    + "  |  " + type + ": "
                    + (title.isBlank()
                            ? recordValue(record, "description")
                            : title);
            schedule.getChildren().add(subheading(line));
        }
        upcomingCount.setText(String.format("%02d", upcomingActivities));
        completedCount.setText(String.format("%02d", completedActivities));
        pendingCount.setText(String.format("%02d", pendingActivities));
    });

    // Farming reminders
    VBox reminders = panel("Farming Reminders");

    reminders.getChildren().addAll(
        subheading("Check soil moisture before irrigation."),
        subheading("Follow the recommended fertilizer schedule."),
        subheading("Inspect crops regularly for pests and diseases."),
        subheading("Record actual harvesting dates.")
    );

    // Add all sections
    contentArea.getChildren().addAll(
        overview,
        schedule,
        addActivity,
        reminders
    );
}
    private void showIrrigationManagement() {

    contentArea.getChildren().clear();

    contentArea.getChildren().addAll(
        heading("Irrigation Management"),
        subheading("Manage water usage and irrigation activities on your farm.")
    );
    addBackButton();

    // Irrigation Overview
    VBox overview = panel("Irrigation Overview");

    HBox cards = new HBox(15);

    VBox waterSource = panel("Water Source");
    Label waterSourceValue = heading("Not configured");
    waterSource.getChildren().add(waterSourceValue);

    VBox system = panel("Irrigation System");
    Label systemValue = heading("Not configured");
    system.getChildren().add(systemValue);

    VBox status = panel("System Status");
    status.getChildren().add(heading("No sensor connected"));

    cards.getChildren().addAll(waterSource, system, status);
    overview.getChildren().add(cards);

    // Crop-wise irrigation
    VBox cropWater = panel("Crop-wise Irrigation");

    cropWater.getChildren().addAll(
        subheading("Oyster Mushroom: Maintain suitable growing-room humidity."),
        subheading("Dragon Fruit: Check soil moisture before watering."),
        subheading("Saffron: Follow crop-stage water requirements."),
        subheading("Vanilla: Maintain suitable moisture around the roots.")
    );

    // Irrigation schedule
    VBox schedule = panel("Irrigation Schedule");

    schedule.getChildren().addAll(
        subheading("Morning: Check soil moisture."),
        subheading("Afternoon: Inspect irrigation equipment."),
        subheading("Evening: Review crop water requirements.")
    );

    // Water monitoring
    VBox monitoring = panel("Water Monitoring");

    monitoring.getChildren().addAll(
        subheading("No sensor readings are connected."),
        subheading("Save water source and irrigation details in My Farm.")
    );

    // Irrigation recommendations
    VBox advice = panel("Smart Irrigation Recommendations");

    advice.getChildren().addAll(
        subheading("Check soil moisture before irrigation."),
        subheading("Avoid unnecessary watering."),
        subheading("Inspect pipes and drip lines regularly."),
        subheading("Adjust irrigation according to crop requirements.")
    );

    contentArea.getChildren().addAll(
        overview,
        cropWater,
        schedule,
        monitoring,
        advice
    );

    loadFarmerRecord("farms", "water", record -> {
        String source = recordValue(record, "waterSource");
        String method = recordValue(record, "irrigationMethod");
        waterSourceValue.setText(source.isBlank() ? "Not configured" : source);
        systemValue.setText(method.isBlank() ? "Not configured" : method);
    });
}

}
