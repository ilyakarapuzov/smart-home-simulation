package com.smarthome.rules;

import java.util.Map;

public class TimeCondition implements ConditionStrategy {
    private final int fromHour;
    private final int toHour;

    public TimeCondition(int fromHour, int toHour) {
        this.fromHour = fromHour;
        this.toHour = toHour;
    }

    @Override
    public boolean check(Map<String, Double> sensorValues, int hour) {
        if (fromHour <= toHour) {
            return hour >= fromHour && hour <= toHour;
        }
        // переход через полночь, например 23..6
        return hour >= fromHour || hour <= toHour;
    }
}
