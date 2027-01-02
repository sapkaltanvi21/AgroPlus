package com.view;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.controller.NurseryProfileController;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.ListenerRegistration;
// import com.google.firebase.messaging.AndroidConfig.Priority;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONObject;

public class MyNurseryProfile {

    private static final Set<String> EDITABLE_FIELDS = Set.of("nurseryName", "name", "mobile", "address", "city", "district", "state", "pincode");
    private final BorderPane root;
    private final Node dashboardContent;
    private final String nurseryUid;
    private final NurseryProfileController controller;
    private ListenerRegistration profileListener;
    private long profileGeneration;
    private Map<String, Object> currentData = Map.of();
    private Label locationFeedback;

    public MyNurseryProfile(BorderPane root, Node dashboardContent, String nurseryUid) {
        this.root = root;
        this.dashboardContent = dashboardContent;
        this.nurseryUid = nurseryUid;
        this.controller = nurseryUid == null || nurseryUid.isBlank()
                ? null : new NurseryProfileController(nurseryUid);
    }

    // public void showMyNurseryProfile() {
    //     if (controller == null) {
    //         showMessage("Nursery profile unavailable",
    //                 "No logged-in nursery UID was provided to the dashboard.");
    //         return;
    //     }
    //     if (profileListener == null) {
    //         long currentGeneration = ++profileGeneration;
    //         renderLoading();
    //         profileListener = controller.listen((snapshot, error) -> Platform.runLater(() -> {
    //             if (currentGeneration != profileGeneration) return;
    //             if (error != null) {
    //                 renderError(error.getMessage());
    //             } else if (snapshot == null || !snapshot.exists()) {
    //                 currentData = Map.of();
    //                 renderError("Registration details were not found for this nursery account.");
    //             } else {
    //                 currentData = new LinkedHashMap<>(snapshot.getData());
    //                 renderProfile();
    //             }
    //         }));
    //     } else if (!currentData.isEmpty()) {
    //         renderProfile();
    //     }
    // }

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
        root.setCenter(scrollPage(page));
    }

    private VBox pageShell() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(24));
        page.setFillWidth(true);
        page.setStyle(KrushiNextTheme.SCROLL_CONTENT_STYLE);
        page.setBackground(Background.EMPTY);
        return page;
    }

    private void renderError(String message) {
        VBox page = pageShell();
        page.getChildren().add(section("My Nursery Profile",
                new Label(message == null || message.isBlank()
                        ? "Could not load nursery registration details." : message)));
        root.setCenter(scrollPage(page));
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
        Set<String> locationKeys = Set.of("address", "city", "district", "state", "pincode", "pinCode", "latitude", "longitude");
        for (Map.Entry<String, Object> field : currentData.entrySet()) {
            String key = field.getKey();
            if (isPasswordField(key) || key.equals("uid") || locationKeys.contains(key)) continue;
            addField(details, index % 2, index / 2, displayName(key), displayValue(field.getValue()));
            index++;
        }
        if (index == 0) {
            details.add(new Label("No registration fields are available."), 0, 0);
        }
        GridPane location = createGrid();
        Map<String, TextField> locationInputs = new LinkedHashMap<>();
        addLocationInput(location, locationInputs, "State", "state", 0, 0);
        addLocationInput(location, locationInputs, "District", "district", 1, 0);
        addLocationInput(location, locationInputs, "City / Village", "city", 0, 1);
        addLocationInput(location, locationInputs, "PIN Code", "pincode", 1, 1);
        locationInputs.put("latitude", new TextField(value("latitude", "")));
        locationInputs.put("longitude", new TextField(value("longitude", "")));
        TextField address = locationInput("address");
        locationInputs.put("address", address);
        Button selectOnMap = new Button("Select on Map");
        KrushiNextTheme.applyPrimaryButton(selectOnMap);
        selectOnMap.setOnAction(event -> selectNurseryLocation(locationInputs));
        HBox addressRow = new HBox(10, address, selectOnMap);
        addressRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(address, Priority.ALWAYS);
        VBox fullAddress = new VBox(6, new Label("Full Address"), addressRow);
        location.add(fullAddress, 0, 2, 2, 1);
        Button confirmLocation = new Button("Save Location");
        KrushiNextTheme.applyPrimaryButton(confirmLocation);
        confirmLocation.setOnAction(event -> saveLocation(locationInputs));
        location.add(confirmLocation, 1, 3);
        locationFeedback = new Label();
        locationFeedback.setWrapText(true);
        locationFeedback.setStyle("-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + "; -fx-font-size: 13px;");
        location.add(locationFeedback, 1, 4);
        styleDialogControls(location);
        page.getChildren().addAll(header, banner,
                section("Nursery Registration Information", details),
                section("Location & Address", location));
        root.setCenter(scrollPage(page));
    }

    private void addLocationInput(GridPane grid, Map<String, TextField> inputs,
            String label, String key, int column, int row) {
        TextField input = locationInput(key);
        inputs.put(key, input);
        VBox field = new VBox(6, new Label(label), input);
        grid.add(field, column, row);
    }

    private TextField locationInput(String key) {
        TextField input = new TextField(value(key, ""));
        input.setPromptText("Enter " + displayName(key).toLowerCase(Locale.ROOT));
        input.setPrefColumnCount(22);
        return input;
    }

    private void saveLocation(Map<String, TextField> inputs) {
        Map<String, Object> updates = new LinkedHashMap<>();
        inputs.forEach((key, input) -> {
            String edited = input.getText().trim();
            if (!edited.isEmpty() && !edited.equals(displayValue(currentData.get(key)))) {
                updates.put(key, edited);
            }
        });
        if (updates.isEmpty()) {
            if (locationFeedback != null) locationFeedback.setText("No location changes to save.");
            return;
        }
        controller.update(updates, error -> Platform.runLater(() -> {
            if (locationFeedback != null) {
                locationFeedback.setText(error == null
                        ? "Location saved."
                        : "Could not save location: " + error.getMessage());
            }
        }));
    }

    private Node scrollPage(VBox page) {
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        KrushiNextTheme.applyScrollPane(scroll);
        return scroll;
    }



    private Node createProfileImage() {
        Label mark = new Label("🌱");
        mark.setStyle("-fx-font-size: 34px; -fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";");
        StackPane avatar = new StackPane(new Circle(36, Color.WHITE), mark);
        avatar.setMinSize(76, 76);
        avatar.setPrefSize(76, 76);
        return avatar;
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
// public class MyNurseryProfile {

//     private final BorderPane root;
//     private final Node dashboardContent;

//     public MyNurseryProfile(BorderPane root, Node dashboardContent) {
//         this.root = root;
//         this.dashboardContent = dashboardContent;
//     }

    public void showMyNurseryProfile() {
        if (controller == null) {
            renderError("No logged-in nursery account was provided.");
            return;
        }
        if (profileListener != null) profileListener.remove();
        long generation = ++profileGeneration;
        renderLoading();
        profileListener = controller.listen((snapshot, error) -> Platform.runLater(() -> {
            if (generation != profileGeneration) return;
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
    }

    private VBox section(String title) {

        VBox box = new VBox(18);
        box.setPadding(new Insets(22));
        KrushiNextTheme.applyCard(box);

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + KrushiNextTheme.DARK_GREEN + ";");

        box.getChildren().add(heading);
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
        inputs.put("latitude", new TextField(value("latitude", "")));
        inputs.put("longitude", new TextField(value("longitude", "")));
        int row = 0;
        for (String key : EDITABLE_FIELDS) {
            Label label = new Label(displayName(key) + ":");
            TextField input = new TextField(displayValue(currentData.get(key)));
            input.setPrefColumnCount(28);
            grid.add(label, 0, row);
            if (key.equals("address")) {
                Button selectOnMap = new Button("Select on Map");
                KrushiNextTheme.applyPrimaryButton(selectOnMap);
                selectOnMap.setOnAction(event -> selectNurseryLocation(inputs));
                HBox addressRow = new HBox(10, input, selectOnMap);
                addressRow.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(input, Priority.ALWAYS);
                grid.add(addressRow, 1, row++);
            } else {
                grid.add(input, 1, row++);
            }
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

    private void selectNurseryLocation(Map<String, TextField> inputs) {
        Dialog<ButtonType> mapDialog = new Dialog<>();
        mapDialog.setTitle("Select Nursery Location");
        mapDialog.setHeaderText("Choose the nursery location on the map");
        ButtonType confirm = new ButtonType("Confirm Location", ButtonBar.ButtonData.OK_DONE);
        mapDialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);
        MapView map = new MapView(false);
        map.setPrefSize(1000, 680);
        map.setMinSize(0, 0);
        mapDialog.getDialogPane().setContent(map);
        mapDialog.getDialogPane().setPrefSize(1020, 740);
        mapDialog.setResizable(true);
        mapDialog.showAndWait().ifPresent(result -> {
            if (result != confirm) return;
            double latitude = map.getLatitude();
            double longitude = map.getLongitude();
            inputs.get("latitude").setText(Double.toString(latitude));
            inputs.get("longitude").setText(Double.toString(longitude));
            TextField address = inputs.get("address");
            address.clear();
            reverseGeocode(latitude, longitude, inputs);
        });
    }

    private void reverseGeocode(double latitude, double longitude, Map<String, TextField> inputs) {
        String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="
                + latitude + "&lon=" + longitude + "&accept-language=en";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("User-Agent", "KrushiNext/1.0")
                .GET().build();
        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) return;
                    JSONObject result = new JSONObject(response.body());
                    JSONObject place = result.optJSONObject("address");
                    if (place == null) return;
                    Platform.runLater(() -> {
                        inputs.get("address").setText(result.optString("display_name", ""));
                        inputs.get("city").setText(firstPlace(place, "city", "town", "village", "suburb"));
                        inputs.get("district").setText(firstPlace(place, "state_district", "county", "district"));
                        inputs.get("state").setText(place.optString("state", ""));
                        inputs.get("pincode").setText(place.optString("postcode", ""));
                    });
                }).exceptionally(error -> null);
    }

    private static String firstPlace(JSONObject place, String... keys) {
        for (String key : keys) {
            String value = place.optString(key, "").trim();
            if (!value.isBlank()) return value;
        }
        return "";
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

        GridPane grid = new GridPane();
        grid.setHgap(35);
        grid.setVgap(22);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);

        grid.getColumnConstraints().addAll(c1, c2);
    }

    // private void addField(
    //         GridPane grid, int col, int row,
    //         String title, String value) {

    //     VBox field = new VBox(6);

    //     Label name = new Label(title);
    //     name.setStyle(
    //             "-fx-text-fill: #718174;"
    //             + "-fx-font-size: 13px;"
    //             + "-fx-font-weight: bold;"
    //     );

    //     Label data = new Label(value);
    //     data.setWrapText(true);
    //     data.setStyle(
    //             "-fx-text-fill: " + KrushiNextTheme.TEXT_DARK + ";"
    //             + "-fx-font-size: 15px;"
    //     );

    //     field.getChildren().addAll(name, data);
    //     grid.add(field, col, row);
    // }

    // private void showEditDialog() {

    //     Dialog<ButtonType> dialog = new Dialog<>();

    //     dialog.setTitle("Edit Nursery Profile");
    //     dialog.setHeaderText("Update Your Nursery Information");

    //     ButtonType save = new ButtonType(
    //             "Save Changes", ButtonBar.ButtonData.OK_DONE);

    //     dialog.getDialogPane().getButtonTypes().addAll(
    //             save, ButtonType.CANCEL
    //     );

    //     GridPane grid = new GridPane();
    //     grid.setHgap(15);
    //     grid.setVgap(15);
    //     grid.setPadding(new Insets(20));

    //     TextField nursery = new TextField("Green Valley Nursery");
    //     TextField owner = new TextField("Nursery Owner");
    //     TextField contact = new TextField("+91 9876543210");
    //     TextField email = new TextField("nursery@gmail.com");
    //     TextField address = new TextField("Your Nursery Address");
    //     TextField city = new TextField("Your City");

    //     grid.add(new Label("Nursery Name:"), 0, 0);
    //     grid.add(nursery, 1, 0);

    //     grid.add(new Label("Owner Name:"), 0, 1);
    //     grid.add(owner, 1, 1);

    //     grid.add(new Label("Contact:"), 0, 2);
    //     grid.add(contact, 1, 2);

    //     grid.add(new Label("Email:"), 0, 3);
    //     grid.add(email, 1, 3);

    //     grid.add(new Label("Address:"), 0, 4);
    //     grid.add(address, 1, 4);

    //     grid.add(new Label("City:"), 0, 5);
    //     grid.add(city, 1, 5);

    //     dialog.getDialogPane().setContent(grid);

    //     // Style dialog controls with the same application palette.
    //     dialog.getDialogPane().setStyle(
    //             "-fx-background-color: " + KrushiNextTheme.BACKGROUND + ";"
    //     );
    //     styleDialogControls(grid);

    //     dialog.showAndWait().ifPresent(result -> {
    //         if (result == save) {
    //             Alert alert = new Alert(Alert.AlertType.INFORMATION);
    //             alert.setTitle("Success");
    //             alert.setHeaderText(null);
    //             alert.setContentText(
    //                     "Nursery profile saved successfully."
    //             );
    //             alert.showAndWait();
    //         }
    //     });
    // }

    private void styleDialogControls(Node node) {
        if (node instanceof TextField) {
            TextField field = (TextField) node;
            field.setStyle(
                    "-fx-background-color: #E2E5E3;"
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
