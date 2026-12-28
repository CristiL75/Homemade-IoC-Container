package orders;

import ioc.*;
public record Order(String product, int quantity, long totalCents) {}
