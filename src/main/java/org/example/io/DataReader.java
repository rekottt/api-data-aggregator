package org.example.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataReader {

    public List<String> readAllLines(String filename) throws IOException {
        File file = new File(filename);

        if (!file.exists()) {
            throw new IOException("Файл не найден: " + filename +
                ". Сначала сохраните данные (действие 1 или 2).");
        }

        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        return lines;
    }

    public List<String> readBySource(String filename, String source) throws IOException {
        List<String> allLines = readAllLines(filename);
        List<String> result = new ArrayList<>();

        for (String line : allLines) {
            if (line.startsWith("id;")) {
                result.add(line);
                continue;
            }

            if (line.contains(source)) {
                result.add(line);
            }
        }

        return result;
    }
}
