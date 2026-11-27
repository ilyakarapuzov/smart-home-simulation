package com.smarthome.core;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseSensor implements Sensor {
    private final String id;
    private final String type;
    private double value;
    private final List<SensorObserver> observers = new ArrayList<>();

    protected BaseSensor(String id, String type, double initialValue) {
        this.id = id;
        this.type = type;
        this.value = normalize(initialValue);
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
    public double getValue() {
        return value;
    }

    @Override
    public void addObserver(SensorObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(SensorObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void update(double newValue, int hour) {
        this.value = normalize(newValue);
        SensorReading reading = new SensorReading(id, type, this.value, hour);
        for (SensorObserver obs : new ArrayList<>(observers)) {
            obs.onUpdate(reading);
        }
    }

    protected double normalize(double val) {
        return val;
    }
}
