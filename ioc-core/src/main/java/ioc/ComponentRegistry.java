package ioc;

import java.util.*;

final class ComponentRegistry {
    private final Map<Class<?>, ComponentDescriptor> components = new LinkedHashMap<>();

    void register(Class<?> type) {
        if (type == null || components.containsKey(type)) {
            throw new InvalidComponentException("Null or duplicate registration: " + type);
        }
        components.put(type, ComponentDescriptor.inspect(type));
    }

    List<ComponentDescriptor> candidates(Class<?> contract) {
        return components.values().stream().filter(c -> contract.isAssignableFrom(c.type())).toList();
    }
}
