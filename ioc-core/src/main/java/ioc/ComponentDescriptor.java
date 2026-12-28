package ioc;

import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Quality
record ComponentDescriptor(Class<?> type, Constructor<?> constructor, Component config,
                           Quality quality, List<Dependency> dependencies) {
    record Dependency(Class<?> contract, Requires requirements) {}

    ComponentDescriptor {
        dependencies = List.copyOf(dependencies);
    }

    boolean provides(Class<?> contract) {
        return contract.isAssignableFrom(type);
    }

    static ComponentDescriptor inspect(Class<?> type) {
        Component config = type.getAnnotation(Component.class);
        if (config == null || Modifier.isAbstract(type.getModifiers()) || !Modifier.isPublic(type.getModifiers())
                || type.isEnum() || (type.isMemberClass() && !Modifier.isStatic(type.getModifiers()))) {
            throw new InvalidComponentException("Expected public concrete @Component: " + type);
        }
        var constructors = type.getDeclaredConstructors();
        var marked = Arrays.stream(constructors).filter(c -> c.isAnnotationPresent(Inject.class)).toList();
        if (marked.size() != 1 && constructors.length != 1) {
            throw new InvalidComponentException("Specify exactly one @Inject constructor: " + type);
        }
        var constructor = marked.isEmpty() ? constructors[0] : marked.getFirst();
        if (!Modifier.isPublic(constructor.getModifiers()) || !constructor.canAccess(null)) {
            throw new InvalidComponentException("Constructor must be accessible and public: " + type);
        }
        Quality q = type.getAnnotation(Quality.class);
        if (q == null) q = ComponentDescriptor.class.getAnnotation(Quality.class);
        validate(type, q.reliability(), q.security(), q.performance(), q.latencyMs(), q.cost());
        var dependencies = new ArrayList<Dependency>();
        for (Parameter parameter : constructor.getParameters()) {
            Requires r = parameter.getAnnotation(Requires.class);
            if (r != null) validate(type, r.minReliability(), r.minSecurity(), r.minPerformance(),
                    r.maxLatencyMs(), r.maxCost());
            dependencies.add(new Dependency(parameter.getType(), r));
        }
        return new ComponentDescriptor(type, constructor, config, q, dependencies);
    }

    private static void validate(Class<?> type, int reliability, int security, int performance,
                                 int latency, int cost) {
        if (reliability < 0 || reliability > 100 || security < 0 || security > 100
                || performance < 0 || performance > 100 || latency < 0 || cost < 0) {
            throw new InvalidComponentException("Invalid quality or requirement on " + type);
        }
    }
}
