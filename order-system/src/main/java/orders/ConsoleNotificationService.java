package orders;

import ioc.*;
@Component(priority = 0)
public class ConsoleNotificationService implements NotificationService {
    public void send(String message) {
        System.out.println("[Order notification] " + message);
    }
}
