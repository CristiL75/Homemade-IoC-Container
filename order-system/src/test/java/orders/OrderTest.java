package orders;

import ioc.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    @Test void checkout() {
        var c = OrderApplication.configure();
        var service = c.getComponent(OrderService.class);
        assertInstanceOf(SimulatedCardPaymentService.class, ((DefaultOrderService) service).payment());
        assertTrue(service.place("Notebook", 2));
        assertFalse(service.place("Notebook", 4));
        assertFalse(service.place("Notebook", -1));
        assertEquals(java.util.List.of(new Order("Notebook", 2, 900)),
                c.getComponent(InMemoryOrderRepository.class).entries());
    }

    @Test void bothProfilesShareInventoryAndStoreTheirOwnTotals() {
        var c = OrderApplication.configure();
        var service = c.getComponent(OrderService.class);
        var checkout = assertInstanceOf(DefaultOrderService.class, service);
        assertInstanceOf(SimulatedCardPaymentService.class, checkout.payment());
        assertInstanceOf(SimulatedBankTransferService.class, checkout.economyPayment());
        assertInstanceOf(SimulatedEmailNotificationService.class, checkout.notifications());
        assertTrue(service.place("Notebook", 2));
        assertTrue(service.placeEconomy("Notebook", 3));
        assertFalse(service.place("Notebook", 1));
        var repository = assertInstanceOf(InMemoryOrderRepository.class, checkout.repository());
        assertEquals(java.util.List.of(new Order("Notebook", 2, 900), new Order("Notebook", 3, 1350)),
                repository.entries());
    }

    @Component(priority = 100)
    @Quality(security = 100, performance = 100, cost = 0)
    public static class Events implements PaymentService, OrderRepository, NotificationService {
        final java.util.List<String> events = new java.util.ArrayList<>();

        public void pay(long cents) { events.add("paid " + cents); }
        public void save(Order order) { events.add("saved " + order.totalCents()); }
        public void send(String message) { events.add("sent " + message); }
    }

    @Test void rejectedOrdersHaveNoSideEffectsAndSuccessFollowsCheckoutSequence() {
        var c = OrderApplication.configure();
        c.register(Events.class);
        var service = c.getComponent(OrderService.class);
        var events = c.getComponent(Events.class).events;
        assertFalse(service.place("Unknown", 1));
        assertFalse(service.placeEconomy("Notebook", 0));
        assertFalse(service.place("Notebook", 6));
        assertTrue(events.isEmpty());
        assertTrue(service.placeEconomy("Notebook", 5));
        assertEquals(java.util.List.of("paid 2250", "saved 2250", "sent Confirmed 5 x Notebook for 2250 cents"),
                events);
    }
}
