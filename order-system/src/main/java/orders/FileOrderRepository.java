package orders;

import ioc.*;
import java.io.*;
import java.nio.file.*;

@Component
public class FileOrderRepository implements OrderRepository {
    public void save(Order value) {
        try {
            Files.writeString(Path.of("Order.log"), value + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
