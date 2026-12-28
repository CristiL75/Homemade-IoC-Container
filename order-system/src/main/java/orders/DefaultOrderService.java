package orders;

import ioc.Component;
import ioc.Requires;

@Component
public record DefaultOrderService(
        InventoryService inventory,
        @Requires(minSecurity = 95, minPerformance = 85, maxCost = 5) PaymentService payment,
        @Requires(minSecurity = 99, minPerformance = 60, maxCost = 1) PaymentService economyPayment,
        OrderRepository repository,
        NotificationService notifications) implements OrderService {

    private static final long NOTEBOOK_PRICE_CENTS = 450;

    public boolean place(String product, int quantity) {
        return checkout(product, quantity, "Standard", payment);
    }

    public boolean placeEconomy(String product, int quantity) {
        return checkout(product, quantity, "Economy", economyPayment);
    }

    private boolean checkout(String product, int quantity, String profile, PaymentService processor) {
        System.out.printf("%n%s | %d x %s%n", profile, quantity, product);
        if (!inventory.reserve(product, quantity)) {
            System.out.println("Declined | Invalid item, quantity or insufficient stock");
            return false;
        }
        var order = new Order(product, quantity, NOTEBOOK_PRICE_CENTS * quantity);
        System.out.println("Stock reserved | " + processor.getClass().getSimpleName());
        processor.pay(order.totalCents());
        repository.save(order);
        System.out.println("Saved via " + repository.getClass().getSimpleName());
        notifications.send("Confirmed " + quantity + " x " + product + " for " + order.totalCents() + " cents");
        return true;
    }
}
