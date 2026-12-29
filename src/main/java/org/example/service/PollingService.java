package org.example.service;

import org.example.model.DataWrapper;
import org.example.source.ApiSource;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;


public class PollingService {

    private final List<ApiSource> sources;
    private final int formatChoice;
    private final long intervalSeconds;
    private final AggregatorService aggregatorService;
    private final String filename;

    private final ScheduledExecutorService executor;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger errorCount = new AtomicInteger(0);
    private final Thread shutdownHook = new Thread(this::stop);

    public PollingService(List<ApiSource> sources,
                           int formatChoice,
                           int maxConcurrentTasks,
                           long intervalSeconds,
                           AggregatorService aggregatorService) {
        if (sources == null || sources.isEmpty()) {
            throw new IllegalArgumentException("Список источников для опроса пуст");
        }
        if (maxConcurrentTasks < 1) {
            throw new IllegalArgumentException("Максимальное число потоков (n) должно быть не меньше 1");
        }
        if (intervalSeconds < 0) {
            throw new IllegalArgumentException("Интервал опроса (t) не может быть отрицательным");
        }

        this.sources = sources;
        this.formatChoice = formatChoice;
        this.intervalSeconds = intervalSeconds;
        this.aggregatorService = aggregatorService;
        this.filename = AggregatorService.filenameFor(formatChoice);
        this.executor = Executors.newScheduledThreadPool(maxConcurrentTasks);
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        Runtime.getRuntime().addShutdownHook(shutdownHook);
        for (ApiSource source : sources) {
            scheduleNext(source, 0);
        }
    }


    public void stop() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        try {
            Runtime.getRuntime().removeShutdownHook(shutdownHook);
        } catch (IllegalStateException ignored) {
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getErrorCount() {
        return errorCount.get();
    }

    private void scheduleNext(ApiSource source, long delaySeconds) {
        if (!running.get()) {
            return;
        }
        try {
            executor.schedule(() -> pollOnce(source), delaySeconds, TimeUnit.SECONDS);
        } catch (RejectedExecutionException e) {
        }
    }

    private void pollOnce(ApiSource source) {
        if (!running.get()) {
            return;
        }
        try {
            DataWrapper<?> wrapper = source.fetch();
            aggregatorService.saveWrapper(wrapper, formatChoice, filename, true);
            successCount.incrementAndGet();
            System.out.println("✓ [" + source.getDisplayName() + "] опрошен, сохранено в " + filename);
        } catch (IOException e) {
            errorCount.incrementAndGet();
            System.err.println("✗ [" + source.getDisplayName() + "]: " + e.getMessage());
        } finally {
            scheduleNext(source, intervalSeconds);
        }
    }
}
