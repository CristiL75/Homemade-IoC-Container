package ioc;

/** Single-threaded facade for registration and constructor injection. */
public final class IoCContainer {
    private final ComponentRegistry registry = new ComponentRegistry();
    private final DependencyResolver resolver = new DependencyResolver(registry);
    private boolean started;

    /** Validate and register one annotated implementation before the first lookup. */
    public void register(Class<?> type) {
        if (started) throw new InvalidComponentException("Register all components before lookup");
        registry.register(type);
    }

    /** Resolve an interface or class and all of its constructor dependencies. */
    public <T> T getComponent(Class<T> contract) {
        if (contract == null) throw new InvalidComponentException("Requested type cannot be null");
        started = true;
        return resolver.resolve(contract);
    }
}
