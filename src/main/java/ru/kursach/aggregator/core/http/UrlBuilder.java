package ru.kursach.aggregator.core.http;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

public final class UrlBuilder {
    private UrlBuilder() {
    }

    public static String build(String baseUrl, Map<String, String> params) {
        if (params.isEmpty()) {
            return baseUrl;
        }
        String query = params.entrySet().stream()
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
        return baseUrl + "?" + query;
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}