package orders;

import ioc.*;
@Component(priority = 10)
@Quality(security = 99, performance = 65, cost = 1)
public class SimulatedBankTransferService implements PaymentService {
    public void pay(long cents) {
        System.out.println("Simulated bank transfer payment of " + cents + " cents");
    }
}
