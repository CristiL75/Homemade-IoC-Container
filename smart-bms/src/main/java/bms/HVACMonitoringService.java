package bms;

import ioc.*;
@Component
public record HVACMonitoringService(TemperatureService temperature, AlarmService alarms,
                                    DataRepository repository, NotificationService notifications)
        implements MonitoringService {
    public void monitor(int cycle) {
        System.out.println("AHU-01 | Cycle " + cycle);
        if (cycle == 1) {
            System.out.println("  Primary / backup: " + temperature.sources());
            System.out.println("  " + repository.getClass().getSimpleName() + " | "
                    + notifications.getClass().getSimpleName());
        }
        Reading reading;
        try {
            reading = temperature.sample(cycle);
        } catch (IllegalStateException failure) {
            notifications.send("Communication failure: " + failure.getMessage());
            return;
        }
        System.out.println("  " + reading.display());
        repository.save(reading);
        alarms.evaluate(reading).forEach(notifications::send);
    }
}
