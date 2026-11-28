package com.smarthome.emulator;

import com.smarthome.core.Device;
import com.smarthome.core.Sensor;

import java.util.List;

public class EnvironmentEmulator {
    private final List<Sensor> sensors;
    private final List<Device> devices;

    private int hour = 0;
    private int ticks = 0;
    private double temp = 19.5;
    private double light = 10.0;
    private double motion = 0.0;

    public EnvironmentEmulator(List<Sensor> sensors, List<Device> devices) {
        this.sensors = sensors;
        this.devices = devices;
    }

    public int getHour() {
        return hour;
    }

    public int getTicks() {
        return ticks;
    }

    public double getTemp() {
        return temp;
    }

    public double getLight() {
        return light;
    }

    public double getMotion() {
        return motion;
    }

    public boolean isDayDone() {
        return ticks >= 24;
    }

    public void step() {
        double outTemp = 21.5 + 7.5 * Math.sin((hour - 9.0) * Math.PI / 12.0);
        double heat = 0;
        double cool = 0;
        double lampLux = 0;

        for (Device d : devices) {
            if (!d.isOn()) {
                continue;
            }
            if (d.getType().equals("heater")) {
                heat += 2.6;
            } else if (d.getType().equals("ac")) {
                cool += 2.8;
            } else if (d.getType().equals("lamp")) {
                lampLux += 140;
            }
        }

        temp = temp + (outTemp - temp) * 0.35 + heat - cool;
        temp = Math.round(temp * 10.0) / 10.0;

        if (hour >= 6 && hour <= 20) {
            double k = Math.sin((hour - 6.0) / 14.0 * Math.PI);
            light = Math.round(10 + 750 * k + lampLux);
        } else {
            light = Math.round(10 + lampLux);
        }

        motion = ((hour >= 7 && hour <= 8) || (hour >= 18 && hour <= 22)) ? 1.0 : 0.0;

        for (Sensor s : sensors) {
            if (s.getType().equals("temp")) {
                s.update(temp, hour);
            } else if (s.getType().equals("light")) {
                s.update(light, hour);
            } else if (s.getType().equals("motion")) {
                s.update(motion, hour);
            }
        }

        hour = (hour + 1) % 24;
        ticks++;
    }
}
