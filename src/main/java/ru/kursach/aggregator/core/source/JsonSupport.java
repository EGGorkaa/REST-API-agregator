package ru.kursach.aggregator.core.source;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kursach.aggregator.core.http.ApiException;

import java.util.Map;

public final class JsonSupport {
    private JsonSupport() {
    }

    public static JsonNode parse(ObjectMapper mapper, String json, String sourceName) {
        try {
            return mapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new ApiException("Invalid JSON from " + sourceName + " API", e);
        }
    }

    public static void putIfPresent(Map<String, String> map, String key, JsonNode node) {
        if (!node.isMissingNode() && !node.isNull()) {
            map.put(key, node.asText());
        }
    }
}