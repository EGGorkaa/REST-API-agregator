package ru.course.aggregator.source;

import java.io.IOException;

public class ApiDataException extends IOException {

    public ApiDataException(String message) {
        super(message);
    }
}
