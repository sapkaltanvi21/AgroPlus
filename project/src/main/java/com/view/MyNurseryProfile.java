package com.view;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.scene.paint.Color;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.shape.Circle;

public class MyNurseryProfile {

    private final BorderPane root;
    private final Node dashboardContent;

    public MyNurseryProfile(BorderPane root, Node dashboardContent) {
        this.root = root;
        this.dashboardContent = dashboardContent;
    }

    public void showMyNurseryProfile() {

        VBox page = new VBox(22);
        page.setPadding(new Insets(25));
        page.setStyle("-fx-background-color: transparent;");

        // HEADER
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox headingBox = new VBox(5);

        Label heading = new Label("🌿 My Nursery Profile");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        heading.setStyle("-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";");

        Label subtitle = new Label(
                "Manage your nursery information and business identity");
        subtitle.setStyle("-fx-text-fill: #66776A;");

        headingBox.getChildren().addAll(heading, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button edit = new Button("✏ Edit Profile");
        KrushiNextTheme.applyPrimaryButton(edit);
        edit.setOnAction(e -> showEditDialog());

        Button back = new Button("← Back to Dashboard");
        KrushiNextTheme.applyPrimaryButton(back);
        back.setOnAction(e -> root.setCenter(dashboardContent));

        header.getChildren().addAll(headingBox, spacer, edit, back);

        // NURSERY BANNER
        HBox banner = new HBox(25);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(25));
        banner.setStyle(
                "-fx-background-color: linear-gradient(to right, "
                + KrushiNextTheme.SIDEBAR_GREEN + ", "
                + KrushiNextTheme.DARK_GREEN + ");"
                + "-fx-background-radius: 15;"
        );

        Circle circle = new Circle(48, Color.WHITE);

        Label logo = new Label("🌾");
        logo.setStyle(
                "-fx-font-size: 48px;"
                + "-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";"
        );

        StackPane logoPane = new StackPane(circle, logo);
        VBox details = new VBox(9);

        Label nurseryName = new Label("Green Valley Nursery");
        nurseryName.setFont(Font.font("Arial", FontWeight.BOLD, 27));
        nurseryName.setStyle("-fx-text-fill: white;");

        Label owner = new Label("Owner: Nursery Owner");
        owner.setStyle("-fx-text-fill: white;");

        Label id = new Label("Nursery ID: AGRO-2026-001");
        id.setStyle("-fx-text-fill: #E8F8D9;");

        Label verified = new Label("✓ Verified Nursery");
        verified.setStyle(
                "-fx-background-color: #D9F8D9;"
                + "-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";"
                + "-fx-background-radius: 15;"
                + "-fx-padding: 6 12;"
        );

        details.getChildren().addAll(nurseryName, owner, id, verified);
        banner.getChildren().addAll(logoPane, details);

        // STATISTICS
        HBox stats = new HBox(15);
        stats.getChildren().addAll(
                stat("🌱", "Total Products", "120"),
                stat("📦", "Total Orders", "85"),
                stat("👥", "Customers", "64"),
                stat("⭐", "Reviews", "45"),
                stat("📊", "Rating", "4.5/5")
        );

        // NURSERY INFORMATION
        VBox nursery = section("🏡 Nursery Information");
        GridPane nurseryGrid = createGrid();

        addField(nurseryGrid, 0, 0, "Nursery Name", "Green Valley Nursery");
        addField(nurseryGrid, 1, 0, "Owner Name", "Nursery Owner");
        addField(nurseryGrid, 0, 1, "Contact Number", "+91 9876543210");
        addField(nurseryGrid, 1, 1, "Email Address", "nursery@gmail.com");
        addField(nurseryGrid, 0, 2, "Established Year", "2018");
        addField(nurseryGrid, 1, 2, "Nursery Area", "5 Acres");
        addField(nurseryGrid, 0, 3, "Employees", "12");
        addField(nurseryGrid, 1, 3, "Nursery Type", "Retail & Wholesale");

        nursery.getChildren().add(nurseryGrid);

        // LOCATION
        VBox location = section("📍 Location & Address");
        GridPane locationGrid = createGrid();

        addField(locationGrid, 0, 0, "State", "Maharashtra");
        addField(locationGrid, 1, 0, "District", "Pune");
        addField(locationGrid, 0, 1, "City / Village", "Your City");
        addField(locationGrid, 1, 1, "PIN Code", "411001");
        addField(locationGrid, 0, 2, "Full Address", "Your Nursery Address");

        location.getChildren().add(locationGrid);

        // BUSINESS INFORMATION
        VBox business = section("💼 Business Information");
        GridPane businessGrid = createGrid();

        addField(businessGrid, 0, 0, "Business Category", "Plant Nursery");
        addField(businessGrid, 1, 0, "Plant Categories",
                "Flowers, Fruits, Indoor Plants");
        addField(businessGrid, 0, 1, "Delivery", "Available");
        addField(businessGrid, 1, 1, "Payment Methods", "UPI, Cash, Online");
        addField(businessGrid, 0, 2, "Working Hours", "9 AM - 6 PM");
        addField(businessGrid, 1, 2, "Website", "www.greennursery.com");

        business.getChildren().add(businessGrid);

        // DOCUMENTS
        VBox documentsSection = section("📄 Certifications & Documents");
        VBox documents = new VBox(12);

        documents.getChildren().addAll(
                documentCard("📜", "Nursery Registration Certificate"),
                documentCard("📋", "Business License"),
                documentCard("📑", "GST Certificate"),
                documentCard("🏅", "Quality Certification")
        );

        documentsSection.getChildren().add(documents);

        // SOCIAL MEDIA
        VBox social = section("🌐 Social Media & Contact Links");
        GridPane socialGrid = createGrid();

        addField(socialGrid, 0, 0, "Instagram", "@greennursery");
        addField(socialGrid, 1, 0, "Facebook", "Green Valley Nursery");
        addField(socialGrid, 0, 1, "WhatsApp", "+91 9876543210");
        addField(socialGrid, 1, 1, "YouTube", "Green Valley Nursery");

        social.getChildren().add(socialGrid);

        // ACCOUNT SETTINGS
        VBox settingsSection = section("⚙ Account Settings");
        VBox settings = new VBox(12);

        settings.getChildren().addAll(
                settingRow("🔐", "Change Password"),
                settingRow("📧", "Update Email Address"),
                settingRow("📱", "Update Mobile Number"),
                settingRow("🔔", "Notification Preferences")
        );

        settingsSection.getChildren().add(settings);

        Label footer = new Label(
                "© 2026 AgroPlus | Growing Together, Greener Tomorrow 🌱"
        );
        footer.setMaxWidth(Double.MAX_VALUE);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(20));
        footer.setStyle(
                "-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";"
                + "-fx-font-weight: bold;"
        );

        page.getChildren().addAll(
                header, banner, stats,
                nursery, location, business,
                documentsSection,
                social, settingsSection, footer
        );

        ScrollPane scroll = new ScrollPane(page);

                scroll.setFitToWidth(true);
                scroll.setPannable(true);

                // Hide both scrollbars but keep scrolling enabled
                scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

                scroll.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
                        + "-fx-border-color: transparent;"
                );

