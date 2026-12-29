package org.example.ui;

import org.example.source.ApiSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                System.out.println("Ошибка: ввод не может быть пустым. Введите число от " + min + " до " + max + ".");
                continue;
            }

            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Ошибка: значение должно быть от " + min + " до " + max + ". Получено: " + value);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: \"" + line + "\" не является целым числом. Повторите ввод.");
            }
        }
    }

    public int readPositiveInt(String prompt) {
        return readIntInRange(prompt, 1, Integer.MAX_VALUE);
    }

    public int readNonNegativeInt(String prompt) {
        return readIntInRange(prompt, 0, Integer.MAX_VALUE);
    }

    public String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Ошибка: ввод не может быть пустым.");
        }
    }

    public List<ApiSource> readSourceSelection(String prompt, Map<String, ApiSource> registry) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                System.out.println("Ошибка: нужно указать хотя бы один ID источника.");
                continue;
            }

            String[] tokens = line.split("\\s+");
            List<ApiSource> selected = new ArrayList<>();
            for (String token : tokens) {
                ApiSource source = registry.get(token);
                if (source != null) {
                    if (!selected.contains(source)) {
                        selected.add(source);
                    }
                } else {
                    System.out.println("  ⚠ Неизвестный ID источника: \"" + token + "\", пропускаем.");
                }
            }

            if (!selected.isEmpty()) {
                return selected;
            }
            System.out.println("Ошибка: не выбрано ни одного допустимого источника. Повторите ввод.");
        }
    }


    public int readFormatChoice(String prompt) {
        return readIntInRange(prompt, 1, 2);
    }
}
