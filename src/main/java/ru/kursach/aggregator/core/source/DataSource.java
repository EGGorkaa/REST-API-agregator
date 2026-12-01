package ru.kursach.aggregator.core.source;

import ru.kursach.aggregator.core.model.DataRecord;

import java.util.List;
import java.util.Map;

public interface DataSource {
    String name();

    List<DataRecord> fetch(Map<String, String> params);
}