package com.smarthome.core;

import java.util.HashMap;
import java.util.Map;

public class DeviceFactory {
    public interface Creator {
        Device create(String id, double powerWatts);
    }

    private static final Map<String, Creator> creators = new HashMap<>();

    static {
        register("lamp", Lamp::new);
        register("heater", Heater::new);
        register("ac", AirConditioner::new);
    }

    public static void register(String type, Creator creator) {
        creators.put(type.toLowerCase(), creator);
    }

    public static Device create(String type, String id, double powerWatts) {
        Creator c = creators.get(type.toLowerCase());
        if (c == null) {
            throw new IllegalArgumentException("Неизвестный тип устройства: " + type);
        }
        return c.create(id, powerWatts);
    }

    public static Device create(String type, String id) {
        double defaultWatts = switch (type.toLowerCase()) {
            case "lamp" -> 60;
            case "heater" -> 1500;
            case "ac" -> 1200;
            default -> 100;
        };
        return create(type, id, defaultWatts);
    }
}
