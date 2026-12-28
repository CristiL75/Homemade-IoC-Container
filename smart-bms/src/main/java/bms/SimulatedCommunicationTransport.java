package bms;

import ioc.Component;

@Component
public class SimulatedCommunicationTransport implements CommunicationTransport {
    public Reading fetch(String protocol, int cycle) {
        // A primary-only timeout demonstrates failover before the shared outage.
        if (cycle == 4 || (cycle == 2 && "BACnet".equals(protocol))) {
            throw new CommunicationException(protocol + " timeout");
        }

        // Fixed snapshots make alarms reproducible. Valve positions are observed signals.
        return switch (cycle) {
            case 2 -> new Reading(cycle, 30, 26, 58, 750, 105, true, true, 20, 500, 0, 80);
            case 3 -> new Reading(cycle, 12, 21, 49, 420, 280, true, false, 20, 500, 75, 0);
            case 5 -> new Reading(cycle, 21, 23, 46, 505, 78, true, true, 20, 500, 0, 15);
            default -> new Reading(cycle, 20, 23, 45, 490, 85, true, true, 20, 500, 0, 10);
        };
    }
}
