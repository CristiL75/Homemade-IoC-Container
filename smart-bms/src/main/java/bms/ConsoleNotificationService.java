package bms;

import ioc.*;
@Component(priority = 1)
public class ConsoleNotificationService implements NotificationService {
    public void send(String message) {
        System.out.println("[Alarm] " + message);
    }
}
