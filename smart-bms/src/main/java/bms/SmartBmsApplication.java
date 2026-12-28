package bms;

import ioc.*;
import java.util.List;

public class SmartBmsApplication {
    public static IoCContainer configure() {
        var container = new IoCContainer();
        for (Class<?> type : List.of(
                InMemoryDataRepository.class,
                FileDataRepository.class,
                ConsoleNotificationService.class,
                SimulatedEmailNotificationService.class,
                SimulatedCommunicationTransport.class,
                DefaultTemperatureService.class,
                HVACAlarmService.class,
                HVACMonitoringService.class,
                BacnetSensorGateway.class,
                ModbusSensorGateway.class,
                SimulatedSensorGateway.class)) {
            container.register(type);
        }
        return container;
    }

    public static void main(String[] args) {
        var container = configure();
        var service = container.getComponent(MonitoringService.class);
        for (int cycle = 1; cycle <= 5; cycle++) service.monitor(cycle);
    }
}
