package bms;

import ioc.*;
@Component
public record HVACMonitoringService(TemperatureService temperature, AlarmService alarms,
                                    DataRepository repository, NotificationService notifications)
        implements MonitoringService {
    public void monitor(int cycle) {
        if (cycle == 1) {
            System.out.println("SmartBMS | AHU-01 | Simulated monitoring");
            System.out.println("  Primary / backup: " + temperature.sources());
            System.out.println("  " + repository.getClass().getSimpleName() + " | "
                    + notifications.getClass().getSimpleName());
        }
        System.out.println();
        System.out.println("Cycle " + cycle);
        Reading reading;
        try {
            reading = temperature.sample(cycle);
        } catch (CommunicationException failure) {
            notifications.send("Communication failure: " + failure.getMessage());
            return;
        }
        System.out.print(reading.display().indent(2));
        repository.save(reading);
        var active = alarms.evaluate(reading);
        System.out.println("  Reading saved | " + (active.isEmpty() ? "Normal" : "Alarms " + active.size()));
        active.forEach(notifications::send);
    }
}
