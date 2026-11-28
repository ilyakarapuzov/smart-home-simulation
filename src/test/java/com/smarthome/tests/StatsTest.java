package com.smarthome.tests;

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

import static com.smarthome.tests.AllTests.check;

public class StatsTest {
    public static void run() throws IOException {
        Device heater = DeviceFactory.create("heater", "h1", 1500);
        heater.turnOn();
        EnergyStats stats = new EnergyStats();
        stats.recordHour(0, List.of(heater));
        stats.recordHour(1, List.of(heater));
        check(Math.abs(stats.getTotalKwh() - 3.0) < 0.001, "1500 Вт за 2 часа должно быть 3.0 кВт*ч");

        List<Sensor> sensors = List.of(
                SensorFactory.create("temp", "t1"),
                SensorFactory.create("light", "l1"),
                SensorFactory.create("motion", "m1")
        );
        List<Device> devices = List.of(
                DeviceFactory.create("lamp", "lamp1"),
                DeviceFactory.create("heater", "heater1"),
                DeviceFactory.create("ac", "ac1")
        );

        EventLogger logger = new EventLogger(false, false);
        RuleEngine engine = new RuleEngine(Path.of("rules.txt"), devices, logger::log);
        for (Sensor s : sensors) {
            s.addObserver(engine);
            s.addObserver(logger);
        }
        EnvironmentEmulator emu = new EnvironmentEmulator(sensors, devices);
        EnergyStats dayStats = new EnergyStats();

        while (!emu.isDayDone()) {
            int h = emu.getHour();
            emu.step();
            dayStats.recordHour(h, devices);
        }

        check(dayStats.getTotalKwh() > 0, "Суточное потребление должно быть больше 0");
        check(logger.getEntries().size() > 70, "В журнале должны быть записи датчиков и событий за 24 часа");

        Path tmpDir = Files.createTempDirectory("smarthome_test_");
        try {
            Path logFile = tmpDir.resolve("events.log");
            Path repFile = tmpDir.resolve("report.txt");
            logger.saveToFile(logFile);
            dayStats.saveReport(repFile, devices);
            check(Files.exists(logFile) && Files.exists(repFile), "Файлы журнала и отчета должны сохраняться");
        } finally {
            Files.deleteIfExists(tmpDir.resolve("events.log"));
            Files.deleteIfExists(tmpDir.resolve("report.txt"));
            Files.deleteIfExists(tmpDir);
        }
    }
}
