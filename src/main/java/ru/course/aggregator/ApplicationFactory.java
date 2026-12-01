package ru.course.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import ru.course.aggregator.cli.CliApplication;
import ru.course.aggregator.http.ApiHttpClient;
import ru.course.aggregator.http.JdkApiHttpClient;
import ru.course.aggregator.service.AggregationService;
import ru.course.aggregator.source.*;
import ru.course.aggregator.storage.*;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

public final class ApplicationFactory {

    private ApplicationFactory() {
    }

    public static CliApplication create() {

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        ApiHttpClient http = new JdkApiHttpClient(client);

        Storage json = new JsonStorage(mapper);
        Storage csv = new CsvStorage();

        List<DataSource> sources = List.of(
                new WeatherSource(http, mapper),
                new CryptoSource(http, mapper),
                new GeoSource(http, mapper)
        );

        return new CliApplication(
                new AggregationService(sources, json, csv)
        );
    }
}
