package orders;

public interface OrderService {
    boolean place(String product, int quantity);
    boolean placeEconomy(String product, int quantity);
}
