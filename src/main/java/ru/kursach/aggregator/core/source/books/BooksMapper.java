package ru.kursach.aggregator.core.source.books;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kursach.aggregator.core.http.ApiException;
import ru.kursach.aggregator.core.model.DataRecord;
import ru.kursach.aggregator.core.source.JsonSupport;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;
import java.util.stream.Collectors;

public class BooksMapper {
    private final ObjectMapper objectMapper;

    public BooksMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<DataRecord> map(String json, Map<String, String> requestParams, Instant fetchedAt) {
        JsonNode root = JsonSupport.parse(objectMapper, json, "books");
        JsonNode docs = root.path("docs");
        if (!docs.isArray()) {
            throw new ApiException("Books response has no 'docs' array");
        }

        List<DataRecord> records = new ArrayList<>();
        for (JsonNode doc : docs) {
            String title = doc.path("title").asText("");
            if (title.isBlank()) {
                continue; // запись без названия не имеет смысла
            }
            JsonNode year = doc.path("first_publish_year");
            Double value = year.isNumber() ? year.asDouble() : null;

            Map<String, String> details = new LinkedHashMap<>();
            JsonNode authors = doc.path("author_name");
            if (authors.isArray() && !authors.isEmpty()) {
                details.put("authors", StreamSupport.stream(authors.spliterator(), false)
                        .map(JsonNode::asText)
                        .collect(Collectors.joining(", ")));
            }
            JsonSupport.putIfPresent(details, "editionCount", doc.path("edition_count"));
            JsonSupport.putIfPresent(details, "key", doc.path("key"));
            JsonSupport.putIfPresent(details, "totalFound", root.path("numFound"));

            records.add(new DataRecord("books", requestParams, fetchedAt, title, value, "year", details));
        }
        return records;
    }
}