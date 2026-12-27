package com.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Optional;
import java.util.Locale;
import javafx.concurrent.Task;
import com.controller.UserController;
import com.model.UserModel;

public class AdminAccountVerification {

    // ===============================
    // COLOR THEME
    // ===============================

    private final String DARK_GREEN = KrushiNextTheme.DARK_GREEN;

    // ===============================
    // MAIN PAGE
    // ===============================

    private ScrollPane pageContent;

    private VBox mainContent;

    // ===============================
    // APPLICATION DATA
    // ===============================

    private ObservableList<ApplicationData> applications =
            FXCollections.observableArrayList();

    private FilteredList<ApplicationData> filteredApplications;

    // ===============================
    // DASHBOARD CARDS
    // ===============================

    private Label totalLabel;
    private Label pendingLabel;
    private Label approvedLabel;

    // ===============================
    // SEARCH AND FILTER
    // ===============================

    private TextField searchField;

    private ComboBox<String> statusFilter;
    private ComboBox<String> roleFilter;
    private Button refreshButton;
    private Label stateLabel;
    private boolean loading;
    private final String adminIdentifier;

    // ===============================
    // TABLE
    // ===============================

    private TableView<ApplicationData> applicationTable;

    // ===============================
    // CONSTRUCTOR
    // ===============================

    public AdminAccountVerification() {
        this("admin");
    }

    public AdminAccountVerification(String adminIdentifier) {
        this.adminIdentifier = adminIdentifier == null || adminIdentifier.isBlank()
                ? "admin" : adminIdentifier.trim();

        filteredApplications = new FilteredList<>(
                applications, p -> true
        );

        pageContent = createMainContent();
    }

    /** Refreshes the shared users collection. Call on entry or when the Refresh button is used. */
    public void refreshData() {
        loadAccountsFromFirestore();
    }

    // ===============================
    // GET PAGE CONTENT
    // ===============================

