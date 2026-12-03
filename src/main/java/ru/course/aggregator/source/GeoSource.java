package ru.course.aggregator.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.course.aggregator.http.ApiHttpClient;
import ru.course.aggregator.model.AggregatedRecord;

import java.io.IOException;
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
    public List<AggregatedRecord> fetch(
            Map<String, String> options
    ) throws IOException, InterruptedException {

        String query = options.getOrDefault("query", "Berlin");

        String url = "https://nominatim.openstreetmap.org/search?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&format=jsonv2&limit=5";

        JsonNode root = mapper.readTree(http.get(url));

        if (!root.isArray()) {
            throw new ApiDataException(
                    "Некорректный ответ Nominatim"
            );
        }

        List<AggregatedRecord> records = new ArrayList<>();

        for (JsonNode place : root) {

            String lat = place.path("lat").asText("");
            String lon = place.path("lon").asText("");

            Map<String, String> metadata = new LinkedHashMap<>();

            metadata.put("latitude", lat);
            metadata.put("longitude", lon);
            metadata.put("type", place.path("type").asText(""));

            records.add(new AggregatedRecord(
                    name(),
                    place.path("place_id").asText(),
                    place.path("display_name").asText("Место"),
                    lat + ", " + lon,
                    "coordinates",
                    "Результат геопоиска",
                    Instant.now(),
                    metadata
            ));
        }

        if (records.isEmpty()) {
            throw new ApiDataException(
                    "Nominatim не нашёл: " + query
            );
        }

        return records;
    }
}
