package com.smarthome.rules;

import java.util.Map;

public interface ConditionStrategy {
    boolean check(Map<String, Double> sensorValues, int hour);
}
