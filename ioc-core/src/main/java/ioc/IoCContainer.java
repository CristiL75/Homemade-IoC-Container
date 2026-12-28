package ioc;

import java.util.ArrayDeque;

public final class IoCContainer {
    private final ComponentRegistry registry = new ComponentRegistry();
    private final DependencyResolver resolver = new DependencyResolver(registry);
    private boolean started;

    public void register(Class<?> type) {
        if (started) throw new InvalidComponentException("Register all components before lookup");
        registry.register(type);
    }

    public <T> T getComponent(Class<T> contract) {
        started = true;
        return contract.cast(resolver.resolve(contract, null, new ArrayDeque<>()));
    }
}