    public ScrollPane getPageContent() {

        return pageContent;
    }
    // ==========================================
// MAIN CONTENT
// ==========================================

private ScrollPane createMainContent() {

    mainContent = new VBox(18);
    mainContent.setPadding(new Insets(18, 24, 24, 24));
    mainContent.setFillWidth(true);
    mainContent.setMinWidth(0);
    KrushiNextTheme.applyDashboardBackground(mainContent);

    // Page Header
    HBox header = createPageHeader();

    // Summary Cards
    HBox summaryCards = createSummaryCards();

    // Search and Filter
    HBox searchFilter = createSearchFilter();

    // Application Table
    VBox tableSection = createApplicationTable();
    stateLabel = new Label("Waiting to load registered accounts...");
    KrushiNextTheme.applyMutedText(stateLabel);

    mainContent.getChildren().addAll(
            header,
            summaryCards,
            searchFilter,
            stateLabel,
            tableSection
    );

    ScrollPane scrollPane = new ScrollPane(mainContent);

    KrushiNextTheme.applyScrollPane(scrollPane);
    scrollPane.setPannable(true);

    return scrollPane;
}


// ==========================================
// PAGE HEADER
// ==========================================

private HBox createPageHeader() {

    Label title = new Label("Account Verification");

    title.setStyle(KrushiNextTheme.PAGE_TITLE_STYLE);

    Label subtitle = new Label(
            "Review Farmer, Nursery, and Delivery Partner registrations."
    );

    KrushiNextTheme.applySubheading(subtitle);

    VBox titleBox = new VBox(6, title, subtitle);

    titleBox.setAlignment(Pos.CENTER_LEFT);

    refreshButton = new Button("Refresh");
    KrushiNextTheme.applySecondaryButton(refreshButton);
    refreshButton.setOnAction(event -> refreshData());
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox header = new HBox(12, titleBox, spacer, refreshButton);

    header.setAlignment(Pos.CENTER_LEFT);

    return header;
}


// ==========================================
// SUMMARY CARDS
// ==========================================

private HBox createSummaryCards() {

    totalLabel = new Label("0");
    pendingLabel = new Label("0");
    approvedLabel = new Label("0");

    HBox cards = new HBox(18);

    cards.setAlignment(Pos.CENTER);

    VBox totalCard = createSummaryCard(
            "Total Applications",
            totalLabel,
            "#176B45",
            "▤"
    );

    VBox pendingCard = createSummaryCard(
            "Pending Applications",
            pendingLabel,
            "#C58B28",
            "◷"
    );

    VBox approvedCard = createSummaryCard(
            "Approved Accounts",
            approvedLabel,
            "#347C55",
            "✓"
    );

    HBox.setHgrow(totalCard, Priority.ALWAYS);
    HBox.setHgrow(pendingCard, Priority.ALWAYS);
    HBox.setHgrow(approvedCard, Priority.ALWAYS);

    cards.getChildren().addAll(
            totalCard,
            pendingCard,
            approvedCard
    );

    updateSummaryCards();

    return cards;
}


// ==========================================
// INDIVIDUAL SUMMARY CARD
// ==========================================

private VBox createSummaryCard(
        String heading,
        Label valueLabel,
        String accentColor,
        String iconText) {

    Label icon = new Label(iconText);

    icon.setFont(Font.font("Arial", FontWeight.BOLD, 22));
    icon.setTextFill(Color.BLACK);
    icon.setAlignment(Pos.CENTER);
    icon.setMinSize(44, 44);
    icon.setPrefSize(44, 44);
    icon.setStyle(
            "-fx-text-fill: black;" +
            "-fx-background-color: rgba(255,255,255,0.62);" +
            "-fx-background-radius: 12;"
    );

    valueLabel.setFont(Font.font(
            "Arial", FontWeight.BOLD, 28
    ));

    valueLabel.setTextFill(Color.web(DARK_GREEN));

    Label title = new Label(heading);

    KrushiNextTheme.applyMutedText(title);

    VBox card = new VBox(12);

    card.setPadding(new Insets(20));

    card.setMinHeight(125);
    card.setPrefHeight(125);

    card.setAlignment(Pos.CENTER_LEFT);

    applyVerificationCard(card);

    Region spacer = new Region();

    HBox top = new HBox(icon, spacer);

    HBox.setHgrow(spacer, Priority.ALWAYS);

    card.getChildren().addAll(
            top,
            valueLabel,
            title
    );

    return card;
}


// ==========================================
// UPDATE SUMMARY CARDS
// ==========================================

private void updateSummaryCards() {

    if (totalLabel == null ||
            pendingLabel == null ||
            approvedLabel == null) {
        return;
    }

    totalLabel.setText(
            String.valueOf(applications.size())
    );

    long pending = applications.stream()
            .filter(a -> "Pending".equalsIgnoreCase(a.getStatus()))
            .count();

    long approved = applications.stream()
            .filter(a -> "Approved".equalsIgnoreCase(a.getStatus()))
            .count();

    pendingLabel.setText(String.valueOf(pending));

    approvedLabel.setText(String.valueOf(approved));
}
// ==========================================
// SEARCH AND FILTER
// ==========================================

private HBox createSearchFilter() {

    Label searchIcon = new Label("⌕");
    searchIcon.setFont(Font.font(22));
    searchIcon.setTextFill(Color.BLACK);

    searchField = new TextField();
    searchField.setPromptText("Search by name, mobile, or email...");
    searchField.setPrefWidth(300);
    searchField.setPrefHeight(40);

    KrushiNextTheme.applyInput(searchField);

    statusFilter = new ComboBox<>();

    statusFilter.getItems().addAll(
            "All Status",
            "Pending",
            "Approved",
            "Rejected"
    );

    statusFilter.setValue("All Status");
    statusFilter.setPrefWidth(150);
    statusFilter.setPrefHeight(40);

    KrushiNextTheme.applyInput(statusFilter);

    roleFilter = new ComboBox<>();
    roleFilter.getItems().addAll(
            "All Roles", "Farmer", "Nursery", "Delivery Partner");
    roleFilter.setValue("All Roles");
    roleFilter.setPrefWidth(170);
    roleFilter.setPrefHeight(40);
    KrushiNextTheme.applyInput(roleFilter);

    searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> applyFilters()
    );

    statusFilter.valueProperty().addListener(
            (obs, oldValue, newValue) -> applyFilters()
    );
    roleFilter.valueProperty().addListener(
            (obs, oldValue, newValue) -> applyFilters()
    );

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    HBox searchBox = new HBox(8, searchIcon, searchField);
    searchBox.setAlignment(Pos.CENTER_LEFT);

