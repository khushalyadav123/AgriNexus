package com.kisanvalue.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.kisanvalue.dto.WeatherResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

@Service
public class WeatherService {
    private static final Map<String, Place> PLACES = Map.of(
            "kanpur", new Place("Kanpur, Uttar Pradesh", 26.4499, 80.3319),
            "jhansi", new Place("Jhansi, Uttar Pradesh", 25.4484, 78.5685),
            "lucknow", new Place("Lucknow, Uttar Pradesh", 26.8467, 80.9462)
    );

    private final RestClient restClient;

    public WeatherService() {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    public WeatherResponse forecast(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("location is required");
        }
        Place place = PLACES.get(location.trim().toLowerCase(Locale.ROOT));
        if (place == null) {
            throw new IllegalArgumentException("Supported locations are Kanpur, Jhansi, and Lucknow");
        }

        try {
            JsonNode payload = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.open-meteo.com")
                            .path("/v1/forecast")
                            .queryParam("latitude", place.latitude())
                            .queryParam("longitude", place.longitude())
                            .queryParam("current", "temperature_2m,relative_humidity_2m,wind_speed_10m,surface_pressure,weather_code")
                            .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
                            .queryParam("forecast_days", 7)
                            .queryParam("timezone", "auto")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
            if (payload == null || payload.path("current").isMissingNode() || payload.path("daily").isMissingNode()) {
                throw new IllegalStateException("Weather provider returned an incomplete forecast");
            }

            JsonNode current = payload.path("current");
            var dailyNode = payload.path("daily");
            var days = new ArrayList<WeatherResponse.DailyForecast>();
            int count = dailyNode.path("time").size();
            for (int i = 0; i < count; i++) {
                int code = dailyNode.path("weather_code").path(i).asInt(-1);
                days.add(new WeatherResponse.DailyForecast(
                        dailyNode.path("time").path(i).asText(),
                        dailyNode.path("temperature_2m_min").path(i).asDouble(),
                        dailyNode.path("temperature_2m_max").path(i).asDouble(),
                        dailyNode.path("precipitation_probability_max").path(i).asInt(0),
                        condition(code)));
            }
            if (days.isEmpty()) {
                throw new IllegalStateException("Weather provider returned no daily forecast");
            }

            int currentCode = current.path("weather_code").asInt(-1);
            return new WeatherResponse(
                    place.label(),
                    new WeatherResponse.CurrentWeather(
                            current.path("time").asText(),
                            current.path("temperature_2m").asDouble(),
                            current.path("relative_humidity_2m").asInt(),
                            current.path("wind_speed_10m").asDouble(),
                            current.path("surface_pressure").asDouble(),
                            condition(currentCode)),
                    days);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Weather service is temporarily unavailable. Please try again shortly.",
                    ex);
        }
    }

    private String condition(int code) {
        if (code == 0) return "Clear";
        if (code == 1 || code == 2) return "Partly cloudy";
        if (code == 3) return "Cloudy";
        if (code >= 45 && code <= 48) return "Fog";
        if (code >= 51 && code <= 67) return "Drizzle or rain";
        if (code >= 71 && code <= 77) return "Snow";
        if (code >= 80 && code <= 82) return "Rain showers";
        if (code >= 95) return "Thunderstorm";
        return "Condition unavailable";
    }

    private record Place(String label, double latitude, double longitude) {
    }
}
