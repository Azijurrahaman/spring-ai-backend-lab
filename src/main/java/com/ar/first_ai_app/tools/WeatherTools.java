
package com.ar.first_ai_app.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import tools.jackson.databind.JsonNode;

@Component
public class WeatherTools {

    private static final Logger log =
            LoggerFactory.getLogger(WeatherTools.class);

    private final RestClient restClient;

    public WeatherTools(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Tool(description = "Get the current real weather report and temperature for a given city")
    public String getWeather(
            @ToolParam(description = "City name, for example Kolkata, Delhi, Mumbai")
            String city
    ) {

        try {

            // STEP 1: Get city location using Geocoding API

            JsonNode geoResponse = restClient.get()
                    .uri("https://geocoding-api.open-meteo.com/v1/search",
                            uriBuilder -> uriBuilder
                                    .queryParam("name", city)
                                    .queryParam("count", 1)
                                    .queryParam("language", "en")
                                    .queryParam("format", "json")
                                    .build())
                    .retrieve()
                    .body(JsonNode.class);

            // Check city availability

            if (geoResponse == null
                    || !geoResponse.has("results")
                    || geoResponse.get("results").isEmpty()) {

                return "City not found: " + city;
            }

            JsonNode location = geoResponse.get("results").get(0);

            double latitude = location.get("latitude").asDouble();
            double longitude = location.get("longitude").asDouble();

            String cityName = location.get("name").asText();

            String country = location.has("country")
                    ? location.get("country").asText()
                    : "Unknown";

            // STEP 2: Fetch current weather using coordinates

            JsonNode weatherResponse = restClient.get()
                    .uri("https://api.open-meteo.com/v1/forecast",
                            uriBuilder -> uriBuilder
                                    .queryParam("latitude", latitude)
                                    .queryParam("longitude", longitude)
                                    .queryParam(
                                            "current",
                                            "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                                    )
                                    .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (weatherResponse == null
                    || !weatherResponse.has("current")) {

                return "Weather data unavailable for " + cityName;
            }

            // STEP 3: Extract weather information

            JsonNode current = weatherResponse.get("current");

            double temperature =
                    current.get("temperature_2m").asDouble();

            double feelsLike =
                    current.get("apparent_temperature").asDouble();

            int humidity =
                    current.get("relative_humidity_2m").asInt();

            double windSpeed =
                    current.get("wind_speed_10m").asDouble();

            int weatherCode =
                    current.get("weather_code").asInt();

            String condition = getWeatherCondition(weatherCode);

            // STEP 4: Return weather report

            return String.format(
                    """
                    Current Weather Report:

                    City: %s
                    Country: %s

                    Temperature: %.1f °C
                    Feels Like: %.1f °C
                    Condition: %s
                    Humidity: %d%%
                    Wind Speed: %.1f km/h
                    """,
                    cityName,
                    country,
                    temperature,
                    feelsLike,
                    condition,
                    humidity,
                    windSpeed
            );

        } catch (RestClientResponseException e) {

            log.error(
                    "Weather API error. Status: {}, Response: {}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString(),
                    e
            );

            return "Weather API error: " + e.getStatusCode();

        } catch (Exception e) {

            log.error(
                    "Unexpected error while fetching weather for: {}",
                    city,
                    e
            );

            return "Unable to fetch weather data for " + city;
        }
    }

    // STEP 5: Convert weather code into readable condition

    private String getWeatherCondition(int code) {

        return switch (code) {

            case 0 -> "Clear sky";

            case 1 -> "Mainly clear";

            case 2 -> "Partly cloudy";

            case 3 -> "Overcast";

            case 45, 48 -> "Fog";

            case 51, 53, 55 -> "Drizzle";

            case 61, 63, 65 -> "Rain";

            case 66, 67 -> "Freezing rain";

            case 71, 73, 75, 77 -> "Snowfall";

            case 80, 81, 82 -> "Rain showers";

            case 85, 86 -> "Snow showers";

            case 95, 96, 99 -> "Thunderstorm";

            default -> "Unknown weather condition";
        };
    }
}