    HBox filterBox = new HBox(10,
            new Label("Role:"), roleFilter,
            new Label("Status:"), statusFilter);
    filterBox.setAlignment(Pos.CENTER_RIGHT);

    HBox container = new HBox(15, searchBox, spacer, filterBox);

    container.setAlignment(Pos.CENTER_LEFT);
    container.setPadding(new Insets(16, 18, 16, 18));
    applyVerificationCard(container);

    return container;
}


// ==========================================
// APPLY SEARCH AND FILTER
// ==========================================

private void applyFilters() {

    String searchText = searchField.getText()
            .trim()
            .toLowerCase();

    String selectedStatus = statusFilter.getValue();
    String selectedRole = roleFilter.getValue();

    filteredApplications.setPredicate(application -> {

        boolean matchesSearch =
                contains(application.getApplicantName(), searchText)
                || contains(application.getMobile(), searchText)
                || contains(application.getEmail(), searchText);

        boolean matchesStatus =
                selectedStatus.equals("All Status")
                || application.getStatus().equalsIgnoreCase(selectedStatus);

        boolean matchesRole = selectedRole.equals("All Roles")
                || application.getAccountType().equalsIgnoreCase(selectedRole);

        return matchesSearch && matchesStatus && matchesRole;
    });
}

private boolean contains(String value, String searchText) {
    return value != null && value.toLowerCase(Locale.ROOT).contains(searchText);
}


// ==========================================
// APPLICATION TABLE SECTION
// ==========================================

private VBox createApplicationTable() {

    Label tableTitle = new Label("Application Details");

    KrushiNextTheme.applyHeading(tableTitle);

    applicationTable = new TableView<>();

    applicationTable.setItems(filteredApplications);

    applicationTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
    );

    applicationTable.setPrefHeight(450);
    applicationTable.setMinHeight(350);

    applicationTable.setPlaceholder(
            new Label("Loading registered accounts from Firestore...")
    );

    applicationTable.setFixedCellSize(45);
    applicationTable.setStyle(
            "-fx-background-color: rgba(193,235,190,0.52);" +
            "-fx-control-inner-background: rgba(241,251,239,0.62);" +
            "-fx-control-inner-background-alt: rgba(221,244,217,0.54);" +
            "-fx-table-cell-border-color: rgba(6,69,47,0.12);" +
            "-fx-selection-bar: " + KrushiNextTheme.FRESH_GREEN + ";" +
            "-fx-selection-bar-non-focused: " + KrushiNextTheme.MINT_GREEN + ";" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: rgba(255,255,255,0.82);" +
            "-fx-border-radius: 14;" +
            "-fx-font-size: 12px;"
    );

    // Application ID
    TableColumn<ApplicationData, String> idColumn =
            new TableColumn<>("Firebase UID");

    idColumn.setCellValueFactory(
            data -> data.getValue().applicationIdProperty()
    );

    // Applicant Name
    TableColumn<ApplicationData, String> nameColumn =
            new TableColumn<>("Applicant Name");

    nameColumn.setCellValueFactory(
            data -> data.getValue().applicantNameProperty()
    );

    // Account Type
    TableColumn<ApplicationData, String> typeColumn =
            new TableColumn<>("Account Type");

    typeColumn.setCellValueFactory(
            data -> data.getValue().accountTypeProperty()
    );

    // Mobile Number
    TableColumn<ApplicationData, String> mobileColumn =
            new TableColumn<>("Mobile");

    mobileColumn.setCellValueFactory(
            data -> data.getValue().mobileProperty()
    );

    TableColumn<ApplicationData, String> emailColumn =
            new TableColumn<>("Email");
    emailColumn.setCellValueFactory(data -> data.getValue().emailProperty());

    TableColumn<ApplicationData, String> registrationDateColumn =
            new TableColumn<>("Registration Date");
    registrationDateColumn.setCellValueFactory(
            data -> data.getValue().registrationDateProperty());

    // Status
    TableColumn<ApplicationData, String> statusColumn =
            new TableColumn<>("Status");

    statusColumn.setCellValueFactory(
            data -> data.getValue().statusProperty()
    );

    statusColumn.setCellFactory(column ->
            new TableCell<ApplicationData, String>() {

        @Override
        protected void updateItem(String status, boolean empty) {

            super.updateItem(status, empty);

            if (empty || status == null) {
                setText(null);
                setStyle("");
                return;
            }

            setText(status);

            if (status.equals("Pending")) {

                setStyle(
                        "-fx-text-fill: " + KrushiNextTheme.WARNING_AMBER + ";" +
                        "-fx-font-weight: bold;"
                );

            } else if (status.equals("Approved")) {

                setStyle(
                        "-fx-text-fill: " + KrushiNextTheme.SUCCESS_GREEN + ";" +
                        "-fx-font-weight: bold;"
                );

            } else if (status.equals("Rejected")) {

                setStyle(
                        "-fx-text-fill: " + KrushiNextTheme.ERROR_RED + ";" +
                        "-fx-font-weight: bold;"
                );
            }
        }
    });

    // Action
    TableColumn<ApplicationData, Void> actionColumn =
            new TableColumn<>("Action");

    actionColumn.setCellFactory(column ->
            new TableCell<ApplicationData, Void>() {

        private final Button viewButton = new Button("View");

        {
            KrushiNextTheme.applyPrimaryButton(viewButton);

            viewButton.setOnAction(event -> {

                ApplicationData application =
                        getTableView().getItems().get(getIndex());

                showApplicationDetails(application);
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {

            super.updateItem(item, empty);

            if (empty) {
                setGraphic(null);
            } else {
                setGraphic(viewButton);
                setAlignment(Pos.CENTER);
            }
        }
    });

    applicationTable.getColumns().addAll(
            idColumn,
            nameColumn,
            typeColumn,
            mobileColumn,
            emailColumn,
            registrationDateColumn,
            statusColumn,
            actionColumn
    );

    applyVerificationTableTheme(applicationTable);

    VBox tableBox = new VBox(15);

    tableBox.setPadding(new Insets(20));

    applyVerificationCard(tableBox);

    tableBox.getChildren().addAll(
            tableTitle,
            applicationTable
    );

    return tableBox;
}

private void applyVerificationCard(Region panel) {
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
        panel.setTranslateY(-3);
        panel.setStyle(hoverStyle);
    });
    panel.setOnMouseExited(e -> {
        panel.setTranslateY(0);
        panel.setStyle(normalStyle);
    });
}

