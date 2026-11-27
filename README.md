# Система умного дома (симуляция)

Учебный проект на Java SE без внешних фреймворков. Программа эмулирует показания датчиков (температура, освещенность, движение) за 24 часа, применяет правила из текстового файла `rules.txt`, управляет устройствами и сохраняет журнал событий и статистику энергопотребления.

## Структура проекта

- `src/main/java/com/smarthome/core` — интерфейсы датчиков и устройств, реализации 3 датчиков (`TemperatureSensor`, `LightSensor`, `MotionSensor`) и 3 устройств (`Lamp`, `Heater`, `AirConditioner`), фабрики `SensorFactory` и `DeviceFactory`
- `src/main/java/com/smarthome/emulator` — эмулятор среды на 24 часа (`EnvironmentEmulator`)
- `src/main/java/com/smarthome/rules` — стратегии условий (`ConditionStrategy`), парсер и движок правил с перечитыванием `rules.txt` (`RuleEngine`)
- `src/main/java/com/smarthome/stats` — журнал событий (`EventLogger`) и суточная статистика (`EnergyStats`)
- `src/main/java/com/smarthome/demo` — пример добавления нового устройства (`Kettle`) без изменения существующих классов (`NewDeviceDemo`)
- `src/test/java/com/smarthome/tests` — тесты по всем 4 модулям (`AllTests`)
- `docs/` — диаграмма классов и отчет

## Требования

- JDK 21 или новее (чистая Java SE, сторонние библиотеки не нужны).

## Сборка и запуск из терминала

Сборка:

```bash
mkdir -p out/main out/test
javac --release 21 -d out/main $(find src/main/java -name '*.java')
javac --release 21 -cp out/main -d out/test $(find src/test/java -name '*.java')
```

Запуск программы (меню выбора режима):

```bash
java -cp out/main com.smarthome.Main
```

Прямой запуск 24-часового сценария:

```bash
java -cp out/main com.smarthome.Main --demo
```

Запуск пошагового режима (для проверки перечитывания `rules.txt` на лету):

```bash
java -cp out/main com.smarthome.Main --step
```

Демонстрация добавления нового устройства (`Kettle`) без изменения существующих классов:

```bash
java -cp out/main com.smarthome.demo.NewDeviceDemo
```

Запуск тестов:

```bash
java -cp out/main:out/test com.smarthome.tests.AllTests
```

После прогона суток результаты сохраняются в `reports/events.log` и `reports/daily_report.txt`.

## Запуск в IntelliJ IDEA

1. Откройте папку проекта в IntelliJ IDEA.
2. В верхнем списке конфигураций выберите `Main`, `NewDeviceDemo` или `AllTests` и нажмите Run.

## Формат файла правил (`rules.txt`)

Каждая строка имеет вид:

```text
<имя_правила> | <условие через AND> | <id_устройства> <ON|OFF>
```

Поддерживаются сравнения по датчикам (`temp`, `light`, `motion` с операторами `<`, `<=`, `>`, `>=`, `==`, `!=`) и диапазон времени `time <от>..<до>`. При редактировании `rules.txt` в пошаговом режиме правила перечитываются автоматически без перезапуска программы.
