package bms;

public record Reading(int cycle, int supply, int returnAir, int humidity, int ductPressure,
                      int filterDrop, boolean supplyFan, boolean exhaustFan, int targetTemp,
                      int targetPressure, int heating, int cooling) {
    public String display() {
        return """
                  Air      Supply %d C (target %d C) | Return %d C | RH %d%%
                  Pressure Duct %d Pa (target %d Pa) | Filter differential %d Pa
                  Fans     Supply %s | Exhaust %s | Valves heating %d%%, cooling %d%%"""
                .formatted(supply, targetTemp, returnAir, humidity, ductPressure, targetPressure,
                        filterDrop, supplyFan ? "ON" : "OFF", exhaustFan ? "ON" : "OFF", heating, cooling);
    }
}
