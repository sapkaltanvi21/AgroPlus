
package com.controller;

import com.model.WeatherModel;

public class WeatherApiTest {

    public static void main(String[] args) {

        WeatherController controller = new WeatherController();

        try {
            WeatherModel weather = controller.getWeather(
                    18.5204,
                    73.8567,
                    "Pune",
                    "India"
            );

            System.out.println("===== LIVE WEATHER =====");
            System.out.println("City: " + weather.getCity());
            System.out.println("Country: " + weather.getCountry());
            System.out.println("Temperature: " + weather.getTemperature() + " °C");
            System.out.println("Feels Like: " + weather.getFeelsLike() + " °C");
            System.out.println("Humidity: " + weather.getHumidity() + " %");
            System.out.println("Wind Speed: " + weather.getWindSpeed() + " km/h");
            System.out.println("Weather Code: " + weather.getWeatherCode());
            System.out.println("Day: " + weather.isDay());

        } catch (Exception e) {
            System.out.println("Weather API Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

