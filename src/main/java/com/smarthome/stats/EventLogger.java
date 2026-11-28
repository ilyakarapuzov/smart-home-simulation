package com.smarthome.stats;

import com.smarthome.core.SensorObserver;
import com.smarthome.core.SensorReading;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EventLogger implements SensorObserver {
    private final List<String> entries = new ArrayList<>();
    private final boolean printToConsole;
    private final boolean printSensorReadings;

    public EventLogger(boolean printToConsole, boolean printSensorReadings) {
        this.printToConsole = printToConsole;
        this.printSensorReadings = printSensorReadings;
    }

    @Override
    public void onUpdate(SensorReading reading) {
        String line = String.format("[%02d:00] Датчик %s (%s) = %.1f",
                reading.hour, reading.sensorId, reading.type, reading.value);
        entries.add(line);
        if (printToConsole && printSensorReadings) {
            System.out.println(line);
        }
    }

    public void log(int hour, String message) {
        String line = String.format("[%02d:00] %s", hour, message);
        entries.add(line);
        if (printToConsole) {
            System.out.println(line);
        }
    }

    public List<String> getEntries() {
        return entries;
    }

    public void saveToFile(Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, entries);
    }
}
