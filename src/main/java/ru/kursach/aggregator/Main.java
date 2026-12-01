package ru.kursach.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kursach.aggregator.core.http.JdkApiHttpClient;
import ru.kursach.aggregator.core.source.weather.WeatherMapper;
import ru.kursach.aggregator.core.source.weather.WeatherSource;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        var client = new JdkApiHttpClient(HttpClient.newHttpClient(), Duration.ofSeconds(10));
        var source = new WeatherSource(client, new WeatherMapper(new ObjectMapper()), Clock.systemUTC());
        source.fetch(Map.of()).forEach(System.out::println);
    }
}