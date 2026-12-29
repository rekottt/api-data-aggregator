package org.example.source;

import org.example.model.DataWrapper;
import org.example.service.ApiService;
import java.io.IOException;

public class WeatherSource implements ApiSource {

    private static final String URL =
        "https://api.open-meteo.com/v1/forecast" +
        "?latitude=59.93&longitude=30.31&current_weather=true";

    private final ApiService apiService;

    public WeatherSource(ApiService apiService) {
        this.apiService = apiService;
    }

    @Override
    public String getId() {
        return "1";
    }

    @Override
    public String getDisplayName() {
        return "Погода (Open-Meteo)";
    }

    @Override
    public DataWrapper<?> fetch() throws IOException {
        String rawJson = apiService.getRawData(URL);

        return new DataWrapper<>("Open-Meteo", apiService.parseWeather(rawJson));
    }
}
