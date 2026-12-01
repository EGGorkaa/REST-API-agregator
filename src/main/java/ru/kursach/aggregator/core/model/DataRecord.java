package ru.kursach.aggregator.core.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record DataRecord(
        String source,
        Map<String, String> requestParams,
        Instant fetchedAt,
        String title,
        Double value,
        String unit,
        Map<String, String> details
) {
    public DataRecord {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(fetchedAt, "fetchedAt");
        Objects.requireNonNull(title, "title");
        requestParams = requestParams == null ? Map.of() : Map.copyOf(requestParams);
        details = details == null ? Map.of() : Map.copyOf(details);
    }
}