package com.smarthome.demo;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceFactory;
import com.smarthome.core.Sensor;
import com.smarthome.core.SensorFactory;
import com.smarthome.emulator.EnvironmentEmulator;
import com.smarthome.rules.RuleEngine;
import com.smarthome.stats.EnergyStats;
import com.smarthome.stats.EventLogger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class NewDeviceDemo {
    public static void main(String[] args) throws IOException {
        run();
    }

    public static void run() throws IOException {
        System.out.println("=== Демонстрация добавления нового устройства (Kettle) без изменения существующих классов ===");

        DeviceFactory.register("kettle", Kettle::new);

        List<Sensor> sensors = List.of(
                SensorFactory.create("temp", "temp1"),
                SensorFactory.create("light", "light1"),
                SensorFactory.create("motion", "motion1")
        );
        List<Device> devices = List.of(
                DeviceFactory.create("lamp", "lamp1"),
                DeviceFactory.create("heater", "heater1"),
                DeviceFactory.create("ac", "ac1"),
                DeviceFactory.create("kettle", "kettle1", 2000)
        );

        Path tmpRules = Files.createTempFile("demo_rules_", ".txt");
        try {
            String baseRules = Files.readString(Path.of("rules.txt"));
            String extra = "\nmorning_kettle | motion == 1 AND time 7..8 | kettle1 ON\n"
                    + "kettle_off | motion == 0 | kettle1 OFF\n";
            Files.writeString(tmpRules, baseRules + extra);

            EventLogger logger = new EventLogger(true, false);
            RuleEngine engine = new RuleEngine(tmpRules, devices, logger::log);
            for (Sensor s : sensors) {
                s.addObserver(engine);
                s.addObserver(logger);
            }

            EnvironmentEmulator emu = new EnvironmentEmulator(sensors, devices);
            EnergyStats stats = new EnergyStats();

            while (!emu.isDayDone()) {
                int h = emu.getHour();
                emu.step();
                stats.recordHour(h, devices);
            }

            System.out.println();
            System.out.println(stats.buildReport(devices));
        } finally {
            Files.deleteIfExists(tmpRules);
        }
    }
}
