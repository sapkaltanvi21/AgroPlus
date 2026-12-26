package com.controller;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

public class FarmerDataController {

    private static final String DOCUMENTS_URL =
            "https://firestore.googleapis.com/v1/projects/krushinext-15d2c"
            + "/databases/(default)/documents";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    private final String idToken;
    private final String uid;
    private String errorMessage;

    public FarmerDataController(String idToken, String uid) {
        this.idToken = idToken;
        this.uid = uid;
    }

    public boolean save(
            String collection,
            String documentId,
            Map<String, ?> values) {
        return saveAtUrl(documentUrl(collection, documentId), values);
    }

    public boolean saveUser(Map<String, ?> values) {
        return saveAtUrl(userRoot(), values);
    }

    private boolean saveAtUrl(String documentUrl, Map<String, ?> values) {
        try {
            JSONObject fields = new JSONObject();
            for (Map.Entry<String, ?> entry : values.entrySet()) {
                fields.put(entry.getKey(), toFirestoreValue(entry.getValue()));
            }

            StringBuilder url = new StringBuilder(documentUrl);
            boolean firstParameter = true;
            for (String field : values.keySet()) {
                url.append(firstParameter ? '?' : '&')
                        .append("updateMask.fieldPaths=")
                        .append(encode(field));
                firstParameter = false;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url.toString()))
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
            errorMessage = "Unable to save data: " + exception.getMessage();
            return false;
        }
    }

    public String add(
            String collection,
            Map<String, ?> values) {
        String documentId = UUID.randomUUID().toString();
        return save(collection, documentId, values) ? documentId : null;
    }

    public Map<String, Object> load(
            String collection,
            String documentId) {
        return loadUrl(documentUrl(collection, documentId), documentId);
    }

    public Map<String, Object> loadUser() {
        return loadUrl(userRoot(), uid);
    }

    private Map<String, Object> loadUrl(String url, String documentId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + idToken)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                errorMessage = null;
                return null;
            }
            if (response.statusCode() != 200) {
                setError(response.body());
                return null;
            }

            JSONObject document = new JSONObject(response.body());
            Map<String, Object> values = readFields(
                    document.optJSONObject("fields"));
            values.put("documentId", documentId);
            errorMessage = null;
            return values;
        } catch (Exception exception) {
            errorMessage = "Unable to load data: " + exception.getMessage();
            return null;
        }
    }

    public List<Map<String, Object>> loadAll(String collection) {
        return loadAllFromUrl(collectionUrl(collection));
    }

    public List<Map<String, Object>> loadPublicLandListings() {
        return loadAllFromUrl(DOCUMENTS_URL + "/landListings");
    }

    private List<Map<String, Object>> loadAllFromUrl(String collectionUrl) {
        List<Map<String, Object>> documents = new ArrayList<>();
        String nextPageToken = null;

        try {
            do {
                String url = collectionUrl;
                if (nextPageToken != null) {
                    url += "?pageToken=" + encode(nextPageToken);
                }

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(30))
                        .header("Authorization", "Bearer " + idToken)
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) {
                    setError(response.body());
                    return List.of();
                }

                JSONObject result = new JSONObject(response.body());
                JSONArray records = result.optJSONArray("documents");
                if (records != null) {
                    for (int index = 0; index < records.length(); index++) {
                        JSONObject document = records.getJSONObject(index);
                        String path = document.optString("name", "");
                        String documentId = path.substring(path.lastIndexOf('/') + 1);
                        Map<String, Object> values = readFields(
                                document.optJSONObject("fields"));
                        values.put("documentId", documentId);
                        documents.add(values);
                    }
                }
                nextPageToken = result.optString("nextPageToken", null);
            } while (nextPageToken != null && !nextPageToken.isBlank());

            errorMessage = null;
            return documents;
        } catch (Exception exception) {
            errorMessage = "Unable to load records: " + exception.getMessage();
            return List.of();
        }
    }

    private String collectionUrl(String collection) {
        return userRoot() + "/" + encode(collection);
    }

    private String documentUrl(String collection, String documentId) {
        return collectionUrl(collection) + "/" + encode(documentId);
    }

    private String userRoot() {
        return DOCUMENTS_URL + "/users/" + encode(uid);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }

    private JSONObject toFirestoreValue(Object value) {
        if (value == null) {
            return new JSONObject().put("nullValue", JSONObject.NULL);
        }
        if (value instanceof Boolean booleanValue) {
            return new JSONObject().put("booleanValue", booleanValue);
        }
        if (value instanceof Integer || value instanceof Long) {
            return new JSONObject().put("integerValue", value.toString());
        }
        if (value instanceof Number number) {
            return new JSONObject().put("doubleValue", number.doubleValue());
        }
        if (value instanceof List<?> list) {
            JSONArray values = new JSONArray();
            for (Object item : list) {
                values.put(toFirestoreValue(item));
            }
            return new JSONObject().put(
                    "arrayValue",
                    new JSONObject().put("values", values));
        }
        return new JSONObject().put("stringValue", value.toString());
    }

    private Map<String, Object> readFields(JSONObject fields) {
        Map<String, Object> values = new LinkedHashMap<>();
        if (fields == null) {
            return values;
        }
        for (String key : fields.keySet()) {
            values.put(key, readValue(fields.optJSONObject(key)));
        }
        return values;
    }

    private Object readValue(JSONObject value) {
        if (value == null) {
            return null;
        }
        if (value.has("stringValue")) {
            return value.optString("stringValue");
        }
        if (value.has("booleanValue")) {
            return value.optBoolean("booleanValue");
        }
        if (value.has("integerValue")) {
            try {
                return Long.parseLong(value.optString("integerValue"));
            } catch (NumberFormatException exception) {
                return 0L;
            }
        }
        if (value.has("doubleValue")) {
            return value.optDouble("doubleValue");
        }
        if (value.has("nullValue")) {
            return null;
        }
        if (value.has("arrayValue")) {
            List<Object> items = new ArrayList<>();
            JSONArray array = value.optJSONObject("arrayValue")
                    .optJSONArray("values");
            if (array != null) {
                for (int index = 0; index < array.length(); index++) {
                    items.add(readValue(array.optJSONObject(index)));
                }
            }
            return items;
        }
        return null;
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
