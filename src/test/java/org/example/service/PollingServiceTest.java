package org.example.service;

import org.example.io.DataWriter;
import org.example.model.DataWrapper;
import org.example.source.ApiSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PollingServiceTest {

    @AfterEach
    void cleanupOutputFiles() throws IOException {
        Files.deleteIfExists(Path.of("output.json"));
        Files.deleteIfExists(Path.of("output.csv"));
    }

    private static class CountingSource implements ApiSource {
        private final String name;
        private final AtomicInteger current = new AtomicInteger(0);
        private final AtomicInteger peakConcurrent = new AtomicInteger(0);
        private final AtomicInteger callCount = new AtomicInteger(0);
        private final long workMillis;

        CountingSource(String name, long workMillis) {
            this.name = name;
            this.workMillis = workMillis;
        }

        @Override
        public String getId() { return name; }

        @Override
        public String getDisplayName() { return name; }

        @Override
        public DataWrapper<?> fetch() throws IOException {
            int now = current.incrementAndGet();
            peakConcurrent.updateAndGet(peak -> Math.max(peak, now));
            try {
                Thread.sleep(workMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                current.decrementAndGet();
            }
            callCount.incrementAndGet();
            return new DataWrapper<>(name, "payload-" + callCount.get());
        }
    }

    @Test
    @Timeout(15)
    void start_pollsEverySourceAtLeastOnce() throws InterruptedException {
        CountingSource sourceA = new CountingSource("A", 10);
        CountingSource sourceB = new CountingSource("B", 10);
        AggregatorService aggregator = new AggregatorService(new DataWriter());

        PollingService polling = new PollingService(List.of(sourceA, sourceB), AggregatorService.FORMAT_JSON, 2, 0, aggregator);

        polling.start();
        Thread.sleep(300); // даём фоновым потокам поработать
        polling.stop();

        assertFalse(polling.isRunning());
        assertTrue(sourceA.callCount.get() > 0, "Источник A ни разу не опрошен");
        assertTrue(sourceB.callCount.get() > 0, "Источник B ни разу не опрошен");
    }

    @Test
    @Timeout(15)
    void concurrencyNeverExceedsConfiguredMax() throws InterruptedException {
        int maxThreads = 2;
        CountingSource sourceA = new CountingSource("A", 40);
        CountingSource sourceB = new CountingSource("B", 40);
        CountingSource sourceC = new CountingSource("C", 40);
        AggregatorService aggregator = new AggregatorService(new DataWriter());

        PollingService polling = new PollingService(
            List.of(sourceA, sourceB, sourceC), AggregatorService.FORMAT_JSON, maxThreads, 0, aggregator);

        polling.start();
        Thread.sleep(400);
        polling.stop();

        int observedPeak = Math.max(sourceA.peakConcurrent.get(),
            Math.max(sourceB.peakConcurrent.get(), sourceC.peakConcurrent.get()));
        assertTrue(observedPeak <= maxThreads,
            "Пиковая параллельность " + observedPeak + " превышает лимит " + maxThreads);
    }

    @Test
    void stop_isIdempotentAndSafeWithoutStart() {
        AggregatorService aggregator = new AggregatorService(new DataWriter());
        PollingService polling = new PollingService(
            List.of(new CountingSource("A", 5)), AggregatorService.FORMAT_JSON, 1, 0, aggregator);

        assertDoesNotThrow(polling::stop); // stop без start
        polling.start();
        assertDoesNotThrow(polling::stop);
        assertDoesNotThrow(polling::stop); // повторный stop
        assertFalse(polling.isRunning());
    }

    @Test
    void constructor_rejectsInvalidArguments() {
        AggregatorService aggregator = new AggregatorService(new DataWriter());
        List<ApiSource> sources = List.of(new CountingSource("A", 1));

        assertThrows(IllegalArgumentException.class, () ->
            new PollingService(sources, AggregatorService.FORMAT_JSON, 0, 1, aggregator)); // n < 1
        assertThrows(IllegalArgumentException.class, () ->
            new PollingService(sources, AggregatorService.FORMAT_JSON, 1, -1, aggregator)); // t < 0
        assertThrows(IllegalArgumentException.class, () ->
            new PollingService(List.of(), AggregatorService.FORMAT_JSON, 1, 1, aggregator)); // пустой список
    }

    @Test
    @Timeout(15)
    void errorsAreCountedAndDontStopPolling() throws InterruptedException {
        ApiSource failingSource = new ApiSource() {
            private final AtomicInteger calls = new AtomicInteger(0);

            @Override
            public String getId() { return "fail"; }

            @Override
            public String getDisplayName() { return "Failing"; }

            @Override
            public DataWrapper<?> fetch() throws IOException {
                calls.incrementAndGet();
                throw new IOException("simulated failure");
            }
        };

        AggregatorService aggregator = new AggregatorService(new DataWriter());
        PollingService polling = new PollingService(List.of(failingSource), AggregatorService.FORMAT_JSON, 1, 0, aggregator);

        polling.start();
        Thread.sleep(200);
        polling.stop();

        assertTrue(polling.getErrorCount() > 0);
        assertEquals(0, polling.getSuccessCount());
    }
}
