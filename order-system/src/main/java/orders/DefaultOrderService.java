package orders;

import ioc.*;
@Component
public record DefaultOrderService(InventoryService inventory,
        @Requires(minSecurity = 95, minPerformance = 85, maxCost = 5) PaymentService payment,
        OrderRepository repository, NotificationService notifications) implements OrderService {
    public boolean place(String product, int quantity) {
        System.out.println("Order | " + quantity + " x " + product);
        if (!inventory.reserve(product, quantity)) {
            System.out.println("Inventory unavailable");
            return false;
        }
        var order = new Order(product, quantity, 450L * quantity);
        System.out.println("Reserved stock | " + payment.getClass().getSimpleName());
        payment.pay(order.totalCents());
        repository.save(order);
        System.out.println("Saved via " + repository.getClass().getSimpleName());
        notifications.send("Confirmed " + order);
        return true;
    }
}
