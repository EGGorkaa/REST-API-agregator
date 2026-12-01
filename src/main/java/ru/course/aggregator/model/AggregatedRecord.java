package ru.course.aggregator.model;

import java.time.Instant;
import java.util.Map;

public record AggregatedRecord(
        String source,
        String externalId,
        String title,
        String value,
        String unit,
        String description,
        Instant fetchedAt,
        Map<String, String> metadata
) {
}
