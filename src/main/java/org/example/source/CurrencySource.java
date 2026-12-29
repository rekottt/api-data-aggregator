package org.example.source;

import org.example.model.DataWrapper;
import org.example.service.ApiService;
import java.io.IOException;

public class CurrencySource implements ApiSource {

    private static final String URL = "https://open.er-api.com/v6/latest/USD";

    private final ApiService apiService;

    public CurrencySource(ApiService apiService) {
        this.apiService = apiService;
    }

    @Override
    public String getId() {
        return "2";
    }

    @Override
    public String getDisplayName() {
        return "Валюта (ExchangeRate)";
    }

    @Override
    public DataWrapper<?> fetch() throws IOException {
        String rawJson = apiService.getRawData(URL);
        return new DataWrapper<>("ExchangeRate", apiService.parseCurrency(rawJson));
    }
}
