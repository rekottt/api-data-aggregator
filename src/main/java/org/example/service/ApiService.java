package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.example.model.CurrencyResponse;
import org.example.model.UserResponse;
import org.example.model.WeatherResponse;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ApiService {

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS) // Ожидание установки соединения
            .readTimeout(30, TimeUnit.SECONDS)    // Ожидание получения данных от сервера
            .writeTimeout(30, TimeUnit.SECONDS)   // Ожидание при отправке данных
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public String getRawData(String url) throws IOException {

        Request request = new Request.Builder()
                .url(url)
                .build();


        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Сервер вернул ошибку: " + response.code());
            }
            return response.body().string();
        }
    }


    public WeatherResponse parseWeather(String json) throws IOException {
        return mapper.readValue(json, WeatherResponse.class);
    }

    public CurrencyResponse parseCurrency(String json) throws IOException {
        return mapper.readValue(json, CurrencyResponse.class);
    }

    public UserResponse parseUser(String json) throws IOException {
        return mapper.readValue(json, UserResponse.class);
    }
}