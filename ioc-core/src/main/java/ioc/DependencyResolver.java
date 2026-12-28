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
        return contract.cast(resolve(contract, null, new ArrayDeque<>()));
    }

    private Object resolve(Class<?> contract, Requires requirements, Deque<Class<?>> path) {
        var component = selector.select(contract, registry.candidates(contract), requirements);
        Class<?> type = component.type();
        if (singletons.containsKey(type)) return singletons.get(type);
        if (path.contains(type)) {
            String chain = path.stream().map(Class::getSimpleName).collect(Collectors.joining(" -> "));
            throw new CircularDependencyException(chain + " -> " + type.getSimpleName());
        }
        path.addLast(type);
        try {
            Object[] arguments = component.dependencies().stream()
                    .map(dependency -> resolve(dependency.contract(), dependency.requirements(), path))
                    .toArray();
            Object instance = component.constructor().newInstance(arguments);
            if (component.config().scope() == Scope.SINGLETON) singletons.put(type, instance);
            return instance;
        } catch (ReflectiveOperationException e) {
            throw new ComponentInstantiationException("Cannot construct " + type,
                    e instanceof InvocationTargetException ? e.getCause() : e);
        } finally {
            path.removeLast();
        }
    }
}
