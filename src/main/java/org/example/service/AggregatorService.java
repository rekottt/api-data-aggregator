package org.example.service;

import org.example.io.DataWriter;
import org.example.model.DataWrapper;
import org.example.source.ApiSource;

import java.io.IOException;
import java.util.List;

public class AggregatorService {

    public static final int FORMAT_JSON = 1;
    public static final int FORMAT_CSV = 2;

    private final DataWriter dataWriter;

    public AggregatorService(DataWriter dataWriter) {
        this.dataWriter = dataWriter;
    }


    public void fetchAndSave(List<ApiSource> sources, int formatChoice, boolean append) {
        String filename = filenameFor(formatChoice);

        for (ApiSource source : sources) {
            try {
                DataWrapper<?> wrapper = source.fetch();
                saveWrapper(wrapper, formatChoice, filename, append);

                System.out.println("✓ Данные от [" + source.getDisplayName() +
                    "] сохранены в " + filename);

                append = true;

            } catch (IOException e) {
                System.err.println("✗ Ошибка [" + source.getDisplayName() +
                    "]: " + e.getMessage());
            }
        }
    }


    public void saveWrapper(DataWrapper<?> wrapper, int formatChoice, String filename, boolean append) throws IOException {
        if (formatChoice == FORMAT_JSON) {
            dataWriter.saveToJson(wrapper, filename, append);
        } else {
            dataWriter.saveToCsv(wrapper, filename, append);
        }
    }

    public static String filenameFor(int formatChoice) {
        return "output." + (formatChoice == FORMAT_JSON ? "json" : "csv");
    }
}
