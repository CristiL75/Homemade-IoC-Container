package orders;

import ioc.*;
import java.util.*;

@Component(priority = 10)
public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> entries = new ArrayList<>();

    public void save(Order value) {
        entries.add(value);
    }

    public List<Order> entries() {
        return List.copyOf(entries);
    }
}
