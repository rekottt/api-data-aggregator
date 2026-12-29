package org.example.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataReaderTest {

    private final DataReader reader = new DataReader();

    @Test
    void readAllLines_throwsForMissingFile() {
        IOException ex = assertThrows(IOException.class,
            () -> reader.readAllLines("/no/such/file/definitely.csv"));
        assertTrue(ex.getMessage().contains("не найден"));
    }

    @Test
    void readAllLines_returnsEveryLineInOrder(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, "id;source;timestamp;data\n1;api1;t1;d1\n2;api2;t2;d2\n");

        List<String> lines = reader.readAllLines(file.toString());

        assertEquals(3, lines.size());
        assertEquals("1;api1;t1;d1", lines.get(1));
    }

    @Test
    void readBySource_keepsHeaderAndMatchingRowsOnly(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file,
            "id;source;timestamp;data\n" +
            "1;Open-Meteo;t1;d1\n" +
            "2;ExchangeRate;t2;d2\n" +
            "3;Open-Meteo;t3;d3\n");

        List<String> lines = reader.readBySource(file.toString(), "Open-Meteo");

        assertEquals(3, lines.size()); // header + 2 matching rows
        assertTrue(lines.get(0).startsWith("id;"));
        assertTrue(lines.get(1).contains("Open-Meteo"));
        assertTrue(lines.get(2).contains("Open-Meteo"));
    }

    @Test
    void readBySource_returnsHeaderOnlyWhenNoMatches(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, "id;source;timestamp;data\n1;ExchangeRate;t1;d1\n");

        List<String> lines = reader.readBySource(file.toString(), "NoSuchSource");

        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("id;"));
    }
}
