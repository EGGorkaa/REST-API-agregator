package ru.course.aggregator.cli;

public class CliException extends IllegalArgumentException {

    public CliException(String message) {
        super(message);
    }
}