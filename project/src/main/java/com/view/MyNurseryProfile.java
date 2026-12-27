package com.view;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.controller.NurseryProfileController;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.ListenerRegistration;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class MyNurseryProfile {
    private static final Set<String> EDITABLE_FIELDS = Set.of(
            "nurseryName", "name", "mobile", "address", "city", "state", "profileImage");

    private final BorderPane root;
    private final Node dashboardContent;
    private final String nurseryUid;
    private final NurseryProfileController controller;
    private ListenerRegistration profileListener;
    private long profileGeneration;
    private Map<String, Object> currentData = Map.of();

    public MyNurseryProfile(BorderPane root, Node dashboardContent, String nurseryUid) {
        this.root = root;
        this.dashboardContent = dashboardContent;
        this.nurseryUid = nurseryUid;
        this.controller = nurseryUid == null || nurseryUid.isBlank()
                ? null : new NurseryProfileController(nurseryUid);
    }

    public void showMyNurseryProfile() {
        if (controller == null) {
            showMessage("Nursery profile unavailable",
                    "No logged-in nursery UID was provided to the dashboard.");
            return;
        }
        if (profileListener == null) {
            long currentGeneration = ++profileGeneration;
            renderLoading();
            profileListener = controller.listen((snapshot, error) -> Platform.runLater(() -> {
                if (currentGeneration != profileGeneration) return;
                if (error != null) {
                    renderError(error.getMessage());
                } else if (snapshot == null || !snapshot.exists()) {
                    currentData = Map.of();
                    renderError("Registration details were not found for this nursery account.");
                } else {
                    currentData = new LinkedHashMap<>(snapshot.getData());
                    renderProfile();
                }
            }));
        } else if (!currentData.isEmpty()) {
            renderProfile();
        }
    }

    public void close() {
        stopListening();
        if (controller != null) controller.close();
    }

    public void stopListening() {
        profileGeneration++;
        if (profileListener != null) {
            profileListener.remove();
            profileListener = null;
        }
    }

    private void renderLoading() {
        VBox page = pageShell();
        page.getChildren().add(section("My Nursery Profile", new Label("Loading registration details...")));
        root.setCenter(page);
    }

    private void renderError(String message) {
        VBox page = pageShell();
        page.getChildren().add(section("My Nursery Profile",
                new Label(message == null || message.isBlank()
                        ? "Could not load nursery registration details." : message)));
        root.setCenter(page);
    }

    private void renderProfile() {
        VBox page = pageShell();
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titles = new VBox(5);
        Label heading = new Label("My Nursery Profile");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: "
                + KrushiNextTheme.DARK_GREEN + ";");
        Label subtitle = new Label("Registration details for the signed-in nursery account");
        subtitle.setStyle("-fx-text-fill: #66776A;");
        titles.getChildren().addAll(heading, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button edit = new Button("Edit Profile");
        KrushiNextTheme.applyPrimaryButton(edit);
        edit.setOnAction(event -> showEditDialog());
        Button back = new Button("Back to Dashboard");
        KrushiNextTheme.applyPrimaryButton(back);
        back.setOnAction(event -> root.setCenter(dashboardContent));
        header.getChildren().addAll(titles, spacer, edit, back);

        HBox banner = new HBox(22);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(24));
        banner.setStyle("-fx-background-color: " + KrushiNextTheme.DARK_GREEN
                + "; -fx-background-radius: 15;");
        Node avatar = createProfileImage();
        VBox identity = new VBox(8);
        Label nursery = new Label(value("nurseryName", "Nursery"));
        nursery.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label owner = new Label("Owner: " + value("name", "Not provided"));
        owner.setStyle("-fx-text-fill: white;");
        Label uid = new Label("Nursery UID: " + nurseryUid);
        uid.setStyle("-fx-text-fill: #E8F8D9;");
        identity.getChildren().addAll(nursery, owner, uid);
        banner.getChildren().addAll(avatar, identity);

        GridPane details = createGrid();
        int index = 0;
        for (Map.Entry<String, Object> field : currentData.entrySet()) {
            String key = field.getKey();
            if (isPasswordField(key) || key.equals("uid")) continue;
            addField(details, index % 2, index / 2, displayName(key), displayValue(field.getValue()));
            index++;
        }
        if (index == 0) {
            details.add(new Label("No registration fields are available."), 0, 0);
        }
        page.getChildren().addAll(header, banner,
                section("Nursery Registration Information", details));
        root.setCenter(page);
    }

    private Node createProfileImage() {
        Object imageValue = currentData.get("profileImage");
        if (imageValue instanceof String url && !url.isBlank()) {
            try {
                Image image = new Image(url, 90, 90, true, true, true);
                ImageView view = new ImageView(image);
                view.setFitWidth(90);
                view.setFitHeight(90);
                view.setPreserveRatio(true);
                return view;
            } catch (RuntimeException ignored) {
                // Keep the neutral avatar if a stored image URL cannot be loaded.
            }
        }
        Circle circle = new Circle(45, Color.WHITE);
        Label initials = new Label("N");
        initials.setStyle("-fx-font-size: 30px; -fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";");
        return new StackPane(circle, initials);
    }

    private VBox pageShell() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(25));
        page.setStyle("-fx-background-color: transparent;");
        return page;
    }

    private VBox section(String title, Node content) {
        VBox box = new VBox(18);
        box.setPadding(new Insets(22));
        KrushiNextTheme.applyCard(box);
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: "
                + KrushiNextTheme.DARK_GREEN + ";");
        box.getChildren().addAll(heading, content);
        return box;
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(35);
        grid.setVgap(20);
        ColumnConstraints first = new ColumnConstraints();
        first.setPercentWidth(50);
        ColumnConstraints second = new ColumnConstraints();
        second.setPercentWidth(50);
        grid.getColumnConstraints().addAll(first, second);
        return grid;
    }

    private void addField(GridPane grid, int column, int row, String title, String value) {
        VBox field = new VBox(6);
        Label name = new Label(title);
        name.setStyle("-fx-text-fill: #718174; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label data = new Label(value);
        data.setWrapText(true);
        data.setStyle("-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + "; -fx-font-size: 14px;");
        field.getChildren().addAll(name, data);
        grid.add(field, column, row);
    }

    private void showEditDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Nursery Profile");
        dialog.setHeaderText("Edit existing registration information");
        ButtonType save = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(18));
        Map<String, TextField> inputs = new LinkedHashMap<>();
        int row = 0;
        for (String key : EDITABLE_FIELDS) {
            if (!currentData.containsKey(key)) continue;
            Label label = new Label(displayName(key) + ":");
            TextField input = new TextField(displayValue(currentData.get(key)));
            input.setPrefColumnCount(28);
            grid.add(label, 0, row);
            grid.add(input, 1, row++);
            inputs.put(key, input);
        }
        if (inputs.isEmpty()) {
            showMessage("Nothing to edit", "No supported editable fields exist in this Firestore document.");
            return;
        }
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setStyle("-fx-background-color: " + KrushiNextTheme.BACKGROUND + ";");
        dialog.showAndWait().ifPresent(result -> {
            if (result != save) return;
            Map<String, Object> updates = new LinkedHashMap<>();
            inputs.forEach((key, input) -> {
                String edited = input.getText().trim();
                if (!edited.isEmpty() && !edited.equals(displayValue(currentData.get(key)))) {
                    updates.put(key, edited);
                }
            });
            if (updates.isEmpty()) return;
            controller.update(updates, error -> Platform.runLater(() -> {
                if (error == null) {
                    showMessage("Profile updated", "Changes saved to the existing nursery account.");
                } else {
                    showMessage("Profile update failed", error.getMessage());
                }
            }));
        });
    }

    private String value(String key, String fallback) {
        Object value = currentData.get(key);
        String text = value == null ? "" : displayValue(value);
        return text.isBlank() ? fallback : text;
    }

    private static boolean isPasswordField(String key) {
        return key.toLowerCase(Locale.ROOT).contains("password");
    }

    private static String displayValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static String displayName(String key) {
        String spaced = key.replaceAll("([a-z0-9])([A-Z])", "$1 $2")
                .replace('_', ' ').trim();
        if (spaced.isEmpty()) return key;
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private static void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null || message.isBlank() ? title : message);
        alert.show();
    }
}
