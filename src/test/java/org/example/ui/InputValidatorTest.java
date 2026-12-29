package org.example.ui;

import org.example.model.DataWrapper;
import org.example.source.ApiSource;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    /** Простая тестовая заглушка источника, без сети и без Mockito. */
    private static class StubSource implements ApiSource {
        private final String id;
        private final String name;

        StubSource(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String getId() { return id; }

        @Override
        public String getDisplayName() { return name; }

        @Override
        public DataWrapper<?> fetch() throws IOException { return null; }
    }

    private InputValidator validatorFor(String simulatedInput) {
        Scanner scanner = new Scanner(simulatedInput);
        return new InputValidator(scanner);
    }

    @Test
    void readIntInRange_rejectsNonNumericThenAcceptsValid() {
        // "abc" -> не число, "99" -> вне диапазона, "3" -> валидно
        InputValidator validator = validatorFor("abc\n99\n3\n");
        redirectingStdout(() -> {
            int result = validator.readIntInRange("prompt: ", 1, 10);
            assertEquals(3, result);
        });
    }

    @Test
    void readIntInRange_rejectsEmptyLine() {
        InputValidator validator = validatorFor("\n5\n");
        redirectingStdout(() -> {
            int result = validator.readIntInRange("prompt: ", 1, 10);
            assertEquals(5, result);
        });
    }

    @Test
    void readPositiveInt_rejectsZeroAndNegative() {
        InputValidator validator = validatorFor("0\n-5\n7\n");
        redirectingStdout(() -> {
            int result = validator.readPositiveInt("prompt: ");
            assertEquals(7, result);
        });
    }

    @Test
    void readFormatChoice_onlyAcceptsOneOrTwo() {
        InputValidator validator = validatorFor("3\n0\n2\n");
        redirectingStdout(() -> {
            int result = validator.readFormatChoice("prompt: ");
            assertEquals(2, result);
        });
    }

    @Test
    void readNonEmptyLine_skipsBlankInput() {
        InputValidator validator = validatorFor("   \n\nhello\n");
        redirectingStdout(() -> {
            String result = validator.readNonEmptyLine("prompt: ");
            assertEquals("hello", result);
        });
    }

    @Test
    void readSourceSelection_dropsUnknownIdsButKeepsValidOnes() {
        Map<String, ApiSource> registry = new LinkedHashMap<>();
        registry.put("1", new StubSource("1", "Weather"));
        registry.put("2", new StubSource("2", "Currency"));

        InputValidator validator = validatorFor("9 1 2\n");
        redirectingStdout(() -> {
            List<ApiSource> result = validator.readSourceSelection("prompt: ", registry);
            assertEquals(2, result.size());
        });
    }

    @Test
    void readSourceSelection_reprompsWhenNothingValid() {
        Map<String, ApiSource> registry = new LinkedHashMap<>();
        registry.put("1", new StubSource("1", "Weather"));

        // "9" -> ничего валидного, повторный запрос -> "1" валиден
        InputValidator validator = validatorFor("9\n1\n");
        redirectingStdout(() -> {
            List<ApiSource> result = validator.readSourceSelection("prompt: ", registry);
            assertEquals(1, result.size());
            assertEquals("1", result.get(0).getId());
        });
    }

    /** Подавляет вывод в System.out на время выполнения — валидатор печатает подсказки, это не часть проверки. */
    private void redirectingStdout(Runnable action) {
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            action.run();
        } finally {
            System.setOut(original);
        }
    }
}
