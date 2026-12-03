package ru.course.aggregator.cli;

import ru.course.aggregator.model.AggregatedRecord;
import ru.course.aggregator.service.AggregationService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CliApplication {

    private final AggregationService service;

    public CliApplication(AggregationService service) {
        this.service = service;
    }

    public void run(String[] args) throws IOException, InterruptedException {

        if (args.length == 0
                || args[0].equalsIgnoreCase("help")
                || args[0].equalsIgnoreCase("--help")) {

            help();
            return;
        }

        String command = args[0].toLowerCase(Locale.ROOT);

        if (!command.equals("fetch") && !command.equals("read")) {
            throw new IllegalArgumentException(
                    "Неизвестная команда: " + command
                            + ". Доступные команды: fetch, read"
            );
        }

        Map<String, String> parameters = parse(args);

        validateOptions(command, parameters);

        String format = required(parameters, "format")
                .toLowerCase(Locale.ROOT);

        if (!format.equals("json") && !format.equals("csv")) {
            throw new IllegalArgumentException(
                    "Неверный формат файла: " + format
                            + ". Допустимые форматы: json, csv"
            );
        }

        Path file = Path.of(required(parameters, "file"));

        if (command.equals("fetch")) {
            fetch(parameters, format, file);
        } else {
            read(parameters, format, file);
        }
    }

    private void fetch(
            Map<String, String> parameters,
            String format,
            Path file
    ) throws IOException, InterruptedException {

        String apiParameter = parameters.getOrDefault(
                "apis",
                "weather,crypto,geo"
        );

        List<String> apis = Arrays.stream(apiParameter.split(",", -1))
                .map(String::trim)
                .toList();

        if (apis.isEmpty() || apis.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException(
                    "Список API пуст или содержит пустое название"
            );
        }

        String mode = parameters.getOrDefault(
                "mode",
                "create"
        ).toLowerCase(Locale.ROOT);

        if (!mode.equals("create") && !mode.equals("append")) {
            throw new IllegalArgumentException(
                    "Неверный режим: " + mode
                            + ". Допустимые режимы: create, append"
            );
        }

        service.fetch(apis, format, mode, file, parameters);
    }

    private void read(
            Map<String, String> parameters,
            String format,
            Path file
    ) throws IOException {

        List<AggregatedRecord> records = service.read(format, file);

        String api = parameters.get("api");

        if (api != null) {

            if (api.isBlank()) {
                throw new IllegalArgumentException(
                        "Параметр --api не должен быть пустым"
                );
            }

            records = records.stream()
                    .filter(record -> record.source().equalsIgnoreCase(api))
                    .toList();
        }

        System.out.println("Прочитано записей: " + records.size());

        for (AggregatedRecord record : records) {
            System.out.printf(
                    "[%s] %s | %s %s | %s | %s%n",
                    record.source(),
                    record.title(),
                    record.value(),
                    record.unit(),
                    record.description(),
                    record.fetchedAt()
            );
        }
    }

    private Map<String, String> parse(String[] args) {

        Map<String, String> parameters = new LinkedHashMap<>();

        for (int i = 1; i < args.length; i++) {

            String key = args[i];

            if (!key.startsWith("--") || key.length() == 2) {
                throw new IllegalArgumentException(
                        "Ожидался параметр вида --название: " + key
                );
            }

            if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                throw new IllegalArgumentException(
                        "Не указано значение параметра " + key
                );
            }

            String parameterName = key.substring(2)
                    .toLowerCase(Locale.ROOT);

            if (parameters.containsKey(parameterName)) {
                throw new IllegalArgumentException(
                        "Параметр указан несколько раз: " + key
                );
            }

            parameters.put(parameterName, args[++i]);
        }

        return parameters;
    }

    private void validateOptions(
            String command,
            Map<String, String> parameters
    ) {

        Set<String> allowedOptions;

        if (command.equals("fetch")) {
            allowedOptions = Set.of(
                    "apis",
                    "format",
                    "mode",
                    "file",
                    "latitude",
                    "longitude",
                    "currency",
                    "coins",
                    "query"
            );
        } else {
            allowedOptions = Set.of(
                    "format",
                    "file",
                    "api"
            );
        }

        for (String parameter : parameters.keySet()) {
            if (!allowedOptions.contains(parameter)) {
                throw new IllegalArgumentException(
                        "Неизвестный параметр: --" + parameter
                );
            }
        }
    }

    private String required(
            Map<String, String> parameters,
            String key
    ) {

        String value = parameters.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Необходимо указать параметр --" + key
            );
        }

        return value;
    }

    private void help() {

        System.out.println(
                "REST Data Aggregator — этап 1\n"
                        + "\n"
                        + "Получение данных:\n"
                        + "fetch --apis weather,crypto,geo "
                        + "--format json|csv "
                        + "--mode create|append "
                        + "--file путь\n"
                        + "\n"
                        + "Чтение данных:\n"
                        + "read --format json|csv "
                        + "--file путь "
                        + "[--api weather|crypto|geo]\n"
                        + "\n"
                        + "Дополнительные параметры получения данных:\n"
                        + "--latitude 55.75 --longitude 37.61 "
                        + "--currency usd --coins bitcoin,ethereum "
                        + "--query Berlin"
        );
    }
}