package ru.course.aggregator.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.course.aggregator.http.ApiHttpClient;
import ru.course.aggregator.model.AggregatedRecord;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class WeatherSource implements DataSource {

    private final ApiHttpClient http;
    private final ObjectMapper mapper;

    public WeatherSource(ApiHttpClient http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    @Override
    public String name() {
        return "weather";
    }

    @Override
    public List<AggregatedRecord> fetch(Map<String, String> o) throws Exception {

        String lat = o.getOrDefault("latitude", "55.75");
        String lon = o.getOrDefault("longitude", "37.61");

        String url = "https://api.open-meteo.com/v1/forecast?latitude="
                + enc(lat)
                + "&longitude="
                + enc(lon)
                + "&current=temperature_2m,wind_speed_10m&timezone=auto";

        JsonNode root = mapper.readTree(http.get(url));
        JsonNode cur = root.path("current");

        if (cur.isMissingNode() || cur.isNull()) {
            throw new IllegalStateException(
                    "В ответе Open-Meteo нет current"
            );
        }

        String wind = cur.path("wind_speed_10m").asText();

        return List.of(
                new AggregatedRecord(
                        name(),
                        "current-" + lat + "-" + lon,
                        "Текущая погода",
                        cur.path("temperature_2m").asText(),
                        root.path("current_units")
                                .path("temperature_2m")
                                .asText("°C"),
                        "Ветер: " + wind + " "
                                + root.path("current_units")
                                        .path("wind_speed_10m")
                                        .asText("km/h"),
                        Instant.now(),
                        Map.of(
                                "latitude", lat,
                                "longitude", lon,
                                "windSpeed", wind,
                                "apiTime", cur.path("time").asText("")
                        )
                )
        );
    }

    private String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
