package ru.kursach.aggregator.core.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class JdkApiHttpClient implements ApiHttpClient {
    private final HttpClient client;
    private final Duration timeout;

    public JdkApiHttpClient(HttpClient client, Duration timeout) {
        this.client = client;
        this.timeout = timeout;
    }

    @Override
    public String get(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(timeout)
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                throw new ApiException("HTTP " + status + " for " + url);
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException("I/O error for " + url + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // не глотаем сигнал прерывания
            throw new ApiException("Interrupted while requesting " + url, e);
        }
    }
}