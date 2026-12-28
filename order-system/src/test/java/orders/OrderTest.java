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
}
