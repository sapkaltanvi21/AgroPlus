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

    private Label totalCount;
    private Label unreadCount;
    private Label readCount;

    private ObservableList<NotificationData> notifications =
            FXCollections.observableArrayList();

    // =========================================
    // MAIN PAGE CONTENT
    // =========================================

    public VBox getPageContent() {

        mainContent = new VBox(18);
        mainContent.setPadding(new Insets(18, 24, 24, 24));
        mainContent.setFillWidth(true);
        mainContent.setMinWidth(0);
        mainContent.setStyle("-fx-background-color: transparent;");

        // Sample Notifications
        loadNotifications();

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
        return page;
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

        Button clearButton = new Button("Clear All Read");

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

        // Notification List
        refreshNotificationList();

        section.getChildren().addAll(
                heading,
                notificationList
        );

        return section;
    }

    // =========================================
    // LOAD SAMPLE NOTIFICATIONS
    // =========================================

    private void loadNotifications() {

        notifications.clear();

        notifications.addAll(

                new NotificationData(
                        "New Farmer Registered",
                        "A new farmer joined KrushiNext.",
                        "21 Dec 2026",
                        false,
                        "👨‍🌾"
                ),

                new NotificationData(
                        "Nursery Verification",
                        "New nursery verification request.",
                        "20 Dec 2026",
                        true,
                        "🌱"
                ),

                new NotificationData(
                        "New Order Received",
                        "A new order has been placed.",
                        "20 Dec 2026",
                        false,
                        "🛒"
                ),

                new NotificationData(
                        "Buyback Agreement",
                        "New buyback agreement created.",
                        "19 Dec 2026",
                        true,
                        "🤝"
                ),

                new NotificationData(
                        "Crop Progress Update",
                        "Farmer updated crop progress.",
                        "18 Dec 2026",
                        true,
                        "🌾"
                )
        );
    }

    // =========================================
    // REFRESH NOTIFICATION LIST
    // =========================================

    private void refreshNotificationList() {

        notificationList.getChildren().clear();

        if (notifications.isEmpty()) {

            Label emptyLabel = new Label(
                    "No notifications available."
            );

            emptyLabel.setFont(Font.font("Arial", 14));

            emptyLabel.setTextFill(Color.GRAY);

            emptyLabel.setPadding(new Insets(30));

            emptyLabel.setMaxWidth(Double.MAX_VALUE);

            emptyLabel.setAlignment(Pos.CENTER);

            notificationList.getChildren().add(emptyLabel);

        } else {

            for (NotificationData data : notifications) {

                VBox notificationCard =
                        createNotificationCard(data);

                notificationList.getChildren().add(
                        notificationCard
                );
            }
        }

        updateSummary();
    }

    // =========================================
    // SINGLE NOTIFICATION CARD
    // =========================================

    private VBox createNotificationCard(NotificationData data) {

        VBox card = new VBox(7);

        card.setPadding(new Insets(13, 10, 13, 10));

        card.setMaxWidth(Double.MAX_VALUE);

        applyNotificationPanelStyle(card);
        card.setCursor(javafx.scene.Cursor.HAND);

        // Top Row
        HBox topRow = new HBox(10);

        topRow.setAlignment(Pos.CENTER_LEFT);

        // Icon
        Label icon = new Label(data.getIcon());

        icon.setFont(Font.font(19));

        // Notification Title
        Label title = new Label(data.getTitle());

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        title.setTextFill(Color.web(DARK_GREEN));

        HBox.setHgrow(title, Priority.ALWAYS);

        // Date
        Label date = new Label(data.getDate());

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
                data.getDescription()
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

        // Click to mark as read
        card.setOnMouseClicked(e -> {

            if (!data.isRead()) {

                data.setRead(true);

                refreshNotificationList();
            }
        });

        // Bottom Border
        Region separator = new Region();

        separator.setMinHeight(1);

        separator.setMaxHeight(1);

        separator.setStyle(
                "-fx-background-color: rgba(6,69,47,0.14);"
        );

        card.getChildren().addAll(
                topRow,
                bottomRow,
                separator
        );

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

        int total = notifications.size();

        int read = 0;

        int unread = 0;

        for (NotificationData data : notifications) {

            if (data.isRead()) {

                read++;

            } else {

                unread++;
            }
        }

        totalCount.setText(String.valueOf(total));

        unreadCount.setText(String.valueOf(unread));

        readCount.setText(String.valueOf(read));
    }

    // =========================================
    // CLEAR ALL READ NOTIFICATIONS
    // =========================================

    private void clearAllRead() {

        notifications.removeIf(
                NotificationData::isRead
        );

        refreshNotificationList();
    }

    // =========================================
    // NOTIFICATION MODEL CLASS
    // =========================================

    private static class NotificationData {

        private String title;

        private String description;

        private String date;

        private boolean read;

        private String icon;

        public NotificationData(
                String title,
                String description,
                String date,
                boolean read,
                String icon) {

            this.title = title;

            this.description = description;

            this.date = date;

            this.read = read;

            this.icon = icon;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getDate() {
            return date;
        }

        public boolean isRead() {
            return read;
        }

        public void setRead(boolean read) {
            this.read = read;
        }

        public String getIcon() {
            return icon;
        }
    }
}
