package orders;

import ioc.*;
import java.util.List;

public class OrderApplication {
    public static IoCContainer configure() {
        var container = new IoCContainer();
        for (Class<?> type : List.of(
                InMemoryOrderRepository.class,
                FileOrderRepository.class,
                ConsoleNotificationService.class,
                SimulatedEmailNotificationService.class,
                DefaultInventoryService.class,
                DefaultOrderService.class,
                SimulatedBankTransferService.class,
                SimulatedCardPaymentService.class)) {
            container.register(type);
        }
        return container;
    }

    public static void main(String[] args) {
        var container = configure();
        var service = container.getComponent(OrderService.class);
        service.place("Notebook", 2);
        service.place("Notebook", 4);
    }
}
