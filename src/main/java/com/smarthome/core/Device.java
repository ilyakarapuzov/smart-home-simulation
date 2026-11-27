package com.smarthome.core;

public interface Device {
    String getId();
    String getType();
    void turnOn();
    void turnOff();
    boolean isOn();
    double getPowerWatts();
}
