package com.smarthome.core;

public interface Sensor {
    String getId();
    String getType();
    double getValue();
    void update(double value, int hour);
    void addObserver(SensorObserver observer);
    void removeObserver(SensorObserver observer);
}
