
package com.view;



import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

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

    // Theme Colors
    private final String DARK_GREEN = "#176B45";
    private final String LIGHT_GREEN = "#EAF6E9";
    private final String BACKGROUND = "#F5F9F4";

    public VBox getPageContent() {

        contentArea = new VBox(20);
        contentArea.setPadding(new Insets(25));
        contentArea.setStyle("-fx-background-color: " + BACKGROUND + ";");

        // Page Heading
        Label title = new Label("Orders & Payments");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Manage crop orders and monitor payment transactions.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#666666"));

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

        return contentArea;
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
    card.setPrefWidth(250);
    card.setPrefHeight(115);
    card.setAlignment(Pos.CENTER_LEFT);

    card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E1E9E0;" +
            "-fx-border-radius: 12;"
    );

    Label iconLabel = new Label(icon);
    iconLabel.setFont(Font.font(22));
    iconLabel.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-background-radius: 8;" +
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


    
private VBox createFilterSection() {

    VBox filterBox = new VBox(15);
    filterBox.setPadding(new Insets(18));

    filterBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E1E9E0;" +
            "-fx-border-radius: 12;"
    );

    Label filterTitle = new Label("Search & Filters");
    filterTitle.setFont(Font.font("Arial", FontWeight.BOLD, 17));
    filterTitle.setTextFill(Color.web(DARK_GREEN));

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
String inputStyle =
        "-fx-background-color: #FFFFFF;" +
        "-fx-border-color: #D5E2D4;" +
        "-fx-border-radius: 7;" +
        "-fx-background-radius: 7;" +
        "-fx-font-size: 13px;";

searchField.setStyle(inputStyle);
orderStatus.setStyle(inputStyle);
paymentStatus.setStyle(inputStyle);


    // Clear Button
    Button clearButton = new Button("Clear Filters");
    clearButton.setPrefHeight(38);
    clearButton.setStyle(
            "-fx-background-color: #EAF6E9;" +
            "-fx-text-fill: #176B45;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;"
    );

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

    tableBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E1E9E0;" +
            "-fx-border-radius: 12;"
    );

    Label tableTitle = new Label("All Orders");
    tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
    tableTitle.setTextFill(Color.web(DARK_GREEN));

    Label subtitle = new Label(
            "View crop orders and their payment information."
    );
    subtitle.setTextFill(Color.web("#777777"));
    subtitle.setFont(Font.font(12));

    TableView<Order> orderTable = new TableView<>();

    orderTable.setPrefHeight(350);
    orderTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );
    // Table Styling
orderTable.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 10;" +
        "-fx-border-color: #E1E9E0;" +
        "-fx-border-radius: 10;" +
        "-fx-padding: 5;"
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
            viewButton.setStyle(
                    "-fx-background-color: #176B45;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 6;"
            );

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
    // Add Sample Orders
orderList.addAll(
        new Order("OR001", "Rahul Patil", "Green Agro",
                "Wheat", "20 Qtl", "₹50,000",
                "Delivered", "Paid"),

        new Order("OR002", "Sneha Jadhav", "Fresh Farm",
                "Rice", "30 Qtl", "₹66,000",
                "Processing", "Pending"),

        new Order("OR003", "Amit Shinde", "Agro Mart",
                "Soybean", "15 Qtl", "₹67,500",
                "Confirmed", "Paid"),

        new Order("OR004", "Priya Pawar", "Nature Foods",
                "Cotton", "25 Qtl", "₹1,75,000",
                "Pending", "Pending")
);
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

    details.setStyle("-fx-background-color: #F5F9F4;");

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
