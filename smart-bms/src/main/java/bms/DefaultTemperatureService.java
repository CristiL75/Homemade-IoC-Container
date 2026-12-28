package bms;

import ioc.*;
@Component
public record DefaultTemperatureService(
        @Requires(minReliability = 98) SensorGateway primary,
        @Requires(maxLatencyMs = 20, minPerformance = 90) SensorGateway backup)
        implements TemperatureService {
    public Reading sample(int cycle) {
        try {
            return primary.read(cycle);
        } catch (CommunicationException failure) {
            System.out.println("  " + failure.getMessage() + ", retrying via " + backup.getClass().getSimpleName());
            return backup.read(cycle);
        }
    }

    public String sources() {
        return primary.getClass().getSimpleName() + " / " + backup.getClass().getSimpleName();
    }
}
