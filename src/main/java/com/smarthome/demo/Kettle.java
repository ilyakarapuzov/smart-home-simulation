package com.smarthome.demo;

import com.smarthome.core.BaseDevice;

// новое устройство добавляется отдельным классом без правки существующих файлов
public class Kettle extends BaseDevice {
    public Kettle(String id, double powerWatts) {
        super(id, "kettle", powerWatts);
    }
}
