package orders;

import ioc.*;
@Component
public class DefaultInventoryService implements InventoryService {
    private int available = 5;

    public boolean reserve(String product, int quantity) {
        if (!"Notebook".equals(product) || quantity <= 0 || quantity > available) return false;
        available -= quantity;
        return true;
    }
}
