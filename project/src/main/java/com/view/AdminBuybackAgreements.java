package com.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminBuybackAgreements {

    private VBox contentArea;

    private TableView<Agreement> table;

    private ObservableList<Agreement> agreementList;

    private FilteredList<Agreement> filteredList;

    private TextField searchField;

    private ComboBox<String> statusFilter;

    private ComboBox<String> cropFilter;

    private Label totalCount;
    private Label activeCount;
    private Label pendingCount;
    private Label completedCount;
    private Label rejectedCount;

    // THEME COLORS

    private final String DARK_GREEN = "#176B45";
    private final String DEEP_GREEN = "#10452F";
    private final String BACKGROUND = "#F5EBD7";
    private final String TEXT_DARK = "#20352A";
    private final String GREY = "#718078";

    private final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    // MAIN PAGE

    public VBox getPageContent() {

        contentArea = new VBox(22);

        contentArea.setPadding(new Insets(25));

        contentArea.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        contentArea.getChildren().addAll(
                createPageHeader(),
                createSummaryCards(),
                createSearchFilter(),
                createAgreementTable()
        );

        ScrollPane scrollPane = new ScrollPane(contentArea);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;"
        );

        VBox page = new VBox(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return page;
    }

    // PAGE HEADER

    private HBox createPageHeader() {

        HBox header = new HBox(15);

        header.setAlignment(Pos.CENTER_LEFT);

        header.setPadding(new Insets(10, 0, 20, 0));

        VBox titleBox = new VBox(6);

        Label title = new Label("Buyback Agreements");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 27)
        );

        title.setTextFill(Color.web(DEEP_GREEN));

        Label subtitle = new Label(
                "Manage Farmer and Buyer Crop Purchase Agreements"
        );

        subtitle.setFont(Font.font("Arial", 13));

        subtitle.setTextFill(Color.web(GREY));

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("+ Add New Agreement");

        addButton.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        addButton.setTextFill(Color.WHITE);

        addButton.setPadding(new Insets(12, 20, 12, 20));

        addButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #176B45, #64764B);" +
                "-fx-background-radius: 9;" +
                "-fx-cursor: hand;"
        );

        addButton.setOnAction(
                e -> showAddAgreementDialog()
        );

        header.getChildren().addAll(
                titleBox,
                spacer,
                addButton
        );

        return header;
    }

    // SUMMARY CARDS

    private HBox createSummaryCards() {

        HBox cards = new HBox(15);

        cards.setAlignment(Pos.CENTER);

        cards.setPadding(new Insets(5, 0, 10, 0));

        totalCount = new Label("0");
        activeCount = new Label("0");
        pendingCount = new Label("0");
        completedCount = new Label("0");
        rejectedCount = new Label("0");

        VBox totalCard = createSummaryCard(
                "📋",
                totalCount,
                "Total Agreements",
                "All registered agreements",
                "linear-gradient(to right, #10452F, #176B45)"
        );

        VBox activeCard = createSummaryCard(
                "✓",
                activeCount,
                "Active Agreements",
                "Currently active agreements",
                "linear-gradient(to right, #176B45, #3C9B62)"
        );

        VBox pendingCard = createSummaryCard(
                "⏳",
                pendingCount,
                "Pending Approval",
                "Waiting for admin approval",
                "linear-gradient(to right, #3C9B62, #C5A83A)"
        );

        VBox completedCard = createSummaryCard(
                "✔",
                completedCount,
                "Completed Agreements",
                "Successfully completed",
                "linear-gradient(to right, #176B45, #87964B)"
        );

        VBox rejectedCard = createSummaryCard(
                "✕",
                rejectedCount,
                "Rejected Agreements",
                "Agreements not approved",
                "linear-gradient(to right, #176B45, #B85C50)"
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(activeCard, Priority.ALWAYS);
        HBox.setHgrow(pendingCard, Priority.ALWAYS);
        HBox.setHgrow(completedCard, Priority.ALWAYS);
        HBox.setHgrow(rejectedCard, Priority.ALWAYS);

        cards.getChildren().addAll(
                totalCard,
                activeCard,
                pendingCard,
                completedCard,
                rejectedCard
        );

        return cards;
    }

    // SUMMARY CARD DESIGN

    private VBox createSummaryCard(
            String icon,
            Label countLabel,
            String heading,
            String description,
            String gradient) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(18, 15, 18, 15));

        card.setPrefHeight(155);

        card.setMinHeight(145);

        card.setAlignment(Pos.CENTER_LEFT);

        card.setStyle(
                "-fx-background-color: " + gradient + ";" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.16), 8, 0, 0, 3);"
        );

        HBox topRow = new HBox();

        Label headingLabel = new Label(heading);

        headingLabel.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );

        headingLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label iconLabel = new Label(icon);

        iconLabel.setFont(
                Font.font("Arial", FontWeight.BOLD, 22)
        );

        iconLabel.setTextFill(Color.WHITE);

        topRow.setAlignment(Pos.CENTER_LEFT);

        topRow.getChildren().addAll(
                headingLabel,
                spacer,
                iconLabel
        );

        countLabel.setFont(
                Font.font("Arial", FontWeight.BOLD, 29)
        );

        countLabel.setTextFill(Color.WHITE);

        Label descriptionLabel = new Label(description);

        descriptionLabel.setFont(Font.font("Arial", 10));

        descriptionLabel.setTextFill(Color.WHITE);

        descriptionLabel.setWrapText(true);

        card.getChildren().addAll(
                topRow,
                countLabel,
                descriptionLabel
        );

        return card;
    }

    // SEARCH AND FILTER

    private VBox createSearchFilter() {

        VBox box = new VBox(15);

        box.setPadding(new Insets(20));

        box.setStyle(
                "-fx-background-color: rgba(255,255,255,0.80);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(255,255,255,0.95);" +
                "-fx-border-radius: 18;" +
                "-fx-effect: dropshadow(gaussian, rgba(20,70,40,0.12), 15, 0.1, 0, 4);"
        );

        Label heading = new Label("Search & Filter");

        heading.setFont(
                Font.font("Arial", FontWeight.BOLD, 17)
        );

        heading.setTextFill(Color.web(TEXT_DARK));

        searchField = new TextField();

        searchField.setPromptText(
                "Search Farmer / Buyer / Crop"
        );

        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
                "All Status",
                "Active",
                "Pending",
                "Completed",
                "Rejected"
        );

        statusFilter.setValue("All Status");

        cropFilter = new ComboBox<>();

        cropFilter.getItems().addAll(
                "All Crops",
                "Wheat",
                "Rice",
                "Soybean",
                "Cotton"
        );

        cropFilter.setValue("All Crops");

        String inputStyle =
                "-fx-background-color: white;" +
                "-fx-border-color: #D9E6D9;" +
                "-fx-border-radius: 9;" +
                "-fx-background-radius: 9;" +
                "-fx-padding: 10;" +
                "-fx-font-size: 12px;";

        searchField.setStyle(inputStyle);

        statusFilter.setStyle(inputStyle);

        cropFilter.setStyle(inputStyle);

        Button clearButton = new Button("Clear Filters");

        clearButton.setStyle(
                "-fx-background-color: #EAF3E9;" +
                "-fx-text-fill: #176B45;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 9;" +
                "-fx-padding: 10 18;" +
                "-fx-cursor: hand;"
        );

        clearButton.setOnAction(e -> {

            searchField.clear();

            statusFilter.setValue("All Status");

            cropFilter.setValue("All Crops");

        });

        HBox filterRow = new HBox(12);

        filterRow.setAlignment(Pos.CENTER_LEFT);

        filterRow.getChildren().addAll(
                searchField,
                statusFilter,
                cropFilter,
                clearButton
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);

        HBox.setHgrow(statusFilter, Priority.ALWAYS);

        HBox.setHgrow(cropFilter, Priority.ALWAYS);

        searchField.setMaxWidth(Double.MAX_VALUE);

        statusFilter.setMaxWidth(Double.MAX_VALUE);

        cropFilter.setMaxWidth(Double.MAX_VALUE);

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters()
        );

        statusFilter.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters()
        );

        cropFilter.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters()
        );

        box.getChildren().addAll(
                heading,
                filterRow
        );

        return box;
    }

    // AGREEMENT TABLE

    private VBox createAgreementTable() {

        VBox box = new VBox(15);

        box.setPadding(new Insets(20));

        box.setStyle(
                "-fx-background-color: rgba(255,255,255,0.82);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: rgba(255,255,255,0.95);" +
                "-fx-border-radius: 18;" +
                "-fx-effect: dropshadow(gaussian, rgba(20,70,40,0.13), 15, 0.1, 0, 4);"
        );

        Label heading = new Label(
                "Buyback Agreements Records"
        );

        heading.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );

        heading.setTextFill(Color.web(TEXT_DARK));

        table = new TableView<>();

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(350);

        table.setMinHeight(300);

        table.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: #E5EDE5;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;"
        );

        // FARMER COLUMN

        TableColumn<Agreement, String> farmerCol =
                new TableColumn<>("Farmer");

        farmerCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().farmer
                )
        );

        // BUYER COLUMN

        TableColumn<Agreement, String> buyerCol =
                new TableColumn<>("Buyer");

        buyerCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().buyer
                )
        );

        // CROP COLUMN

        TableColumn<Agreement, String> cropCol =
                new TableColumn<>("Crop");

        cropCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().crop
                )
        );

        // QUANTITY COLUMN

        TableColumn<Agreement, String> quantityCol =
                new TableColumn<>("Quantity");

        quantityCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().quantity
                )
        );

        // PRICE COLUMN

        TableColumn<Agreement, String> priceCol =
                new TableColumn<>("Price / Quintal");

        priceCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().price
                )
        );

        // STATUS COLUMN

        TableColumn<Agreement, String> statusCol =
                new TableColumn<>("Status");

        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().status
                )
        );

        statusCol.setCellFactory(column ->
                new TableCell<Agreement, String>() {

                    private final Label badge = new Label();

                    @Override
                    protected void updateItem(
                            String status,
                            boolean empty) {

                        super.updateItem(status, empty);

                        if (empty || status == null) {

                            setGraphic(null);

                        } else {

                            badge.setText(status);

                            badge.setFont(
                                    Font.font(
                                            "Arial",
                                            FontWeight.BOLD,
                                            10
                                    )
                            );

                            badge.setPadding(
                                    new Insets(6, 10, 6, 10)
                            );

                            badge.setStyle(
                                    getStatusStyle(status)
                            );

                            setAlignment(Pos.CENTER);

                            setGraphic(badge);
                        }
                    }
                }
        );

        // ACTION COLUMN

        TableColumn<Agreement, Void> actionCol =
                new TableColumn<>("Action");

        actionCol.setCellFactory(column ->
                new TableCell<Agreement, Void>() {

                    private final Button viewButton =
                            new Button("View");

                    {

                        viewButton.setStyle(
                                "-fx-background-color: " + DARK_GREEN + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 11px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 7;" +
                                "-fx-padding: 6 13;" +
                                "-fx-cursor: hand;"
                        );

                        viewButton.setOnAction(e -> {

                            Agreement agreement =
                                    getTableRow().getItem();

                            if (agreement != null) {

                                showAgreementDetails(agreement);
                            }
                        });
                    }

                    @Override
                    protected void updateItem(
                            Void item,
                            boolean empty) {

                        super.updateItem(item, empty);

                        setGraphic(
                                empty ? null : viewButton
                        );
                    }
                }
        );

        table.getColumns().addAll(
                farmerCol,
                buyerCol,
                cropCol,
                quantityCol,
                priceCol,
                statusCol,
                actionCol
        );

        loadAgreementData();

        table.setItems(filteredList);

        box.getChildren().addAll(
                heading,
                table
        );

        return box;
    }

    // STATUS BADGE STYLE

    private String getStatusStyle(String status) {

        switch (status) {

            case "Active":

                return
                        "-fx-background-color: #DDF3E2;" +
                        "-fx-text-fill: #176B45;" +
                        "-fx-background-radius: 15;";

            case "Pending":

                return
                        "-fx-background-color: #FFF0D5;" +
                        "-fx-text-fill: #B87913;" +
                        "-fx-background-radius: 15;";

            case "Completed":

                return
                        "-fx-background-color: #DCEBFA;" +
                        "-fx-text-fill: #2463A0;" +
                        "-fx-background-radius: 15;";

            case "Rejected":

                return
                        "-fx-background-color: #FCE2E2;" +
                        "-fx-text-fill: #C0392B;" +
                        "-fx-background-radius: 15;";

            default:

                return
                        "-fx-background-color: #EEEEEE;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-background-radius: 15;";
        }
    }

    // SAMPLE AGREEMENT DATA

    private void loadAgreementData() {

        agreementList = FXCollections.observableArrayList(

                new Agreement(
                        "BA001",
                        "Rahul Patil",
                        "Green Agro",
                        "Wheat",
                        "20 Quintal",
                        "₹2,500",
                        "Active",
                        "15 Dec 2026",
                        "15 Mar 2027",
                        ""
                ),

                new Agreement(
                        "BA002",
                        "Sneha Jadhav",
                        "Fresh Farm",
                        "Rice",
                        "30 Quintal",
                        "₹2,200",
                        "Pending",
                        "17 Dec 2026",
                        "20 Jan 2027",
                        ""
                ),

                new Agreement(
                        "BA003",
                        "Amit Shinde",
                        "Agro Mart",
                        "Soybean",
                        "15 Quintal",
                        "₹4,500",
                        "Completed",
                        "10 Oct 2026",
                        "15 Dec 2026",
                        ""
                ),

                new Agreement(
                        "BA004",
                        "Priya Pawar",
                        "Nature Foods",
                        "Cotton",
                        "25 Quintal",
                        "₹7,000",
                        "Active",
                        "12 Dec 2026",
                        "10 Feb 2027",
                        ""
                ),

                new Agreement(
                        "BA005",
                        "Rohit Kale",
                        "Green Agro",
                        "Wheat",
                        "18 Quintal",
                        "₹2,450",
                        "Rejected",
                        "08 Dec 2026",
                        "10 Mar 2027",
                        "Agreement information incomplete."
                )
        );

        filteredList = new FilteredList<>(
                agreementList,
                agreement -> true
        );

        updateSummary();
    }

    // SEARCH AND FILTER FUNCTIONALITY

    private void applyFilters() {

        if (filteredList == null) {
            return;
        }

        String search = searchField.getText()
                .trim()
                .toLowerCase();

        String selectedStatus = statusFilter.getValue();

        String selectedCrop = cropFilter.getValue();

        filteredList.setPredicate(agreement -> {

            boolean matchesSearch =
                    agreement.farmer.toLowerCase().contains(search)
                    ||
                    agreement.buyer.toLowerCase().contains(search)
                    ||
                    agreement.crop.toLowerCase().contains(search);

            boolean matchesStatus =
                    "All Status".equals(selectedStatus)
                    ||
                    agreement.status.equals(selectedStatus);

            boolean matchesCrop =
                    "All Crops".equals(selectedCrop)
                    ||
                    agreement.crop.equals(selectedCrop);

            return matchesSearch
                    && matchesStatus
                    && matchesCrop;
        });
    }

    // ADD NEW AGREEMENT

    private void showAddAgreementDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Add New Agreement");

        dialog.setHeaderText(
                "Enter Buyback Agreement Details"
        );

        TextField farmerField = new TextField();

        farmerField.setPromptText("Enter Farmer Name");

        TextField buyerField = new TextField();

        buyerField.setPromptText("Enter Buyer Name");

        ComboBox<String> cropBox = new ComboBox<>();

        cropBox.getItems().addAll(
                "Wheat",
                "Rice",
                "Soybean",
                "Cotton"
        );

        cropBox.setPromptText("Select Crop");

        TextField quantityField = new TextField();

        quantityField.setPromptText("Example: 20");

        TextField priceField = new TextField();

        priceField.setPromptText("Example: 2500");

        DatePicker agreementDate = new DatePicker();

        agreementDate.setPromptText("Agreement Date");

        agreementDate.setValue(LocalDate.now());

        DatePicker deliveryDate = new DatePicker();

        deliveryDate.setPromptText("Delivery Date");

        GridPane form = new GridPane();

        form.setHgap(12);

        form.setVgap(15);

        form.setPadding(new Insets(20));

        form.addRow(
                0,
                new Label("Farmer Name:"),
                farmerField
        );

        form.addRow(
                1,
                new Label("Buyer Name:"),
                buyerField
        );

        form.addRow(
                2,
                new Label("Crop:"),
                cropBox
        );

        form.addRow(
                3,
                new Label("Quantity (Quintal):"),
                quantityField
        );

        form.addRow(
                4,
                new Label("Price / Quintal:"),
                priceField
        );

        form.addRow(
                5,
                new Label("Agreement Date:"),
                agreementDate
        );

        form.addRow(
                6,
                new Label("Delivery Date:"),
                deliveryDate
        );

        dialog.getDialogPane().setContent(form);

        ButtonType saveButton = new ButtonType(
                "Save Agreement",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        Button save = (Button) dialog.getDialogPane()
                .lookupButton(saveButton);

        save.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    if (farmerField.getText().trim().isEmpty()
                            || buyerField.getText().trim().isEmpty()
                            || cropBox.getValue() == null
                            || quantityField.getText().trim().isEmpty()
                            || priceField.getText().trim().isEmpty()
                            || agreementDate.getValue() == null
                            || deliveryDate.getValue() == null) {

                        event.consume();

                        showMessage(
                                "Missing Information",
                                "Please fill all agreement details."
                        );

                        return;
                    }

                    try {

                        double quantity = Double.parseDouble(
                                quantityField.getText().trim()
                        );

                        double price = Double.parseDouble(
                                priceField.getText().trim()
                        );

                        if (quantity <= 0 || price <= 0) {

                            event.consume();

                            showMessage(
                                    "Invalid Input",
                                    "Quantity and price must be greater than zero."
                            );

                            return;
                        }

                    } catch (NumberFormatException ex) {

                        event.consume();

                        showMessage(
                                "Invalid Input",
                                "Enter valid numeric quantity and price."
                        );

                        return;
                    }

                    if (!deliveryDate.getValue().isAfter(
                            agreementDate.getValue())) {

                        event.consume();

                        showMessage(
                                "Invalid Date",
                                "Delivery date must be after agreement date."
                        );
                    }
                }
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == saveButton) {

                String id = generateAgreementId();

                Agreement agreement = new Agreement(
                        id,
                        farmerField.getText().trim(),
                        buyerField.getText().trim(),
                        cropBox.getValue(),
                        quantityField.getText().trim() + " Quintal",
                        formatPrice(priceField.getText().trim()),
                        "Pending",
                        agreementDate.getValue().format(DATE_FORMAT),
                        deliveryDate.getValue().format(DATE_FORMAT),
                        ""
                );

                agreementList.add(agreement);

                updateSummary();

                applyFilters();

                table.refresh();

                showMessage(
                        "Success",
                        "New agreement added successfully."
                );
            }
        });
    }

    // GENERATE AGREEMENT ID

    private String generateAgreementId() {

        int maxId = 0;

        for (Agreement agreement : agreementList) {

            try {

                int number = Integer.parseInt(
                        agreement.agreementId.substring(2)
                );

                maxId = Math.max(maxId, number);

            } catch (NumberFormatException ex) {

                // Ignore invalid ID.
            }
        }

        return String.format("BA%03d", maxId + 1);
    }

    // FORMAT PRICE

    private String formatPrice(String price) {

        try {

            double value = Double.parseDouble(price);

            return "₹" + String.format(
                    Locale.US,
                    "%,.2f",
                    value
            );

        } catch (NumberFormatException ex) {

            return "₹" + price;
        }
    }

    // VIEW AGREEMENT DETAILS

    private void showAgreementDetails(Agreement agreement) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Agreement Details");

        dialog.setHeaderText(
                "Buyback Agreement Information"
        );

        VBox details = new VBox(12);

        details.setPadding(new Insets(20));

        details.setStyle(
                "-fx-background-color: #F5F9F4;" +
                "-fx-background-radius: 12;"
        );

        details.getChildren().addAll(

                createDetailLabel(
                        "Agreement ID: " + agreement.agreementId
                ),

                createDetailLabel(
                        "Farmer Name: " + agreement.farmer
                ),

                createDetailLabel(
                        "Buyer Name: " + agreement.buyer
                ),

                createDetailLabel(
                        "Crop: " + agreement.crop
                ),

                createDetailLabel(
                        "Agreed Quantity: " + agreement.quantity
                ),

                createDetailLabel(
                        "Price Per Quintal: " + agreement.price
                ),

                createDetailLabel(
                        "Total Agreement Amount: " +
                        calculateAmount(agreement)
                ),

                createDetailLabel(
                        "Agreement Date: " + agreement.agreementDate
                ),

                createDetailLabel(
                        "Delivery Date: " + agreement.deliveryDate
                ),

                createDetailLabel(
                        "Status: " + agreement.status
                )
        );

        if (!agreement.rejectReason.isEmpty()) {

            details.getChildren().add(
                    createDetailLabel(
                            "Reject Reason: " +
                            agreement.rejectReason
                    )
            );
        }

        dialog.getDialogPane().setContent(details);

        ButtonType approveButton = new ButtonType(
                "Approve",
                ButtonBar.ButtonData.OTHER
        );

        ButtonType rejectButton = new ButtonType(
                "Reject",
                ButtonBar.ButtonData.OTHER
        );

        ButtonType closeButton = new ButtonType(
                "Close",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        if (agreement.status.equals("Pending")) {

            dialog.getDialogPane()
                    .getButtonTypes()
                    .addAll(
                            approveButton,
                            rejectButton,
                            closeButton
                    );

        } else {

            dialog.getDialogPane()
                    .getButtonTypes()
                    .add(closeButton);
        }

        dialog.showAndWait().ifPresent(result -> {

            if (result == approveButton) {

                agreement.status = "Active";

                agreement.rejectReason = "";

                table.refresh();

                applyFilters();

                updateSummary();

                showMessage(
                        "Success",
                        "Agreement approved successfully."
                );
            }

            else if (result == rejectButton) {

                rejectAgreement(agreement);
            }
        });
    }

    // CALCULATE TOTAL AMOUNT

    private String calculateAmount(Agreement agreement) {

        try {

            String quantityText = agreement.quantity
                    .replace("Quintal", "")
                    .trim();

            String priceText = agreement.price
                    .replace("₹", "")
                    .replace(",", "")
                    .trim();

            double quantity = Double.parseDouble(quantityText);

            double price = Double.parseDouble(priceText);

            double total = quantity * price;

            return "₹" + String.format(
                    Locale.US,
                    "%,.2f",
                    total
            );

        } catch (NumberFormatException e) {

            return "Not Available";
        }
    }

    // REJECT AGREEMENT

    private void rejectAgreement(Agreement agreement) {

        TextInputDialog rejectDialog = new TextInputDialog();

        rejectDialog.setTitle("Reject Agreement");

        rejectDialog.setHeaderText(
                "Enter Reason for Rejection"
        );

        rejectDialog.setContentText("Reject Reason:");

        rejectDialog.showAndWait().ifPresent(reason -> {

            if (reason.trim().isEmpty()) {

                showMessage(
                        "Invalid Reason",
                        "Please enter a rejection reason."
                );

                return;
            }

            agreement.status = "Rejected";

            agreement.rejectReason = reason.trim();

            table.refresh();

            applyFilters();

            updateSummary();

            showMessage(
                    "Agreement Rejected",
                    "Agreement has been rejected successfully."
            );
        });
    }

    // DETAIL LABEL

    private Label createDetailLabel(String text) {

        Label label = new Label(text);

        label.setFont(
                Font.font(
                        "Arial",
                        FontWeight.NORMAL,
                        13
                )
        );

        label.setTextFill(Color.web(TEXT_DARK));

        label.setWrapText(true);

        return label;
    }

    // SUMMARY UPDATE

    private void updateSummary() {

        int total = agreementList.size();

        int active = 0;

        int pending = 0;

        int completed = 0;

        int rejected = 0;

        for (Agreement agreement : agreementList) {

            switch (agreement.getStatus()) {

                case "Active":
                    active++;
                    break;

                case "Pending":
                    pending++;
                    break;

                case "Completed":
                    completed++;
                    break;

                case "Rejected":
                    rejected++;
                    break;
            }
        }

        totalCount.setText(String.valueOf(total));

        activeCount.setText(String.valueOf(active));

        pendingCount.setText(String.valueOf(pending));

        completedCount.setText(String.valueOf(completed));

        rejectedCount.setText(String.valueOf(rejected));
    }

    // MESSAGE ALERT

    private void showMessage(
            String title,
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // AGREEMENT MODEL

    private static class Agreement {

        String agreementId;

        String farmer;

        String buyer;

        String crop;

        String quantity;

        String price;

        String status;

        String agreementDate;

        String deliveryDate;

        String rejectReason;

        Agreement(
                String agreementId,
                String farmer,
                String buyer,
                String crop,
                String quantity,
                String price,
                String status,
                String agreementDate,
                String deliveryDate,
                String rejectReason) {

            this.agreementId = agreementId;

            this.farmer = farmer;

            this.buyer = buyer;

            this.crop = crop;

            this.quantity = quantity;

            this.price = price;

            this.status = status;

            this.agreementDate = agreementDate;

            this.deliveryDate = deliveryDate;

            this.rejectReason = rejectReason;
        }


        // GET STATUS
                // GET STATUS
        public String getStatus() {
            return status;
        }

        
    }
}