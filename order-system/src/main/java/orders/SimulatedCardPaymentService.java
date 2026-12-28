package orders;

import ioc.*;
@Component(priority = 5)
@Quality(security = 98, performance = 95, cost = 4)
public class SimulatedCardPaymentService implements PaymentService {
    public void pay(long cents) {
        System.out.println("Simulated Card payment of " + cents + " cents");
    }
}
