package org.example.service;

import org.example.model.CurrencyResponse;
import org.example.model.UserResponse;
import org.example.model.WeatherResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiServiceTest {

    private final ApiService apiService = new ApiService();

    @Test
    void parseWeather_mapsKnownFields() throws Exception {
        String json = "{\"current_weather\":{\"temperature\":-5.2,\"windspeed\":3.1," +
            "\"weathercode\":2,\"is_day\":1,\"time\":\"2026-02-04T12:00\"}}";

        WeatherResponse response = apiService.parseWeather(json);

        assertNotNull(response.currentData);
        assertEquals(-5.2, response.currentData.temperature);
        assertEquals(3.1, response.currentData.windspeed);
        assertEquals(2, response.currentData.weathercode);
        assertEquals(1, response.currentData.isDay);
        assertEquals("2026-02-04T12:00", response.currentData.time);
    }

    @Test
    void parseWeather_ignoresUnknownFields() throws Exception {
        String json = "{\"current_weather\":{\"temperature\":1.0,\"windspeed\":1.0," +
            "\"weathercode\":0,\"is_day\":1,\"time\":\"t\"},\"unexpected_field\":\"value\"}";

        assertDoesNotThrow(() -> apiService.parseWeather(json));
    }

    @Test
    void parseCurrency_mapsRatesMap() throws Exception {
        String json = "{\"base_code\":\"USD\",\"time_last_update_utc\":\"a\"," +
            "\"time_next_update_utc\":\"b\",\"result\":\"success\",\"provider\":\"test\"," +
            "\"rates\":{\"EUR\":0.9,\"RUB\":90.5}}";

        CurrencyResponse response = apiService.parseCurrency(json);

        assertEquals("USD", response.baseCode);
        assertEquals("success", response.result);
        assertEquals(2, response.rates.size());
        assertEquals(0.9, response.rates.get("EUR"));
        assertEquals(90.5, response.rates.get("RUB"));
    }

    @Test
    void parseUser_mapsNestedObjectsAndLists() throws Exception {
        String json = "{\"results\":[{\"gender\":\"female\",\"email\":\"a@b.com\"," +
            "\"name\":{\"first\":\"Anna\",\"last\":\"Ivanova\"}," +
            "\"location\":{\"city\":\"Moscow\",\"country\":\"Russia\"}}]}";

        UserResponse response = apiService.parseUser(json);

        assertEquals(1, response.results.size());
        UserResponse.User user = response.results.get(0);
        assertEquals("female", user.gender);
        assertEquals("a@b.com", user.email);
        assertEquals("Anna", user.name.first);
        assertEquals("Ivanova", user.name.last);
        assertEquals("Moscow", user.location.city);
        assertEquals("Russia", user.location.country);
    }

    @Test
    void parseWeather_throwsOnMalformedJson() {
        assertThrows(Exception.class, () -> apiService.parseWeather("{not valid json"));
    }
}
