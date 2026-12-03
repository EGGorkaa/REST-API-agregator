package ru.course.aggregator.source;

import ru.course.aggregator.model.AggregatedRecord;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface DataSource {

    String name();

    List<AggregatedRecord> fetch(
            Map<String, String> options
    ) throws IOException, InterruptedException;
}
