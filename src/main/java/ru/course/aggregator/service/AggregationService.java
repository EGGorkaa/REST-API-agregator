package ru.course.aggregator.service;

import ru.course.aggregator.model.AggregatedRecord;
import ru.course.aggregator.source.DataSource;
import ru.course.aggregator.storage.Storage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AggregationService {

    private final List<DataSource> sources;
    private final Storage json;
    private final Storage csv;

    public AggregationService(
            List<DataSource> sources,
            Storage json,
            Storage csv
    ) {
        this.sources = List.copyOf(sources);
        this.json = json;
        this.csv = csv;
    }

    public void fetch(
            List<String> names,
            String format,
            String mode,
            Path file,
            Map<String, String> options
    ) throws IOException, InterruptedException {

        List<AggregatedRecord> all = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (String name : names) {

            DataSource source = sources.stream()
                    .filter(s -> s.name().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);

            if (source == null) {
                errors.add("Неизвестный API: " + name);
                continue;
            }

            try {
                List<AggregatedRecord> records = source.fetch(options);
                all.addAll(records);

                System.out.println(
                        "Источник " + source.name()
                                + ": получено записей — " + records.size()
                );

            } catch (IOException e) {
                errors.add(source.name() + ": " + e.getMessage());

                System.err.println(
                        "Ошибка источника " + source.name()
                                + ": " + e.getMessage()
                );
            }
        }

        if (!all.isEmpty()) {
            storage(format).write(
                    file,
                    all,
                    "append".equalsIgnoreCase(mode)
            );

            System.out.println(
                    "Сохранено записей: " + all.size()
                            + " -> " + file.toAbsolutePath()
            );
        }

        if (all.isEmpty() && !errors.isEmpty()) {
            throw new IOException(
                    "Не удалось получить данные: "
                            + String.join(" | ", errors)
            );
        }

        if (!errors.isEmpty()) {
            System.err.println(
                    "Предупреждения: " + String.join(" | ", errors)
            );
        }
    }

    public List<AggregatedRecord> read(
            String format,
            Path file
    ) throws IOException {

        return storage(format).read(file);
    }

    private Storage storage(String format) {

        return switch (format.toLowerCase()) {
            case "json" -> json;
            case "csv" -> csv;
            default -> throw new IllegalArgumentException(
                    "Формат должен быть json или csv"
            );
        };
    }
}