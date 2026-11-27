# Диаграмма классов с отмеченными паттернами

```mermaid
classDiagram
    class Sensor {
        <<interface / Observer Subject>>
        +getId() String
        +getType() String
        +getValue() double
        +update(double, int) void
        +addObserver(SensorObserver) void
        +removeObserver(SensorObserver) void
    }

    class SensorObserver {
        <<interface / Observer>>
        +onUpdate(SensorReading) void
    }

    class BaseSensor {
        <<abstract>>
        -observers List~SensorObserver~
        +update(double, int) void
    }

    class TemperatureSensor
    class LightSensor
    class MotionSensor

    Sensor <|.. BaseSensor
    BaseSensor <|-- TemperatureSensor
    BaseSensor <|-- LightSensor
    BaseSensor <|-- MotionSensor
    BaseSensor o--> "*" SensorObserver

    class Device {
        <<interface>>
        +getId() String
        +getType() String
        +turnOn() void
        +turnOff() void
        +isOn() boolean
        +getPowerWatts() double
    }

    class BaseDevice {
        <<abstract>>
        -on boolean
        -powerWatts double
    }

    class Lamp
    class Heater
    class AirConditioner
    class Kettle {
        <<новое устройство>>
    }

    Device <|.. BaseDevice
    BaseDevice <|-- Lamp
    BaseDevice <|-- Heater
    BaseDevice <|-- AirConditioner
    BaseDevice <|-- Kettle

    class DeviceFactory {
        <<Factory>>
        -creators Map~String, Creator~
        +register(String, Creator) void
        +create(String, String, double) Device
    }

    class SensorFactory {
        <<Factory>>
        -creators Map~String, Creator~
        +register(String, Creator) void
        +create(String, String, double) Sensor
    }

    DeviceFactory ..> Device : creates
    SensorFactory ..> Sensor : creates

    class ConditionStrategy {
        <<interface / Strategy>>
        +check(Map~String, Double~, int) boolean
    }

    class ThresholdCondition
    class TimeCondition
    class AndCondition

    ConditionStrategy <|.. ThresholdCondition
    ConditionStrategy <|.. TimeCondition
    ConditionStrategy <|.. AndCondition

    class Rule {
        +name String
        +condition ConditionStrategy
        +deviceId String
        +turnOn boolean
    }

    class RuleEngine {
        <<Observer>>
        -rules List~Rule~
        +reloadIfChanged(int) boolean
        +onUpdate(SensorReading) void
    }

    Rule o--> "1" ConditionStrategy
    RuleEngine o--> "*" Rule
    SensorObserver <|.. RuleEngine
    RuleEngine --> Device : manages

    class EnvironmentEmulator {
        +step() void
        +isDayDone() boolean
    }

    class EventLogger {
        <<Observer>>
        +onUpdate(SensorReading) void
        +log(int, String) void
        +saveToFile(Path) void
    }

    class EnergyStats {
        +recordHour(int, List~Device~) void
        +buildReport(List~Device~) String
        +saveReport(Path, List~Device~) void
    }

    SensorObserver <|.. EventLogger
    EnvironmentEmulator --> Sensor : updates
    EnvironmentEmulator --> Device : reads state
    EnergyStats ..> Device : reads power
```
