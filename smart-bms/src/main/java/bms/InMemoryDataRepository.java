package bms;

import ioc.*;
import java.util.*;

@Component(priority = 10)
public class InMemoryDataRepository implements DataRepository {
    private final List<Reading> entries = new ArrayList<>();

    public void save(Reading value) {
        entries.add(value);
    }

    public List<Reading> entries() {
        return List.copyOf(entries);
    }
}
