package org.example.ui;

import org.example.io.DataReader;
import org.example.service.AggregatorService;
import org.example.service.PollingService;
import org.example.source.ApiSource;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private final AggregatorService aggregatorService;
    private final DataReader dataReader;
    private final Map<String, ApiSource> registry;
    private final InputValidator input;
    private final Scanner scanner;

    private PollingService activePolling; // не более одного активного опроса за раз в интерактивном режиме

    public ConsoleUI(AggregatorService aggregatorService,
                     DataReader dataReader,
                     Map<String, ApiSource> registry) {
        this.aggregatorService = aggregatorService;
        this.dataReader = dataReader;
        this.registry = registry;
        this.scanner = new Scanner(System.in);
        this.input = new InputValidator(scanner);
    }

    public void run() {
        System.out.println("=== Агрегатор данных ===");

        boolean exit = false;
        while (!exit) {
            printMenu();
            int action = input.readIntInRange("Ваш выбор: ", 0, 6);

            switch (action) {
                case 1:
                    handleFetch(false);
                    break;
                case 2:
                    handleFetch(true);
                    break;
                case 3:
                    handleViewAll();
                    break;
                case 4:
                    handleViewBySource();
                    break;
                case 5:
                    handleStartPolling();
                    break;
                case 6:
                    handleStopPolling();
                    break;
                case 0:
                    handleExit();
                    exit = true;
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Выберите действие:");
        System.out.println("  1 - Получить данные из API один раз (новый файл)");
        System.out.println("  2 - Получить данные из API один раз (дозаписать в файл)");
        System.out.println("  3 - Вывести содержимое файла целиком");
        System.out.println("  4 - Вывести содержимое файла по конкретному источнику");
        System.out.println("  5 - Запустить периодический параллельный опрос");
        System.out.println("  6 - Остановить периодический опрос" +
            (activePolling != null && activePolling.isRunning() ? "" : " (сейчас не запущен)"));
        System.out.println("  0 - Выход");
    }

    private void handleFetch(boolean append) {
        List<ApiSource> selectedSources = input.readSourceSelection(
            "Выберите источники (через пробел, например: 1 2): ", registry);
        int formatChoice = input.readFormatChoice("Формат файла (1 - JSON, 2 - CSV): ");

        aggregatorService.fetchAndSave(selectedSources, formatChoice, append);
    }

    private void handleViewAll() {
        int formatChoice = input.readFormatChoice("Формат файла (1 - JSON, 2 - CSV): ");
        String filename = AggregatorService.filenameFor(formatChoice);
        try {
            List<String> lines = dataReader.readAllLines(filename);
            System.out.println("\n=== Содержимое файла: " + filename +
                " (" + lines.size() + " строк) ===");
            lines.forEach(System.out::println);
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }
    }

    private void handleViewBySource() {
        int formatChoice = input.readFormatChoice("Формат файла (1 - JSON, 2 - CSV): ");
        String filename = AggregatorService.filenameFor(formatChoice);

        System.out.println("Доступные источники для поиска:");
        for (ApiSource source : registry.values()) {
            System.out.println("  - " + source.getDisplayName());
        }
        String sourceName = input.readNonEmptyLine("Введите название источника: ");

        try {
            List<String> lines = dataReader.readBySource(filename, sourceName);
            if (lines.isEmpty()) {
                System.out.println("Записей от источника \"" + sourceName + "\" не найдено.");
            } else {
                System.out.println("\n=== Записи от источника: " + sourceName +
                    " (" + lines.size() + " строк) ===");
                lines.forEach(System.out::println);
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }
    }

    private void handleStartPolling() {
        if (activePolling != null && activePolling.isRunning()) {
            System.out.println("Опрос уже запущен. Сначала остановите его (действие 6).");
            return;
        }

        List<ApiSource> selectedSources = input.readSourceSelection(
            "Выберите источники для периодического опроса (через пробел): ", registry);
        int formatChoice = input.readFormatChoice("Формат файла (1 - JSON, 2 - CSV): ");
        int maxThreads = input.readPositiveInt("Максимальное число одновременных потоков (n): ");
        int intervalSeconds = input.readNonNegativeInt("Интервал опроса каждого источника в секундах (t): ");

        activePolling = new PollingService(selectedSources, formatChoice, maxThreads, intervalSeconds, aggregatorService);
        activePolling.start();
        System.out.println("Опрос запущен в фоне. Данные пишутся в " +
            AggregatorService.filenameFor(formatChoice) + ". Выберите действие 6, чтобы остановить.");
    }

    private void handleStopPolling() {
        if (activePolling == null || !activePolling.isRunning()) {
            System.out.println("Опрос сейчас не запущен.");
            return;
        }
        activePolling.stop();
        System.out.println("Опрос остановлен. Успешных запросов: " + activePolling.getSuccessCount() +
            ", ошибок: " + activePolling.getErrorCount() + ".");
    }

    private void handleExit() {
        if (activePolling != null && activePolling.isRunning()) {
            System.out.println("Останавливаю активный опрос перед выходом...");
            activePolling.stop();
        }
        System.out.println("Завершение работы.");
    }
}
