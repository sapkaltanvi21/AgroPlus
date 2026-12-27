package com.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.concurrent.Task;

import com.controller.NotificationController;
import com.model.NotificationModel;

public class AdminNotifications {

    // =========================================
    // THEME COLORS
    // =========================================

    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;

    // =========================================
    // VARIABLES
    // =========================================

    private VBox mainContent;
    private VBox notificationList;
    private VBox pageRoot;

    private Label totalCount;
    private Label unreadCount;
    private Label readCount;
    private boolean loadingNotifications = true;
    private String notificationLoadError;
    private ComboBox<String> notificationFilter;

    private ObservableList<NotificationModel> notifications =
            FXCollections.observableArrayList();

    // =========================================
    // MAIN PAGE CONTENT
    // =========================================

    public VBox getPageContent() {
        if (pageRoot != null) return pageRoot;

        mainContent = new VBox(18);
        mainContent.setPadding(new Insets(18, 24, 24, 24));
        mainContent.setFillWidth(true);
        mainContent.setMinWidth(0);
        mainContent.setStyle("-fx-background-color: transparent;");

        // Page Header
        HBox header = createHeader();

        // Summary Cards
        HBox summaryCards = createSummaryCards();

        // Notification Section
        VBox notificationSection = createNotificationSection();

        // Footer
        Label footer = new Label(
                "© 2026 KrushiNext | Grow Smarter, Farm Greener."
        );

        footer.setMaxWidth(Double.MAX_VALUE);

        footer.setAlignment(Pos.CENTER);

        footer.setPadding(new Insets(12));

        footer.setStyle(
                "-fx-text-fill: " + KrushiNextTheme.MUTED_TEXT + ";" +
                "-fx-font-size: 11;"
        );

        mainContent.getChildren().addAll(
                header,
                summaryCards,
                notificationSection,
                footer
        );

        ScrollPane scrollPane = new ScrollPane(mainContent);
        KrushiNextTheme.applyScrollPane(scrollPane);
        scrollPane.setPannable(true);

        VBox page = new VBox(scrollPane);
        KrushiNextTheme.applyDashboardBackground(page);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        pageRoot = page;
        loadNotifications();
        return pageRoot;
    }

    // =========================================
    // PAGE HEADER
    // =========================================

