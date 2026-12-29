package org.example.model;

import java.time.Instant;
import java.util.UUID;

public class DataWrapper<T> {
    public String id;
    public String source;
    public String timestamp;
    public T data;

    public DataWrapper(String source, T data) {
        this.id = UUID.randomUUID().toString();
        this.source = source;
        this.timestamp = Instant.now().toString();
        this.data = data;
    }
}