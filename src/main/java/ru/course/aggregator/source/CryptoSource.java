package ru.course.aggregator.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.course.aggregator.http.ApiHttpClient;
import ru.course.aggregator.model.AggregatedRecord;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CryptoSource implements DataSource {

    private final ApiHttpClient http;
    private final ObjectMapper mapper;

    public CryptoSource(ApiHttpClient http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    @Override
    public String name() {
        return "crypto";
    }

    @Override
    public List<AggregatedRecord> fetch(Map<String, String> o) throws Exception {

        String coins = o.getOrDefault("coins", "bitcoin,ethereum");
        String currency = o.getOrDefault("currency", "usd").toLowerCase();

        String url = "https://api.coingecko.com/api/v3/simple/price?ids="
                + URLEncoder.encode(coins, StandardCharsets.UTF_8)
                + "&vs_currencies="
                + URLEncoder.encode(currency, StandardCharsets.UTF_8);

        JsonNode root = mapper.readTree(http.get(url));

        List<AggregatedRecord> out = new ArrayList<>();

        var fields = root.fields();

        while (fields.hasNext()) {

            var e = fields.next();
            JsonNode price = e.getValue().path(currency);

            if (!price.isMissingNode() && !price.isNull()) {

                out.add(new AggregatedRecord(
                        name(),
                        e.getKey(),
                        e.getKey(),
                        price.asText(),
                        currency.toUpperCase(),
                        "Текущая цена криптовалюты",
                        Instant.now(),
                        Map.of("currency", currency)
                ));
            }
        }

        if (out.isEmpty()) {
            throw new IllegalStateException(
                    "CoinGecko не вернул цены; проверьте coins/currency"
            );
        }

        return out;
    }
}