    private HBox createHeader() {

        HBox header = new HBox(10);

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("🔔 Notifications");

        title.setStyle(KrushiNextTheme.PAGE_TITLE_STYLE);

        Label subtitle = new Label(
                "Recent platform updates and alerts."
        );

        KrushiNextTheme.applySubheading(subtitle);

        VBox titleBox = new VBox(5);

        titleBox.getChildren().addAll(
                title,
                subtitle
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button clearButton = new Button("Clear Read Notifications");

        KrushiNextTheme.applySecondaryButton(clearButton);

        clearButton.setOnAction(e -> clearAllRead());

        header.getChildren().addAll(
                titleBox,
                spacer,
                clearButton
        );

        return header;
    }

    // =========================================
    // SUMMARY CARDS
    // =========================================

    private HBox createSummaryCards() {

        HBox cards = new HBox(12);

        cards.setAlignment(Pos.CENTER);

        totalCount = new Label("0");

        unreadCount = new Label("0");

        readCount = new Label("0");

        VBox totalCard = createSummaryCard(
                "🔔",
                totalCount,
                "Total Notifications",
                "rgba(255,255,255,0.62)"
        );

        VBox unreadCard = createSummaryCard(
                "📩",
                unreadCount,
                "Unread Notifications",
                "rgba(255,255,255,0.62)"
        );

        VBox readCard = createSummaryCard(
                "✓",
                readCount,
                "Read Notifications",
                "rgba(255,255,255,0.62)"
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);

        HBox.setHgrow(unreadCard, Priority.ALWAYS);

        HBox.setHgrow(readCard, Priority.ALWAYS);

        cards.getChildren().addAll(
                totalCard,
                unreadCard,
                readCard
        );

        updateSummary();

        return cards;
    }

    // =========================================
    // SINGLE SUMMARY CARD
    // =========================================

    private VBox createSummaryCard(
            String icon,
            Label count,
            String title,
            String cardColor) {

        VBox card = new VBox(8);

        card.setAlignment(Pos.CENTER_LEFT);

        card.setPadding(new Insets(15));

        card.setMinHeight(105);

        card.setMaxWidth(Double.MAX_VALUE);

        applyNotificationPanelStyle(card);

        Label iconLabel = new Label(icon);

        iconLabel.setFont(Font.font(21));
        iconLabel.setTextFill(Color.BLACK);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setMinSize(42, 42);
        iconLabel.setPrefSize(42, 42);
        iconLabel.setStyle(
                "-fx-text-fill: black;" +
                "-fx-background-color: " + cardColor + ";" +
                "-fx-background-radius: 12;"
        );

        count.setFont(
                Font.font("Arial", FontWeight.BOLD, 23)
        );

        count.setTextFill(Color.web(DARK_GREEN));

        Label name = new Label(title);

        name.setFont(Font.font("Arial", 12));

        name.setTextFill(Color.web("#455447"));

        card.getChildren().addAll(
                iconLabel,
                count,
                name
        );

        return card;
    }

    private void applyNotificationPanelStyle(Region panel) {
        String baseStyle =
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
        panel.setStyle(baseStyle);
        panel.setOnMouseEntered(e -> {
            panel.setTranslateY(-3);
            panel.setStyle(hoverStyle);
        });
        panel.setOnMouseExited(e -> {
            panel.setTranslateY(0);
            panel.setStyle(baseStyle);
        });
    }

    // =========================================
    // NOTIFICATION SECTION
    // =========================================

    private VBox createNotificationSection() {

        VBox section = new VBox(12);

        section.setPadding(new Insets(17));

        section.setMaxWidth(Double.MAX_VALUE);

        applyNotificationPanelStyle(section);

        Label heading = new Label("RECENT NOTIFICATIONS");

        KrushiNextTheme.applyHeading(heading);

        notificationList = new VBox(12);

        notificationList.setFillWidth(true);

        notificationFilter = new ComboBox<>();
        notificationFilter.getItems().addAll("All", "Orders", "Payments", "Delivery", "Unread");
        notificationFilter.setValue("All");
        notificationFilter.setPrefWidth(160);
        KrushiNextTheme.applyInput(notificationFilter);
        notificationFilter.valueProperty().addListener((obs, oldValue, newValue) -> refreshNotificationList());
        HBox filterRow = new HBox(10, new Label("Show:"), notificationFilter);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        // Notification List
        refreshNotificationList();

        section.getChildren().addAll(
                heading,
                filterRow,
                notificationList
        );

        return section;
    }

    // =========================================
    // FIRESTORE NOTIFICATIONS
    // =========================================
    private void loadNotifications() {
        loadingNotifications = true;
        notificationLoadError = null;
        refreshNotificationList();

        Task<java.util.List<NotificationModel>> task = new Task<>() {
            @Override
            protected java.util.List<NotificationModel> call() {
                return new NotificationController().getAllNotifications();
            }
        };
        task.setOnSucceeded(event -> {
            loadingNotifications = false;
            notifications.setAll(task.getValue());
            refreshNotificationList();
        });
        task.setOnFailed(event -> {
            loadingNotifications = false;
            notificationLoadError = "Notifications could not be loaded.";
            notifications.clear();
            refreshNotificationList();
        });
        Thread loader = new Thread(task, "admin-notifications-loader");
        loader.setDaemon(true);
        loader.start();
    }

    public void refreshNotifications() {
        if (notificationList != null) loadNotifications();
    }

    // =========================================
    // REFRESH NOTIFICATION LIST
    // =========================================

    private void refreshNotificationList() {

        notificationList.getChildren().clear();

        if (loadingNotifications) {
            showNotificationState("Loading notifications...");
        } else if (notificationLoadError != null) {
            showNotificationState(notificationLoadError);
        } else if (notifications.isEmpty()) {
            showNotificationState("No notifications yet.");
        } else {
            java.util.List<NotificationModel> visible = notifications.stream()
                    .filter(this::matchesNotificationFilter)
                    .toList();
            if (visible.isEmpty()) {
                showNotificationState("No notifications match this filter.");
            }
            for (NotificationModel data : visible) {

                VBox notificationCard =
                        createNotificationCard(data);

                notificationList.getChildren().add(
                        notificationCard
                );
            }
        }

        updateSummary();
    }

    private boolean matchesNotificationFilter(NotificationModel data) {
        if (notificationFilter == null || notificationFilter.getValue() == null
                || "All".equals(notificationFilter.getValue())) return true;
        String type = data.getType() == null ? "" : data.getType().toUpperCase(java.util.Locale.ROOT);
        return switch (notificationFilter.getValue()) {
            case "Orders" -> type.startsWith("ORDER_");
            case "Payments" -> type.startsWith("PAYMENT_");
            case "Delivery" -> type.startsWith("DELIVERY_");
            case "Unread" -> !data.isRead();
            default -> true;
        };
    }

    private void showNotificationState(String message) {
        Label state = new Label(message);
        state.setFont(Font.font("Arial", 14));
        state.setTextFill(Color.GRAY);
        state.setPadding(new Insets(30));
        state.setMaxWidth(Double.MAX_VALUE);
        state.setAlignment(Pos.CENTER);
        notificationList.getChildren().add(state);
    }

    // =========================================
    // SINGLE NOTIFICATION CARD
    // =========================================

    private VBox createNotificationCard(NotificationModel data) {

        VBox card = new VBox(7);

        card.setPadding(new Insets(13, 10, 13, 10));

        card.setMaxWidth(Double.MAX_VALUE);

        applyNotificationPanelStyle(card);
        card.setCursor(javafx.scene.Cursor.HAND);

        // Top Row
        HBox topRow = new HBox(10);

        topRow.setAlignment(Pos.CENTER_LEFT);

        // Icon
        Label icon = new Label(iconForType(data.getType()));

        icon.setFont(Font.font(19));

        // Notification Title
        Label title = new Label(data.getTitle());

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        title.setTextFill(Color.web(DARK_GREEN));

        HBox.setHgrow(title, Priority.ALWAYS);

        // Date
        com.google.cloud.Timestamp displayTimestamp = data.getOrderCreatedAt() != null
                ? data.getOrderCreatedAt()
                : data.getDeliveryUpdatedAt() != null ? data.getDeliveryUpdatedAt() : data.getCreatedAt();
        Label date = new Label(formatDate(displayTimestamp));

        date.setFont(Font.font("Arial", 11));

        date.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));

