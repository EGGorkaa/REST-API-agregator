package ru.kursach.aggregator.core.source.currency;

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

public class CurrencyMapper {
    private final ObjectMapper objectMapper;

    public CurrencyMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<DataRecord> map(String json, Map<String, String> requestParams, Instant fetchedAt) {
        JsonNode root = JsonSupport.parse(objectMapper, json, "currency");
        JsonNode rates = root.path("rates");
        if (!rates.isObject()) {
            throw new ApiException("Currency response has no 'rates' object");
        }
        String base = root.path("base").asText("");

        List<DataRecord> records = new ArrayList<>();
        for (Map.Entry<String, JsonNode> rate : rates.properties()) {
            JsonNode rateValue = rate.getValue();
            Double value = rateValue.isNumber() ? rateValue.asDouble() : null;

            Map<String, String> details = new LinkedHashMap<>();
            JsonSupport.putIfPresent(details, "base", root.path("base"));
            JsonSupport.putIfPresent(details, "rateDate", root.path("date"));
            JsonSupport.putIfPresent(details, "amount", root.path("amount"));

            records.add(new DataRecord("currency", requestParams, fetchedAt,
                    base + "/" + rate.getKey(), value, rate.getKey(), details));
        }
        return records;
    }
}