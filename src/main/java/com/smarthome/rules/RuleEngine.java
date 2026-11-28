package com.smarthome.rules;

import com.smarthome.core.Device;
import com.smarthome.core.SensorObserver;
import com.smarthome.core.SensorReading;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class RuleEngine implements SensorObserver {
    private final Path rulesPath;
    private final Map<String, Device> devices = new HashMap<>();
    private final Map<String, Double> sensorValues = new HashMap<>();
    private final BiConsumer<Integer, String> logger;

    private List<Rule> rules = new ArrayList<>();
    private String lastText = "";
    private String lastAttemptedText = "";

    public RuleEngine(Path rulesPath, List<Device> deviceList, BiConsumer<Integer, String> logger) {
        this.rulesPath = rulesPath;
        this.logger = logger;
        for (Device d : deviceList) {
            devices.put(d.getId(), d);
        }
        reloadIfChanged(0);
    }

    public boolean reloadIfChanged(int hour) {
        if (rulesPath == null || !Files.exists(rulesPath)) {
            return false;
        }
        try {
            String text = Files.readString(rulesPath);
            if (text.equals(lastAttemptedText)) {
                return false;
            }
            lastAttemptedText = text;
            List<Rule> parsed = RuleParser.parse(text);
            this.rules = parsed;
            this.lastText = text;
            if (logger != null) {
                logger.accept(hour, "Правила загружены/обновлены (" + parsed.size() + " шт.)");
            }
            return true;
        } catch (Exception e) {
            if (logger != null) {
                logger.accept(hour, "Ошибка чтения правил (оставлены старые): " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public void onUpdate(SensorReading reading) {
        sensorValues.put(reading.type, reading.value);
        reloadIfChanged(reading.hour);
        applyRules(reading.hour);
    }

    public void applyRules(int hour) {
        for (Rule r : rules) {
            if (r.condition.check(sensorValues, hour)) {
                Device d = devices.get(r.deviceId);
                if (d == null) {
                    continue;
                }
                if (d.isOn() != r.turnOn) {
                    if (r.turnOn) {
                        d.turnOn();
                    } else {
                        d.turnOff();
                    }
                    if (logger != null) {
                        logger.accept(hour, "Сработало правило [" + r.name + "] -> "
                                + d.getId() + " " + (r.turnOn ? "ON" : "OFF"));
                    }
                }
            }
        }
    }

    public List<Rule> getRules() {
        return rules;
    }

    public String getLastLoadedText() {
        return lastText;
    }
}
