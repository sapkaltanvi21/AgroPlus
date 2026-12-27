
package com.view;



import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.controller.OrderController;
import com.model.OrderModel;

public class AdminOrderPayments {

    private VBox contentArea;
    private Label totalOrdersValue;
    private Label totalRevenueValue;
private Label paidAmountValue;
private Label pendingAmountValue;
private Label failedPaymentsValue;
private Label pendingOrdersValue;
private Label confirmedOrdersValue;
private Label completedOrdersValue;
    // Search and Filter Variables
private TextField searchField;
private ComboBox<String> orderStatus;
private ComboBox<String> paymentStatus;

// Orders Data
private javafx.collections.ObservableList<Order> orderList =
        javafx.collections.FXCollections.observableArrayList();

// Filtered Orders
private javafx.collections.transformation.FilteredList<Order> filteredOrders;
private TableView<Order> orderTable;

    // Theme Colors
    public VBox getPageContent() {

        contentArea = new VBox(18);
        contentArea.setPadding(new Insets(18, 24, 24, 24));
        contentArea.setFillWidth(true);
        contentArea.setMinWidth(0);
        KrushiNextTheme.applyDashboardBackground(contentArea);

        // Page Heading
        Label title = new Label("Orders & Payments");
        title.setStyle(KrushiNextTheme.PAGE_TITLE_STYLE);

        Label subtitle = new Label(
                "Read-only Firestore orders and payment information (up to 500 records).");
        KrushiNextTheme.applySubheading(subtitle);

        VBox heading = new VBox(7, title, subtitle);

        // Summary Cards
        HBox summaryCards = createSummaryCards();
        HBox paymentCards = createPaymentCards();

        // Search and Filter Section
        VBox filterSection = createFilterSection();

        // Orders Table Section
        VBox tableSection = createOrdersTableSection();

        
        contentArea.getChildren().addAll(
        heading,
        summaryCards,
        paymentCards,
        filterSection,
        tableSection
);

        loadOrdersFromFirestore();

        ScrollPane scrollPane = new ScrollPane(contentArea);
        KrushiNextTheme.applyScrollPane(scrollPane);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox page = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return page;
    }

    
private HBox createSummaryCards() {

    HBox cards = new HBox(18);
    cards.setAlignment(Pos.CENTER_LEFT);

    VBox totalOrders = createCard(
            "📦", "Total Orders", "Loading...", "#E8F1FF", "#2864B0");

    VBox pendingOrders = createCard(
            "⏳", "Pending Orders", "Loading...", "#FFF3DD", "#D58A18");

    VBox confirmedOrders = createCard(
            "✓", "Confirmed Orders", "Loading...", "#E5F6EB", "#25834A");

    VBox completedOrders = createCard(
            "✔", "Completed Orders", "Loading...", "#F0EAFE", "#7952B3");

    cards.getChildren().addAll(
            totalOrders,
            pendingOrders,
            confirmedOrders,
            completedOrders
    );

    for (javafx.scene.Node card : cards.getChildren()) {
        HBox.setHgrow(card, Priority.ALWAYS);
    }

    return cards;
}
private HBox createPaymentCards() {

    HBox cards = new HBox(18);
    cards.setAlignment(Pos.CENTER_LEFT);

    VBox totalRevenue = createCard(
            "₹", "Total Revenue", "Loading...",
            "#E5F6EB", "#176B45");

    VBox paidAmount = createCard(
            "✓", "Paid Amount", "Loading...",
            "#E8F1FF", "#2864B0");

    VBox pendingAmount = createCard(
            "⏳", "Pending Amount", "Loading...",
            "#FFF3DD", "#D58A18");

    VBox failedPayments = createCard(
            "!", "Failed Payments", "Loading...",
            "#FCEAEA", "#C0392B");

    cards.getChildren().addAll(
            totalRevenue,
            paidAmount,
            pendingAmount,
            failedPayments
    );

    for (javafx.scene.Node card : cards.getChildren()) {
        HBox.setHgrow(card, Priority.ALWAYS);
    }

    return cards;
}




private VBox createCard(
        String icon,
        String title,
        String value,
        String bgColor,
        String textColor) {

    VBox card = new VBox(12);
    card.setPadding(new Insets(18));
    card.setMinWidth(150);
    card.setPrefHeight(115);
    card.setMaxWidth(Double.MAX_VALUE);
    card.setAlignment(Pos.CENTER_LEFT);

    applyOrderGlassEffect(card);

    Label iconLabel = new Label(icon);
    iconLabel.setFont(Font.font(22));
    iconLabel.setTextFill(Color.BLACK);
    iconLabel.setStyle(
            "-fx-text-fill: black;" +
            "-fx-background-color: rgba(255,255,255,0.62);" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + bgColor + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 8;"
    );

    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font("Arial", 13));
    titleLabel.setTextFill(Color.web("#666666"));

