package ru.course.aggregator;

public class Main {

    public static void main(String[] args) {

        try {
            ApplicationFactory.create().run(args);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }
}
