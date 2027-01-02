package com.view;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ConcurrentHashMap;

public class MapView extends BorderPane {

    // OpenStreetMap tiles are requested concurrently while the user pans/zooms.
    // HTTP/1.1 avoids exhausting the server's HTTP/2 concurrent-stream limit.
    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private static final ExecutorService TILE_REQUEST_EXECUTOR =
            Executors.newFixedThreadPool(6, runnable -> {
                Thread thread = new Thread(runnable, "map-tile-loader");
                thread.setDaemon(true);
                return thread;
            });

    private final ConcurrentHashMap<String, Image> tileCache =
            new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CompletableFuture<Image>> tileRequests =
            new ConcurrentHashMap<>();

    private final Pane mapPane = new Pane();

    private StackPane mapContainer;

    private Label locationMarker;
    private Label coordinatesLabel;
    private final boolean showCoordinates;
    private TextField searchField;
    private Label searchStatus;

    // Selected Location
    private double latitude = 18.5204;
    private double longitude = 73.8567;

    // Map Center Location
    private double centerLatitude = 18.5204;
    private double centerLongitude = 73.8567;

    private int zoom = 13;

    private final int tileSize = 256;

    // Drag Variables
    private double mouseStartX;
    private double mouseStartY;

    private double mapStartX;
    private double mapStartY;

    private double dragDistance;

    private boolean isDragging = false;

    public MapView() {
        this(false);
    }

    public MapView(boolean showCoordinates) {
        this.showCoordinates = showCoordinates;
        createMap();
    }

    private void createMap() {

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(12));
        searchBar.setStyle("-fx-background-color: #F4FAF3;");
        searchField = new TextField();
        searchField.setPromptText("Search for a village, city, or address");
        searchField.setPrefHeight(42);
        HBox.setHgrow(searchField, javafx.scene.layout.Priority.ALWAYS);
        Button searchButton = new Button("Search Location");
        searchButton.setPrefHeight(42);
        searchButton.setStyle(
                "-fx-background-color: #08784F; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 0 18; -fx-cursor: hand;"
        );
        searchStatus = new Label();
        searchStatus.setStyle("-fx-text-fill: #245E3D; -fx-font-size: 12px;");
        searchButton.setOnAction(event -> searchLocation());
        searchField.setOnAction(event -> searchLocation());
        searchBar.getChildren().addAll(searchField, searchButton, searchStatus);
        setTop(searchBar);

        mapContainer = new StackPane();

        mapContainer.setStyle(
                "-fx-background-color: #E8F5E9;"
        );

        mapPane.setPrefSize(2560, 2048);
        mapPane.resize(2560, 2048);
        mapPane.setMinSize(0, 0);
        mapPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Parent StackPane च्या sizing मध्ये mapPane अडथळा आणणार नाही
        mapPane.setManaged(false);

        // Mouse events detect होतील
        mapPane.setPickOnBounds(true);
        mapPane.setMouseTransparent(true);

        mapContainer.setPickOnBounds(true);

        // रिकाम्या जागेवरसुद्धा Mouse Events detect होतील
        mapPane.setPickOnBounds(true);

        mapContainer.getChildren().add(mapPane);

        mapContainer.setPickOnBounds(true);

        // Mouse events mapContainer वर handle होतील
        mapPane.setMouseTransparent(true);

        // LOCATION MARKER

        locationMarker = new Label("📍");

        locationMarker.setStyle(
                "-fx-font-size: 31px;"
        );

        locationMarker.setMouseTransparent(true);

        // COORDINATES

        coordinatesLabel = new Label();

        coordinatesLabel.setStyle(
                "-fx-background-color: white;" +
                "-fx-padding: 8;" +
                "-fx-font-size: 13px;"
        );
        coordinatesLabel.setVisible(showCoordinates);
        coordinatesLabel.setManaged(showCoordinates);

        updateCoordinates();

        mapContainer.getChildren().addAll(
                locationMarker,
                coordinatesLabel
        );

        StackPane.setAlignment(
                locationMarker,
                Pos.CENTER
        );

        StackPane.setAlignment(
                coordinatesLabel,
                Pos.BOTTOM_CENTER
        );

        // MAP CLIP

        Rectangle clip = new Rectangle();

        mapContainer.setClip(clip);

