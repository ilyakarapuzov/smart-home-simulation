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

        EmulatorTest.run();
        System.out.println("PASS: EmulatorTest");

        RulesTest.run();
        System.out.println("PASS: RulesTest");

        StatsTest.run();
        System.out.println("PASS: StatsTest");

        System.out.println("Все тесты пройдены успешно.");
    }
}
