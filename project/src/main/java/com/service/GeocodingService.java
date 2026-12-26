
package com.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;

public class GeocodingService {

    private final HttpClient client;

    public GeocodingService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public double[] searchCity(String cityName) throws Exception {

        String encodedCity = URLEncoder.encode(
                cityName,
                StandardCharsets.UTF_8
        );

        String url = "https://geocoding-api.open-meteo.com/v1/search"
                + "?name=" + encodedCity
                + "&count=1"
                + "&language=en"
                + "&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Geocoding API Error: " + response.statusCode()
            );
        }

        JSONObject json = new JSONObject(response.body());

        if (!json.has("results")) {
            throw new RuntimeException("City not found: " + cityName);
        }

        JSONArray results = json.getJSONArray("results");

        if (results.isEmpty()) {
            throw new RuntimeException("City not found: " + cityName);
        }

        JSONObject location = results.getJSONObject(0);

        double latitude = location.getDouble("latitude");
        double longitude = location.getDouble("longitude");

        return new double[]{latitude, longitude};
    }
}

