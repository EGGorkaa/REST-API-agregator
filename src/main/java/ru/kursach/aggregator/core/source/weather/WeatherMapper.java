package ru.kursach.aggregator.core.source.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kursach.aggregator.core.http.ApiException;
import ru.kursach.aggregator.core.model.DataRecord;
import ru.kursach.aggregator.core.source.JsonSupport;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WeatherMapper {
    private final ObjectMapper objectMapper;

    public WeatherMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<DataRecord> map(String json, Map<String, String> requestParams,
                                String title, Instant fetchedAt) {
        JsonNode root = JsonSupport.parse(objectMapper, json, "weather");

        JsonNode current = root.path("current");
        if (!current.isObject()) {
            throw new ApiException("Weather response has no 'current' object");
        }
        JsonNode units = root.path("current_units");

        JsonNode temperature = current.path("temperature_2m");
        Double value = temperature.isNumber() ? temperature.asDouble() : null;
        String unit = units.path("temperature_2m").asText(null);

        Map<String, String> details = new LinkedHashMap<>();
        JsonSupport.putIfPresent(details, "observedAt", current.path("time"));
        JsonSupport.putIfPresent(details, "windSpeed", current.path("wind_speed_10m"));
        JsonSupport.putIfPresent(details, "windSpeedUnit", units.path("wind_speed_10m"));
        JsonSupport.putIfPresent(details, "humidity", current.path("relative_humidity_2m"));
        JsonSupport.putIfPresent(details, "humidityUnit", units.path("relative_humidity_2m"));
        JsonSupport.putIfPresent(details, "timezone", root.path("timezone"));
        JsonSupport.putIfPresent(details, "elevation", root.path("elevation"));

        return List.of(new DataRecord("weather", requestParams, fetchedAt, title, value, unit, details));
    }
}