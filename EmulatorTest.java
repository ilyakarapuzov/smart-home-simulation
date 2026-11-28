package com.smarthome.tests;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceFactory;
import com.smarthome.core.Sensor;
import com.smarthome.core.SensorFactory;
import com.smarthome.emulator.EnvironmentEmulator;

import java.util.List;

import static com.smarthome.tests.AllTests.check;

public class EmulatorTest {
    public static void run() {
        Sensor t1 = SensorFactory.create("temp", "t1");
        Sensor l1 = SensorFactory.create("light", "l1");
        Sensor m1 = SensorFactory.create("motion", "m1");

        EnvironmentEmulator emuCold = new EnvironmentEmulator(List.of(t1, l1, m1), List.of());
        for (int i = 0; i < 4; i++) {
            emuCold.step();
        }
        double coldTemp = t1.getValue();

        Sensor t2 = SensorFactory.create("temp", "t2");
        Device heater = DeviceFactory.create("heater", "h1");
        heater.turnOn();
        EnvironmentEmulator emuWarm = new EnvironmentEmulator(List.of(t2), List.of(heater));
        for (int i = 0; i < 4; i++) {
            emuWarm.step();
        }
        check(t2.getValue() > coldTemp + 3.0, "Включенный обогреватель должен нагревать комнату");

        while (!emuCold.isDayDone()) {
            emuCold.step();
        }
        check(emuCold.getTicks() == 24 && emuCold.getHour() == 0, "Сутки должны длиться ровно 24 шага");
    }
}
