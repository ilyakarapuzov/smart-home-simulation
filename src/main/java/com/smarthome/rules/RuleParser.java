package com.smarthome.rules;

import java.util.ArrayList;
import java.util.List;

public class RuleParser {
    public static List<Rule> parse(String text) {
        List<Rule> list = new ArrayList<>();
        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            list.add(parseLine(line, i + 1));
        }
        return list;
    }

    private static Rule parseLine(String line, int lineNum) {
        String[] parts = line.split("\\|");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Строка " + lineNum + ": ожидается формат <имя> | <условие> | <прибор ON/OFF>");
        }
        String name = parts[0].trim();
        String condPart = parts[1].trim();
        String actionPart = parts[2].trim();

        ConditionStrategy cond = parseConditions(condPart, lineNum);

        String[] actTokens = actionPart.split("\\s+");
        if (actTokens.length != 2) {
            throw new IllegalArgumentException("Строка " + lineNum + ": неверное действие '" + actionPart + "'");
        }
        String devId = actTokens[0];
        String cmd = actTokens[1].toUpperCase();
        if (!cmd.equals("ON") && !cmd.equals("OFF")) {
            throw new IllegalArgumentException("Строка " + lineNum + ": команда должна быть ON или OFF");
        }
        return new Rule(name, cond, devId, cmd.equals("ON"), line);
    }

    private static ConditionStrategy parseConditions(String expr, int lineNum) {
        String[] items = expr.split("\\s+AND\\s+");
        if (items.length == 1) {
            return parseSingle(items[0], lineNum);
        }
        List<ConditionStrategy> list = new ArrayList<>();
        for (String item : items) {
            list.add(parseSingle(item.trim(), lineNum));
        }
        return new AndCondition(list);
    }

    private static ConditionStrategy parseSingle(String expr, int lineNum) {
        String[] tokens = expr.trim().split("\\s+");
        if (tokens.length == 2 && tokens[0].equalsIgnoreCase("time")) {
            String[] range = tokens[1].split("\\.\\.");
            if (range.length != 2) {
                throw new IllegalArgumentException("Строка " + lineNum + ": неверный диапазон времени '" + tokens[1] + "'");
            }
            int from = Integer.parseInt(range[0]);
            int to = Integer.parseInt(range[1]);
            return new TimeCondition(from, to);
        }
        if (tokens.length == 3) {
            String sensorType = tokens[0];
            String op = tokens[1];
            double val = Double.parseDouble(tokens[2]);
            return new ThresholdCondition(sensorType, op, val);
        }
        throw new IllegalArgumentException("Строка " + lineNum + ": не удалось разобрать условие '" + expr + "'");
    }
}