    Label valueLabel = new Label(value);
    valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 23));
    valueLabel.setTextFill(Color.web(textColor));

    switch (title) {
    case "Total Orders":
        totalOrdersValue = valueLabel;
        break;

    case "Pending Orders":
        pendingOrdersValue = valueLabel;
        break;

    case "Confirmed Orders":
        confirmedOrdersValue = valueLabel;
        break;

    case "Completed Orders":
        completedOrdersValue = valueLabel;
        break;
    case "Total Revenue":
    totalRevenueValue = valueLabel;
    break;

case "Paid Amount":
    paidAmountValue = valueLabel;
    break;

case "Pending Amount":
    pendingAmountValue = valueLabel;
    break;

case "Failed Payments":
    failedPaymentsValue = valueLabel;
    break;    
}
    HBox top = new HBox(10, iconLabel, titleLabel);
    top.setAlignment(Pos.CENTER_LEFT);

    card.getChildren().addAll(top, valueLabel);

    return card;
}

private void applyOrderGlassEffect(Region panel) {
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

    panel.setStyle(normalStyle);
    panel.setOnMouseEntered(e -> {
        panel.setStyle(hoverStyle);
        panel.setTranslateY(-3);
    });
    panel.setOnMouseExited(e -> {
        panel.setStyle(normalStyle);
        panel.setTranslateY(0);
    });
}


    
private VBox createFilterSection() {

    VBox filterBox = new VBox(15);
    filterBox.setPadding(new Insets(18));

    applyOrderGlassEffect(filterBox);

    Label filterTitle = new Label("Search & Filters");
    KrushiNextTheme.applyHeading(filterTitle);

    // Search Field
    searchField = new TextField();
    searchField.setPromptText("Search Order ID, Farmer or Buyer...");
    searchField.setPrefWidth(300);
    searchField.setPrefHeight(38);

    // Order Status Filter
    orderStatus = new ComboBox<>();
    orderStatus.getItems().addAll(
            "All Orders",
            "Pending",
            "Confirmed",
            "Processing",
            "Delivered",
            "Cancelled"
    );
    orderStatus.setValue("All Orders");
    orderStatus.setPrefWidth(160);
    orderStatus.setPrefHeight(38);

    // Payment Status Filter
    paymentStatus = new ComboBox<>();
    paymentStatus.getItems().addAll(
            "All Payments",
            "Pending",
            "Paid",
            "Failed"
    );
    paymentStatus.setValue("All Payments");
    paymentStatus.setPrefWidth(160);
    paymentStatus.setPrefHeight(38);
    // Filter Controls Styling
KrushiNextTheme.applyInput(searchField);
KrushiNextTheme.applyInput(orderStatus);
KrushiNextTheme.applyInput(paymentStatus);


    // Clear Button
    Button clearButton = new Button("Clear Filters");
    clearButton.setPrefHeight(38);
    KrushiNextTheme.applySecondaryButton(clearButton);
    clearButton.setOnMouseEntered(e -> {
        clearButton.setStyle(
                "-fx-background-color: rgba(200,235,203,0.95);" +
                "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + KrushiNextTheme.PRIMARY_GREEN + ";" +
                "-fx-border-radius: 22;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;"
        );
        clearButton.setTranslateY(-1);
    });
    clearButton.setOnMouseExited(e -> {
        KrushiNextTheme.applySecondaryButton(clearButton);
        clearButton.setTranslateY(0);
    });

    clearButton.setOnAction(e -> {
        searchField.clear();
        orderStatus.setValue("All Orders");
        paymentStatus.setValue("All Payments");
    });

    HBox filterRow = new HBox(12);
    filterRow.setAlignment(Pos.CENTER_LEFT);

    filterRow.getChildren().addAll(
            searchField,
            orderStatus,
            paymentStatus,
            clearButton
    );

    filterBox.getChildren().addAll(filterTitle, filterRow);

    return filterBox;
}


