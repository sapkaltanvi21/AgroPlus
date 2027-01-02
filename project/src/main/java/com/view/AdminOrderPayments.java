
package com.view;




import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.controller.OrderController;
import com.model.OrderModel;
import com.config.FirebaseConfig;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.ListenerRegistration;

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
// Orders Data
private javafx.collections.ObservableList<Order> orderList =
        javafx.collections.FXCollections.observableArrayList();

private ListenerRegistration pendingOrdersRegistration;
private ListenerRegistration confirmedOrdersRegistration;
private final OrderController orderController = new OrderController();
private final java.util.Map<String, Order> pendingOrderRows = new java.util.LinkedHashMap<>();
private final java.util.Map<String, Order> confirmedOrderRows = new java.util.LinkedHashMap<>();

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
                "Manage crop orders and monitor payment transactions.");
        KrushiNextTheme.applySubheading(subtitle);

        VBox heading = new VBox(7, title, subtitle);

        // Summary Cards
        HBox summaryCards = createSummaryCards();
        HBox paymentCards = createPaymentCards();

        // Orders Table Section
        VBox tableSection = createOrdersTableSection();

        
        contentArea.getChildren().addAll(
        heading,
        summaryCards,
        paymentCards,
        tableSection
);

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
            "📦", "Total Orders", "120", "#E8F1FF", "#2864B0");

    VBox pendingOrders = createCard(
            "⏳", "Pending Orders", "25", "#FFF3DD", "#D58A18");

    VBox confirmedOrders = createCard(
            "✓", "Confirmed Orders", "65", "#E5F6EB", "#25834A");

    VBox completedOrders = createCard(
            "✔", "Completed Orders", "30", "#F0EAFE", "#7952B3");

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
            "₹", "Total Revenue", "₹0",
            "#E5F6EB", "#176B45");

    VBox paidAmount = createCard(
            "✓", "Paid Amount", "₹0",
            "#E8F1FF", "#2864B0");

    VBox pendingAmount = createCard(
            "⏳", "Pending Amount", "₹0",
            "#FFF3DD", "#D58A18");

    VBox failedPayments = createCard(
            "!", "Failed Payments", "₹0",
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
    iconLabel.setFont(Font.font(23));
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
    titleLabel.setFont(Font.font("Arial", 14));
    titleLabel.setTextFill(Color.web("#666666"));

    Label valueLabel = new Label(value);
    valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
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

    TableView<Order> orderTable = new TableView<>();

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
orderTable.setPlaceholder(
        new Label("No Orders Found")
);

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

orderTable.setItems(orderList);
loadOrdersFromFirestore();

    

    

    tableBox.getChildren().addAll(
            tableTitle,
            subtitle,
            orderTable
    );

    return tableBox;
}

private void loadOrdersFromFirestore() {
    try {
        FirebaseConfig.getFirebaseConfig();
        pendingOrdersRegistration = orderController.listenToOrders(orders -> {
            synchronized (pendingOrderRows) {
                pendingOrderRows.clear();
                for (OrderModel model : orders) pendingOrderRows.put(model.getDocumentId(), fromModel(model));
            }
            refreshOrderRows();
        }, error -> { });
        confirmedOrdersRegistration = FirebaseConfig.getFirestore().collection("confirmed_orders")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;
                    synchronized (confirmedOrderRows) {
                        confirmedOrderRows.clear();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            String id = document.getId();
                            double price = numeric(document.get("cropPrice"));
                            int quantity = Math.max(1, (int) numeric(document.get("quantity")));
                            confirmedOrderRows.put(id, new Order(id,
                                    text(document, "farmerName", "buyerName"), text(document, "nurseryName"),
                                    text(document, "cropName", "productName"), quantity + "",
                                    "₹" + String.format(java.util.Locale.ROOT, "%,.0f", price * quantity),
                                    displayStatus(text(document, "orderStatus")),
                                    displayStatus(text(document, "paymentStatus"))));
                        }
                    }
                    refreshOrderRows();
                });
    } catch (RuntimeException error) {
        orderList.clear();
        updateSummaryCards();
        updatePaymentSummary();
    }
}

private static Order fromModel(OrderModel model) {
    int quantity = Math.max(1, model.getQuantity());
    return new Order(model.getOrderId(), model.getBuyerName(), model.getNurseryName(),
            model.getCropName(), String.valueOf(quantity),
            "₹" + String.format(java.util.Locale.ROOT, "%,.0f", model.getCropPrice() * quantity),
            displayStatus(model.getOrderStatus()), displayStatus(model.getPaymentStatus()));
}

private void refreshOrderRows() {
    java.util.Map<String, Order> merged = new java.util.LinkedHashMap<>();
    synchronized (pendingOrderRows) { merged.putAll(pendingOrderRows); }
    synchronized (confirmedOrderRows) { merged.putAll(confirmedOrderRows); }
    javafx.application.Platform.runLater(() -> {
        orderList.setAll(merged.values());
        updateSummaryCards();
        updatePaymentSummary();
    });
}

private static String text(DocumentSnapshot document, String... fields) {
    for (String field : fields) {
        Object value = document.get(field);
        if (value != null && !value.toString().isBlank()) return value.toString().trim();
    }
    return "—";
}

private static double numeric(Object value) {
    return value instanceof Number ? ((Number) value).doubleValue() : 0;
}

private static String displayStatus(String value) {
    if (value == null || value.isBlank() || "—".equals(value)) return "Pending";
    String normalized = value.trim().toLowerCase(java.util.Locale.ROOT);
    return Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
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
                        Font.font("Arial", FontWeight.BOLD, 13)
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
        label.setFont(Font.font("Arial", 15));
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

        if (status.equals("Pending")) {
            pending++;
        }
        else if (status.equals("Confirmed")
                || status.equals("Processing")) {
            confirmed++;
        }
        else if (status.equals("Delivered")) {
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

        String amountText = order.getAmount()
                .replace("₹", "")
                .replace(",", "")
                .trim();

        double amount = Double.parseDouble(amountText);

        String status = order.getPaymentStatus();

        if (status.equals("Paid")) {
            paidAmount += amount;
        }
        else if (status.equals("Pending")) {
            pendingAmount += amount;
        }
        else if (status.equals("Failed")) {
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
