package ru.course.aggregator.http;

import java.io.IOException;

public interface ApiHttpClient {

    String get(String url) throws IOException, InterruptedException;
}
