package ioc;

import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

final class DependencyResolver {
    private final ComponentRegistry registry;
    private final ImplementationSelector selector = new ImplementationSelector();
    private final Map<Class<?>, Object> singletons = new HashMap<>();

    DependencyResolver(ComponentRegistry registry) {
        this.registry = registry;
    }

    <T> T resolve(Class<T> contract) {
        return contract.cast(resolve(contract, null, new LinkedHashSet<>()));
    }

    private Object resolve(Class<?> contract, Requires requirements, LinkedHashSet<Class<?>> path) {
        var component = selector.select(contract, registry.candidates(contract), requirements,
                () -> path.isEmpty() ? contract.getSimpleName() : chain(path) + " -> " + contract.getSimpleName());
        Class<?> type = component.type();
        if (singletons.containsKey(type)) return singletons.get(type);
        if (!path.add(type)) {
            throw new CircularDependencyException(chain(path) + " -> " + type.getSimpleName());
        }
        try {
            var dependencies = component.dependencies();
            Object[] arguments = new Object[dependencies.size()];
            for (int i = 0; i < arguments.length; i++) {
                var dependency = dependencies.get(i);
                arguments[i] = resolve(dependency.contract(), dependency.requirements(), path);
            }
            Object instance = component.constructor().newInstance(arguments);
            if (component.config().scope() == Scope.SINGLETON) singletons.put(type, instance);
            return instance;
        } catch (ReflectiveOperationException | ExceptionInInitializerError e) {
            throw new ComponentInstantiationException("Cannot construct " + type.getName() + " along " + chain(path),
                    e instanceof InvocationTargetException ? e.getCause() : e);
        } finally {
            path.remove(type);
        }
    }

    private String chain(Set<Class<?>> path) {
        return path.stream().map(Class::getSimpleName).collect(Collectors.joining(" -> "));
    }
}
