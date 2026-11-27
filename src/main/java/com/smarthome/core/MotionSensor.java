package com.smarthome.core;

public class MotionSensor extends BaseSensor {
    public MotionSensor(String id, double initialMotion) {
        super(id, "motion", initialMotion);
    }

    @Override
    protected double normalize(double val) {
        return val >= 0.5 ? 1.0 : 0.0;
    }
}