private VBox createOrdersTableSection() {

    VBox tableBox = new VBox(15);
    tableBox.setPadding(new Insets(20));

    applyOrderGlassEffect(tableBox);

    Label tableTitle = new Label("All Orders");
    KrushiNextTheme.applyHeading(tableTitle);

    Label subtitle = new Label(
            "View crop orders and their payment information."
    );
    KrushiNextTheme.applyMutedText(subtitle);

    orderTable = new TableView<>();

    orderTable.setPrefHeight(350);
    orderTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );
    // Table Styling
orderTable.setStyle(
        "-fx-background-color: rgba(193,235,190,0.52);" +
        "-fx-control-inner-background: rgba(241,251,239,0.62);" +
        "-fx-control-inner-background-alt: rgba(221,244,217,0.54);" +
        "-fx-table-cell-border-color: rgba(6,69,47,0.12);" +
        "-fx-selection-bar: " + KrushiNextTheme.FRESH_GREEN + ";" +
        "-fx-selection-bar-non-focused: " + KrushiNextTheme.MINT_GREEN + ";" +
        "-fx-background-radius: 14;" +
        "-fx-border-color: rgba(255,255,255,0.82);" +
        "-fx-border-radius: 14;"
);

// Row Height
orderTable.setFixedCellSize(48);

// Empty Table Message
orderTable.setPlaceholder(new Label("Loading orders from Firestore..."));

    // Order ID Column
    TableColumn<Order, String> idCol =
            new TableColumn<>("Order ID");
    idCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getOrderId()
            )
    );

    // Farmer Column
    TableColumn<Order, String> farmerCol =
            new TableColumn<>("Farmer");
    farmerCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getFarmer()
            )
    );

    // Buyer Column
    TableColumn<Order, String> buyerCol =
            new TableColumn<>("Buyer");
    buyerCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getBuyer()
            )
    );

    // Crop Column
    TableColumn<Order, String> cropCol =
            new TableColumn<>("Crop");
    cropCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getCrop()
            )
    );

    // Quantity Column
    TableColumn<Order, String> quantityCol =
            new TableColumn<>("Quantity");
    quantityCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getQuantity()
            )
    );

    // Amount Column
    TableColumn<Order, String> amountCol =
            new TableColumn<>("Amount");
    amountCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getAmount()
            )
    );

    // Order Status Column
    TableColumn<Order, String> orderStatusCol =
            new TableColumn<>("Order Status");
    orderStatusCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getOrderStatus()
            )
    );

    // Payment Status Column
    TableColumn<Order, String> paymentStatusCol =
            new TableColumn<>("Payment Status");
    paymentStatusCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getPaymentStatus()
            )
    );

    // View Button Column
    TableColumn<Order, Void> actionCol =
            new TableColumn<>("Action");

    actionCol.setCellFactory(column -> new TableCell<>() {

        private final Button viewButton = new Button("View");

        {
            KrushiNextTheme.applyPrimaryButton(viewButton);
            viewButton.setOnMouseEntered(e ->
                    KrushiNextTheme.applyPrimaryButtonHover(viewButton, true));
            viewButton.setOnMouseExited(e ->
                    KrushiNextTheme.applyPrimaryButtonHover(viewButton, false));

            viewButton.setOnAction(event -> {
                Order order = getTableView()
                        .getItems().get(getIndex());

                showOrderDetails(order);
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);

            setGraphic(empty ? null : viewButton);
        }
    });

    orderTable.getColumns().addAll(
            idCol,
            farmerCol,
            buyerCol,
            cropCol,
            quantityCol,
            amountCol,
            orderStatusCol,
            paymentStatusCol,
            actionCol
    );
    applyOrderTableTheme(orderTable);
    orderList.clear();
updateSummaryCards();
updatePaymentSummary();


// Connect Filtered List
filteredOrders = new FilteredList<>(orderList, order -> true);

// Display Filtered Orders
orderTable.setItems(filteredOrders);

    

    

    tableBox.getChildren().addAll(
            tableTitle,
            subtitle,
            orderTable
    );

    return tableBox;
}

