package ru.course.aggregator.storage;

import ru.course.aggregator.model.AggregatedRecord;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface Storage {

    void write(
            Path file,
            List<AggregatedRecord> records,
            boolean append
    ) throws IOException;

    List<AggregatedRecord> read(Path file) throws IOException;
}