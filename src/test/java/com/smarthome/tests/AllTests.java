package com.smarthome.tests;

public class AllTests {
    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws Exception {
        ArchitectTest.run();
        System.out.println("PASS: ArchitectTest");
        System.out.println("Все тесты модуля 1 пройдены успешно.");
    }
}