private void loadOrdersFromFirestore() {
    javafx.concurrent.Task<java.util.List<OrderModel>> task = new javafx.concurrent.Task<>() {
        @Override
        protected java.util.List<OrderModel> call() {
            return new OrderController().getAllOrders();
        }
    };
    task.setOnSucceeded(event -> {
        orderList.clear();
        for (OrderModel record : task.getValue()) {
            double amount = record.getCropPrice() * Math.max(0, record.getQuantity());
            orderList.add(new Order(
                    valueOrFallback(record.getOrderId(), "Not provided"),
                    valueOrFallback(record.getFarmerId(), "Not provided"),
                    valueOrFallback(record.getBuyerName(), "Not provided"),
                    valueOrFallback(record.getCropName(), "Not provided"),
                    String.valueOf(record.getQuantity()),
                    String.format(java.util.Locale.ROOT, "₹%,.2f", amount),
                    valueOrFallback(record.getOrderStatus(), "Not provided"),
                    valueOrFallback(record.getPaymentStatus(), "Not provided")));
        }
        updateSummaryCards();
        updatePaymentSummary();
        orderTable.setPlaceholder(new Label(orderList.isEmpty()
                ? "No orders found in Firestore." : "No orders match the current filters."));
    });
    task.setOnFailed(event -> {
        orderList.clear();
        updateSummaryCards();
        updatePaymentSummary();
        orderTable.setPlaceholder(new Label("Orders could not be loaded from Firestore."));
    });
    Thread loader = new Thread(task, "admin-orders-firestore-loader");
    loader.setDaemon(true);
    loader.start();
}

private String valueOrFallback(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
}

private void applyOrderTableTheme(TableView<?> table) {
    Runnable styleTable = () -> javafx.application.Platform.runLater(() -> {
        for (javafx.scene.Node header :
                table.lookupAll(".column-header-background")) {
            header.setStyle(
                    "-fx-background-color: linear-gradient(to right, " +
                    KrushiNextTheme.DARK_GREEN + ", " +
                    KrushiNextTheme.PRIMARY_GREEN + ");"
            );
        }
        for (javafx.scene.Node header : table.lookupAll(".column-header")) {
            header.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-border-color: transparent rgba(255,255,255,0.18) " +
                    "rgba(255,255,255,0.18) transparent;"
            );
        }
        for (javafx.scene.Node node :
                table.lookupAll(".column-header .label")) {
            if (node instanceof Label) {
                ((Label) node).setTextFill(Color.WHITE);
                ((Label) node).setFont(
                        Font.font("Arial", FontWeight.BOLD, 12)
                );
            }
        }
        for (javafx.scene.Node node : table.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar) {
                ScrollBar bar = (ScrollBar) node;
                bar.setOpacity(0);
                bar.setMouseTransparent(true);
                bar.setMinWidth(0);
                bar.setPrefWidth(0);
                bar.setMaxWidth(0);
                bar.setMinHeight(0);
                bar.setPrefHeight(0);
                bar.setMaxHeight(0);
            }
        }
    });

    table.sceneProperty().addListener((obs, oldScene, newScene) -> {
        if (newScene != null) {
            styleTable.run();
        }
    });
    table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
        if (newSkin != null) {
            styleTable.run();
        }
    });
}

// Order Model Class
public static class Order {

