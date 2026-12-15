package com.kisanvalue.dto;

import java.util.List;

public record WeatherResponse(
        String location,
        CurrentWeather current,
        List<DailyForecast> daily) {

    public record CurrentWeather(
            String time,
            double temperatureC,
            int humidityPercent,
            double windSpeedKmh,
            double pressureHpa,
            String condition) {
    }

    public record DailyForecast(
            String date,
            double minimumTemperatureC,
            double maximumTemperatureC,
            int precipitationProbabilityPercent,
            String condition) {
    }
}