        mapContainer.widthProperty().addListener(
                (obs, oldVal, newVal) -> {

                    clip.setWidth(newVal.doubleValue());
                    resizeMapPaneForViewport();
                    resetMapPosition();
                    mapPane.getChildren().clear();
                    loadMapTiles(mapContainer);
                }
        );

        mapContainer.heightProperty().addListener(
                (obs, oldVal, newVal) -> {

                    clip.setHeight(newVal.doubleValue());
                    resizeMapPaneForViewport();
                    resetMapPosition();
                    mapPane.getChildren().clear();
                    loadMapTiles(mapContainer);
                }
        );

        // ZOOM CONTROLS

        VBox zoomControls = new VBox(10);

        Button zoomIn = new Button("+");
        Button zoomOut = new Button("-");

        zoomIn.setPrefSize(45, 45);
        zoomOut.setPrefSize(45, 45);

        String buttonStyle =
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: white;" +
                "-fx-text-fill: #123D2B;" +
                "-fx-border-color: #246B45;" +
                "-fx-border-radius: 5;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;";

        zoomIn.setStyle(buttonStyle);
        zoomOut.setStyle(buttonStyle);

        zoomIn.setOnAction(e -> {
            System.out.println("ZOOM IN CLICKED");
            changeZoom(1);
        });

        zoomOut.setOnAction(e -> {
            System.out.println("ZOOM OUT CLICKED");
            changeZoom(-1);
        });

        zoomControls.getChildren().addAll(zoomIn, zoomOut);

        zoomControls.setAlignment(Pos.CENTER);
        zoomControls.setMaxSize(45, 100);
        zoomControls.setMouseTransparent(false);

        mapContainer.getChildren().add(zoomControls);

        StackPane.setAlignment(zoomControls, Pos.CENTER_RIGHT);
        StackPane.setMargin(zoomControls, new Insets(0, 20, 0, 0));

        setCenter(mapContainer);

        Platform.runLater(() -> {
            zoomControls.toFront();
            System.out.println("Zoom Controls Bounds: " +
                    zoomControls.getBoundsInParent());
        });

                // MAP DRAG AND CLICK EVENTS

        mapContainer.setOnMousePressed(event -> {

            mouseStartX = event.getSceneX();
            mouseStartY = event.getSceneY();

            mapStartX = mapPane.getTranslateX();
            mapStartY = mapPane.getTranslateY();

            dragDistance = 0;
            isDragging = false;
        });

        mapContainer.setOnMouseDragged(event -> {

            double dx = event.getSceneX() - mouseStartX;
            double dy = event.getSceneY() - mouseStartY;

            dragDistance = Math.sqrt(dx * dx + dy * dy);

            if (dragDistance > 5) {

                isDragging = true;

                mapPane.setTranslateX(mapStartX + dx);
                mapPane.setTranslateY(mapStartY + dy);

                System.out.println("MAP DRAGGING");

            }
        });

        mapContainer.setOnMouseReleased(event -> {

            if (isDragging) {

                updateMapCenterAfterDrag();

                mapPane.getChildren().clear();

                loadMapTiles(mapContainer);

                isDragging = false;
            }
        });

        mapContainer.setOnMouseClicked(event -> {

            if (dragDistance > 5) {
                return;
            }

            double[] world = getWorldPosition(
                    event.getSceneX(),
                    event.getSceneY()
            );

            setSelectedLocation(world[0], world[1]);

            javafx.geometry.Point2D point =
                    mapContainer.sceneToLocal(
                            event.getSceneX(),
                            event.getSceneY()
                    );

            locationMarker.setTranslateX(
                    point.getX() - mapContainer.getWidth() / 2
            );

            locationMarker.setTranslateY(
                    point.getY() - mapContainer.getHeight() / 2
            );
        });

        loadMapTiles(mapContainer);

        // ATTRIBUTION

        Label attribution = new Label(
                "© OpenStreetMap contributors"
        );

        attribution.setStyle(
                "-fx-background-color: white;" +
                "-fx-padding: 6 10 6 10;" +
                "-fx-font-size: 12px;"
        );

        BorderPane.setAlignment(
                attribution,
                Pos.BOTTOM_RIGHT
        );