private void applyVerificationTableTheme(TableView<?> table) {
    Runnable styleTable = () -> javafx.application.Platform.runLater(() -> {
        for (Node header : table.lookupAll(".column-header-background")) {
            header.setStyle(
                    "-fx-background-color: linear-gradient(to right, " +
                    KrushiNextTheme.DARK_GREEN + ", " +
                    KrushiNextTheme.PRIMARY_GREEN + ");"
            );
        }
        for (Node header : table.lookupAll(".column-header")) {
            header.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-border-color: transparent rgba(255,255,255,0.18) " +
                    "rgba(255,255,255,0.18) transparent;"
            );
        }
        for (Node node : table.lookupAll(".column-header .label")) {
            if (node instanceof Label) {
                ((Label) node).setTextFill(Color.WHITE);
                ((Label) node).setFont(
                        Font.font("Arial", FontWeight.BOLD, 12)
                );
            }
        }
        for (Node node : table.lookupAll(".scroll-bar")) {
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

// ==========================================
// VIEW APPLICATION DETAILS
// ==========================================

private void showApplicationDetails(ApplicationData application) {

    Dialog<ButtonType> dialog = new Dialog<>();

    dialog.setTitle("Application Details");
    dialog.setHeaderText("Review Applicant Information");

    ButtonType approveButton = new ButtonType(
            "✓ Approve",
            ButtonBar.ButtonData.OK_DONE
    );

    ButtonType rejectButton = new ButtonType(
            "✕ Reject",
            ButtonBar.ButtonData.OTHER
    );

    ButtonType closeButton = new ButtonType(
            "Close",
            ButtonBar.ButtonData.CANCEL_CLOSE
    );

    dialog.getDialogPane().getButtonTypes().addAll(
            approveButton,
            rejectButton,
            closeButton
    );

    GridPane details = new GridPane();

    details.setHgap(20);
    details.setVgap(15);
    details.setPadding(new Insets(20));

    addDetailRow(details, 0, "User ID / Firebase UID:",
            application.getApplicationId());

    addDetailRow(details, 1, "Applicant Name:",
            application.getApplicantName());

    addDetailRow(details, 2, "Account Type:",
            application.getAccountType());

    addDetailRow(details, 3, "Mobile Number:",
            application.getMobile());

    addDetailRow(details, 4, "Email:",
            application.getEmail());

    addDetailRow(details, 5, "Address:",
            application.getAddress());

    addDetailRow(details, 6, "Status:",
            application.getStatus());

    addDetailRow(details, 7, "Registration Date:",
            application.getRegistrationDate());

    if (!application.getRejectionReason().isEmpty()) {

        addDetailRow(details, 8, "Rejection Reason:",
                application.getRejectionReason());
    }

    dialog.getDialogPane().setContent(details);
    details.setStyle(KrushiNextTheme.SECTION_STYLE);
    dialog.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);

    dialog.getDialogPane().setPrefWidth(480);

    // Disable Approve and Reject for processed applications
    Node approveNode = dialog.getDialogPane()
            .lookupButton(approveButton);

    Node rejectNode = dialog.getDialogPane()
            .lookupButton(rejectButton);

    if (approveNode instanceof Button) {
        KrushiNextTheme.applyPrimaryButton((Button) approveNode);
    }
    if (rejectNode instanceof Button) {
        ((Button) rejectNode).setStyle(
                "-fx-background-color: " + KrushiNextTheme.ERROR_RED + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 22;" +
                "-fx-padding: 10 20;"
        );
    }

    boolean isPending = application.getStatus().equals("Pending");

    approveNode.setDisable(!isPending);
    rejectNode.setDisable(!isPending);

    Optional<ButtonType> result = dialog.showAndWait();

    if (result.isPresent()) {

        if (result.get() == approveButton) {
            persistStatus(application, "Approved", "");

        } else if (result.get() == rejectButton) {

            showRejectDialog(application);
        }
    }
}


// ==========================================
// ADD DETAIL ROW
// ==========================================

private void addDetailRow(
        GridPane grid,
        int row,
        String heading,
        String value) {

    Label headingLabel = new Label(heading);

    headingLabel.setFont(
            Font.font("Arial", FontWeight.BOLD, 12)
    );

    headingLabel.setTextFill(Color.web(DARK_GREEN));

    Label valueLabel = new Label(
            value == null || value.isEmpty() ? "Not provided" : value
    );

    valueLabel.setFont(Font.font("Arial", 12));

    valueLabel.setTextFill(Color.web("#444444"));

    valueLabel.setWrapText(true);

    grid.add(headingLabel, 0, row);
    grid.add(valueLabel, 1, row);
}


// ==========================================
// REJECT APPLICATION
// ==========================================

private void showRejectDialog(ApplicationData application) {

    Dialog<ButtonType> dialog = new Dialog<>();

    dialog.setTitle("Reject Application");
    dialog.setHeaderText(
            "Enter the reason for rejecting this application."
    );

    ButtonType confirmButton = new ButtonType(
            "Confirm Reject",
            ButtonBar.ButtonData.OK_DONE
    );

    ButtonType cancelButton = new ButtonType(
            "Cancel",
            ButtonBar.ButtonData.CANCEL_CLOSE
    );

    dialog.getDialogPane().getButtonTypes().addAll(
            confirmButton,
            cancelButton
    );

    Label reasonLabel = new Label("Rejection Reason");
    KrushiNextTheme.applyFieldLabel(reasonLabel);

    TextArea reasonArea = new TextArea();

    reasonArea.setPromptText(
            "Enter the reason for rejection..."
    );

    reasonArea.setPrefRowCount(5);

    reasonArea.setWrapText(true);

    KrushiNextTheme.applyInput(reasonArea);

    VBox content = new VBox(12);

    content.setPadding(new Insets(15));

    content.getChildren().addAll(
            reasonLabel,
            reasonArea
    );

    dialog.getDialogPane().setContent(content);
    content.setStyle(KrushiNextTheme.SECTION_STYLE);
    dialog.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);

    dialog.getDialogPane().setPrefWidth(420);

    Button confirmNode = (Button) dialog.getDialogPane()
            .lookupButton(confirmButton);

    confirmNode.addEventFilter(
            javafx.event.ActionEvent.ACTION,
            event -> {

                if (reasonArea.getText().trim().isEmpty()) {

                    event.consume();

                    showMessage(
                            "Required",
                            "Please enter a rejection reason."
                    );
                }
            }
    );

    Optional<ButtonType> result = dialog.showAndWait();

    if (result.isPresent() &&
            result.get() == confirmButton) {

        String reason = reasonArea.getText().trim();

        persistStatus(application, "Rejected", reason);
    }
}

private void persistStatus(ApplicationData application, String status, String rejectionReason) {
    applicationTable.setDisable(true);
    refreshButton.setDisable(true);
    stateLabel.setText("Saving " + status.toLowerCase(Locale.ROOT) + " status to Firestore...");

    UserModel account = new UserModel(
            application.getApplicationId(),
            application.getApplicantName(),
            application.getEmail(),
            application.getMobile(),
            application.getAccountType(),
            "");
    Task<Void> task = new Task<>() {
        @Override
        protected Void call() {
            new UserController().updateAccountStatusAndNotify(account, status, adminIdentifier);
            return null;
        }
    };
    task.setOnSucceeded(event -> {
        applicationTable.setDisable(false);
        refreshButton.setDisable(false);
        application.setRejectionReason(rejectionReason);
        showMessage("Success", "Account status saved as " + status
                + ". The Admin notification was saved to Firestore.");
        loadAccountsFromFirestore();
    });
    task.setOnFailed(event -> {
        applicationTable.setDisable(false);
        refreshButton.setDisable(false);
        Throwable error = task.getException();
        String message = error == null || error.getMessage() == null
                ? "The account status could not be saved." : error.getMessage();
        stateLabel.setText("Account update failed. Refreshing saved data...");
        loadAccountsFromFirestore();
        showError("Account Update Failed", message);
    });
    Thread worker = new Thread(task, "admin-account-status-update");
    worker.setDaemon(true);
    worker.start();
}


// ==========================================
// COMMON MESSAGE
// ==========================================

private void showMessage(String title, String message) {

    Alert alert = new Alert(Alert.AlertType.INFORMATION);

    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);

    alert.showAndWait();
}

