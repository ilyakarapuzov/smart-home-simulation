package com.smarthome.core;

public interface SensorObserver {
    void onUpdate(SensorReading reading);
}