        setBottom(attribution);
    }

    // RESET MAP POSITION

   private void resetMapPosition() {

    if (mapContainer.getWidth() <= 0 ||
            mapContainer.getHeight() <= 0) {
        return;
    }

    mapPane.setTranslateX(
            mapContainer.getWidth() / 2 - mapPane.getWidth() / 2
    );

    mapPane.setTranslateY(
            mapContainer.getHeight() / 2 - mapPane.getHeight() / 2
    );
}

    private void resizeMapPaneForViewport() {
        if (mapContainer == null) return;
        double width = Math.max(2560, mapContainer.getWidth() + tileSize * 4.0);
        double height = Math.max(2048, mapContainer.getHeight() + tileSize * 4.0);
        mapPane.setPrefSize(width, height);
        mapPane.resize(width, height);
    }

    private void searchLocation() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        if (query.isEmpty()) {
            searchStatus.setText("Enter a location to search");
            return;
        }
        searchStatus.setText("Searching…");
        String url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "KrushiNext/1.0")
                .header("Accept-Language", "en")
                .GET()
                .build();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) {
                        Platform.runLater(() -> searchStatus.setText("Location search failed"));
                        return;
                    }
                    JSONArray results = new JSONArray(response.body());
                    if (results.length() == 0) {
                        Platform.runLater(() -> searchStatus.setText("No matching location found"));
                        return;
                    }
                    JSONObject result = results.getJSONObject(0);
                    double lat = Double.parseDouble(result.getString("lat"));
                    double lon = Double.parseDouble(result.getString("lon"));
                    String displayName = result.optString("display_name", query);
                    Platform.runLater(() -> {
                        searchField.setText(displayName);
                        searchStatus.setText("");
                        centerOn(lat, lon);
                    });
                })
                .exceptionally(error -> {
                    Platform.runLater(() -> searchStatus.setText("Location search failed"));
                    return null;
                });
    }

    public void showLocation(String location) {
        if (location == null || location.isBlank()) return;
        searchField.setText(location.trim());
        searchLocation();
    }

    private void centerOn(double lat, double lon) {
        centerLatitude = lat;
        centerLongitude = lon;
        setSelectedLocation(lat, lon);
        resizeMapPaneForViewport();
        resetMapPosition();
        locationMarker.setTranslateX(0);
        locationMarker.setTranslateY(0);
        mapPane.getChildren().clear();
        loadMapTiles(mapContainer);
    }
    // WORLD COORDINATES

    private double longitudeToWorldX(double lon) {

        double totalSize = tileSize * Math.pow(2, zoom);

        return (lon + 180) / 360 * totalSize;
    }

    private double latitudeToWorldY(double lat) {

        double totalSize = tileSize * Math.pow(2, zoom);

        double latRad = Math.toRadians(lat);

        return (1 - Math.log(
                Math.tan(latRad) + 1 / Math.cos(latRad)
        ) / Math.PI) / 2 * totalSize;
    }

    // WORLD POSITION FROM SCREEN

    private double[] getWorldPosition(double sceneX, double sceneY) {

        javafx.geometry.Point2D local =
                mapPane.sceneToLocal(sceneX, sceneY);

        double worldX =
                longitudeToWorldX(centerLongitude)
                + local.getX() - mapPane.getWidth() / 2;

        double worldY =
                latitudeToWorldY(centerLatitude)
                + local.getY() - mapPane.getHeight() / 2;

        double totalSize = tileSize * Math.pow(2, zoom);

        double lon = worldX / totalSize * 360 - 180;

        double n = Math.PI -
                (2 * Math.PI * worldY / totalSize);

        double lat = Math.toDegrees(
                Math.atan(Math.sinh(n))
        );

        return new double[]{lat, lon};
    }

    // UPDATE SELECTED LOCATION

    private void setSelectedLocation(double lat, double lon) {

        latitude = lat;
        longitude = lon;

        updateCoordinates();
    }

    // UPDATE COORDINATES LABEL

    private void updateCoordinates() {

        coordinatesLabel.setText(
                String.format(
                        "Lat: %.6f | Lon: %.6f",
                        latitude,
                        longitude
                )
        );
    }

    // UPDATE MAP CENTER AFTER DRAG

    private void updateMapCenterAfterDrag() {

        double centerX = mapContainer.getWidth() / 2;
        double centerY = mapContainer.getHeight() / 2;

        javafx.geometry.Point2D local =
                mapPane.sceneToLocal(
                        mapContainer.localToScene(centerX, centerY)
                );

        double worldX =
                longitudeToWorldX(centerLongitude)
                + local.getX() - mapPane.getWidth() / 2;

        double worldY =
                latitudeToWorldY(centerLatitude)
                + local.getY() - mapPane.getHeight() / 2;

        double totalSize = tileSize * Math.pow(2, zoom);

        centerLongitude = worldX / totalSize * 360 - 180;

        double n = Math.PI -
                (2 * Math.PI * worldY / totalSize);

        centerLatitude = Math.toDegrees(
                Math.atan(Math.sinh(n))
        );

        // Drag केल्यानंतर center pin location select करणे

        setSelectedLocation(
                centerLatitude,
                centerLongitude
        );

        // Reset map position

        resetMapPosition();

        locationMarker.setTranslateX(0);
        locationMarker.setTranslateY(0);
    }

    // ZOOM FUNCTION

   private void changeZoom(int amount) {

    int newZoom = zoom + amount;

    if (newZoom < 3 || newZoom > 19) {
        return;
    }

    zoom = newZoom;

    mapPane.getChildren().clear();

    resetMapPosition();

    locationMarker.setTranslateX(0);
    locationMarker.setTranslateY(0);

    loadMapTiles(mapContainer);

    System.out.println("Current Zoom: " + zoom);
}
    // LOAD MAP TILES

    private void loadMapTiles(StackPane container) {

        int totalTiles = 1 << zoom;

        double worldX =
                longitudeToWorldX(centerLongitude) / tileSize;

        double worldY =
                latitudeToWorldY(centerLatitude) / tileSize;

        int centerX = (int) Math.floor(worldX);
        int centerY = (int) Math.floor(worldY);

        double offsetX =
                (worldX - centerX) * tileSize;

        double offsetY =
                (worldY - centerY) * tileSize;

        int xRadius = Math.max(2, (int) Math.ceil(container.getWidth() / tileSize / 2) + 1);
        int yRadius = Math.max(2, (int) Math.ceil(container.getHeight() / tileSize / 2) + 1);
        double mapCenterX = mapPane.getWidth() / 2;
        double mapCenterY = mapPane.getHeight() / 2;

        for (int x = -xRadius; x <= xRadius; x++) {

            for (int y = -yRadius; y <= yRadius; y++) {

                int tileX = centerX + x;
                int tileY = centerY + y;

                if (tileX < 0 || tileX >= totalTiles ||
                        tileY < 0 || tileY >= totalTiles) {
                    continue;
                }

                double posX =
                        mapCenterX + (x * tileSize) - offsetX;

                double posY =
                        mapCenterY + (y * tileSize) - offsetY;

                loadTile(
                        tileX,
                        tileY,
                        posX,
                        posY
                );
            }
        }
    }

    // LOAD INDIVIDUAL TILE

    private void loadTile(
            int x,
            int y,
            double posX,
            double posY
    ) {

        String key = zoom + "/" + x + "/" + y;

        ImageView imageView = new ImageView();

        imageView.setMouseTransparent(true);

        imageView.setFitWidth(tileSize);
        imageView.setFitHeight(tileSize);

        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);

        mapPane.getChildren().add(imageView);

        Image cached = tileCache.get(key);

        if (cached != null) {

            imageView.setImage(cached);
            return;
        }

        String url =
                "https://tile.openstreetmap.org/"
                + zoom + "/" + x + "/" + y + ".png";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("User-Agent", "KrushiNext/1.0")
                .GET()
                .build();

        CompletableFuture<Image> tileRequest = tileRequests.computeIfAbsent(
                key,
                ignored -> CompletableFuture.supplyAsync(() -> {
                    try {
                        HttpResponse<byte[]> response = client.send(
                                request,
                                HttpResponse.BodyHandlers.ofByteArray());
                        if (response.statusCode() != 200) return null;
                        Image image = new Image(
                                new java.io.ByteArrayInputStream(response.body()));
                        tileCache.put(key, image);
                        return image;
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        return null;
                    } catch (Exception exception) {
                        return null;
                    }
                }, TILE_REQUEST_EXECUTOR)
        );

        tileRequest.whenComplete((image, error) ->
                tileRequests.remove(key, tileRequest));
        tileRequest.thenAccept(image -> {
            if (image != null) {
                Platform.runLater(() -> {
                    if (imageView.getParent() != null) {
                        imageView.setImage(image);
                    }
                });
            }
        });
    }

    // GET SELECTED LATITUDE

    public double getLatitude() {
        return latitude;
    }

    // GET SELECTED LONGITUDE

    public double getLongitude() {
        return longitude;
    }
}
