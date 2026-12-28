package bms;

import ioc.*;
public record Reading(int cycle, int supply, int returnAir, int humidity, int ductPressure,
                      int filterDrop, boolean supplyFan, boolean exhaustFan, int targetTemp,
                      int targetPressure, int heating, int cooling) {
    public String display() {
        return ("Supply/return %d/%d C (target %d C) | RH %d%% | duct %d Pa (target %d Pa)"
                + " | filter %d Pa | fans %s/%s | heat/cool %d%%/%d%%")
                .formatted(supply, returnAir, targetTemp, humidity, ductPressure, targetPressure,
                        filterDrop, supplyFan, exhaustFan, heating, cooling);
    }
}
