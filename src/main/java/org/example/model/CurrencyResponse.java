package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CurrencyResponse {
    @JsonProperty("base_code")
    public String baseCode;

    @JsonProperty("time_last_update_utc")
    public String lastUpdate;

    @JsonProperty("time_next_update_utc")
    public String nextUpdate;

    public String result;
    public String provider;

    // ключ - валюта, значение - курс
    public Map<String, Double> rates;
}