package orders;

import ioc.*;
@Component(priority = 1)
public class SimulatedEmailNotificationService implements NotificationService {
    public void send(String message) {
        System.out.println("[Simulated email] " + message);
    }
}
