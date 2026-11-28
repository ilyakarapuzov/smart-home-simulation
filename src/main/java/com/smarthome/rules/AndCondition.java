package com.smarthome.rules;

import java.util.List;
import java.util.Map;

public class AndCondition implements ConditionStrategy {
    private final List<ConditionStrategy> parts;

    public AndCondition(List<ConditionStrategy> parts) {
        this.parts = parts;
    }

    @Override
    public boolean check(Map<String, Double> sensorValues, int hour) {
        for (ConditionStrategy part : parts) {
            if (!part.check(sensorValues, hour)) {
                return false;
            }
        }
        return true;
    }
}
