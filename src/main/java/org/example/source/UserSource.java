package org.example.source;

import org.example.model.DataWrapper;
import org.example.service.ApiService;
import java.io.IOException;

public class UserSource implements ApiSource {

    private static final String URL = "https://randomuser.me/api/?results=1";

    private final ApiService apiService;

    public UserSource(ApiService apiService) {

        this.apiService = apiService;
    }

    @Override
    public String getId() {
        return "3";
    }

    @Override
    public String getDisplayName() {
        return "Пользователи (RandomUser)";
    }

    @Override
    public DataWrapper<?> fetch() throws IOException {
        String rawJson = apiService.getRawData(URL);
        return new DataWrapper<>("RandomUser", apiService.parseUser(rawJson));
    }
}
