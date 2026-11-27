package com.smarthome.tests;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceFactory;
import com.smarthome.core.Sensor;
import com.smarthome.core.SensorFactory;
import com.smarthome.core.SensorObserver;
import com.smarthome.demo.Kettle;

import java.util.ArrayList;
import java.util.List;

import static com.smarthome.tests.AllTests.check;

public class ArchitectTest {
    public static void run() {
        Sensor t = SensorFactory.create("temp", "t1");
        Sensor l = SensorFactory.create("light", "l1");
        Sensor m = SensorFactory.create("motion", "m1");
        check(t.getType().equals("temp"), "Неверный тип датчика температуры");
        check(l.getType().equals("light"), "Неверный тип датчика света");
        check(m.getType().equals("motion"), "Неверный тип датчика движения");

        Device lamp = DeviceFactory.create("lamp", "lamp1");
        Device heater = DeviceFactory.create("heater", "heater1");
        Device ac = DeviceFactory.create("ac", "ac1");
        check(lamp.getType().equals("lamp"), "Неверный тип лампы");
        check(heater.getType().equals("heater"), "Неверный тип обогревателя");
        check(ac.getType().equals("ac"), "Неверный тип кондиционера");

        List<Double> values = new ArrayList<>();
        SensorObserver obs = r -> values.add(r.value);
        t.addObserver(obs);
        t.update(23.5, 10);
        check(values.size() == 1 && Math.abs(values.get(0) - 23.5) < 0.01, "Наблюдатель не получил показание");
        t.removeObserver(obs);
        t.update(24.0, 11);
        check(values.size() == 1, "Отписанный наблюдатель не должен получать обновления");

        DeviceFactory.register("kettle", Kettle::new);
        Device kettle = DeviceFactory.create("kettle", "k1", 2000);
        check(kettle.getType().equals("kettle") && kettle.getPowerWatts() == 2000, "Ошибка регистрации нового устройства");
    }
}
