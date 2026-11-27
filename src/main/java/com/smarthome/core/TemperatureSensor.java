package com.smarthome.core;

public class TemperatureSensor extends BaseSensor {
    public TemperatureSensor(String id, double initialTemp) {
        super(id, "temp", initialTemp);
    }

    @Override
    protected double normalize(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
