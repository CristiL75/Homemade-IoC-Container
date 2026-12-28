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

    @Test void backupSuppliesTheReadingDuringAPrimaryTimeout() {
        var c = SmartBmsApplication.configure();
        var sensors = (DefaultTemperatureService) c.getComponent(TemperatureService.class);
        assertThrows(CommunicationException.class, () -> sensors.primary().read(2));
        assertEquals(sensors.backup().read(2), sensors.sample(2));
        assertThrows(CommunicationException.class, () -> sensors.sample(4));
    }

    @Test void prioritySelectsStorageAndNotifications() {
        var c = SmartBmsApplication.configure();
        assertInstanceOf(InMemoryDataRepository.class, c.getComponent(DataRepository.class));
        assertInstanceOf(ConsoleNotificationService.class, c.getComponent(NotificationService.class));
    }

    @Test void alarmThresholdsAreStrictAndEitherFanCanFail() {
        var alarms = SmartBmsApplication.configure().getComponent(AlarmService.class);
        assertTrue(alarms.evaluate(new Reading(1, 25, 22, 45, 600, 200, true, true, 20, 500, 0, 0)).isEmpty());
        for (boolean supplyFan : new boolean[]{true, false}) {
            var reading = new Reading(1, 15, 22, 45, 500, 80, supplyFan, !supplyFan, 20, 500, 0, 0);
            assertEquals(java.util.List.of("Fan failure"), alarms.evaluate(reading));
        }
    }

    @Test void outageSendsOneAlarmAndStoresNoStaleReading() {
        var c = SmartBmsApplication.configure();
        c.register(RecordingNotifications.class);
        var monitor = c.getComponent(MonitoringService.class);
        monitor.monitor(1);
        monitor.monitor(4);
        monitor.monitor(5);
        var notifications = c.getComponent(RecordingNotifications.class);
        assertEquals(java.util.List.of("Communication failure: Modbus timeout"), notifications.messages);
        var records = c.getComponent(InMemoryDataRepository.class).entries();
        assertEquals(java.util.List.of(1, 5), records.stream().map(Reading::cycle).toList());
    }

    @Component(priority = 100)
    public static class RecordingNotifications implements NotificationService {
        final java.util.List<String> messages = new java.util.ArrayList<>();

        public void send(String message) {
            messages.add(message);
        }
    }
}
