package bms;

import ioc.*;
@Component
public class SimulatedCommunicationTransport implements CommunicationTransport {
    public Reading fetch(String protocol, int cycle) {
        if (cycle == 4) throw new IllegalStateException(protocol + " timeout");
        int supply = switch (cycle) {
            case 2 -> 30;
            case 3 -> 12;
            default -> 20;
        };
        return new Reading(cycle, supply, 23, 45, cycle == 2 ? 750 : 490,
                cycle == 3 ? 280 : 85, cycle != 3, true, 20, 500,
                supply < 20 ? 75 : 0, supply > 20 ? 80 : 0);
    }
}