private void showError(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.getDialogPane().setStyle(KrushiNextTheme.DIALOG_PANE_STYLE);
    alert.showAndWait();
}
// ==========================================
// FIRESTORE ACCOUNT READ
// ==========================================

private void loadAccountsFromFirestore() {
    if (loading) return;
    loading = true;
    if (refreshButton != null) refreshButton.setDisable(true);
    if (stateLabel != null) stateLabel.setText("Loading registrations from Firestore...");
    Task<java.util.List<UserModel>> task = new Task<>() {
        @Override
        protected java.util.List<UserModel> call() {
            return new UserController().getAllUsers();
        }
    };
    task.setOnSucceeded(event -> {
        loading = false;
        if (refreshButton != null) refreshButton.setDisable(false);
        applications.clear();
        java.util.List<UserModel> users = task.getValue();
        if (users != null) for (UserModel user : users) {
            String role = displayRole(user.getRole());
            if (role == null) continue;
            String status = displayStatus(user.getAccountStatus());
            applications.add(new ApplicationData(
                    valueOrFallback(user.getUid(), "Not provided"),
                    valueOrFallback(user.getName(), "Not provided"),
                    role,
                    valueOrFallback(user.getMobile(), "Not provided"),
                    valueOrFallback(user.getEmail(), "Not provided"),
                    valueOrFallback(user.getLocation(), "Not provided"),
                    status,
                    "",
                    valueOrFallback(user.getRegistrationDate(), "Not provided")));
        }
        updateSummaryCards();
        applicationTable.setPlaceholder(new Label(applications.isEmpty()
                ? "No Farmer, Nursery, or Delivery Partner registrations found."
                : "No accounts match the current filters."));
        stateLabel.setText(applications.isEmpty()
                ? "No registrations are available."
                : "Loaded " + applications.size() + " registrations from Firestore.");
    });
    task.setOnFailed(event -> {
        loading = false;
        if (refreshButton != null) refreshButton.setDisable(false);
        updateSummaryCards();
        applicationTable.setPlaceholder(new Label("Registered accounts could not be loaded from Firestore. Use Refresh to try again."));
        stateLabel.setText("Firebase error: " + safeError(task.getException()));
    });
    Thread loader = new Thread(task, "admin-account-verification-loader");
    loader.setDaemon(true);
    loader.start();
}

