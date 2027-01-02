

package com.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import java.util.prefs.Preferences;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.time.ZoneId;

import com.controller.OrderController;
import com.controller.DeliveryAssignmentController;
import java.util.HashSet;
import java.util.Set;
import com.controller.OrderController;
import com.controller.AuthController;
import com.controller.CallController;
import com.controller.NurseryProductController;
import com.controller.CropGuideController;
import com.model.NurseryProductModel;
import com.model.OrderModel;
import com.model.OrderStatsModel;
import com.model.CropGuideModel;
import com.model.DeliveryAssignmentModel;
import com.model.SalesAnalyticsData;
import com.service.CloudinaryService;
import com.service.SalesAnalyticsService;
import com.service.DeliveryAssignmentService.DeliveryPartner;
import com.service.AudioRecordingService;
import com.service.SpeechToTextService;
import com.model.CallModel;
import com.service.FirebaseCallService.ConsultationMessage;
import com.service.CloudinaryService;
import com.service.CallWindow;
import com.google.cloud.firestore.ListenerRegistration;


import javafx.application.Platform;
import javafx.concurrent.Task;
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
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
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
    private final String forestGreen = KrushiNextTheme.PRIMARY_GREEN;
    private final String lightGreen = "#A8D76A";

    private final String background = "#E8F5E9";
    private final String cardColor = "#FEFCF7";
    private final String muted = "#626B62";
    private Preferences dashboardStatsCache;


    // ================= MAIN VARIABLES =================

    private VBox content;
    private File selectedImageFile;
    private InventoryManagement inventoryManagement;
    private ScrollPane scrollPane;
    private final ObservableList<Product> products1 =
    FXCollections.observableArrayList();
    // Newly Added Products
    private final ObservableList<Product> customProducts =
    FXCollections.observableArrayList();
    private VBox mainContent = new VBox();
    private ObservableList<Auction> auctionList =
        FXCollections.observableArrayList();
    // private InventoryManagement inventoryManagement = new InventoryManagement(content);
    private TableView<Auction> auctionTable = new TableView<>();
    private BorderPane root;
    private Node dashboardContent;
    private Stage primaryStage;
    private Label availableProductsValue;
    private final AuthController authController;
    private ListenerRegistration incomingCallRegistration;
    private ListenerRegistration consultationMessageRegistration;
    private ListenerRegistration activeConversationRegistration;
    private final Set<String> shownConsultationMessages = new HashSet<>();
    private String activeConsultationId;
    private String activeConsultationFarmerId;
    private String activeConsultationFarmerName;
    private VBox consultationMessageList;
    private Label consultationChatStatus;
    private TextField consultationReplyField;
    private AudioRecordingService consultationAudioRecorder;
    private boolean consultationRecording;
    private final SpeechToTextService consultationSpeechService = new SpeechToTextService();
    private VBox mainArea;
    private Label totalProductsValue;
    private Label reportTotalProductsValue;
    private String productCountText = "0";
    private ListenerRegistration productCountRegistration;
    private ListenerRegistration orderStatsRegistration;
    private ListenerRegistration nurseryOrderNotificationRegistration;
    private ListenerRegistration deliveryNotificationRegistration;
    private final Map<String, NurseryNotification> nurseryNotifications = new LinkedHashMap<>();
    private Label nurseryNotificationBadge;
    private ListenerRegistration ordersPageRegistration;
    private boolean orderStatsListenerActive;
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
    private ListenerRegistration transportAssignmentsRegistration;
    private ListenerRegistration transportNurseryPartnerRegistration;
    private DeliveryPartner transportNurseryPartner;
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
    private ListenerRegistration catalogueProductsRegistration;
    private long catalogueProductsGeneration;

    private static final class NurseryNotification {
        private final String title;
        private final String message;
        private final String destination;
        private boolean read;

        private NurseryNotification(String title, String message, String destination) {
            this.title = title;
            this.message = message;
            this.destination = destination;
        }
    }

    private final ObservableList<Product> products =
        FXCollections.observableArrayList();

    private final ObservableList<BuyerLot> buyerLots =
        FXCollections.observableArrayList();

    private final ObservableList<OrderData> orderList =
        FXCollections.observableArrayList();

    // ================= CONSTRUCTOR =================

    public NurseryDashboard(String nurseryUid) {
        this.nurseryUid = nurseryUid;
        this.authController = null;
    }

    public NurseryDashboard(AuthController authController) {
        this.authController = authController;
        this.nurseryUid = authController == null ? null : authController.getLocalId();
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

       inventoryManagement = new InventoryManagement(content, this::showDashboard, nurseryUid);
        // IMPORTANT: Only ONE ScrollPane
        scrollPane = new ScrollPane();

        scrollPane.setContent(content);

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
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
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

        // IMPORTANT: Store the original dashboard ScrollPane.
        dashboardContent = scrollPane;

content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        // Keep a stable reference to the one shared scroll container.
        dashboardContent = scrollPane;
        content.setMaxWidth(Double.MAX_VALUE);

        // Fixed footer
        //root.setBottom(createFooter());

        // Initial page
        showDashboard();
        startNurseryNotificationListeners();


        return new Scene(root, 1540, 790);
    }

    private Label createGreenLabel(String text) {
    Label label = new Label(text);
    label.setTextFill(Color.web("#246B45"));
    return label;
    }

    public void show(Stage stage) {
    this.primaryStage = stage;
    stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> {
        stopDashboardListeners();
        if (incomingCallRegistration != null) incomingCallRegistration.remove();
        if (consultationMessageRegistration != null) consultationMessageRegistration.remove();
        if (activeConversationRegistration != null) activeConversationRegistration.remove();
    });
    Scene scene = getScene(); // Use the actual name of your method
    stage.setScene(scene);
    stage.setTitle("AgroPlus - Nursery Dashboard");
    stage.setMaximized(true);
    stage.show();
}

    private void startIncomingCallListener() {
        if (authController == null || authController.getLocalId() == null) return;
        try {
            CallController calls = new CallController();
            incomingCallRegistration = calls.listenForIncomingCalls(
                    authController.getLocalId(), (call, error) -> {
                        if (error == null && call != null) {
                            Platform.runLater(() -> showIncomingCall(calls, call));
                        }
                    });
            consultationMessageRegistration = calls.listenForMessagesTo(
                    authController.getLocalId(), message -> {
                        if (!shownConsultationMessages.add(message.id())) return;
                        Platform.runLater(() -> {
                            activeConsultationId = message.conversationId();
                            activeConsultationFarmerId = message.senderId();
                            activeConsultationFarmerName = message.senderName();
                            attachActiveConversationListener(calls);
                            showIncomingConsultationMessage(calls, message);
                        });
                    }, error -> Platform.runLater(() ->
                            showCallAlert("Chat Unavailable", "Could not receive consultation messages: " + error.getMessage())));
        } catch (RuntimeException error) {
            showCallAlert("Calls Unavailable", "Could not listen for incoming calls: " + error.getMessage());
        }
    }

    private void showIncomingConsultationMessage(CallController calls, ConsultationMessage message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Consultation message");
        alert.setHeaderText("Message from farmer");
        alert.setContentText(message.text());
        ButtonType reply = new ButtonType("Reply", ButtonBar.ButtonData.OK_DONE);
        ButtonType openChat = new ButtonType("Open chat", ButtonBar.ButtonData.OTHER);
        ButtonType close = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(reply, openChat, close);
        alert.showAndWait().ifPresent(choice -> {
            if (choice == openChat) {
                showConsultationChat();
                return;
            }
            if (choice != reply) return;
            TextInputDialog response = new TextInputDialog();
            response.setTitle("Reply to farmer");
            response.setHeaderText("Send a consultation reply");
            response.setContentText("Message:");
            response.showAndWait().ifPresent(text -> {
                if (text.isBlank()) return;
                calls.sendMessage(message.conversationId(), authController.getLocalId(),
                        "Nursery", message.senderId(), text.trim(), (saved, error) -> {
                            if (error != null) Platform.runLater(() ->
                                    showCallAlert("Reply Failed", error.getMessage()));
                        });
            });
        });
    }

    private void showConsultationChat() {
        content.getChildren().clear();
        content.setPadding(new Insets(24));
        content.setSpacing(14);
        Button backButton = actionButton("\u2190", this::showDashboard);
        backButton.setMinSize(44, 44);
        backButton.setStyle("-fx-background-color: " + forestGreen + ";"
                + "-fx-background-radius: 22; -fx-text-fill: white;"
                + "-fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand;");

        Label avatar = new Label("F");
        avatar.setAlignment(Pos.CENTER);
        avatar.setMinSize(44, 44);
        avatar.setStyle("-fx-background-color: " + natureGreen + ";"
                + "-fx-background-radius: 22; -fx-text-fill: white;"
                + "-fx-font-size: 18px; -fx-font-weight: bold;");

        String farmerName = activeConsultationFarmerName == null
                || activeConsultationFarmerName.isBlank() ? "Farmer" : activeConsultationFarmerName;
        Label heading = new Label(farmerName);
        heading.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + darkGreen + ";");
        consultationChatStatus = new Label(activeConsultationFarmerId == null
                ? "Waiting for a farmer to start a consultation." : "Connected to farmer conversation.");
        consultationChatStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: " + muted + ";");
        VBox identity = new VBox(2, heading, consultationChatStatus);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Button voiceCall = actionButton("\u260E Voice", () -> startConsultationCall("voice"));
        voiceCall.setAccessibleText("Start voice call");
        Button videoCall = actionButton("\u25A3 Video", () -> startConsultationCall("video"));
        videoCall.setAccessibleText("Start video call");

        HBox chatHeader = new HBox(12, backButton, avatar, identity, voiceCall, videoCall);
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setPadding(new Insets(14, 18, 14, 18));
        chatHeader.setStyle("-fx-background-color: rgba(255,255,255,0.62);"
                + "-fx-background-radius: 16 16 0 0;"
                + "-fx-border-color: rgba(54,123,80,0.24);"
                + "-fx-border-radius: 16 16 0 0;");

        consultationMessageList = new VBox(10);
        consultationMessageList.setPadding(new Insets(16));
        consultationMessageList.setFillWidth(true);
        ScrollPane conversation = new ScrollPane(consultationMessageList);
        conversation.setFitToWidth(true);
        conversation.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        conversation.setStyle("-fx-background: #E7F5E5; -fx-background-color: #E7F5E5;");
        VBox.setVgrow(conversation, Priority.ALWAYS);
        consultationReplyField = new TextField();
        consultationReplyField.setPromptText("Type a message");
        consultationReplyField.setStyle("-fx-background-color: #D6F4D6;"
                + "-fx-control-inner-background: #D6F4D6;"
                + "-fx-text-fill: #073F2B; -fx-prompt-text-fill: #52745E;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: rgba(54,123,80,0.35);"
                + "-fx-border-radius: 8; -fx-border-width: 1;");
        HBox.setHgrow(consultationReplyField, Priority.ALWAYS);
        Button send = actionButton("Send", () -> { });
        Runnable sendReply = () -> {
            String text = consultationReplyField.getText().trim();
            if (text.isEmpty()) return;
            if (activeConsultationId == null || activeConsultationFarmerId == null) {
                consultationChatStatus.setText("Open a farmer conversation before replying.");
                return;
            }
            CallController calls = new CallController();
            calls.sendMessage(activeConsultationId, authController.getLocalId(), "Nursery",
                    activeConsultationFarmerId, text, (saved, error) -> Platform.runLater(() -> {
                        if (saved) consultationReplyField.clear();
                        else consultationChatStatus.setText("Reply could not be sent: " + error.getMessage());
                    }));
        };
        send.setOnAction(event -> sendReply.run());
        consultationReplyField.setOnAction(event -> sendReply.run());

        Button microphone = actionButton("\uD83C\uDF99", () -> { });
        microphone.setAccessibleText("Record a voice message");
        microphone.setMinSize(48, 48);
        microphone.setStyle("-fx-background-color: " + natureGreen + ";"
                + "-fx-text-fill: white; -fx-font-size: 16px;"
                + "-fx-background-radius: 24; -fx-cursor: hand;");
        microphone.setOnAction(event -> {
            if (!consultationRecording) {
                try {
                    consultationAudioRecorder = new AudioRecordingService();
                    consultationAudioRecorder.startRecording();
                    consultationRecording = true;
                    microphone.setText("\u25A0");
                } catch (Exception error) {
                    showCallAlert("Microphone Error", error.getMessage());
                }
                return;
            }

            try {
                File audioFile = consultationAudioRecorder.stopRecording();
                consultationRecording = false;
                microphone.setDisable(true);
                microphone.setText("...");
                Task<String> transcription = new Task<>() {
                    @Override
                    protected String call() throws Exception {
                        return consultationSpeechService.transcribe(audioFile, "en");
                    }
                };
                transcription.setOnSucceeded(taskEvent -> {
                    String spokenText = transcription.getValue();
                    if (spokenText != null && !spokenText.isBlank()) {
                        consultationReplyField.setText(spokenText.trim());
                    } else {
                        showCallAlert("Voice Message", "I couldn't recognize the message. Please try again.");
                    }
                    microphone.setDisable(false);
                    microphone.setText("\uD83C\uDF99");
                    audioFile.delete();
                });
                transcription.setOnFailed(taskEvent -> {
                    Throwable error = transcription.getException();
                    showCallAlert("Speech Recognition Error", error == null
                            ? "Could not transcribe the recording." : error.getMessage());
                    microphone.setDisable(false);
                    microphone.setText("\uD83C\uDF99");
                    audioFile.delete();
                });
                Thread transcriptionThread = new Thread(transcription, "nursery-chat-transcription");
                transcriptionThread.setDaemon(true);
                transcriptionThread.start();
            } catch (Exception error) {
                consultationRecording = false;
                microphone.setText("\uD83C\uDF99");
                microphone.setDisable(false);
                showCallAlert("Recording Error", error.getMessage());
            }
        });

        HBox composer = new HBox(10, consultationReplyField, send, microphone);
        composer.setAlignment(Pos.CENTER_LEFT);
        composer.setPadding(new Insets(12, 16, 12, 16));
        composer.setStyle("-fx-background-color: rgba(255,255,255,0.62);"
                + "-fx-background-radius: 0 0 16 16;"
                + "-fx-border-color: rgba(54,123,80,0.24);"
                + "-fx-border-radius: 0 0 16 16;");
        VBox chatPanel = new VBox(chatHeader, conversation, composer);
        chatPanel.setMinHeight(520);
        chatPanel.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(chatPanel, Priority.ALWAYS);
        content.getChildren().setAll(chatPanel);
        // The dashboard-wide feature theme runs when the panel is attached; restore
        // the same chat-specific surfaces and controls used by Farmer consultation.
        conversation.setStyle("-fx-background: #E7F5E5; -fx-background-color: #E7F5E5;");
        consultationReplyField.setStyle("-fx-background-color: #D6F4D6;"
                + "-fx-control-inner-background: #D6F4D6;"
                + "-fx-text-fill: #073F2B; -fx-prompt-text-fill: #52745E;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: rgba(54,123,80,0.35);"
                + "-fx-border-radius: 8; -fx-border-width: 1;");
        for (Button button : new Button[]{backButton, voiceCall, videoCall, send, microphone}) {
            KrushiNextTheme.applyPrimaryButton(button);
        }
        if (activeConsultationId != null) attachActiveConversationListener(new CallController());
    }

    private void startConsultationCall(String callType) {
        if (activeConsultationFarmerId == null || authController == null
                || authController.getLocalId() == null) {
            consultationChatStatus.setText("Open a farmer conversation before calling.");
            return;
        }
        String room = "agroplus-" + java.util.UUID.randomUUID().toString()
                .replace("-", "").substring(0, 16);
        try {
            new CallController().startCall(authController.getLocalId(),
                    activeConsultationFarmerId, callType, room, (saved, error) -> {
                        if (!saved) Platform.runLater(() -> consultationChatStatus.setText(
                                "Call could not be sent: " + error.getMessage()));
                    });
            CallWindow.openRoom(room, callType);
            consultationChatStatus.setText("Calling " + (activeConsultationFarmerName == null
                    ? "farmer" : activeConsultationFarmerName) + "...");
        } catch (RuntimeException error) {
            consultationChatStatus.setText("Call could not start: " + error.getMessage());
        }
    }

    private void attachActiveConversationListener(CallController calls) {
        if (activeConsultationId == null || consultationMessageList == null) return;
        if (activeConversationRegistration != null) activeConversationRegistration.remove();
        consultationChatStatus.setText("Live conversation with farmer");
        activeConversationRegistration = calls.listenToConversation(activeConsultationId,
                updates -> Platform.runLater(() -> {
                    consultationMessageList.getChildren().clear();
                    for (ConsultationMessage message : updates) {
                        Label bubble = new Label(message.text() == null ? "" : message.text());
                        bubble.setWrapText(true);
                        bubble.setMaxWidth(650);
                        boolean nurseryMessage = authController.getLocalId().equals(message.senderId());
                        bubble.setStyle("-fx-background-color: "
                                + (nurseryMessage ? "#D1F3C8" : "#FFFFFF")
                                + "; -fx-background-radius: 14; -fx-padding: 10 14 10 14;"
                                + " -fx-text-fill: #073F2B;");
                        HBox row = new HBox(bubble);
                        row.setAlignment(nurseryMessage ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                        consultationMessageList.getChildren().add(row);
                    }
                }), error -> Platform.runLater(() ->
                        consultationChatStatus.setText("Chat connection failed: " + error.getMessage())));
    }

    private void showIncomingCall(CallController calls, CallModel call) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Incoming consultation call");
        alert.setHeaderText("Incoming " + call.getCallType() + " call");
        alert.setContentText("A farmer is calling your nursery. Accept the call?");
        ButtonType accept = new ButtonType("Accept call", ButtonBar.ButtonData.OK_DONE);
        ButtonType decline = new ButtonType("Decline", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(accept, decline);
        alert.showAndWait().ifPresent(choice -> {
            if (choice == accept) {
                calls.acceptCall(call.getCallId(), (saved, error) -> Platform.runLater(() -> {
                    if (error != null) showCallAlert("Call Error", error.getMessage());
                    else CallWindow.openRoom(call.getRoomName(), call.getCallType());
                }));
            } else {
                calls.rejectCall(call.getCallId(), (saved, error) -> { });
            }
        });
    }

    private void showCallAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? "An unexpected call or chat error occurred." : message);
        alert.showAndWait();
    }

    // ================= SIDEBAR =================

    private void startNurseryNotificationListeners() {
        if (nurseryUid == null || nurseryUid.isBlank()) return;
        if (nurseryOrderNotificationRegistration == null) {
            try {
                nurseryOrderNotificationRegistration = orderController.listenToNurseryOrders(
                    nurseryUid,
                    orders -> Platform.runLater(() -> {
                        for (OrderModel order : orders) {
                            if (!"Pending".equalsIgnoreCase(order.getOrderStatus())) continue;
                            String orderKey = order.getDocumentId() == null
                                || order.getDocumentId().isBlank() ? order.getOrderId() : order.getDocumentId();
                            if (orderKey == null || orderKey.isBlank()) continue;
                            String farmer = order.getBuyerName() == null || order.getBuyerName().isBlank()
                                ? "A farmer" : order.getBuyerName().trim();
                            String product = order.getCropName() == null || order.getCropName().isBlank()
                                ? "an item" : order.getCropName().trim();
                            String message = farmer + " placed an order for " + order.getQuantity()
                                + " × " + product + ". Order ID: " + order.getOrderId() + ".";
                            nurseryNotifications.putIfAbsent("order:" + orderKey,
                                new NurseryNotification("New farmer order", message, "orders"));
                        }
                        refreshNurseryNotificationBadge();
                        if (isNotificationsPageShowing()) showNotifications();
                    }), error -> { });
            } catch (RuntimeException ignored) {
                // Keep the rest of the nursery dashboard usable if notifications are unavailable.
            }
        }

        if (deliveryNotificationRegistration == null) {
            try {
                deliveryNotificationRegistration = deliveryAssignmentController.listenToAllAssignments(
                    assignments -> Platform.runLater(() -> {
                        for (DeliveryAssignmentModel assignment : assignments) {
                            String assignmentId = assignment.getDocumentId();
                            if (assignmentId == null || assignmentId.isBlank()) continue;
                            if (!nurseryUid.equals(assignment.getAssignedByNurseryId())) continue;

                            String status = assignment.getDeliveryStatus();
                            if (status == null || status.isBlank()) status = assignment.getAssignmentStatus();
                            boolean accepted = "Accepted".equalsIgnoreCase(status);
                            boolean rejected = "Rejected".equalsIgnoreCase(status);
                            if (!accepted && !rejected) continue;

                            String partner = assignment.getDeliveryPartnerName();
                            if (partner == null || partner.isBlank()) partner = "The delivery partner";
                            String product = assignment.getProductName();
                            if (product == null || product.isBlank()) product = "the order";
                            String orderId = assignment.getOrderId();
                            if (orderId == null || orderId.isBlank()) orderId = assignmentId;
                            String response = accepted ? "accepted" : "rejected";
                            String key = "delivery-response:" + assignmentId + ":" + status.toLowerCase();
                            String message = partner + " " + response + " the delivery request for " + product
                                + ". Order ID: " + orderId + ".";
                            if (rejected && assignment.getRejectionReason() != null
                                    && !assignment.getRejectionReason().isBlank()) {
                                message += " Reason: " + assignment.getRejectionReason() + ".";
                            }
                            nurseryNotifications.putIfAbsent(key,
                                new NurseryNotification(accepted
                                    ? "Delivery request accepted" : "Delivery request rejected",
                                    message, "transport"));
                        }
                        refreshNurseryNotificationBadge();
                        if (isNotificationsPageShowing()) showNotifications();
                    }), error -> { });
            } catch (RuntimeException ignored) {
                // Keep the rest of the nursery dashboard usable if notifications are unavailable.
            }
        }
    }

    private void showNotifications() {
        content.getChildren().clear();
        content.setPadding(new Insets(25));
        content.setSpacing(14);
        content.getChildren().addAll(
            sectionHeading("🔔 Notifications"),
            notificationSubheading("Updates about farmer orders and delivery requests.")
        );

        long unread = nurseryNotifications.values().stream().filter(item -> !item.read).count();
        Label unreadLabel = notificationSubheading("Unread notifications: " + unread);
        Button markAllRead = actionButton("Mark All as Read", () -> {
            nurseryNotifications.values().forEach(item -> item.read = true);
            showNotifications();
        });
        content.getChildren().addAll(unreadLabel, markAllRead);

        if (nurseryNotifications.isEmpty()) {
            content.getChildren().add(notificationSubheading("No notifications yet."));
        } else {
            List<NurseryNotification> items = new ArrayList<>(nurseryNotifications.values());
            java.util.Collections.reverse(items);
            for (NurseryNotification item : items) {
                VBox card = new VBox(9);
                card.setPadding(new Insets(16));
                card.setStyle(cardStyle());
                Label title = new Label(item.title + (item.read ? " · Read" : " · Unread"));
                title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: "
                    + (item.read ? muted : darkGreen) + ";");
                Label message = new Label(item.message);
                message.setWrapText(true);
                Button open = actionButton(
                    "orders".equals(item.destination) ? "View Orders" : "View Transport Management",
                    () -> {
                        item.read = true;
                        refreshNurseryNotificationBadge();
                        if ("orders".equals(item.destination)) showOrders();
                        else showTransportManagement();
                    });
                Button markRead = actionButton(item.read ? "Read" : "Mark as Read", () -> {
                    item.read = true;
                    showNotifications();
                });
                markRead.setDisable(item.read);
                card.getChildren().addAll(title, message, new HBox(8, open, markRead));
                applyCardHover(card);
                content.getChildren().add(card);
            }
        }
        refreshNurseryNotificationBadge();
    }

    private Label notificationSubheading(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: " + muted + ";");
        return label;
    }

    private void refreshNurseryNotificationBadge() {
        long unread = nurseryNotifications.values().stream().filter(item -> !item.read).count();
        if (nurseryNotificationBadge != null) {
            nurseryNotificationBadge.setText(Long.toString(unread));
            nurseryNotificationBadge.setVisible(unread > 0);
        }
    }

    private boolean isNotificationsPageShowing() {
        if (content == null || content.getChildren().isEmpty()) return false;
        Node first = content.getChildren().get(0);
        return first instanceof Label label && "🔔 Notifications".equals(label.getText());
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(3);
        sidebar.setPrefWidth(255);
        sidebar.setMinWidth(255);
        sidebar.setMaxWidth(255);
        sidebar.setFillWidth(true);
        sidebar.setSpacing(2);
        sidebar.setPadding(new Insets(18, 14, 16, 14));
        KrushiNextTheme.applySidebar(sidebar);

        Label logo = new Label("\uD83C\uDF31 KrushiNext");
        logo.setFont(Font.font("Arial", 24));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("Nursery & Buyer");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web(lightGreen));

        VBox logoBox = new VBox(7, logo, subtitle);
        logoBox.setPadding(new Insets(8, 10, 24, 10));
        logoBox.setStyle("-fx-border-color: transparent transparent rgba(255,255,255,0.45) transparent; -fx-border-width: 0 0 1 0;");
        sidebar.getChildren().add(logoBox);

        addNavButton(sidebar, "\u25A6  Dashboard", this::showDashboard);
        addNavButton(sidebar, "\uD83C\uDF3F  My Nursery Profile", () -> {
            if (nurseryProfile == null) {
                nurseryProfile = new MyNurseryProfile(root, mainArea, nurseryUid);
            }
            nurseryProfile.showMyNurseryProfile();
        });
        addNavButton(sidebar, "\uD83C\uDF31  Product Catalogue", this::showCatalogue);
        addNavButton(sidebar, "\uD83C\uDF31  Inventory Management",
                () -> inventoryManagement.showInventoryManagement());
        addNavButton(sidebar, "\uD83D\uDCE6  Orders & Reservations", this::showOrders);
        // addNavButton(sidebar, "\uD83D\uDED2  Buyer Marketplace", this::showBuyerMarketplace);
        // addNavButton(sidebar, "\uD83D\uDCAC  Consultation Chat", this::showConsultationChat);
        addNavButton(sidebar, "\uD83D\uDCC8  Sales & Demand Trends", this::showSalesDemandTrends);
        addNavButton(sidebar, "\uD83D\uDE9A  Transport Management", this::showTransportManagement);
        addNavButton(sidebar, "\uD83D\uDD14  Notifications", this::showNotifications);
        addNavButton(sidebar, "\u2699  Settings", this::showSettings);

        Region sidebarSpacer = new Region();
        VBox.setVgrow(sidebarSpacer, Priority.ALWAYS);
        sidebar.getChildren().add(sidebarSpacer);

        Button logout = new Button("\u21AA  Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(8, 10, 8, 14));
        KrushiNextTheme.applyNavButton(logout);
        logout.setOnMouseEntered(e -> KrushiNextTheme.applyActiveNavButton(logout));
        logout.setOnMouseExited(e -> KrushiNextTheme.applyNavButton(logout));
        logout.setOnAction(e -> showLogoutConfirmation());
        sidebar.getChildren().add(logout);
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

    Button backButton = actionButton("\u2190 Back to Dashboard", this::showDashboard);

    backButton.setStyle(
        "-fx-background-color: " + forestGreen + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 7;" +
        "-fx-padding: 10 18;"
    );

    backButton.setOnAction(e -> showDashboard());

    Button addProductButton = new Button("+ Add Product");

addProductButton.setStyle(
    "-fx-background-color: " + forestGreen + ";" +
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
                    loadMessage.setText("Could not load nursery products from Firestore. Check your Firebase connection.");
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
        loadMessage.setText("Could not start the Firestore product listener.");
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

// private void showBuyerMarketplace() {

//     content.getChildren().clear();

//     VBox main = new VBox(20);
//     main.setPadding(new Insets(25));
//     main.setStyle("-fx-background-color: transparent;");

//     // PAGE HEADER

//     Label heading = new Label("🛒 Buyer Marketplace");
//     heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
//     heading.setStyle("-fx-text-fill: #004D20;");

//     Label subtitle = new Label(
//             "Connect with buyers and grow your nursery business."
//     );

//     subtitle.setFont(Font.font("Arial", 14));
//     subtitle.setStyle("-fx-text-fill: #666666;");

//     Button backButton = actionButton("\u2190", this::showDashboard);

//     backButton.setStyle(
//             "-fx-background-color: " + forestGreen + ";" +
//             "-fx-text-fill: white;" +
//             "-fx-font-weight: bold;" +
//             "-fx-background-radius: 8;" +
//             "-fx-padding: 10 18;"
//     );

//     backButton.setOnAction(e -> showDashboard());

//     VBox titleBox = new VBox(7, heading, subtitle, backButton);

//     // SEARCH BAR

//     TextField searchField = new TextField();

//     searchField.setPromptText("Search buyer or plant name...");
//     searchField.setPrefWidth(350);

//     searchField.setStyle(
//             "-fx-background-radius: 8;" +
//             "-fx-padding: 12;" +
//             "-fx-border-color: #C8E6C9;" +
//             "-fx-border-radius: 8;"
//     );

//     // STATISTICS CARDS

//     HBox stats = new HBox(15);

//     stats.getChildren().addAll(
//             createMarketplaceCard("👥 Total Buyers", "120", "#E8F5E9"),
//             createMarketplaceCard("📩 Active Enquiries", "35", "#FFF3E0"),
//             createMarketplaceCard("📦 Orders Received", "48", "#E3F2FD"),
//             createMarketplaceCard("💰 Total Sales", "₹85,000", "#F3E5F5")
//     );

//     // PLANT CATEGORIES

//     Label categoryTitle = new Label("🌱 Plant Categories");
//     categoryTitle.setStyle("-fx-text-fill: #004D20;");
//     categoryTitle.setFont(
//             Font.font("Arial", FontWeight.BOLD, 20)
//     );

//     ComboBox<String> categoryBox = new ComboBox<>();

//     categoryBox.getItems().addAll(
//             "All Categories",
//             "Flowering Plants",
//             "Fruit Plants",
//             "Indoor Plants",
//             "Medicinal Plants",
//             "Succulents",
//             "Vegetable Plants"
//     );

//     categoryBox.setValue("All Categories");
//     categoryBox.setPrefWidth(250);

//     // AVAILABLE BUYERS

//     Label buyerTitle = new Label("👥 Available Buyers");
//     buyerTitle.setStyle("-fx-text-fill: #004D20;");
//     buyerTitle.setFont(
//             Font.font("Arial", FontWeight.BOLD, 20)
//     );

//     TableView<String[]> buyerTable = new TableView<>();

//     buyerTable.setColumnResizePolicy(
//             TableView.CONSTRAINED_RESIZE_POLICY
//     );

//     buyerTable.setPrefHeight(260);
//     buyerTable.setMinHeight(200);

//     TableColumn<String[], String> idCol =
//             new TableColumn<>("Buyer ID");

//     idCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[0]
//             )
//     );

//     TableColumn<String[], String> nameCol =
//             new TableColumn<>("Buyer Name");

//     nameCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[1]
//             )
//     );

//     TableColumn<String[], String> plantCol =
//             new TableColumn<>("Plant Required");

//     plantCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[2]
//             )
//     );

//     TableColumn<String[], String> quantityCol =
//             new TableColumn<>("Quantity");

//     quantityCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[3]
//             )
//     );

//     TableColumn<String[], String> locationCol =
//             new TableColumn<>("Location");

//     locationCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[4]
//             )
//     );

//     TableColumn<String[], String> budgetCol =
//             new TableColumn<>("Budget");

//     budgetCol.setCellValueFactory(
//             data -> new javafx.beans.property.SimpleStringProperty(
//                     data.getValue()[5]
//             )
//     );

//     buyerTable.getColumns().addAll(
//             idCol, nameCol, plantCol,
//             quantityCol, locationCol, budgetCol
//     );

//     ObservableList<String[]> buyers =
//             FXCollections.observableArrayList();

//     buyers.add(new String[]{
//             "B001", "Rahul Patil", "Rose Plants",
//             "200", "Pune", "₹10,000"
//     });

//     buyers.add(new String[]{
//             "B002", "Amit Sharma", "Mango Plants",
//             "100", "Nashik", "₹15,000"
//     });

//     buyers.add(new String[]{
//             "B003", "Priya Deshmukh", "Indoor Plants",
//             "150", "Mumbai", "₹12,000"
//     });

//     buyers.add(new String[]{
//             "B004", "Sneha Kulkarni", "Medicinal Plants",
//             "300", "Satara", "₹20,000"
//     });

//     buyers.add(new String[]{
//             "B005", "Rohan Joshi", "Succulents",
//             "100", "Kolhapur", "₹8,000"
//     });

//     buyerTable.setItems(buyers);

//     // SEARCH FUNCTIONALITY

//     Runnable filterBuyers = () -> {

//         String keyword = searchField.getText()
//                 .toLowerCase()
//                 .trim();

//         String category = categoryBox.getValue();

//         ObservableList<String[]> filtered =
//                 FXCollections.observableArrayList();

//         for (String[] buyer : buyers) {

//             boolean matchesSearch =
//                     buyer[1].toLowerCase().contains(keyword) ||
//                     buyer[2].toLowerCase().contains(keyword) ||
//                     buyer[4].toLowerCase().contains(keyword);

//             boolean matchesCategory =
//                     category.equals("All Categories") ||
//                     (category.equals("Flowering Plants") &&
//                             buyer[2].equals("Rose Plants")) ||
//                     (category.equals("Fruit Plants") &&
//                             buyer[2].equals("Mango Plants")) ||
//                     (category.equals("Indoor Plants") &&
//                             buyer[2].equals("Indoor Plants")) ||
//                     (category.equals("Medicinal Plants") &&
//                             buyer[2].equals("Medicinal Plants")) ||
//                     (category.equals("Succulents") &&
//                             buyer[2].equals("Succulents"));

//             if (matchesSearch && matchesCategory) {
//                 filtered.add(buyer);
//             }
//         }

//         buyerTable.setItems(filtered);
//     };

//     searchField.textProperty().addListener(
//             (obs, oldValue, newValue) -> filterBuyers.run()
//     );

//     categoryBox.setOnAction(
//             e -> filterBuyers.run()
//     );

//     // VIEW BUYER DETAILS BUTTON

//     Button viewButton = new Button("View Buyer Details");

//     viewButton.setStyle(
//             "-fx-background-color: #08752E;" +
//             "-fx-text-fill: white;" +
//             "-fx-background-radius: 7;" +
//             "-fx-padding: 10 18;"
//     );

//     viewButton.setOnAction(e -> {

//         String[] selected = buyerTable.getSelectionModel()
//                 .getSelectedItem();

//         if (selected == null) {

//             showMarketplaceAlert(
//                     "Please select a buyer first."
//             );

//         } else {

//             Alert alert = new Alert(Alert.AlertType.INFORMATION);

//             alert.setTitle("Buyer Details");
//             alert.setHeaderText("Buyer Information");

//             alert.setContentText(
//                     "Buyer ID: " + selected[0] +
//                     "\nBuyer Name: " + selected[1] +
//                     "\nPlant Required: " + selected[2] +
//                     "\nQuantity: " + selected[3] +
//                     "\nLocation: " + selected[4] +
//                     "\nBudget: " + selected[5]
//             );

//             alert.showAndWait();
//         }
//     });

//     HBox searchBox = new HBox(
//             12,
//             searchField,
//             categoryBox,
//             viewButton
//     );

//     searchBox.setAlignment(Pos.CENTER_LEFT);

//     // BUYER ENQUIRIES

//     Label enquiryTitle = new Label("📩 Buyer Enquiry Management");

//     enquiryTitle.setFont(
//             Font.font("Arial", FontWeight.BOLD, 20)
//     );

//     TableView<String[]> enquiryTable = new TableView<>();

//     enquiryTable.setColumnResizePolicy(
//             TableView.CONSTRAINED_RESIZE_POLICY
//     );

//     enquiryTable.setPrefHeight(220);
//     enquiryTable.setMinHeight(180);

//     TableColumn<String[], String> enquiryId =
//             new TableColumn<>("Enquiry ID");

//     enquiryId.setCellValueFactory(
//             d -> new javafx.beans.property.SimpleStringProperty(
//                     d.getValue()[0]
//             )
//     );

//     TableColumn<String[], String> enquiryBuyer =
//             new TableColumn<>("Buyer Name");

//     enquiryBuyer.setCellValueFactory(
//             d -> new javafx.beans.property.SimpleStringProperty(
//                     d.getValue()[1]
//             )
//     );

//     TableColumn<String[], String> enquiryPlant =
//             new TableColumn<>("Plant");

//     enquiryPlant.setCellValueFactory(
//             d -> new javafx.beans.property.SimpleStringProperty(
//                     d.getValue()[2]
//             )
//     );

//     TableColumn<String[], String> enquiryQuantity =
//             new TableColumn<>("Quantity");

//     enquiryQuantity.setCellValueFactory(
//             d -> new javafx.beans.property.SimpleStringProperty(
//                     d.getValue()[3]
//             )
//     );

//     TableColumn<String[], String> enquiryStatus =
//             new TableColumn<>("Status");

//     enquiryStatus.setCellValueFactory(
//             d -> new javafx.beans.property.SimpleStringProperty(
//                     d.getValue()[4]
//             )
//     );

//     enquiryTable.getColumns().addAll(
//             enquiryId,
//             enquiryBuyer,
//             enquiryPlant,
//             enquiryQuantity,
//             enquiryStatus
//     );

//     ObservableList<String[]> enquiries =
//             FXCollections.observableArrayList();

//     enquiries.add(new String[]{
//             "E001", "Rahul Patil", "Rose Plants",
//             "200", "Pending"
//     });

//     enquiries.add(new String[]{
//             "E002", "Amit Sharma", "Mango Plants",
//             "100", "Accepted"
//     });

//     enquiries.add(new String[]{
//             "E003", "Priya Deshmukh", "Indoor Plants",
//             "150", "Pending"
//     });

//     enquiryTable.setItems(enquiries);

//     // ACCEPT BUTTON

//     Button acceptButton = new Button("✓ Accept Enquiry");

//     acceptButton.setStyle(
//             "-fx-background-color: #08752E;" +
//             "-fx-text-fill: white;" +
//             "-fx-font-weight: bold;" +
//             "-fx-background-radius: 7;" +
//             "-fx-padding: 10 18;"
//     );

//     acceptButton.setOnAction(e -> {

//         String[] selected = enquiryTable.getSelectionModel()
//                 .getSelectedItem();

//         if (selected == null) {

//             showMarketplaceAlert(
//                     "Please select an enquiry first."
//             );

//         } else {

//             selected[4] = "Accepted";

//             enquiryTable.refresh();

//             showMarketplaceAlert(
//                     "Enquiry accepted successfully!"
//             );
//         }
//     });

//     // REJECT BUTTON

//     Button rejectButton = new Button("✕ Reject Enquiry");

//     rejectButton.setStyle(
//             "-fx-background-color: #D32F2F;" +
//             "-fx-text-fill: white;" +
//             "-fx-font-weight: bold;" +
//             "-fx-background-radius: 7;" +
//             "-fx-padding: 10 18;"
//     );

//     rejectButton.setOnAction(e -> {

//         String[] selected = enquiryTable.getSelectionModel()
//                 .getSelectedItem();

//         if (selected == null) {

//             showMarketplaceAlert(
//                     "Please select an enquiry first."
//             );

//         } else {

//             selected[4] = "Rejected";

//             enquiryTable.refresh();

//             showMarketplaceAlert(
//                     "Enquiry rejected."
//             );
//         }
//     });

//     HBox enquiryButtons = new HBox(
//             12, acceptButton, rejectButton
//     );

//     enquiryButtons.setAlignment(Pos.CENTER_LEFT);

//     // RECENT ACTIVITIES

//     Label activityTitle = new Label(
//             "📊 Recent Marketplace Activities"
//     );

//     activityTitle.setFont(
//             Font.font("Arial", FontWeight.BOLD, 20)
//     );

//     VBox activityBox = new VBox(12);

//     activityBox.setPadding(new Insets(18));

//     activityBox.setStyle(
//             "-fx-background-color: white;" +
//             "-fx-background-radius: 12;" +
//             "-fx-border-color: #D5E8D0;" +
//             "-fx-border-radius: 12;"
//     );

//     activityBox.getChildren().addAll(

//             new Label("🟢 New enquiry received from Rahul Patil"),

//             new Label("📦 Order accepted from Amit Sharma"),

//             new Label("🌱 New buyer interested in Indoor Plants"),

//             new Label("💰 Marketplace order completed successfully")
//     );

//     // ADD ALL COMPONENTS

//     main.getChildren().addAll(
//             titleBox,
//             searchBox,
//             stats,
//             categoryTitle,
//             buyerTitle,
//             buyerTable,
//             viewButton,
//             enquiryTitle,
//             enquiryTable,
//             enquiryButtons,
//             activityTitle,
//             activityBox
//     );

//     // SCROLL PANE

//     ScrollPane scrollPane = new ScrollPane(main);

//     scrollPane.setFitToWidth(true);
//     scrollPane.setPannable(true);

//     scrollPane.setVbarPolicy(
//             ScrollPane.ScrollBarPolicy.NEVER
//     );

//     scrollPane.setHbarPolicy(
//             ScrollPane.ScrollBarPolicy.NEVER
//     );

//     scrollPane.setStyle(
//             "-fx-background: #F7FBF2;" +
//             "-fx-background-color: #F7FBF2;"
//     );

//     content.getChildren().setAll(scrollPane);
// }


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
Button backButton = actionButton("\u2190", this::showDashboard);

backButton.setStyle(
        "-fx-background-color: " + forestGreen + ";" +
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

        Button backButton = actionButton("\u2190", this::showDashboard);
        backButton.setStyle(
            "-fx-background-color: " + forestGreen + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 18;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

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

        content.getChildren().addAll(heading, subtitle, backButton,
                liveStatus, metrics, charts, tableCard);

        SalesAnalyticsData[] latestData = new SalesAnalyticsData[1];
        Runnable render = () -> {
            if (latestData[0] == null) return;
            SalesAnalyticsData.Summary summary = latestData[0].summarize(
                    SalesAnalyticsData.Range.LAST_30_DAYS,
                    SalesAnalyticsData.Granularity.DAILY,
                    ZoneId.systemDefault());
            renderSalesAnalytics(summary, values, revenueChart, demandChart, table);
        };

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

    Button backButton = actionButton("\u2190", this::showDashboard);

    backButton.setStyle(
        "-fx-background-color: " + forestGreen + ";" +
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

    Button addDriver = new Button("+ Assign Driver");

    addDriver.setStyle(buttonStyle());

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

    addDriver.setOnAction(event -> assignDriverToNursery());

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

    // Button addDelivery = new Button("+ Add Delivery");

    // addDelivery.setStyle(buttonStyle());

    // addDelivery.setOnAction(e -> {

    //     Dialog<TransportDelivery> dialog =
    //         new Dialog<>();

    //     dialog.setTitle("Add New Delivery");
    //     dialog.setHeaderText("Enter Delivery Information");

    //     ButtonType saveButton =
    //         new ButtonType(
    //             "Save Delivery",
    //             ButtonBar.ButtonData.OK_DONE
    //         );

    //     dialog.getDialogPane().getButtonTypes().addAll(
    //         saveButton,
    //         ButtonType.CANCEL
    //     );

    //     TextField customer = new TextField();
    //     customer.setPromptText("Customer Name");

    //     TextField plant = new TextField();
    //     plant.setPromptText("Plant Name");

    //     TextField quantity = new TextField();
    //     quantity.setPromptText("Quantity");

    //     TextField driver = new TextField();
    //     driver.setPromptText("Driver Name");

    //     DatePicker datePicker = new DatePicker();

    //     ComboBox<String> status =
    //         new ComboBox<>();

    //     status.getItems().addAll(
    //         "Pending",
    //         "In Transit",
    //         "Delivered",
    //         "Cancelled"
    //     );

    //     status.setValue("Pending");

    //     GridPane form = new GridPane();

    //     form.setHgap(12);
    //     form.setVgap(12);

    //     form.add(new Label("Customer:"), 0, 0);
    //     form.add(customer, 1, 0);

    //     form.add(new Label("Plant:"), 0, 1);
    //     form.add(plant, 1, 1);

    //     form.add(new Label("Quantity:"), 0, 2);
    //     form.add(quantity, 1, 2);

    //     form.add(new Label("Driver:"), 0, 3);
    //     form.add(driver, 1, 3);

    //     form.add(new Label("Delivery Date:"), 0, 4);
    //     form.add(datePicker, 1, 4);

    //     form.add(new Label("Status:"), 0, 5);
    //     form.add(status, 1, 5);

    //     dialog.getDialogPane().setContent(form);

    //     dialog.setResultConverter(button -> {

    //         if (button == saveButton) {

    //             if (customer.getText().trim().isEmpty()
    //                 || plant.getText().trim().isEmpty()
    //                 || quantity.getText().trim().isEmpty()
    //                 || driver.getText().trim().isEmpty()
    //                 || datePicker.getValue() == null) {

    //                 showMessage(
    //                     "Error",
    //                     "Please fill all delivery details."
    //                 );

    //                 return null;
    //             }

    //             try {

    //                 int qty = Integer.parseInt(
    //                     quantity.getText().trim()
    //                 );

    //                 if (qty <= 0) {
    //                     showMessage(
    //                         "Error",
    //                         "Quantity must be greater than zero."
    //                     );

    //                     return null;
    //                 }

    //                 return new TransportDelivery(
    //                     "DEL" + (deliveries.size() + 1),
    //                     customer.getText(),
    //                     plant.getText(),
    //                     String.valueOf(qty),
    //                     driver.getText(),
    //                     datePicker.getValue().toString(),
    //                     status.getValue(),
    //                     "Manually entered in Transport Management."
    //                 );

    //             } catch (NumberFormatException ex) {

    //                 showMessage(
    //                     "Error",
    //                     "Enter a valid quantity."
    //                 );

    //                 return null;
    //             }
    //         }

    //         return null;
    //     });

    //     dialog.showAndWait().ifPresent(delivery -> {

    //         deliveries.add(delivery);

    //         showMessage(
    //             "Success",
    //             "Delivery added successfully!"
    //         );

    //         showTransportManagement();
    //     });
    // });


    // DELETE DELIVERY BUTTON

    // Button deleteDelivery =
    //     new Button("🗑 Delete Delivery");

    // deleteDelivery.setStyle(
    //     "-fx-background-color: #B83A3A;" +
    //     "-fx-text-fill: white;" +
    //     "-fx-padding: 10 18;" +
    //     "-fx-background-radius: 7;"
    // );

    // deleteDelivery.setOnAction(e -> {

    //     TransportDelivery selected =
    //         deliveryTable.getSelectionModel()
    //             .getSelectedItem();

    //     if (selected == null) {

    //         showMessage(
    //             "Delivery",
    //             "Please select a delivery to delete."
    //         );

    //         return;
    //     }

    //     deliveries.remove(selected);

    //     showTransportManagement();
    // });


    // HBox deliveryButtons = new HBox(
    //     12,
    //     addDelivery,
    //     deleteDelivery
    // );

    deliveryCard.getChildren().addAll(
        deliveryHeading,
        deliveryTable
    );

    content.getChildren().add(deliveryCard);

    applyTransportAssignments(transportAssignments);
    startTransportAssignmentsListener();


    // =================================
}

private void assignDriverToNursery() {
    deliveryAssignmentController.listDeliveryPartners((partners, error) -> Platform.runLater(() -> {
        if (error != null) {
            showMessage("Assign Driver", error.getMessage() == null
                ? "Could not load available delivery boys." : error.getMessage());
            return;
        }
        if (partners == null || partners.isEmpty()) {
            showMessage("Assign Driver", "No on-duty delivery boys are available.");
            return;
        }

        Map<String, DeliveryPartner> partnerChoices = new LinkedHashMap<>();
        for (DeliveryPartner partner : partners) {
            String label = partner.name() + "  |  " + partner.mobile() + "  |  " + partner.id();
            partnerChoices.put(label, partner);
        }

        ComboBox<String> partnerSelector = new ComboBox<>(
            FXCollections.observableArrayList(partnerChoices.keySet()));
        partnerSelector.setMaxWidth(Double.MAX_VALUE);
        partnerSelector.setPromptText("Select delivery boy");
        partnerSelector.getSelectionModel().selectFirst();

        VBox form = new VBox(10, partnerSelector);
        form.setPadding(new Insets(12));

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Driver");
        dialog.setHeaderText("Select a delivery boy");
        ButtonType linkButton = new ButtonType("Assign & Notify", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(linkButton, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form);
        dialog.showAndWait().ifPresent(result -> {
            if (result != linkButton) return;
            DeliveryPartner partner = partnerChoices.get(partnerSelector.getValue());
            if (partner == null) {
                showMessage("Assign Driver", "Select a delivery boy first.");
                return;
            }
            deliveryAssignmentController.linkPartnerToNursery(
                nurseryUid, partner.id(), (saved, saveError) ->
                    Platform.runLater(() -> {
                        if (saveError != null || !Boolean.TRUE.equals(saved)) {
                            showMessage("Assign Driver", saveError == null
                                ? "The driver could not be linked." : saveError.getMessage());
                            return;
                        }
                    }));
        });
    }));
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
    long generation = transportListenerGeneration;
    if (transportAssignmentsRegistration == null) {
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
    if (transportNurseryPartnerRegistration == null) {
        try {
            transportNurseryPartnerRegistration =
                deliveryAssignmentController.listenToNurseryLinkedPartner(
                    nurseryUid,
                    partner -> Platform.runLater(() -> {
                        if (generation != transportListenerGeneration) return;
                        transportNurseryPartner = partner;
                        refreshTransportDrivers();
                    }),
                    error -> Platform.runLater(() -> {
                        if (generation == transportListenerGeneration) {
                            showMessage("Driver Management", error.getMessage() == null
                                ? "Could not load the nursery's linked driver." : error.getMessage());
                        }
                    }));
        } catch (RuntimeException error) {
            showMessage("Driver Management", error.getMessage() == null
                ? "Could not connect to the nursery's linked driver." : error.getMessage());
        }
    }
}

private void stopTransportAssignmentsListener() {
    transportListenerGeneration++;
    if (transportAssignmentsRegistration != null) {
        transportAssignmentsRegistration.remove();
        transportAssignmentsRegistration = null;
    }
    if (transportNurseryPartnerRegistration != null) {
        transportNurseryPartnerRegistration.remove();
        transportNurseryPartnerRegistration = null;
    }
    transportNurseryPartner = null;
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
    if (transportNurseryPartner != null
            && !partners.containsKey(transportNurseryPartner.id())) {
        rows.add(new String[]{
            transportNurseryPartner.id(),
            transportNurseryPartner.name().isBlank()
                ? "Not provided" : transportNurseryPartner.name(),
            transportNurseryPartner.mobile().isBlank()
                ? "Not provided" : transportNurseryPartner.mobile(),
            "Not provided",
            "Linked to nursery"
        });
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

// private void showCommunicationHub() {

//     content.getChildren().clear();
//     content.setSpacing(15);
//     content.setPadding(new Insets(18));

//     // PAGE HEADING
//     addPageHeading(
//         "💬 Communication Hub",
//         "Connect and communicate with your farmers."
//     );

//     // MAIN CONTAINER
//     HBox mainContainer = new HBox(15);
//     mainContainer.setPadding(new Insets(10));
//     mainContainer.setMinHeight(570);
//     mainContainer.setPrefHeight(650);
//     mainContainer.setMaxWidth(Double.MAX_VALUE);

//     // =====================================
//     // LEFT SIDE - FARMER CONTACTS
//     // =====================================

//     VBox contactsPanel = new VBox(12);
//     contactsPanel.setPadding(new Insets(18));
//     contactsPanel.setPrefWidth(300);
//     contactsPanel.setMinWidth(260);
//     contactsPanel.setMaxWidth(320);
//     contactsPanel.setStyle(KrushiNextTheme.CARD_STYLE);

//     Label contactsHeading = new Label("Farmers");
//     contactsHeading.setFont(
//         Font.font("Arial", FontWeight.BOLD, 20)
//     );

//     TextField searchField = new TextField();
//     searchField.setPromptText("Search farmer...");

//     VBox farmerList = new VBox(8);

//     String[][] farmers = {
//         {"Rahul Patil", "Pune", "Online"},
//         {"Sneha Kulkarni", "Nashik", "Offline"},
//         {"Amit Sharma", "Satara", "Online"},
//         {"Priya Deshmukh", "Mumbai", "Offline"},
//         {"Rohan Joshi", "Kolhapur", "Online"}
//     };

//     Label selectedFarmer = new Label("Rahul Patil");

//     VBox messagesBox = new VBox(12);
//     messagesBox.setPadding(new Insets(15));

//     Label chatTitle = new Label("Rahul Patil");
//     chatTitle.setFont(
//         Font.font("Arial", FontWeight.BOLD, 19)
//     );

//     Label chatSubtitle = new Label("Farmer • Pune");

//     Runnable showDemoMessages = () -> {

//         messagesBox.getChildren().clear();

//         Label received = new Label(
//             "Hello, I want information about your plants."
//         );
//         received.setWrapText(true);
//         received.setMaxWidth(300);
//         received.setPadding(new Insets(12));
//         received.setStyle(
//             "-fx-background-color: #DDF4D9;" +
//             "-fx-background-radius: 12;"
//         );

//         Label sent = new Label(
//             "Sure! Please tell me which plant you are interested in."
//         );
//         sent.setWrapText(true);
//         sent.setMaxWidth(300);
//         sent.setPadding(new Insets(12));
//         sent.setStyle(
//             "-fx-background-color: #C8EBCB;" +
//             "-fx-background-radius: 12;"
//         );

//         HBox receivedBox = new HBox(received);
//         receivedBox.setAlignment(Pos.CENTER_LEFT);

//         HBox sentBox = new HBox(sent);
//         sentBox.setAlignment(Pos.CENTER_RIGHT);

//         messagesBox.getChildren().addAll(
//             receivedBox,
//             sentBox
//         );
//     };

//     for (String[] farmer : farmers) {

//         Button farmerButton = new Button(
//             "👤  " + farmer[0] +
//             "\n      " + farmer[1] +
//             " • " + farmer[2]
//         );

//         farmerButton.setMaxWidth(Double.MAX_VALUE);
//         farmerButton.setMinHeight(65);
//         farmerButton.setAlignment(Pos.CENTER_LEFT);
//         farmerButton.setWrapText(true);

//         farmerButton.setOnAction(e -> {

//             selectedFarmer.setText(farmer[0]);
//             chatTitle.setText(farmer[0]);
//             chatSubtitle.setText(
//                 "Farmer • " + farmer[1] +
//                 " • " + farmer[2]
//             );

//             showDemoMessages.run();
//         });

//         searchField.textProperty().addListener(
//             (obs, oldValue, newValue) -> {

//                 boolean matches =
//                     farmer[0].toLowerCase().contains(
//                         newValue.toLowerCase()
//                     );

//                 farmerButton.setVisible(matches);
//                 farmerButton.setManaged(matches);
//             }
//         );

//         farmerList.getChildren().add(farmerButton);
//     }

//     ScrollPane contactsScroll = new ScrollPane(farmerList);
//     contactsScroll.setFitToWidth(true);
//     contactsScroll.setHbarPolicy(
//         ScrollPane.ScrollBarPolicy.NEVER
//     );
//     contactsScroll.setVbarPolicy(
//         ScrollPane.ScrollBarPolicy.NEVER
//     );

//     VBox.setVgrow(contactsScroll, Priority.ALWAYS);

//     contactsPanel.getChildren().addAll(
//         contactsHeading,
//         searchField,
//         contactsScroll
//     );

    // =====================================
    // RIGHT SIDE - CHAT WINDOW
    // =====================================

    // VBox chatPanel = new VBox(12);
    // chatPanel.setPadding(new Insets(18));
    // chatPanel.setStyle(KrushiNextTheme.CARD_STYLE);
    // HBox.setHgrow(chatPanel, Priority.ALWAYS);

    // // CHAT HEADER
    // HBox chatHeader = new HBox(12);
    // chatHeader.setAlignment(Pos.CENTER_LEFT);

    // VBox farmerDetails = new VBox(5);
    // farmerDetails.getChildren().addAll(
    //     chatTitle,
    //     chatSubtitle
    // );

    // Region headerSpacer = new Region();
    // HBox.setHgrow(headerSpacer, Priority.ALWAYS);

    // // AUDIO CALL
    // Button audioCallButton = new Button("📞 Audio Call");

    // audioCallButton.setOnAction(e -> {
    //     new Alert(
    //         Alert.AlertType.INFORMATION,
    //         "Audio calling will be connected in the next implementation."
    //     ).showAndWait();
    // });

    // // VIDEO CALL
    // Button videoCallButton = new Button("🎥 Video Call");

    // videoCallButton.setOnAction(e -> {
    //     new Alert(
    //         Alert.AlertType.INFORMATION,
    //         "Video calling will be connected in the next implementation."
    //     ).showAndWait();
    // });

    // chatHeader.getChildren().addAll(
    //     farmerDetails,
    //     headerSpacer,
    //     audioCallButton,
    //     videoCallButton
    // );

    // // MESSAGES AREA
   // ScrollPane messageScroll = new ScrollPane(messagesBox);

    // messageScroll.setFitToWidth(true);
    // messageScroll.setHbarPolicy(
    //     ScrollPane.ScrollBarPolicy.NEVER
    // );
    // messageScroll.setVbarPolicy(
    //     ScrollPane.ScrollBarPolicy.NEVER
    // );
    // messageScroll.setPannable(true);
    // messageScroll.setStyle(
    //     "-fx-background: transparent;" +
    //     "-fx-background-color: transparent;"
    // );

    // VBox.setVgrow(messageScroll, Priority.ALWAYS);

    // // showDemoMessages.run();

    // // MESSAGE INPUT
    // TextField messageInput = new TextField();
    // messageInput.setPromptText("Type a message...");
    // HBox.setHgrow(messageInput, Priority.ALWAYS);

    // Button attachmentButton = new Button("📎");

    // attachmentButton.setOnAction(e -> {
    //     new Alert(
    //         Alert.AlertType.INFORMATION,
    //         "File sharing will be added in the next implementation."
    //     ).showAndWait();
    // });

    // Button sendButton = new Button("➤ Send");

    // Runnable sendMessage = () -> {

    //     String message = messageInput.getText().trim();

    //     if (message.isEmpty()) {
    //         return;
    //     }

    //     Label sentMessage = new Label(message);
    //     sentMessage.setWrapText(true);
    //     sentMessage.setMaxWidth(350);
    //     sentMessage.setPadding(new Insets(12));
    //     sentMessage.setStyle(
    //         "-fx-background-color: #C8EBCB;" +
    //         "-fx-background-radius: 12;"
    //     );

    //     HBox messageRow = new HBox(sentMessage);
    //     messageRow.setAlignment(Pos.CENTER_RIGHT);

    //     messagesBox.getChildren().add(messageRow);

    //     messageInput.clear();

    //     messageScroll.setVvalue(1.0);
    // };

    // sendButton.setOnAction(e -> sendMessage.run());

    // messageInput.setOnAction(e -> sendMessage.run());

    // HBox messageBar = new HBox(
    //     10,
    //     attachmentButton,
    //     messageInput,
    //     sendButton
    // );

//     messageBar.setAlignment(Pos.CENTER);

//     chatPanel.getChildren().addAll(
//         chatHeader,
//         new Separator(),
//         messageScroll,
//         new Separator(),
//         messageBar
//     );

//     mainContainer.getChildren().addAll(
//         contactsPanel,
//         chatPanel
//     );

//     content.getChildren().add(mainContainer);
// }


// ================= SETTINGS =================
private void showSettings() {

    content.getChildren().clear();


    addPageHeading(
        "⚙ Settings",
        "Manage your account and application preferences."
    );

    // BACK TO DASHBOARD BUTTON

Button backButton = actionButton("\u2190", this::showDashboard);

backButton.setStyle(
    "-fx-background-color: " + forestGreen + ";" +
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
        HBox header = new HBox(18);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMinHeight(75);
        header.setPrefHeight(75);
        KrushiNextTheme.applyHeader(header);

        Label heading = new Label("Nursery Dashboard");
        heading.setFont(Font.font("Arial", 20));
        heading.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        SVGPath bellIcon = new SVGPath();
        bellIcon.setContent(
            "M12 2C9.24 2 7 4.24 7 7V11.5C7 13.43 6.21 15.17 5 16.5V18H19V16.5C17.79 15.17 17 13.43 17 11.5V7C17 4.24 14.76 2 12 2ZM10 20C10 21.1 10.9 22 12 22C13.1 22 14 21.1 14 20H10Z"
        );
        bellIcon.setFill(Color.WHITE);

        Button notification = new Button();
        notification.setGraphic(bellIcon);
        notification.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        notification.setAccessibleText("Open notifications");
        notification.setOnAction(e -> showNotifications());

        nurseryNotificationBadge = new Label("0");
        nurseryNotificationBadge.setVisible(false);
        nurseryNotificationBadge.setStyle(
            "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";" +
            "-fx-text-fill: " + KrushiNextTheme.WHITE + ";" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20;" +
            "-fx-padding: 3 6 3 6;"
        );

        StackPane notificationBox = new StackPane(notification, nurseryNotificationBadge);
        StackPane.setAlignment(nurseryNotificationBadge, Pos.TOP_RIGHT);
        nurseryNotificationBadge.setTranslateX(5);
        nurseryNotificationBadge.setTranslateY(-5);
        notificationBox.setMinSize(40, 40);
        notificationBox.setPrefSize(40, 40);

        Button addProduct = new Button("+ Add Product");
        addProduct.setStyle(
            "-fx-background-color: " + lightGreen + ";" +
            "-fx-text-fill: " + darkGreen + ";" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 18;" +
            "-fx-cursor: hand;"
        );
        addProduct.setOnAction(e -> showAddProductDialog());

        header.getChildren().addAll(heading, spacer, notificationBox, addProduct);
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
        content.setPadding(new Insets(22));
        content.setSpacing(18);
        productCountText = readDashboardCacheValue("availableProducts", "0");

        addPageHeading(
            "Nursery & Supplier Dashboard",
            "Manage sapling stock, customer orders, market prices and dispatches."
        );

        GridPane stats = new GridPane();

        stats.setHgap(18);
        stats.setVgap(18);
        stats.setMaxHeight(Region.USE_PREF_SIZE);

        for (int i = 0; i < 3; i++) {

            ColumnConstraints column =
                new ColumnConstraints();

            column.setPercentWidth(33.33);

            stats.getColumnConstraints().add(column);
        }

        availableProductsValue = addStatCard(stats, "Available Product",
            productCountText, 0, 0);
        totalProductsValue = addStatCard(stats, "Total Product",
            readDashboardCacheValue("totalProducts", "0"), 1, 0);
        startProductCountListener();

        totalOrdersValue = addStatCard(stats, "Total Orders", readDashboardCacheValue("totalOrders", "0"), 2, 0);

        monthlySalesValue = addStatCard(stats, "Monthly Sales",
            readDashboardCacheValue("monthlySales", formatRupees(BigDecimal.ZERO)), 0, 1);

        pendingRequestsValue = addStatCard(stats, "Pending Requests", readDashboardCacheValue("pendingRequests", "0"), 1, 1);

        totalRevenueValue = addStatCard(stats, "Total Revenue",
            readDashboardCacheValue("totalRevenue", formatRupees(BigDecimal.ZERO)), 2, 1);

        startOrderStatsListener();
        content.getChildren().add(stats);

// ================= QUICK ACTIONS =================

FlowPane actions = new FlowPane();
actions.setHgap(14);
actions.setVgap(12);
actions.setPrefWrapLength(820);
actions.setMaxWidth(820);
actions.setMinHeight(Region.USE_PREF_SIZE);
actions.setPrefHeight(Region.USE_COMPUTED_SIZE);

List<Button> quickActionButtons = List.of(
    actionButton("\u2795 Add New Product", this::showAddProductDialog),
    actionButton("\uD83D\uDCE6 Manage Inventory", this::showInventory),
    actionButton("\uD83D\uDCE6 View Orders", this::showOrders),
    actionButton("\uD83C\uDF31 Product Catalogue", this::showCatalogue),
    actionButton("\uD83D\uDCC8 Sales & Reports", this::showSalesDemandTrends)
);
for (Button button : quickActionButtons) {
    button.setMinSize(260, 68);
    button.setPrefSize(260, 68);
    button.setMaxSize(260, 68);
    button.getProperties().put("quickActionCard", true);
    button.setStyle(KrushiNextTheme.CARD_STYLE +
        "-fx-font-size: 16px; -fx-font-weight: bold;");
    button.setTextFill(Color.web(natureGreen));
}
actions.getChildren().addAll(quickActionButtons);

Label quickActionsHeading = sectionHeading("Quick Actions");
VBox.setMargin(quickActionsHeading, new Insets(12, 0, 0, 0));
content.getChildren().addAll(quickActionsHeading, actions);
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
        card.setMinHeight(104);
        card.setPrefHeight(104);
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

    private String readDashboardCacheValue(String key, String fallback) {
        try {
            return dashboardStatsCache().get(key, fallback);
        } catch (RuntimeException error) {
            return fallback;
        }
    }

    private void writeDashboardCacheValues(String... keyValues) {
        try {
            Preferences cache = dashboardStatsCache();
            for (int i = 0; i + 1 < keyValues.length; i += 2) {
                cache.put(keyValues[i], keyValues[i + 1]);
            }
        } catch (RuntimeException ignored) {
            // The live Firebase dashboard remains available if local caching is disabled.
        }
    }

    private Preferences dashboardStatsCache() {
        if (dashboardStatsCache == null) {
            String cacheKey = nurseryUid == null || nurseryUid.isBlank()
                    ? "default" : nurseryUid.replaceAll("[^A-Za-z0-9._-]", "_");
            dashboardStatsCache = Preferences.userNodeForPackage(NurseryDashboard.class)
                    .node("dashboardStats").node(cacheKey);
        }
        return dashboardStatsCache;
    }
    private void startProductCountListener() {
        if (productCountRegistration != null) {
            return;
        }

        try {
            productCountRegistration = productController.listenToProductCounts((counts, error) -> {
                Platform.runLater(() -> {
                    if (availableProductsValue == null || totalProductsValue == null) {
                        return;
                    }
                    if (error != null) {
                        setProductCountError(error);
                    } else if (counts != null) {
                        productCountText = String.valueOf(counts.available());
                        updateProductCountLabels();
                        totalProductsValue.setText(String.valueOf(counts.total()));
                        totalProductsValue.setTooltip(null);
                        writeDashboardCacheValues("availableProducts", productCountText,
                                "totalProducts", String.valueOf(counts.total()));
                    }
                });
            });
        } catch (RuntimeException error) {
            setProductCountError(error);
        }
    }

    private void setProductCountError(Throwable error) {
        Tooltip tooltip = new Tooltip("Could not load product count from Firebase: " + error.getMessage());
        if (availableProductsValue != null) availableProductsValue.setTooltip(tooltip);
        if (totalProductsValue != null) totalProductsValue.setTooltip(tooltip);
    }

    private void updateProductCountLabels() {
        if (availableProductsValue != null) {
            availableProductsValue.setText(productCountText);
            availableProductsValue.setTooltip(null);
        }
    }

    private void startOrderStatsListener() {
        if (orderStatsRegistration != null || orderStatsListenerActive) return;
        orderStatsListenerActive = true;
        try {
            orderStatsRegistration = orderController.listenToOrderStats(
                stats -> Platform.runLater(() -> {
                    if (!orderStatsListenerActive) return;
                    String totalOrders = String.valueOf(stats.getTotalOrders());
                    String pendingRequests = String.valueOf(stats.getPendingOrders());
                    String totalRevenue = formatRupees(stats.getTotalRevenue());
                    String monthlySales = formatRupees(stats.getMonthlySales());
                    totalOrdersValue.setText(totalOrders);
                    pendingRequestsValue.setText(pendingRequests);
                    totalRevenueValue.setText(totalRevenue);
                    monthlySalesValue.setText(monthlySales);
                    writeDashboardCacheValues("totalOrders", totalOrders, "pendingRequests", pendingRequests,
                            "totalRevenue", totalRevenue, "monthlySales", monthlySales);
                    clearOrderStatsTooltips();
                }),
                error -> Platform.runLater(() -> {
                    if (orderStatsListenerActive) setOrderStatsUnavailable(error);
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
            if (value != null) value.setTooltip(new Tooltip(message));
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
            return "\u20B9" + compact.format(value.divide(new BigDecimal("10000000"), 1,
                java.math.RoundingMode.HALF_UP)) + "Cr";
        }
        if (abs.compareTo(new BigDecimal("100000")) >= 0) {
            return "\u20B9" + compact.format(value.divide(new BigDecimal("100000"), 1,
                java.math.RoundingMode.HALF_UP)) + "L";
        }
        if (abs.compareTo(new BigDecimal("10000")) >= 0) {
            return "\u20B9" + compact.format(value.divide(new BigDecimal("1000"), 1,
                java.math.RoundingMode.HALF_UP)) + "K";
        }
        NumberFormat rupees = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
        rupees.setMaximumFractionDigits(2);
        rupees.setMinimumFractionDigits(value.stripTrailingZeros().scale() > 0 ? 2 : 0);
        return "\u20B9" + rupees.format(value);
    }

    private void stopDashboardListeners() {
        stopCatalogueProductsListener();
        stopTransportAssignmentsListener();
        stopSalesAnalyticsListener();
        if (nurseryOrderNotificationRegistration != null) {
            nurseryOrderNotificationRegistration.remove();
            nurseryOrderNotificationRegistration = null;
        }
        if (deliveryNotificationRegistration != null) {
            deliveryNotificationRegistration.remove();
            deliveryNotificationRegistration = null;
        }
        if (nurseryProfile != null) {
            nurseryProfile.stopListening();
        }
        if (inventoryManagement != null) {
            inventoryManagement.close();
        }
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

    // searchField.setPromptText(
    //         "Search by Order ID, Customer or Plant Name..."
    // );

    // searchField.setPrefWidth(350);

    // // ComboBox<String> statusFilter = new ComboBox<>();

    // statusFilter.getItems().addAll(
    //         "All Orders",
    //         "Pending",
    //         "Confirmed",
    //         "Dispatched",
    //         "Delivered",
    //         "Cancelled",
    //         "Rejected"
    // );

    // statusFilter.setValue("All Orders");

    // HBox searchBox = new HBox(15,
    //         searchField, statusFilter);

    // searchBox.setAlignment(Pos.CENTER_LEFT);

    ObservableList<OrderData> orderList = FXCollections.observableArrayList();

    FilteredList<OrderData> filteredOrders =
            new FilteredList<>(orderList, p -> true);

    // SEARCH AND FILTER FUNCTIONALITY

    Runnable applyOrderFilter = () -> {

        String search = searchField.getText()
                .toLowerCase().trim();

        // String status = statusFilter.getValue();

        filteredOrders.setPredicate(order -> {

            boolean matchesSearch =
                    order.getOrderId().toLowerCase().contains(search)
                    || order.getCustomer().toLowerCase().contains(search)
                    || order.getPlant().toLowerCase().contains(search);

            // boolean matchesStatus =
            //         status.equals("All Orders")
            //         || order.getStatus().equals(status);

            return matchesSearch /* && matchesStatus */ ;
        });
    };

    searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> applyOrderFilter.run()
    );

    // statusFilter.setOnAction(
    //         e -> applyOrderFilter.run()
    // );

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
            "-fx-background-color: " + forestGreen + ";" +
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
            orderHeading,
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

    // private void showMarketplace() {

    //     content.getChildren().clear();

    //     addPageHeading(
    //         "Buyer Marketplace & Crop Auctions",
    //         "Inspect farmer harvest lots and place purchase offers."
    //     );

    //     TableView<BuyerLot> table =
    //         new TableView<>(buyerLots);

    //     TableColumn<BuyerLot, String> farmer =
    //         new TableColumn<>("Farmer / Lot");

    //     farmer.setCellValueFactory(
    //         data -> data.getValue().farmer
    //     );

    //     TableColumn<BuyerLot, String> crop =
    //         new TableColumn<>("Crop & Grade");

    //     crop.setCellValueFactory(
    //         data -> data.getValue().crop
    //     );

    //     TableColumn<BuyerLot, String> quantity =
    //         new TableColumn<>("Quantity");

    //     quantity.setCellValueFactory(
    //         data -> data.getValue().quantity
    //     );

    //     TableColumn<BuyerLot, String> price =
    //         new TableColumn<>("Ask Price");

    //     price.setCellValueFactory(
    //         data -> data.getValue().price
    //     );

    //     TableColumn<BuyerLot, String> action =
    //         new TableColumn<>("Bid Action");

    //     action.setCellFactory(column ->
    //         new TableCell<BuyerLot, String>() {

    //             private final Button offer =
    //                 new Button("Place Offer");

    //             {
    //                 offer.setStyle(
    //                     "-fx-background-color: " + natureGreen + ";" +
    //                     "-fx-text-fill: white;"
    //                 );

    //                 offer.setOnAction(e -> {

    //                     offer.setText("Offer Sent");
    //                     offer.setDisable(true);

    //                     showMessage(
    //                         "Offer Submitted",
    //                         "Your offer has been submitted!"
    //                     );
    //                 });
    //             }

    //             @Override
    //             protected void updateItem(
    //                 String item,
    //                 boolean empty
    //             ) {

    //                 super.updateItem(item, empty);

    //                 setGraphic(empty ? null : offer);
    //             }
    //         }
    //     );

    //     table.getColumns().addAll(
    //         farmer, crop, quantity, price, action
    //     );

    //     table.setColumnResizePolicy(
    //         TableView.CONSTRAINED_RESIZE_POLICY
    //     );

    //     table.setPrefHeight(350);

    //     content.getChildren().add(table);
    // }

    // ================= BUYER LOT DATA ================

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
                "240 / kg"
            ),

            new BuyerLot(
                "Sunita Shinde · Solapur",
                "Red Dragon Fruit (Export)",
                "1,200 kg",
                "180 / kg"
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
    List<CropGuideModel> verifiedGuides = new ArrayList<>();
    Label guideDetailsLabel = new Label(
        "No guide selected. Growing advice will be marked as unverified."
    );
    guideDetailsLabel.setWrapText(true);
    guideDetailsLabel.setStyle("-fx-text-fill: #626B62; -fx-font-size: 12px;");
    try {
        verifiedGuides.addAll(cropGuideController.getVerified());
        cropGuideBox.setItems(FXCollections.observableArrayList(verifiedGuides));
        if (verifiedGuides.isEmpty()) {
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
        if (enteredName.isBlank()) {
            cropGuideBox.getItems().setAll(verifiedGuides);
            cropGuideBox.setValue(null);
            guideDetailsLabel.setText(
                "No guide selected. Growing advice will be marked as unverified."
            );
            return;
        }

        List<CropGuideModel> matchingGuides = verifiedGuides.stream()
            .filter(guide -> {
                if (guide.getCropName() == null) return false;
                String guideCrop = guide.getCropName().trim().toLowerCase();
                return guideCrop.contains(enteredName)
                    || enteredName.contains(guideCrop);
            })
            .toList();
        CropGuideModel exactMatch = matchingGuides.stream()
            .filter(guide -> {
                String guideCrop = guide.getCropName().trim().toLowerCase();
                return enteredName.equals(guideCrop)
                    || enteredName.startsWith(guideCrop + " ");
            })
            .findFirst()
            .orElse(null);

        cropGuideBox.getItems().setAll(matchingGuides);
        if (exactMatch != null) {
            cropGuideBox.setValue(exactMatch);
        } else if (cropGuideBox.getValue() == null
                || !matchingGuides.contains(cropGuideBox.getValue())) {
            cropGuideBox.setValue(null);
            guideDetailsLabel.setText(matchingGuides.isEmpty()
                ? "No verified guide matches this crop name."
                : "Matching guides found. Select one to view its details.");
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
    cropGuideBox.setStyle(inputStyle);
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

    popupLayout.setStyle(
     "-fx-background-color: " + cardColor + ";" +
    "-fx-background-radius: 20;" +
      "-fx-border-color: #D8DED5;" +
    "-fx-border-radius: 20;" +
      "-fx-border-width: 1;" +
      "-fx-effect: dropshadow(three-pass-box, rgba(0,38,25,0.16), 14, 0, 0, 4);"
);
// Rounded clipping to remove transparent corner areas
javafx.scene.shape.Rectangle clip =
    new javafx.scene.shape.Rectangle();

clip.widthProperty().bind(popupLayout.widthProperty());
clip.heightProperty().bind(popupLayout.heightProperty());

clip.setArcWidth(40);
clip.setArcHeight(40);

popupLayout.setClip(clip);
    popupLayout.setPrefWidth(560);
    Scene scene = new Scene(popupLayout, 560, 480);
    scene.setFill(Color.TRANSPARENT);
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

    Scene scene = new Scene(mainBox, 1540, 790);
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
            boolean forestGreenButton = existingStyle.contains(
                forestGreen.toLowerCase()
            );
            boolean quickActionCard = Boolean.TRUE.equals(
                button.getProperties().get("quickActionCard")
            );

        if (!dangerButton && !forestGreenButton && !quickActionCard) {
                KrushiNextTheme.applyPrimaryButton(button);
            }
        }

        if (node instanceof Region) {
            Region region = (Region) node;
            String existingStyle = region.getStyle() == null
                ? "" : region.getStyle().toLowerCase();
            boolean customForestGreenButton = node instanceof Button
                && existingStyle.contains(forestGreen.toLowerCase());
            if (!(node instanceof ScrollPane) &&
                    !(node instanceof TableView<?>) &&
                    !customForestGreenButton) {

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
                    if (node instanceof Button && Boolean.TRUE.equals(
                            node.getProperties().get("quickActionCard"))) {
                        ((Button) node).setTextFill(Color.web(natureGreen));
                    }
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
