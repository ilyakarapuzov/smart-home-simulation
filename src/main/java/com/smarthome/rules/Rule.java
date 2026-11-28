package com.smarthome.rules;

public class Rule {
    public final String name;
    public final ConditionStrategy condition;
    public final String deviceId;
    public final boolean turnOn;
    public final String raw;

    public Rule(String name, ConditionStrategy condition, String deviceId, boolean turnOn, String raw) {
        this.name = name;
        this.condition = condition;
        this.deviceId = deviceId;
        this.turnOn = turnOn;
        this.raw = raw;
    }
}
