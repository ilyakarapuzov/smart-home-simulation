package com.smarthome.tests;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceFactory;
import com.smarthome.core.Sensor;
import com.smarthome.core.SensorFactory;
import com.smarthome.rules.Rule;
import com.smarthome.rules.RuleEngine;
import com.smarthome.rules.RuleParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.smarthome.tests.AllTests.check;

public class RulesTest {
    public static void run() throws IOException {
        List<Rule> parsed = RuleParser.parse("r1 | motion == 1 AND time 22..6 | lamp1 ON");
        check(parsed.size() == 1 && parsed.get(0).name.equals("r1"), "Ошибка парсинга составного правила");

        Path tmp = Files.createTempFile("test_rules_", ".txt");
        try {
            Files.writeString(tmp, "cold | temp < 20 | heater1 ON\n");
            Sensor temp = SensorFactory.create("temp", "t1");
            Device heater = DeviceFactory.create("heater", "heater1");
            Device lamp = DeviceFactory.create("lamp", "lamp1");

            RuleEngine engine = new RuleEngine(tmp, List.of(heater, lamp), null);
            temp.addObserver(engine);

            temp.update(18.0, 2);
            check(heater.isOn(), "Начальное правило должно включить heater1");
            check(!lamp.isOn(), "lamp1 не должна включаться до добавления правила");

            // меняем файл без перезапуска движка
            Files.writeString(tmp, "cold | temp < 20 | heater1 ON\nnight | time 23..6 | lamp1 ON\n");
            temp.update(18.0, 2);
            check(engine.getRules().size() == 2, "Правила должны перечитаться без перезапуска");
            check(lamp.isOn(), "Новое правило должно сработать сразу после перечитывания");

            // битый синтаксис не должен ломать уже загруженные правила
            Files.writeString(tmp, "broken rule line\n");
            boolean reloaded = engine.reloadIfChanged(3);
            check(!reloaded && engine.getRules().size() == 2, "При ошибке синтаксиса должны оставаться старые правила");
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
