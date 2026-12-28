package bms;

import ioc.*;
@Component(priority = 10)
@Quality(reliability = 95, performance = 95, latencyMs = 15)
public record ModbusSensorGateway(CommunicationTransport transport) implements SensorGateway {
    public Reading read(int cycle) {
        return transport.fetch("Modbus", cycle);
    }
}
