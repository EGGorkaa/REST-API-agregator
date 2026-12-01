package ru.course.aggregator.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.course.aggregator.http.ApiHttpClient;
import ru.course.aggregator.model.AggregatedRecord;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GeoSource implements DataSource {

    private final ApiHttpClient http;
    private final ObjectMapper mapper;

    public GeoSource(ApiHttpClient http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    @Override
    public String name() {
        return "geo";
    }

    @Override
    public List<AggregatedRecord> fetch(Map<String, String> o) throws Exception {

        String query = o.getOrDefault("query", "Berlin");

        String url = "https://nominatim.openstreetmap.org/search?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&format=jsonv2&limit=5";

        JsonNode root = mapper.readTree(http.get(url));

        if (!root.isArray()) {
            throw new IllegalStateException(
                    "Некорректный ответ Nominatim"
            );
        }

        List<AggregatedRecord> out = new ArrayList<>();

        for (JsonNode p : root) {

            String lat = p.path("lat").asText("");
            String lon = p.path("lon").asText("");

            Map<String, String> meta = new LinkedHashMap<>();

            meta.put("latitude", lat);
            meta.put("longitude", lon);
            meta.put("type", p.path("type").asText(""));

            out.add(new AggregatedRecord(
                    name(),
                    p.path("place_id").asText(),
                    p.path("display_name").asText("Место"),
                    lat + ", " + lon,
                    "coordinates",
                    "Результат геопоиска",
                    Instant.now(),
                    meta
            ));
        }

        if (out.isEmpty()) {
            throw new IllegalStateException(
                    "Nominatim не нашёл: " + query
            );
        }

        return out;
    }
}
