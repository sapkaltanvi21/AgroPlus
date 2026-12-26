
package com.controller;

import com.model.WeatherModel;
import com.service.WeatherService;
import com.service.GeocodingService;

public class WeatherController {

    private final WeatherService weatherService;
    private final GeocodingService geocodingService;

    public WeatherController() {
        weatherService = new WeatherService();
        geocodingService = new GeocodingService();
    }

    // Weather using coordinates
    public WeatherModel getWeather(
            double latitude,
            double longitude,
            String city,
            String country) throws Exception {

        return weatherService.getCurrentWeather(
                latitude,
                longitude,
                city,
                country
        );
    }

    // Weather using city name
    public WeatherModel getWeatherByCity(String cityName) throws Exception {

        double[] coordinates =
                geocodingService.searchCity(cityName);

        return weatherService.getCurrentWeather(
                coordinates[0],
                coordinates[1],
                cityName,
                "India"
        );
    }
}
