package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    public List<User> results;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class User {
        public String gender;
        public Name name;
        public String email;
        public Location location;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Name {
        public String first;
        public String last;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        public String city;
        public String country;
    }
}