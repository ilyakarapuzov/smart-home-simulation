package com.smarthome.rules;

import java.util.Map;

public class ThresholdCondition implements ConditionStrategy {
    private final String sensorType;
    private final String op;
    private final double threshold;

    public ThresholdCondition(String sensorType, String op, double threshold) {
        this.sensorType = sensorType.toLowerCase();
        this.op = op;
        this.threshold = threshold;
    }

    @Override
    public boolean check(Map<String, Double> sensorValues, int hour) {
        Double val = sensorValues.get(sensorType);
        if (val == null) {
            return false;
        }
        return switch (op) {
            case "<" -> val < threshold;
            case "<=" -> val <= threshold;
            case ">" -> val > threshold;
            case ">=" -> val >= threshold;
            case "==" -> Math.abs(val - threshold) < 0.0001;
            case "!=" -> Math.abs(val - threshold) >= 0.0001;
            default -> false;
        };
    }
}
