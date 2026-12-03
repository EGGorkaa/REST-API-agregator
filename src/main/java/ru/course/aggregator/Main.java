package ru.course.aggregator;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {
            ApplicationFactory.create().run(args);

        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка аргументов: " + e.getMessage());

        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Выполнение программы было прервано.");
        }
    }
}