private String displayRole(String role) {
    if (role == null) return null;
    String normalized = role.trim().toLowerCase(Locale.ROOT);
    if ("farmer".equals(normalized)) return "Farmer";
    if ("nursery".equals(normalized)) return "Nursery";
    if ("delivery".equals(normalized) || "delivery partner".equals(normalized)
            || "delivery_partner".equals(normalized)) return "Delivery Partner";
    return null;
}

private String displayStatus(String status) {
    if (status == null || status.isBlank()) return "Not provided";
    if ("pending".equalsIgnoreCase(status)) return "Pending";
    if ("approved".equalsIgnoreCase(status)) return "Approved";
    if ("rejected".equalsIgnoreCase(status)) return "Rejected";
    return status.trim();
}

private String safeError(Throwable error) {
    return error == null || error.getMessage() == null
            ? "Could not load registrations." : error.getMessage();
}

private String valueOrFallback(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
}

// ==========================================
// APPLICATION DATA MODEL
// ==========================================

public static class ApplicationData {

    private final javafx.beans.property.SimpleStringProperty applicationId;

    private final javafx.beans.property.SimpleStringProperty applicantName;

    private final javafx.beans.property.SimpleStringProperty accountType;

    private final javafx.beans.property.SimpleStringProperty mobile;

    private final javafx.beans.property.SimpleStringProperty email;

