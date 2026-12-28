package ioc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ContainerTest {
    public interface Port {}
    @Component(priority = 2) public record Fast() implements Port {}
    @Component(priority = 2) public record Peer() implements Port {}
    @Component @Quality(reliability = 98, security = 90, performance = 80, latencyMs = 10, cost = 2)
    public record Safe() implements Port {}
    @Component public record Client(@Requires(minReliability = 98, minSecurity = 90,
            minPerformance = 80, maxLatencyMs = 10, maxCost = 2) Port port) {}
    @Component public record Third(Client client) {}
    @Component public record Second(Third third) {}
    @Component public record Root(Second second) {}
    public interface EntryPoint {}
    @Component public record Application(Root root) implements EntryPoint {}
    @Component public record A(B b) {}
    @Component public record B(A a) {}
    @Component(scope = Scope.TRANSIENT) public record Fresh() {}
    @Component @Quality(cost = -1) public record Bad() {}
    @Component public record Invalid(@Requires(minSecurity = 101) Port port) {}
    @Component public static class Broken {
        public Broken() { throw new IllegalStateException(); }
    }
    @Component public static class Unclear {
        public Unclear() {}
        public Unclear(Port p) {}
    }
    @Component public static class MultipleInject {
        @Inject public MultipleInject() {}
        @Inject public MultipleInject(Port port) {}
    }
    @Component public static class Inaccessible {
        @Inject private Inaccessible() {}
    }
    @Component public abstract static class AbstractProvider implements Port {}
    @Component public static class Explicit {
        final Port port;
        public Explicit() { port = null; }
        @Inject public Explicit(Port port) { this.port = port; }
    }

    private IoCContainer setup(Class<?>... types) {
        var container = new IoCContainer();
        for (var type : types) container.register(type);
        return container;
    }

    @Test void registration() {
        assertNotNull(setup(Fast.class).getComponent(Fast.class));
    }

    @Test void constructor() {
        assertInstanceOf(Fast.class, setup(Explicit.class, Fast.class).getComponent(Explicit.class).port);
    }

    @Test void fiveLevels() {
        var root = setup(Root.class, Second.class, Third.class, Client.class, Safe.class).getComponent(Root.class);
        assertInstanceOf(Safe.class, root.second().third().client().port());
    }

    @Test void sixLevelsResolveFromAnInterfaceWithAConstrainedLeaf() {
        var container = setup(Application.class, Root.class, Second.class, Third.class,
                Client.class, Fast.class, Safe.class);
        var app = assertInstanceOf(Application.class, container.getComponent(EntryPoint.class));
        var leaf = app.root().second().third().client().port();
        assertInstanceOf(Safe.class, leaf);
        assertSame(container.getComponent(Safe.class), leaf);
        assertInstanceOf(Fast.class, container.getComponent(Port.class));
    }

    @Test void priority() {
        assertInstanceOf(Fast.class, setup(Safe.class, Fast.class).getComponent(Port.class));
    }

    @Test void constraints() {
        var client = setup(Client.class, Safe.class, Fast.class).getComponent(Client.class);
        assertInstanceOf(Safe.class, client.port());
    }

    @Test void tie() {
        assertThrows(AmbiguousComponentException.class, () -> setup(Fast.class, Peer.class).getComponent(Port.class));
    }

    @Test void missing() {
        assertThrows(MissingDependencyException.class, () -> setup(Client.class).getComponent(Client.class));
    }

    @Test void unsatisfied() {
        assertThrows(UnsatisfiedRequirementsException.class, () -> setup(Client.class, Fast.class).getComponent(Client.class));
    }

    @Test void cycle() {
        var error = assertThrows(CircularDependencyException.class, () -> setup(A.class, B.class).getComponent(A.class));
        assertEquals("A -> B -> A", error.getMessage());
    }

    @Test void singleton() {
        var c = setup(Fast.class);
        assertSame(c.getComponent(Port.class), c.getComponent(Fast.class));
    }

    @Test void transientScope() {
        var c = setup(Fresh.class);
        assertNotSame(c.getComponent(Fresh.class), c.getComponent(Fresh.class));
    }

    @Test void invalidRegistration() {
        for (var type : new Class<?>[]{String.class, Bad.class, Invalid.class}) {
            assertThrows(InvalidComponentException.class, () -> setup(type));
        }
        assertThrows(InvalidComponentException.class, () -> setup(Fast.class, Fast.class));
    }

    @Test void invalidConstructor() {
        assertThrows(InvalidComponentException.class, () -> setup(Unclear.class));
    }

    @Test void rejectsMultipleInjectConstructors() {
        assertThrows(InvalidComponentException.class, () -> setup(MultipleInject.class));
    }

    @Test void rejectsPrivateInjectionConstructor() {
        assertThrows(InvalidComponentException.class, () -> setup(Inaccessible.class));
    }

    @Test void rejectedRegistrationsLeaveTheRegistryUsable() {
        var container = new IoCContainer();
        assertThrows(InvalidComponentException.class, () -> container.register(null));
        assertThrows(InvalidComponentException.class, () -> container.register(AbstractProvider.class));
        container.register(Safe.class);
        assertInstanceOf(Safe.class, container.getComponent(Port.class));
    }

    @Test void causePreserved() {
        var error = assertThrows(ComponentInstantiationException.class, () -> setup(Broken.class).getComponent(Broken.class));
        assertInstanceOf(IllegalStateException.class, error.getCause());
    }
}
