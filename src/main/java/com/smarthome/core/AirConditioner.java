package com.smarthome.core;

public class AirConditioner extends BaseDevice {
    private int targetTemp = 22;

    public AirConditioner(String id, double powerWatts) {
        super(id, "ac", powerWatts);
    }

    public int getTargetTemp() {
        return targetTemp;
    }

    public void setTargetTemp(int targetTemp) {
        this.targetTemp = targetTemp;
    }
}
