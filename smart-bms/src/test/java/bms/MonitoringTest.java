package bms;

import ioc.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MonitoringTest {
    @Test void gateways() {
        var c = SmartBmsApplication.configure();
        var service = (DefaultTemperatureService) c.getComponent(TemperatureService.class);
        assertInstanceOf(BacnetSensorGateway.class, service.primary());
        assertInstanceOf(ModbusSensorGateway.class, service.backup());
    }

    @Test void alarmsAndRecovery() {
        var c = SmartBmsApplication.configure();
        var service = c.getComponent(MonitoringService.class);
        for (int i = 1; i <= 5; i++) service.monitor(i);
        var entries = c.getComponent(InMemoryDataRepository.class).entries();
        assertEquals(4, entries.size());
        assertEquals(5, entries.getLast().cycle());
        var alarms = c.getComponent(AlarmService.class);
        assertEquals(java.util.List.of("High temperature", "High duct pressure"), alarms.evaluate(entries.get(1)));
        assertEquals(java.util.List.of("Low temperature", "Dirty filter", "Fan failure"), alarms.evaluate(entries.get(2)));
    }
}