                scroll.setBackground(Background.EMPTY);
                page.setBackground(Background.EMPTY);
        scroll.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: transparent;"
                + "-fx-border-color: transparent;"
        );

        // Keep the feature page background transparent so the dashboard
        // background/theme remains visible behind it.
        scroll.setBackground(Background.EMPTY);
        page.setBackground(Background.EMPTY);

        root.setCenter(scroll);
    }

    private VBox stat(String icon, String title, String value) {

        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setPrefWidth(200);

        KrushiNextTheme.applyCard(card);

        Label i = new Label(icon);
        i.setStyle("-fx-font-size: 25px;");

        Label v = new Label(value);
        v.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        v.setStyle("-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + ";");

        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #66776A;");

        card.getChildren().addAll(i, v, t);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private VBox section(String title) {

        VBox box = new VBox(18);
        box.setPadding(new Insets(22));
        KrushiNextTheme.applyCard(box);

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        heading.setStyle("-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";");

        box.getChildren().add(heading);
        return box;
    }

    private GridPane createGrid() {

        GridPane grid = new GridPane();
        grid.setHgap(35);
        grid.setVgap(22);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);

        grid.getColumnConstraints().addAll(c1, c2);
        return grid;
    }

    private void addField(
            GridPane grid, int col, int row,
            String title, String value) {

        VBox field = new VBox(6);

        Label name = new Label(title);
        name.setStyle(
                "-fx-text-fill: #718174;"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
        );

        Label data = new Label(value);
        data.setWrapText(true);
        data.setStyle(
                "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";"
                + "-fx-font-size: 14px;"
        );

        field.getChildren().addAll(name, data);
        grid.add(field, col, row);
    }

    private HBox documentCard(String icon, String title) {

        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(13));
        KrushiNextTheme.applyInnerCard(row);

        Label i = new Label(icon);
        i.setStyle("-fx-font-size: 23px;");

        Label name = new Label(title);
        name.setStyle("-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button view = new Button("View");
        KrushiNextTheme.applyPrimaryButton(view);

        view.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Document");
            alert.setHeaderText(title);
            alert.setContentText("No document uploaded yet.");
            alert.showAndWait();
        });

        row.getChildren().addAll(i, name, spacer, view);
        return row;
    }

    private HBox settingRow(String icon, String title) {

        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(13));
        KrushiNextTheme.applyInnerCard(row);

        Label i = new Label(icon);
        Label name = new Label(title);
        name.setStyle("-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button manage = new Button("Manage →");
        manage.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-text-fill: " + KrushiNextTheme.PRIMARY_GREEN + ";"
                + "-fx-font-weight: bold;"
        );

        manage.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Account Settings");
            alert.setHeaderText(title);
            alert.setContentText(
                    "Connect this option to your account settings.");
            alert.showAndWait();
        });

        row.getChildren().addAll(i, name, spacer, manage);
        return row;
    }

    private void showEditDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Nursery Profile");
        dialog.setHeaderText("Update Your Nursery Information");

        ButtonType save = new ButtonType(
                "Save Changes", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL
        );

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField nursery = new TextField("Green Valley Nursery");
        TextField owner = new TextField("Nursery Owner");
        TextField contact = new TextField("+91 9876543210");
        TextField email = new TextField("nursery@gmail.com");
        TextField address = new TextField("Your Nursery Address");
        TextField city = new TextField("Your City");

        grid.add(new Label("Nursery Name:"), 0, 0);
        grid.add(nursery, 1, 0);

        grid.add(new Label("Owner Name:"), 0, 1);
        grid.add(owner, 1, 1);

        grid.add(new Label("Contact:"), 0, 2);
        grid.add(contact, 1, 2);

        grid.add(new Label("Email:"), 0, 3);
        grid.add(email, 1, 3);

        grid.add(new Label("Address:"), 0, 4);
        grid.add(address, 1, 4);

        grid.add(new Label("City:"), 0, 5);
        grid.add(city, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // Style dialog controls with the same application palette.
        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + KrushiNextTheme.BACKGROUND + ";"
        );
        styleDialogControls(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result == save) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText(
                        "Nursery profile saved successfully."
                );
                alert.showAndWait();
            }
        });
    }

    private void styleDialogControls(Node node) {
        if (node instanceof TextField) {
            TextField field = (TextField) node;
            field.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-border-color: " + KrushiNextTheme.PRIMARY_GREEN + ";"
                    + "-fx-border-radius: 7;"
                    + "-fx-background-radius: 7;"
                    + "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";"
                    + "-fx-padding: 9;"
            );
        } else if (node instanceof Label) {
            ((Label) node).setStyle(
                    "-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";"
            );
        }

        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                styleDialogControls(child);
            }
        }
    }
}
