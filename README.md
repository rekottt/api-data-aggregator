# API Data Aggregator

Консольное приложение на Java: получает данные из нескольких открытых API и сохраняет их в JSON или CSV.

## Возможности

- Три источника: погода в Санкт-Петербурге ([Open-Meteo](https://open-meteo.com)), курсы валют ([ExchangeRate-API](https://www.exchangerate-api.com)), случайные пользователи ([RandomUser](https://randomuser.me)).
- Разовый и периодический опрос в нескольких потоках (`ScheduledExecutorService`).
- Сохранение в JSON (по объекту в строке) или CSV, с дозаписью.
- Интерактивное меню и запуск с аргументами командной строки.

## Технологии

Java 25, Maven, OkHttp, Jackson, JUnit 5, Mockito, JaCoCo.

## Запуск

Нужны JDK 25 и Maven.

```bash
mvn package
java -jar target/coursework.jar               # интерактивное меню
java -jar target/coursework.jar 1,2 1 false   # разовый опрос
java -jar target/coursework.jar 1,2,3 2 true 3 10   # периодический опрос
```

Аргументы: ID источников, формат (1 — JSON, 2 — CSV), дозапись (`true`/`false`), число потоков, интервал в секундах. Остановка периодического опроса: `Ctrl+C`.

## Тесты

```bash
mvn test      # модульные тесты и отчёт о покрытии
mvn verify    # дополнительно проверка покрытия (не менее 70% строк)
```

Отчёт: `target/site/jacoco/index.html`. Из проверки порога исключены `Main`, `ConsoleUI` и пакет `source`.

## Структура

```
src/main/java/org/example
├── source/    источники API
├── service/   запросы, агрегация, периодический опрос
├── io/        чтение и запись файлов
├── model/     модели ответов
└── ui/        консольный интерфейс и проверка ввода
```
