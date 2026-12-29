package org.example.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.DataWrapper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataWriter {
    private final ObjectMapper mapper = new ObjectMapper();

    private final Map<String, Object> fileLocks = new ConcurrentHashMap<>();

    private Object lockFor(String filename) {
        return fileLocks.computeIfAbsent(filename, f -> new Object());
    }

    public void saveToJson(DataWrapper<?> wrapper, String filename, boolean append) throws IOException {
        synchronized (lockFor(filename)) {
            try (FileWriter writer = new FileWriter(new File(filename), append)) {
                String json = mapper.writeValueAsString(wrapper);
                writer.write(json + System.lineSeparator());
            }
        }
    }

    public void saveToCsv(DataWrapper<?> wrapper, String filename, boolean append) throws IOException {
        synchronized (lockFor(filename)) {
            File file = new File(filename);
            boolean isNewFile = !file.exists() || !append;

            try (FileWriter writer = new FileWriter(file, append)) {
                if (isNewFile) {
                    writer.write("id;source;timestamp;data\n"); // Пишем заголовки, если файл новый
                }

                String dataJson = mapper.writeValueAsString(wrapper.data).replace("\"", "\"\"");
                writer.write(String.format("%s;%s;%s;\"%s\"\n",
                        wrapper.id, wrapper.source, wrapper.timestamp, dataJson));
            }
        }
    }
}
