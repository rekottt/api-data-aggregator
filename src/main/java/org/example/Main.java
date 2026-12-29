package org.example;

import org.example.io.DataReader;
import org.example.io.DataWriter;
import org.example.service.AggregatorService;
import org.example.service.ApiService;
import org.example.service.PollingService;
import org.example.source.ApiSource;
import org.example.source.CurrencySource;
import org.example.source.UserSource;
import org.example.source.WeatherSource;
import org.example.ui.ConsoleUI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class Main {

    public static void main(String[] args) {

        ApiService apiService = new ApiService();
        DataWriter dataWriter = new DataWriter();
        DataReader dataReader = new DataReader();
        AggregatorService aggregatorService = new AggregatorService(dataWriter);

        Map<String, ApiSource> registry = new LinkedHashMap<>();
        registry.put("1", new WeatherSource(apiService));  // Open-Meteo
        registry.put("2", new CurrencySource(apiService)); // ExchangeRate
        registry.put("3", new UserSource(apiService));     // RandomUser

        if (args.length > 0) {
            runAutomaticMode(args, aggregatorService, registry);
        } else {
            ConsoleUI ui = new ConsoleUI(aggregatorService, dataReader, registry);
            ui.run();
        }
    }

    private static void runAutomaticMode(String[] args,
                                          AggregatorService aggregatorService,
                                          Map<String, ApiSource> registry) {
        if (args.length != 3 && args.length != 5) {
            System.out.println("Ошибка: неверное количество аргументов.");
            printUsage();
            return;
        }

        List<ApiSource> sources = parseSources(args[0], registry);
        if (sources == null) {
            return; // сообщение об ошибке уже выведено
        }

        Integer formatChoice = parseIntInRange(args[1], 1, 2, "ФОРМАТ");
        if (formatChoice == null) {
            printUsage();
            return;
        }

        Boolean append = parseBoolean(args[2]);
        if (append == null) {
            System.out.println("Ошибка: ДОЗАПИСЬ должна быть true или false, получено: \"" + args[2] + "\".");
            printUsage();
            return;
        }

        if (args.length == 3) {
            System.out.println("Запуск в автоматическом режиме (один опрос каждого источника)...");
            aggregatorService.fetchAndSave(sources, formatChoice, append);
            return;
        }

        Integer maxThreads = parseIntInRange(args[3], 1, Integer.MAX_VALUE, "N (макс. число потоков)");
        Integer intervalSeconds = parseIntInRange(args[4], 0, Integer.MAX_VALUE, "T (интервал в секундах)");
        if (maxThreads == null || intervalSeconds == null) {
            printUsage();
            return;
        }

        System.out.println("Запуск в автоматическом режиме периодического опроса " +
            "(n=" + maxThreads + ", t=" + intervalSeconds + "с). Остановка — Ctrl+C.");

        PollingService polling = new PollingService(sources, formatChoice, maxThreads, intervalSeconds, aggregatorService);
        polling.start();


        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static List<ApiSource> parseSources(String idsArg, Map<String, ApiSource> registry) {
        String[] ids = idsArg.split(",");
        List<ApiSource> sources = new ArrayList<>();
        for (String rawId : ids) {
            String id = rawId.trim();
            ApiSource source = registry.get(id);
            if (source != null) {
                sources.add(source);
            } else {
                System.out.println("Предупреждение: неизвестный ID источника \"" + id + "\", пропускаем.");
            }
        }
        if (sources.isEmpty()) {
            System.out.println("Ошибка: не найдено ни одного допустимого источника среди: \"" + idsArg + "\".");
            printUsage();
            return null;
        }
        return sources;
    }

    private static Integer parseIntInRange(String value, int min, int max, String argName) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < min || parsed > max) {
                System.out.println("Ошибка: " + argName + " должно быть от " + min + " до " + max +
                    ", получено: " + parsed + ".");
                return null;
            }
            return parsed;
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: " + argName + " должно быть целым числом, получено: \"" + value + "\".");
            return null;
        }
    }

    private static Boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value.trim())) {
            return true;
        }
        if ("false".equalsIgnoreCase(value.trim())) {
            return false;
        }
        return null;
    }

    private static void printUsage() {
        System.out.println("Использование:");
        System.out.println("  Разовый опрос:      java -jar app.jar <API_IDs> <ФОРМАТ> <ДОЗАПИСЬ>");
        System.out.println("  Периодический опрос: java -jar app.jar <API_IDs> <ФОРМАТ> <ДОЗАПИСЬ> <N> <T>");
        System.out.println("    API_IDs  — ID источников через запятую: 1,2,3");
        System.out.println("    ФОРМАТ   — 1 (JSON) или 2 (CSV)");
        System.out.println("    ДОЗАПИСЬ — true или false");
        System.out.println("    N        — макс. число одновременно выполняемых задач (>=1)");
        System.out.println("    T        — интервал повторного опроса источника в секундах (>=0)");
        System.out.println("Пример разовый:      java -jar app.jar 1,2,3 1 false");
        System.out.println("Пример периодический: java -jar app.jar 1,2,3 1 false 3 10");
    }
}