    private String orderId;
    private String farmer;
    private String buyer;
    private String crop;
    private String quantity;
    private String amount;
    private String orderStatus;
    private String paymentStatus;

    public Order(
            String orderId,
            String farmer,
            String buyer,
            String crop,
            String quantity,
            String amount,
            String orderStatus,
            String paymentStatus) {

        this.orderId = orderId;
        this.farmer = farmer;
        this.buyer = buyer;
        this.crop = crop;
        this.quantity = quantity;
        this.amount = amount;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getFarmer() {
        return farmer;
    }

    public String getBuyer() {
        return buyer;
    }

    public String getCrop() {
        return crop;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getAmount() {
        return amount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}

private void showOrderDetails(Order order) {

    Dialog<Void> dialog = new Dialog<>();

    dialog.setTitle("Order Details");
    dialog.setHeaderText("Order Information - " + order.getOrderId());

    VBox details = new VBox(13);
    details.setPadding(new Insets(20));
    details.setPrefWidth(420);

    details.setStyle(KrushiNextTheme.GLASS_CARD_STYLE);

    Label farmer = new Label("Farmer: " + order.getFarmer());
    Label buyer = new Label("Buyer: " + order.getBuyer());
    Label crop = new Label("Crop: " + order.getCrop());
    Label quantity = new Label("Quantity: " + order.getQuantity());
    Label amount = new Label("Total Amount: " + order.getAmount());

    Label orderStatus = new Label(
            "Order Status: " + order.getOrderStatus());

    Label paymentStatus = new Label(
            "Payment Status: " + order.getPaymentStatus());

    Label[] labels = {
            farmer, buyer, crop, quantity,
            amount, orderStatus, paymentStatus
    };

    for (Label label : labels) {
        label.setFont(Font.font("Arial", 14));
        label.setTextFill(Color.web("#20352A"));
    }

    details.getChildren().addAll(
            farmer,
            buyer,
            new Separator(),
            crop,
            quantity,
            amount,
            new Separator(),
            orderStatus,
            paymentStatus
    );

    dialog.getDialogPane().setContent(details);
    dialog.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);
    dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

    dialog.showAndWait();
}
private void updateSummaryCards() {

    int total = orderList.size();
    int pending = 0;
    int confirmed = 0;
    int completed = 0;

    for (Order order : orderList) {

        String status = order.getOrderStatus();

        if ("Pending".equalsIgnoreCase(status)) {
            pending++;
        }
        else if ("Confirmed".equalsIgnoreCase(status)
                || "Processing".equalsIgnoreCase(status)) {
            confirmed++;
        }
        else if ("Delivered".equalsIgnoreCase(status)) {
            completed++;
        }
    }

    totalOrdersValue.setText(String.valueOf(total));
    pendingOrdersValue.setText(String.valueOf(pending));
    confirmedOrdersValue.setText(String.valueOf(confirmed));
    completedOrdersValue.setText(String.valueOf(completed));
}

private void updatePaymentSummary() {

    double totalRevenue = 0;
    double paidAmount = 0;
    double pendingAmount = 0;
    double failedAmount = 0;

    for (Order order : orderList) {

        String amountText = order.getAmount().replaceAll("[^0-9.\\-]", "");
        double amount = amountText.isBlank() ? 0 : Double.parseDouble(amountText);

        String status = order.getPaymentStatus();

        if ("Paid".equalsIgnoreCase(status)) {
            paidAmount += amount;
        }
        else if ("Pending".equalsIgnoreCase(status)) {
            pendingAmount += amount;
        }
        else if ("Failed".equalsIgnoreCase(status)) {
            failedAmount += amount;
        }

        totalRevenue += amount;
    }

    totalRevenueValue.setText(
            "₹" + String.format("%,.0f", totalRevenue));

    paidAmountValue.setText(
            "₹" + String.format("%,.0f", paidAmount));

    pendingAmountValue.setText(
            "₹" + String.format("%,.0f", pendingAmount));

    failedPaymentsValue.setText(
            "₹" + String.format("%,.0f", failedAmount));
}





    
}
