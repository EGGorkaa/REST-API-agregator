package ru.kursach.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kursach.aggregator.core.http.JdkApiHttpClient;
import ru.kursach.aggregator.core.source.DataSource;
import ru.kursach.aggregator.core.source.books.BooksMapper;
import ru.kursach.aggregator.core.source.books.BooksSource;
import ru.kursach.aggregator.core.source.currency.CurrencyMapper;
import ru.kursach.aggregator.core.source.currency.CurrencySource;
import ru.kursach.aggregator.core.source.weather.WeatherMapper;
import ru.kursach.aggregator.core.source.weather.WeatherSource;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        var client = new JdkApiHttpClient(HttpClient.newHttpClient(), Duration.ofSeconds(20));
        var mapper = new ObjectMapper();
        var clock = Clock.systemUTC();

        List<DataSource> sources = List.of(
                new WeatherSource(client, new WeatherMapper(mapper), clock),
                new BooksSource(client, new BooksMapper(mapper), clock),
                new CurrencySource(client, new CurrencyMapper(mapper), clock));

        for (DataSource source : sources) {
            System.out.println("== " + source.name());
            source.fetch(Map.of()).forEach(System.out::println);
        }
    }
}