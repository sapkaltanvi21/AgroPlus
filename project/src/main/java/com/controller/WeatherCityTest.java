
package com.controller;

import com.model.WeatherModel;

public class WeatherCityTest {

    public static void main(String[] args) {

        WeatherController controller = new WeatherController();

        try {
            String cityName = "Mumbai";

            WeatherModel weather =
                    controller.getWeatherByCity(cityName);

            System.out.println("===== CITY LIVE WEATHER =====");
            System.out.println("City: " + weather.getCity());
            System.out.println("Temperature: " + weather.getTemperature() + " °C");
            System.out.println("Feels Like: " + weather.getFeelsLike() + " °C");
            System.out.println("Humidity: " + weather.getHumidity() + " %");
            System.out.println("Wind Speed: " + weather.getWindSpeed() + " km/h");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
