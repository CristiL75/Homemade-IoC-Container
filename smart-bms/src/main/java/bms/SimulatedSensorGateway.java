package bms;

import ioc.*;
@Component(priority = 20)
@Quality(reliability = 80, performance = 70, latencyMs = 30)
public record SimulatedSensorGateway(CommunicationTransport transport) implements SensorGateway {
    public Reading read(int cycle) {
        return transport.fetch("Simulated", cycle);
    }
}
