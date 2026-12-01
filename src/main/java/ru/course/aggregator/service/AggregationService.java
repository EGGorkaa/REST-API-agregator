package ru.course.aggregator.service;

import ru.course.aggregator.model.AggregatedRecord;
import ru.course.aggregator.source.DataSource;
import ru.course.aggregator.storage.Storage;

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
    ) throws Exception {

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
                List<AggregatedRecord> got = source.fetch(options);
                all.addAll(got);

                System.out.println(
                        "Источник " + source.name()
                                + ": получено записей — " + got.size()
                );

            } catch (Exception e) {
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
                    mode.equalsIgnoreCase("append")
            );

            System.out.println(
                    "Сохранено записей: " + all.size()
                            + " -> " + file.toAbsolutePath()
            );
        }

        if (all.isEmpty() && !errors.isEmpty()) {
            throw new IllegalStateException(
                    String.join(" | ", errors)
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
    ) throws Exception {

        return storage(format).read(file);
    }

    private Storage storage(String f) {

        return switch (f.toLowerCase()) {
            case "json" -> json;
            case "csv" -> csv;
            default -> throw new IllegalArgumentException(
                    "Формат: json или csv"
            );
        };
    }
}
