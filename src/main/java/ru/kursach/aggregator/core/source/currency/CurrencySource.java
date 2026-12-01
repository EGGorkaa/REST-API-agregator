package ru.kursach.aggregator.core.source.currency;

import ru.kursach.aggregator.core.http.ApiHttpClient;
import ru.kursach.aggregator.core.http.UrlBuilder;
import ru.kursach.aggregator.core.model.DataRecord;
import ru.kursach.aggregator.core.source.DataSource;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CurrencySource implements DataSource {
    private static final String BASE_URL = "https://api.frankfurter.dev/v1/latest";

    private final ApiHttpClient httpClient;
    private final CurrencyMapper mapper;
    private final Clock clock;

    public CurrencySource(ApiHttpClient httpClient, CurrencyMapper mapper, Clock clock) {
        this.httpClient = httpClient;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public String name() {
        return "currency";
    }

    @Override
    public List<DataRecord> fetch(Map<String, String> params) {
        String base = params.getOrDefault("base", "EUR");
        String symbols = params.getOrDefault("symbols", "USD,GBP");

        Map<String, String> query = new LinkedHashMap<>();
        query.put("base", base);
        query.put("symbols", symbols);

        String json = httpClient.get(UrlBuilder.build(BASE_URL, query));

        Map<String, String> effectiveParams = new LinkedHashMap<>();
        effectiveParams.put("base", base);
        effectiveParams.put("symbols", symbols);

        return mapper.map(json, effectiveParams, clock.instant());
    }
}