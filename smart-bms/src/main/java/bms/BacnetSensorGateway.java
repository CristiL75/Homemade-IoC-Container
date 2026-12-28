package bms;

import ioc.*;
@Component(priority = 5)
@Quality(reliability = 99, performance = 80, latencyMs = 60)
public record BacnetSensorGateway(CommunicationTransport transport) implements SensorGateway {
    public Reading read(int cycle) {
        return transport.fetch("Bacnet", cycle);
    }
}
