package com.smarthome.stats;

import com.smarthome.core.Device;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EnergyStats {
    private final Map<String, Double> kwhByDevice = new LinkedHashMap<>();
    private final Map<String, Integer> hoursOnByDevice = new LinkedHashMap<>();
    private final double[] hourlyKwh = new double[24];

    public void recordHour(int hour, List<Device> devices) {
        for (Device d : devices) {
            kwhByDevice.putIfAbsent(d.getId(), 0.0);
            hoursOnByDevice.putIfAbsent(d.getId(), 0);
            if (d.isOn()) {
                double kwh = d.getPowerWatts() / 1000.0;
                kwhByDevice.put(d.getId(), kwhByDevice.get(d.getId()) + kwh);
                hoursOnByDevice.put(d.getId(), hoursOnByDevice.get(d.getId()) + 1);
                hourlyKwh[hour] += kwh;
            }
        }
    }

    public double getTotalKwh() {
        double sum = 0;
        for (double v : kwhByDevice.values()) {
            sum += v;
        }
        return sum;
    }

    public double getDeviceKwh(String deviceId) {
        return kwhByDevice.getOrDefault(deviceId, 0.0);
    }

    public String buildReport(List<Device> devices) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Суточный отчет (24 часа) ===\n");
        sb.append(String.format(Locale.US, "Суммарное потребление: %.3f кВт*ч%n%n", getTotalKwh()));
        sb.append(String.format("%-12s %-10s %-14s %-15s%n",
                "Устройство", "Тип", "Время работы", "Энергия (кВт*ч)"));
        sb.append("------------------------------------------------------\n");
        for (Device d : devices) {
            int hrs = hoursOnByDevice.getOrDefault(d.getId(), 0);
            double kwh = kwhByDevice.getOrDefault(d.getId(), 0.0);
            sb.append(String.format(Locale.US, "%-12s %-10s %-14s %.3f%n",
                    d.getId(), d.getType(), hrs + " ч", kwh));
        }

        sb.append("\nПочасовая статистика:\n");
        for (int h = 0; h < 24; h++) {
            sb.append(String.format(Locale.US, "%02d:00  %.3f кВт*ч%n", h, hourlyKwh[h]));
        }
        return sb.toString();
    }

    public void saveReport(Path path, List<Device> devices) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, buildReport(devices));
    }
}
