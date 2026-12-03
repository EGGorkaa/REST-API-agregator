package ru.course.aggregator.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.course.aggregator.model.AggregatedRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage implements Storage {

    private final ObjectMapper mapper;

    private static final TypeReference<List<AggregatedRecord>> TYPE =
            new TypeReference<>() {
            };

    public JsonStorage(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void write(
            Path file,
            List<AggregatedRecord> records,
            boolean append
    ) throws IOException {

        List<AggregatedRecord> all = new ArrayList<>();

        if (append && Files.exists(file) && Files.size(file) > 0) {
            all.addAll(read(file));
        }

        all.addAll(records);

        Path parent = file.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(file.toFile(), all);
    }

    @Override
    public List<AggregatedRecord> read(Path file) throws IOException {

        if (!Files.exists(file) || Files.size(file) == 0) {
            return new ArrayList<>();
        }

        return mapper.readValue(file.toFile(), TYPE);
    }
}