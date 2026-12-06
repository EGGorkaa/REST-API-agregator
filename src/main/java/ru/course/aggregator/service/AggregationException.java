package ru.course.aggregator.service;

import java.io.IOException;

public class AggregationException extends IOException {

    public AggregationException(String message) {
        super(message);
    }
}