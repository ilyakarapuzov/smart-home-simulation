# Система умного дома (симуляция)

Учебный проект на Java SE без внешних фреймворков. Программа эмулирует показания датчиков (температура, освещенность, движение) за 24 часа, применяет правила из текстового файла `rules.txt`, управляет устройствами и сохраняет журнал событий и статистику энергопотребления.

## Структура проекта

- `src/main/java/com/smarthome/core` — интерфейсы датчиков и устройств, реализации 3 датчиков (`TemperatureSensor`, `LightSensor`, `MotionSensor`) и 3 устройств (`Lamp`, `Heater`, `AirConditioner`), фабрики `SensorFactory` и `DeviceFactory`
- `src/main/java/com/smarthome/emulator` — эмулятор среды на 24 часа (`EnvironmentEmulator`)
- `src/main/java/com/smarthome/rules` — стратегии условий (`ConditionStrategy`), парсер и движок правил с перечитыванием `rules.txt` (`RuleEngine`)
- `src/main/java/com/smarthome/stats` — журнал событий (`EventLogger`) и суточная статистика (`EnergyStats`)
- `src/main/java/com/smarthome/demo` — пример добавления нового устройства (`Kettle`) без изменения существующих классов (`NewDeviceDemo`)
- `src/test/java/com/smarthome/tests` — тесты по всем 4 модулям (`AllTests`)
- `docs/` — диаграмма классов (`uml.md`) и материалы контрольной точки

## Требования

- JDK 21 или новее (чистая Java SE, сторонние библиотеки не нужны).

## Сборка и запуск из терминала (macOS / Linux)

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

## Сборка и запуск в Windows (PowerShell)

```powershell
chcp 65001
mkdir out\main, out\test -Force | Out-Null
javac --release 21 -encoding UTF-8 -d out\main (Get-ChildItem -Recurse src\main\java -Filter *.java | ForEach-Object FullName)
javac --release 21 -encoding UTF-8 -cp out\main -d out\test (Get-ChildItem -Recurse src\test\java -Filter *.java | ForEach-Object FullName)
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp "out\main;out\test" com.smarthome.tests.AllTests
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out\main com.smarthome.Main --demo
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out\main com.smarthome.demo.NewDeviceDemo
```

## Запуск в IntelliJ IDEA

1. Откройте папку проекта в IntelliJ IDEA (`File -> Open`).
2. В дереве проекта отметьте `src/main/java` как **Sources Root**, а `src/test/java` как **Test Sources Root** (при необходимости выберите JDK 21+ в **Setup SDK**).
3. Запустите кнопкой **Run** нужный класс: `com.smarthome.Main`, `com.smarthome.demo.NewDeviceDemo` или `com.smarthome.tests.AllTests`.

## Формат файла правил (`rules.txt`)

Каждая строка имеет вид:

```text
<имя_правила> | <условие через AND> | <id_устройства> <ON|OFF>
```

Поддерживаются сравнения по датчикам (`temp`, `light`, `motion` с операторами `<`, `<=`, `>`, `>=`, `==`, `!=`) и диапазон времени `time <от>..<до>`. При редактировании `rules.txt` в пошаговом режиме правила перечитываются автоматически без перезапуска программы.
