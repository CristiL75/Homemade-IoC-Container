package bms;

import ioc.*;
@Component(priority = 0)
public class SimulatedEmailNotificationService implements NotificationService {
    public void send(String message) {
        System.out.println("[Simulated email] " + message);
    }
}
