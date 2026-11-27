package com.smarthome.core;

public class SensorReading {
    public final String sensorId;
    public final String type;
    public final double value;
    public final int hour;

    public SensorReading(String sensorId, String type, double value, int hour) {
        this.sensorId = sensorId;
        this.type = type;
        this.value = value;
        this.hour = hour;
    }
}