    private final javafx.beans.property.SimpleStringProperty address;

    private final javafx.beans.property.SimpleStringProperty status;

    private final javafx.beans.property.SimpleStringProperty rejectionReason;
    private final javafx.beans.property.SimpleStringProperty registrationDate;


    public ApplicationData(
            String applicationId,
            String applicantName,
            String accountType,
            String mobile,
            String email,
            String address,
            String status,
            String rejectionReason,
            String registrationDate) {

        this.applicationId =
                new javafx.beans.property.SimpleStringProperty(applicationId);

        this.applicantName =
                new javafx.beans.property.SimpleStringProperty(applicantName);

        this.accountType =
                new javafx.beans.property.SimpleStringProperty(accountType);

        this.mobile =
                new javafx.beans.property.SimpleStringProperty(mobile);

        this.email =
                new javafx.beans.property.SimpleStringProperty(email);

        this.address =
                new javafx.beans.property.SimpleStringProperty(address);

        this.status =
                new javafx.beans.property.SimpleStringProperty(status);

        this.rejectionReason =
                new javafx.beans.property.SimpleStringProperty(rejectionReason);
        this.registrationDate =
                new javafx.beans.property.SimpleStringProperty(registrationDate);
    }


    // GETTERS

    public String getApplicationId() {
        return applicationId.get();
    }

    public String getApplicantName() {
        return applicantName.get();
    }

    public String getAccountType() {
        return accountType.get();
    }

    public String getMobile() {
        return mobile.get();
    }

    public String getEmail() {
        return email.get();
    }

    public String getAddress() {
        return address.get();
    }

    public String getStatus() {
        return status.get();
    }

    public String getRejectionReason() {
        return rejectionReason.get();
    }

    public String getRegistrationDate() {
        return registrationDate.get();
    }


    // SETTERS

    public void setStatus(String status) {
        this.status.set(status);
    }

    public void setRejectionReason(String reason) {
        this.rejectionReason.set(reason);
    }


    // PROPERTY METHODS

    public javafx.beans.property.SimpleStringProperty applicationIdProperty() {
        return applicationId;
    }

    public javafx.beans.property.SimpleStringProperty applicantNameProperty() {
        return applicantName;
    }

    public javafx.beans.property.SimpleStringProperty accountTypeProperty() {
        return accountType;
    }

    public javafx.beans.property.SimpleStringProperty mobileProperty() {
        return mobile;
    }

    public javafx.beans.property.SimpleStringProperty statusProperty() {
        return status;
    }

    public javafx.beans.property.SimpleStringProperty emailProperty() {
        return email;
    }

    public javafx.beans.property.SimpleStringProperty registrationDateProperty() {
        return registrationDate;
    }
}

}
