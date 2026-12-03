package ru.course.aggregator.http;

import java.io.IOException;

public class ApiHttpException extends IOException {

    private final int statusCode;
    private final String responseBody;

    public ApiHttpException(int statusCode, String responseBody) {
        super("HTTP " + statusCode + ": " + responseBody);

        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
