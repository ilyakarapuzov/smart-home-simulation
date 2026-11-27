package com.smarthome.core;

import java.util.HashMap;
import java.util.Map;

public class SensorFactory {
    public interface Creator {
        Sensor create(String id, double initialValue);
    }

    private static final Map<String, Creator> creators = new HashMap<>();

    static {
        register("temp", TemperatureSensor::new);
        register("temperature", TemperatureSensor::new);
        register("light", LightSensor::new);
        register("motion", MotionSensor::new);
    }

    public static void register(String type, Creator creator) {
        creators.put(type.toLowerCase(), creator);
    }

    public static Sensor create(String type, String id, double initialValue) {
        Creator c = creators.get(type.toLowerCase());
        if (c == null) {
            throw new IllegalArgumentException("Неизвестный тип датчика: " + type);
        }
        return c.create(id, initialValue);
    }

    public static Sensor create(String type, String id) {
        double init = type.equalsIgnoreCase("temp") || type.equalsIgnoreCase("temperature") ? 20.0 : 0.0;
        return create(type, id, init);
    }
}
