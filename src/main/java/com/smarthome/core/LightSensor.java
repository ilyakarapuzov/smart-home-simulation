package com.smarthome.core;

public class LightSensor extends BaseSensor {
    public LightSensor(String id, double initialLux) {
        super(id, "light", initialLux);
    }

    @Override
    protected double normalize(double val) {
        return Math.max(0, Math.round(val));
    }
}
