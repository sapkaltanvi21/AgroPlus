package com.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class GrowthController {

    private static final String PROJECT_ID = "krushinext-15d2c";
    private static final String BASE_URL =
            "https://firestore.googleapis.com/v1/projects/"
            + PROJECT_ID
            + "/databases/(default)/documents";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    private final String idToken;
    private final String localId;
    private String errorMessage;

    public GrowthController(String idToken, String localId) {
        this.idToken = idToken;
        this.localId = localId;
    }

    public static class CropGrowth {
        private final String documentId;
        private final String cropName;
        private final String stage;
        private final double progress;
        private final String health;
        private final String updatedAt;

        public CropGrowth(
                String documentId,
                String cropName,
                String stage,
                double progress,
                String health,
                String updatedAt) {
            this.documentId = documentId;
            this.cropName = cropName;
            this.stage = stage;
            this.progress = progress;
            this.health = health;
            this.updatedAt = updatedAt;
        }

        public String getDocumentId() {
            return documentId;
        }

        public String getCropName() {
            return cropName;
        }

        public String getStage() {
            return stage;
        }

        public double getProgress() {
            return progress;
        }

        public String getHealth() {
            return health;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }
    }

    public boolean saveCrop(
            String cropName,
            String stage,
            double progress,
            String health) {

        JSONObject fields = new JSONObject();
        fields.put("cropName", stringField(cropName));
        fields.put("stage", stringField(stage));
        fields.put("progress", doubleField(progress));
        fields.put("health", stringField(health));
        fields.put("updatedAt", stringField(Instant.now().toString()));

        return createDocument("crops", fields);
    }

    public boolean updateCrop(
            String documentId,
            String cropName,
            String stage,
            double progress,
            String health) {

        JSONObject fields = new JSONObject();
        fields.put("cropName", stringField(cropName));
        fields.put("stage", stringField(stage));
        fields.put("progress", doubleField(progress));
        fields.put("health", stringField(health));
        fields.put("updatedAt", stringField(Instant.now().toString()));

        try {
            String url = cropDocumentUrl(documentId);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + idToken)
                    .method(
                            "PATCH",
                            HttpRequest.BodyPublishers.ofString(
                                    new JSONObject().put("fields", fields).toString()))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                errorMessage = null;
                return true;
            }

            setError(response.body());
            return false;
        } catch (Exception exception) {
            errorMessage = "Unable to update crop: " + exception.getMessage();
            return false;
        }
    }

    public boolean saveObservation(
            String cropId,
            String cropName,
            String observation) {

        JSONObject fields = new JSONObject();
        fields.put("cropId", stringField(cropId));
        fields.put("cropName", stringField(cropName));
        fields.put("observation", stringField(observation));
        fields.put("recordedAt", stringField(Instant.now().toString()));

        return createDocument("observations", fields);
    }

    public List<CropGrowth> loadCrops() {
        List<CropGrowth> crops = new ArrayList<>();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(cropsCollectionUrl()))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + idToken)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                setError(response.body());
                return crops;
            }

            JSONObject result = new JSONObject(response.body());
            JSONArray documents = result.optJSONArray("documents");
            if (documents == null) {
                return crops;
            }

            for (int i = 0; i < documents.length(); i++) {
                JSONObject document = documents.getJSONObject(i);
                JSONObject fields = document.optJSONObject("fields");
                if (fields == null) {
                    continue;
                }

                String name = getString(fields, "cropName");
                if (name.isBlank()) {
                    continue;
                }

                String documentId = document
                        .optString("name", "")
                        .replaceFirst(".*/", "");

                crops.add(new CropGrowth(
                        documentId,
                        name,
                        getString(fields, "stage"),
                        getDouble(fields, "progress"),
                        getString(fields, "health"),
                        getString(fields, "updatedAt")));
            }

            errorMessage = null;
        } catch (Exception exception) {
            errorMessage = "Unable to load crops: " + exception.getMessage();
        }

        return crops;
    }

    private boolean createDocument(String collection, JSONObject fields) {
        try {
            String url = BASE_URL + "/users/" + localId + "/" + collection;
            JSONObject document = new JSONObject().put("fields", fields);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + idToken)
                    .POST(HttpRequest.BodyPublishers.ofString(document.toString()))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                errorMessage = null;
                return true;
            }

            setError(response.body());
            return false;
        } catch (Exception exception) {
            errorMessage = "Unable to save record: " + exception.getMessage();
            return false;
        }
    }

    private String cropsCollectionUrl() {
        return BASE_URL + "/users/" + localId + "/crops";
    }

    private String cropDocumentUrl(String documentId) {
        return cropsCollectionUrl() + "/" + documentId;
    }

    private JSONObject stringField(String value) {
        return new JSONObject().put("stringValue", value == null ? "" : value);
    }

    private JSONObject doubleField(double value) {
        return new JSONObject().put("doubleValue", value);
    }

    private String getString(JSONObject fields, String key) {
        return fields.optJSONObject(key) == null
                ? ""
                : fields.optJSONObject(key).optString("stringValue", "");
    }

    private double getDouble(JSONObject fields, String key) {
        if (fields.optJSONObject(key) == null) {
            return 0.0;
        }

        Object value = fields.optJSONObject(key).opt("doubleValue");
        if (value instanceof Number number) {
            return number.doubleValue();
        }

        try {
            return Double.parseDouble(
                    fields.optJSONObject(key).optString("integerValue", "0"));
        } catch (NumberFormatException exception) {
            return 0.0;
        }
    }

    private void setError(String body) {
        try {
            JSONObject error = new JSONObject(body).optJSONObject("error");
            errorMessage = error == null
                    ? "Firestore request failed."
                    : error.optString("message", "Firestore request failed.");
        } catch (Exception exception) {
            errorMessage = "Firestore request failed.";
        }
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
