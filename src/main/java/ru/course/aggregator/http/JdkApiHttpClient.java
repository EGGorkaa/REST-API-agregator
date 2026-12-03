package ru.course.aggregator.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

public class JdkApiHttpClient implements ApiHttpClient {

    private final HttpClient client;

    public JdkApiHttpClient(HttpClient client) {
        this.client = Objects.requireNonNull(
                client,
                "HTTP-клиент не должен быть null"
        );
    }

    @Override
    public String get(String url) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("User-Agent", "JavaCourseRestAggregator/1.0")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new ApiHttpException(
                    response.statusCode(),
                    response.body()
            );
        }

        return response.body();
    }
}
