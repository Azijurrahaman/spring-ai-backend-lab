package com.ar.first_ai_app.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {

    @Tool(description = "Get the current weather report and temperature for a given city")
    public String getWeather(@ToolParam(description = "The name of the city, for example Kolkata, Delhi, Mumbai") String city){

        return switch (city.toLowerCase()){
            case "kolkata" -> "Kolkata: 22°C, Sunny with light breeze.";
            case "delhi" -> "Delhi: 14°C, Foggy morning.";
            case "mumbai" -> "Mumbai: 27°C, Clear sky and slightly humid.";
            default -> "Weather data for " + city + " is currently unavailable.";
        };
    }
}
