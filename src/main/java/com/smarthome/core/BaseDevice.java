package com.smarthome.core;

public abstract class BaseDevice implements Device {
    private final String id;
    private final String type;
    private final double powerWatts;
    private boolean on;

    protected BaseDevice(String id, String type, double powerWatts) {
        this.id = id;
        this.type = type;
        this.powerWatts = powerWatts;
        this.on = false;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public void turnOn() {
        on = true;
    }

    @Override
    public void turnOff() {
        on = false;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public double getPowerWatts() {
        return powerWatts;
    }
}
