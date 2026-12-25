package com.view;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.util.concurrent.ConcurrentHashMap;

public class MapView extends BorderPane {

    private final HttpClient client = HttpClient.newHttpClient();

    private final ConcurrentHashMap<String, Image> tileCache =
            new ConcurrentHashMap<>();

    private final Pane mapPane = new Pane();

    private StackPane mapContainer;

    private Label locationMarker;
    private Label coordinatesLabel;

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
        createMap();
    }

    private void createMap() {

        mapContainer = new StackPane();

        mapContainer.setStyle(
                "-fx-background-color: #E8F5E9;"
        );

        mapPane.setPrefSize(1280, 1280);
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
                "-fx-font-size: 30px;"
        );

        locationMarker.setMouseTransparent(true);

        // COORDINATES

        coordinatesLabel = new Label();

        coordinatesLabel.setStyle(
                "-fx-background-color: white;" +
                "-fx-padding: 8;" +
                "-fx-font-size: 12px;"
        );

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

                    resetMapPosition();
                }
        );

        mapContainer.heightProperty().addListener(
                (obs, oldVal, newVal) -> {

                    clip.setHeight(newVal.doubleValue());

                    resetMapPosition();
                }
        );

        // ZOOM CONTROLS

        VBox zoomControls = new VBox(10);

        Button zoomIn = new Button("+");
        Button zoomOut = new Button("-");

        zoomIn.setPrefSize(45, 45);
        zoomOut.setPrefSize(45, 45);

        String buttonStyle =
                "-fx-font-size: 24px;" +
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
                "-fx-font-size: 11px;"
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
            mapContainer.getWidth() / 2 - 640
    );

    mapPane.setTranslateY(
            mapContainer.getHeight() / 2 - 640
    );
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
                + local.getX() - 640;

        double worldY =
                latitudeToWorldY(centerLatitude)
                + local.getY() - 640;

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
                + local.getX() - 640;

        double worldY =
                latitudeToWorldY(centerLatitude)
                + local.getY() - 640;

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

        for (int x = -2; x <= 2; x++) {

            for (int y = -2; y <= 2; y++) {

                int tileX = centerX + x;
                int tileY = centerY + y;

                if (tileX < 0 || tileX >= totalTiles ||
                        tileY < 0 || tileY >= totalTiles) {
                    continue;
                }

                double posX =
                        640 + (x * tileSize) - offsetX;

                double posY =
                        640 + (y * tileSize) - offsetY;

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
                .header("User-Agent", "KrushiNext/1.0")
                .GET()
                .build();

        client.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofByteArray()
        ).thenAccept(response -> {

            if (response.statusCode() == 200) {

                Image image = new Image(
                        new java.io.ByteArrayInputStream(
                                response.body()
                        )
                );

                tileCache.put(key, image);

                Platform.runLater(() ->
                        imageView.setImage(image)
                );
            }

        }).exceptionally(error -> {

            error.printStackTrace();

            return null;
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
