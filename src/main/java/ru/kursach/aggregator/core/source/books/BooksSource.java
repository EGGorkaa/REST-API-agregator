package ru.kursach.aggregator.core.source.books;

import ru.kursach.aggregator.core.http.ApiHttpClient;
import ru.kursach.aggregator.core.http.UrlBuilder;
import ru.kursach.aggregator.core.model.DataRecord;
import ru.kursach.aggregator.core.source.DataSource;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BooksSource implements DataSource {
    private static final String BASE_URL = "https://openlibrary.org/search.json";
    private static final String FIELDS = "key,title,author_name,first_publish_year,edition_count";

    private final ApiHttpClient httpClient;
    private final BooksMapper mapper;
    private final Clock clock;

    public BooksSource(ApiHttpClient httpClient, BooksMapper mapper, Clock clock) {
        this.httpClient = httpClient;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public String name() {
        return "books";
    }

    @Override
    public List<DataRecord> fetch(Map<String, String> params) {
        String q = params.getOrDefault("q", "tolkien");
        String limit = params.getOrDefault("limit", "5");

        Map<String, String> query = new LinkedHashMap<>();
        query.put("q", q);
        query.put("limit", limit);
        query.put("fields", FIELDS);

        String json = httpClient.get(UrlBuilder.build(BASE_URL, query));

        Map<String, String> effectiveParams = new LinkedHashMap<>();
        effectiveParams.put("q", q);
        effectiveParams.put("limit", limit);

        return mapper.map(json, effectiveParams, clock.instant());
    }
}