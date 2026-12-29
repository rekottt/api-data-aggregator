package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherResponse {
    @JsonProperty("current_weather")
    public CurrentData currentData;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentData {
        public double temperature;
        public double windspeed;
        public int weathercode;
        @JsonProperty("is_day")
        public int isDay;
        public String time;
    }
}