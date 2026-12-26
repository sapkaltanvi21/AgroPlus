package com.service;

import com.model.WeatherModel;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

import org.json.JSONObject;

public class WeatherService {

    private final HttpClient client;

    public WeatherService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public WeatherModel getCurrentWeather(
            double latitude,
            double longitude,
            String city,
            String country) throws Exception {

        String url = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast"
            + "?latitude=%.6f"
            + "&longitude=%.6f"
            + "&current=temperature_2m,"
            + "relative_humidity_2m,"
            + "apparent_temperature,"
            + "is_day,"
            + "weather_code,"
            + "wind_speed_10m"
            + "&timezone=auto",
            latitude,
            longitude
        );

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
                "Weather API Error: " + response.statusCode()
            );
        }

        JSONObject json = new JSONObject(response.body());

        JSONObject current = json.getJSONObject("current");

        return new WeatherModel(
            city,
            country,
            current.getDouble("temperature_2m"),
            current.getDouble("apparent_temperature"),
            current.getInt("relative_humidity_2m"),
            current.getDouble("wind_speed_10m"),
            current.getInt("weather_code"),
            current.getInt("is_day") == 1
        );
    }
}