        topRow.getChildren().addAll(
                icon,
                title,
                date
        );

        // Bottom Row
        HBox bottomRow = new HBox(10);

        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label description = new Label(
                data.getMessage()
        );

        description.setFont(Font.font("Arial", 12));

        description.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));

        HBox.setHgrow(description, Priority.ALWAYS);

        // Status Badge
        Label status = new Label(
                data.isRead() ? "READ" : "UNREAD"
        );

        status.setFont(
                Font.font("Arial", FontWeight.BOLD, 10)
        );

        status.setPadding(
                new Insets(5, 10, 5, 10)
        );

        if (data.isRead()) {

            status.setStyle(
                    "-fx-background-color: " + KrushiNextTheme.LIGHT_GREEN + ";" +
                    "-fx-text-fill: " + KrushiNextTheme.SUCCESS_GREEN + ";" +
                    "-fx-background-radius: 12;"
            );

        } else {

            status.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.72);" +
                    "-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
                    "-fx-background-radius: 12;"
            );
        }

        bottomRow.getChildren().addAll(
                description,
                status
        );

        VBox metadata = new VBox(2);

        if (data.getRelatedOrderId() != null && !data.getRelatedOrderId().isBlank()) {
            Label relatedOrder = new Label("Order ID: " + data.getRelatedOrderId());
            relatedOrder.setFont(Font.font("Arial", 11));
            relatedOrder.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));
            metadata.getChildren().add(relatedOrder);
        }

        if (data.getTransactionId() != null && !data.getTransactionId().isBlank()) {
            Label transaction = new Label("Transaction ID: " + data.getTransactionId());
            transaction.setFont(Font.font("Arial", 11));
            transaction.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));
            metadata.getChildren().add(transaction);
        }

        if (data.getDeliveryPartnerName() != null && !data.getDeliveryPartnerName().isBlank()) {
            Label partner = new Label("Delivery Partner: " + data.getDeliveryPartnerName()
                    + (data.getDeliveryPartnerId() == null || data.getDeliveryPartnerId().isBlank()
                            ? "" : " (UID " + data.getDeliveryPartnerId() + ")"));
            partner.setFont(Font.font("Arial", 11));
            partner.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));
            metadata.getChildren().add(partner);
        }
        if (data.getDeliveryStatus() != null && !data.getDeliveryStatus().isBlank()) {
            Label deliveryStatus = new Label("Delivery status: " + data.getDeliveryStatus()
                    + (data.getPreviousDeliveryStatus() == null || data.getPreviousDeliveryStatus().isBlank()
                            ? "" : " (from " + data.getPreviousDeliveryStatus() + ")"));
            deliveryStatus.setFont(Font.font("Arial", 11));
            deliveryStatus.setTextFill(Color.web(KrushiNextTheme.MUTED_TEXT));
            metadata.getChildren().add(deliveryStatus);
        }

        Button markReadButton = new Button(data.isRead() ? "Read" : "Mark as Read");
        markReadButton.setDisable(data.isRead());
        KrushiNextTheme.applySecondaryButton(markReadButton);
        markReadButton.setOnAction(event -> {
            event.consume();
            markNotificationAsRead(data);
        });
        markReadButton.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                javafx.event.Event::consume);
        HBox actionRow = new HBox(markReadButton);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        // Click to mark as read
        card.setOnMouseClicked(e -> markNotificationAsRead(data));

        // Bottom Border
        Region separator = new Region();

        separator.setMinHeight(1);

        separator.setMaxHeight(1);

        separator.setStyle(
                "-fx-background-color: rgba(6,69,47,0.14);"
        );

        card.getChildren().addAll(topRow, bottomRow);
        if (!metadata.getChildren().isEmpty()) card.getChildren().add(metadata);
        card.getChildren().addAll(actionRow, separator);

        return card;
    }

    // =========================================
    // UPDATE SUMMARY COUNTS
    // =========================================

    private void updateSummary() {

        if (totalCount == null ||
                unreadCount == null ||
                readCount == null) {

            return;
        }

        if (loadingNotifications) {
            totalCount.setText("...");
            unreadCount.setText("...");
            readCount.setText("...");
            return;
        }
        if (notificationLoadError != null) {
            totalCount.setText("N/A");
            unreadCount.setText("N/A");
            readCount.setText("N/A");
            return;
        }
        long unread = notifications.stream().filter(notification -> !notification.isRead()).count();
        totalCount.setText(String.valueOf(notifications.size()));
        unreadCount.setText(String.valueOf(unread));
        readCount.setText(String.valueOf(notifications.size() - unread));
    }

    // =========================================
    // CLEAR ALL READ NOTIFICATIONS
    // =========================================

    private void clearAllRead() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                new NotificationController().deleteAllReadNotifications();
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            notifications.removeIf(NotificationModel::isRead);
            refreshNotificationList();
        });
        task.setOnFailed(event -> showActionError("Could not clear read notifications."));
        Thread worker = new Thread(task, "admin-notifications-clear-read");
        worker.setDaemon(true);
        worker.start();
    }

    private void markNotificationAsRead(NotificationModel notification) {
        if (notification.isRead()) return;
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                new NotificationController().markAsRead(notification.getNotificationId());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            notification.setRead(true);
            refreshNotificationList();
        });
        task.setOnFailed(event -> showActionError("Could not mark notification as read."));
        Thread worker = new Thread(task, "admin-notification-mark-read");
        worker.setDaemon(true);
        worker.start();
    }

    private String iconForType(String type) {
        return type != null && type.toUpperCase(java.util.Locale.ROOT).startsWith("REGISTRATION_")
                ? "✓" : "●";
    }

    private String formatDate(com.google.cloud.Timestamp timestamp) {
        if (timestamp == null) return "Date unavailable";
        return java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
                .withZone(java.time.ZoneId.systemDefault())
                .format(timestamp.toDate().toInstant());
    }

    private void showActionError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Notification update failed");
        alert.show();
    }
}
