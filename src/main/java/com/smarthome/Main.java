package com.smarthome;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceFactory;
import com.smarthome.core.Sensor;
import com.smarthome.core.SensorFactory;
import com.smarthome.demo.NewDeviceDemo;
import com.smarthome.emulator.EnvironmentEmulator;
import com.smarthome.rules.Rule;
import com.smarthome.rules.RuleEngine;
import com.smarthome.stats.EnergyStats;
import com.smarthome.stats.EventLogger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final Path RULES_FILE = Path.of("rules.txt");
    private static final Path EVENTS_LOG = Path.of("reports/events.log");
    private static final Path DAILY_REPORT = Path.of("reports/daily_report.txt");

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--demo")) {
            runFullDay();
            return;
        }
        if (args.length > 0 && args[0].equals("--step")) {
            runStepMode();
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.println("Система умного дома (симуляция)");
        System.out.println("1 - Прогон суток (24 часа) и отчет");
        System.out.println("2 - Пошаговый режим (для проверки правки rules.txt на лету)");
        System.out.println("3 - Демо добавления нового устройства без правки старых классов");
        System.out.print("Выбор: ");
        String choice = sc.hasNextLine() ? sc.nextLine().trim() : "1";

        if (choice.equals("2")) {
            runStepMode();
        } else if (choice.equals("3")) {
            NewDeviceDemo.run();
        } else {
            runFullDay();
        }
    }

    private static List<Sensor> defaultSensors() {
        return List.of(
                SensorFactory.create("temp", "temp1"),
                SensorFactory.create("light", "light1"),
                SensorFactory.create("motion", "motion1")
        );
    }

    private static List<Device> defaultDevices() {
        return List.of(
                DeviceFactory.create("lamp", "lamp1"),
                DeviceFactory.create("heater", "heater1"),
                DeviceFactory.create("ac", "ac1")
        );
    }

    private static RuleEngine wireEngine(List<Sensor> sensors, List<Device> devices, EventLogger logger) {
        RuleEngine engine = new RuleEngine(RULES_FILE, devices, logger::log);
        for (Sensor s : sensors) {
            s.addObserver(engine);
            s.addObserver(logger);
        }
        return engine;
    }

    public static void runFullDay() throws IOException {
        List<Sensor> sensors = defaultSensors();
        List<Device> devices = defaultDevices();
        EventLogger logger = new EventLogger(true, false);
        wireEngine(sensors, devices, logger);

        EnvironmentEmulator emulator = new EnvironmentEmulator(sensors, devices);
        EnergyStats stats = new EnergyStats();

        while (!emulator.isDayDone()) {
            int curHour = emulator.getHour();
            emulator.step();
            stats.recordHour(curHour, devices);
        }

        String report = stats.buildReport(devices);
        System.out.println();
        System.out.println(report);

        logger.saveToFile(EVENTS_LOG);
        stats.saveReport(DAILY_REPORT, devices);
        System.out.println("Сохранено в " + EVENTS_LOG + " и " + DAILY_REPORT);
    }

    private static void runStepMode() throws IOException {
        List<Sensor> sensors = defaultSensors();
        List<Device> devices = defaultDevices();
        EventLogger logger = new EventLogger(true, false);
        RuleEngine engine = wireEngine(sensors, devices, logger);

        EnvironmentEmulator emulator = new EnvironmentEmulator(sensors, devices);
        EnergyStats stats = new EnergyStats();
        Scanner sc = new Scanner(System.in);

        System.out.println("Команды: step [n], status, rules, reload, run24, exit");
        printStatus(emulator, devices, stats);

        while (true) {
            System.out.printf("[%02d:00]> ", emulator.getHour());
            if (!sc.hasNextLine()) {
                break;
            }
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                if (cmd.equals("exit")) {
                    break;
                } else if (cmd.equals("step")) {
                    int n = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
                    for (int i = 0; i < n && !emulator.isDayDone(); i++) {
                        int h = emulator.getHour();
                        emulator.step();
                        stats.recordHour(h, devices);
                    }
                    printStatus(emulator, devices, stats);
                } else if (cmd.equals("status")) {
                    printStatus(emulator, devices, stats);
                } else if (cmd.equals("rules")) {
                    for (Rule r : engine.getRules()) {
                        System.out.println("  " + r.raw);
                    }
                } else if (cmd.equals("reload")) {
                    engine.reloadIfChanged(emulator.getHour());
                } else if (cmd.equals("run24")) {
                    while (!emulator.isDayDone()) {
                        int h = emulator.getHour();
                        emulator.step();
                        stats.recordHour(h, devices);
                    }
                    System.out.println(stats.buildReport(devices));
                    logger.saveToFile(EVENTS_LOG);
                    stats.saveReport(DAILY_REPORT, devices);
                    break;
                } else {
                    System.out.println("Неизвестная команда");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ожидалось число после команды step");
            }
        }
    }

    private static void printStatus(EnvironmentEmulator emu, List<Device> devices, EnergyStats stats) {
        System.out.printf(Locale.US, "Среда: temp=%.1f C, light=%.0f lx, motion=%.0f, энергии=%.3f кВт*ч%n",
                emu.getTemp(), emu.getLight(), emu.getMotion(), stats.getTotalKwh());
        for (Device d : devices) {
            System.out.println("  " + d.getId() + " (" + d.getType() + "): " + (d.isOn() ? "ON" : "OFF"));
        }
    }
}
