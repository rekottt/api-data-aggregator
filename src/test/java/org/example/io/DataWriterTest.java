package org.example.io;

import org.example.model.DataWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DataWriterTest {

    private final DataWriter writer = new DataWriter();

    @Test
    void saveToJson_writesOneLinePerRecord(@TempDir Path tempDir) throws IOException {
        String filename = tempDir.resolve("out.json").toString();

        writer.saveToJson(new DataWrapper<>("test", "first"), filename, false);
        writer.saveToJson(new DataWrapper<>("test", "second"), filename, true);

        List<String> lines = Files.readAllLines(Path.of(filename));
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).contains("first"));
        assertTrue(lines.get(1).contains("second"));
    }

    @Test
    void saveToJson_withAppendFalse_overwritesFile(@TempDir Path tempDir) throws IOException {
        String filename = tempDir.resolve("out.json").toString();

        writer.saveToJson(new DataWrapper<>("test", "old"), filename, false);
        writer.saveToJson(new DataWrapper<>("test", "new"), filename, false);

        List<String> lines = Files.readAllLines(Path.of(filename));
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).contains("new"));
    }

    @Test
    void saveToCsv_writesHeaderOnlyOnce(@TempDir Path tempDir) throws IOException {
        String filename = tempDir.resolve("out.csv").toString();

        writer.saveToCsv(new DataWrapper<>("api1", "value1"), filename, false);
        writer.saveToCsv(new DataWrapper<>("api2", "value2"), filename, true);

        List<String> lines = Files.readAllLines(Path.of(filename));
        assertEquals(3, lines.size()); // header + 2 data rows
        assertEquals("id;source;timestamp;data", lines.get(0));
    }

    @Test
    void concurrentWrites_toSameFile_dontCorruptOrLoseLines(@TempDir Path tempDir) throws Exception {
        String filename = tempDir.resolve("concurrent.csv").toString();
        int threadCount = 8;
        int writesPerThread = 20;

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch done = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < writesPerThread; i++) {
                        writer.saveToCsv(new DataWrapper<>("thread-source", "v" + i), filename, true);
                    }
                } catch (IOException e) {
                    fail("Unexpected IOException during concurrent write: " + e.getMessage());
                } finally {
                    done.countDown();
                }
            });
        }

        assertTrue(done.await(30, TimeUnit.SECONDS));
        pool.shutdown();

        List<String> lines = Files.readAllLines(Path.of(filename));
        assertEquals(1 + threadCount * writesPerThread, lines.size());
        for (int i = 1; i < lines.size(); i++) {
            assertTrue(lines.get(i).contains(";thread-source;"), "Corrupted line: " + lines.get(i));
        }
    }
}
