package ru.kursach.aggregator.core.source.weather;

import ru.kursach.aggregator.core.http.ApiHttpClient;
import ru.kursach.aggregator.core.http.UrlBuilder;
import ru.kursach.aggregator.core.model.DataRecord;
import ru.kursach.aggregator.core.source.DataSource;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WeatherSource implements DataSource {
    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String CURRENT_FIELDS = "temperature_2m,wind_speed_10m,relative_humidity_2m";

    private final ApiHttpClient httpClient;
    private final WeatherMapper mapper;
    private final Clock clock;

    public WeatherSource(ApiHttpClient httpClient, WeatherMapper mapper, Clock clock) {
        this.httpClient = httpClient;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public String name() {
        return "weather";
    }

    @Override
    public List<DataRecord> fetch(Map<String, String> params) {
        String city = params.getOrDefault("city", "Berlin");
        String latitude = params.getOrDefault("latitude", "52.52");
        String longitude = params.getOrDefault("longitude", "13.41");

        Map<String, String> query = new LinkedHashMap<>();
        query.put("latitude", latitude);
        query.put("longitude", longitude);
        query.put("current", CURRENT_FIELDS);

        String json = httpClient.get(UrlBuilder.build(BASE_URL, query));

        Map<String, String> effectiveParams = new LinkedHashMap<>();
        effectiveParams.put("city", city);
        effectiveParams.put("latitude", latitude);
        effectiveParams.put("longitude", longitude);

        return mapper.map(json, effectiveParams, city, clock.instant());
    }
}