package ioc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ResolutionTest {
    public interface Service {}
    public interface Port {}
    @Component public record Root(Branch branch) implements Service {}
    @Component public record Branch(Port port) {}
    @Component(scope = Scope.TRANSIENT) public record Loop(Branch branch) implements Port {}
    @Component public record Self(Self self) {}
    @Component public record First() implements Port {}
    @Component public record Second() implements Port {}
    @Component public record Restricted(@Requires(minSecurity = 90) Port port) implements Service {}
    @Component public static class Broken implements Port {
        public Broken() { throw new IllegalStateException("offline"); }
    }

    private IoCContainer configure(Class<?>... providers) {
        var container = new IoCContainer();
        container.register(Root.class);
        container.register(Branch.class);
        for (var provider : providers) container.register(provider);
        return container;
    }

    @Test void nestedCycleIncludesTheRootAndRepeatedNode() {
        var container = configure(Loop.class);
        var error = assertThrows(CircularDependencyException.class, () -> container.getComponent(Service.class));
        assertEquals("Root -> Branch -> Loop -> Branch", error.getMessage());
    }

    @Test void directCycle() {
        var container = configure(Self.class);
        var error = assertThrows(CircularDependencyException.class, () -> container.getComponent(Self.class));
        assertEquals("Self -> Self", error.getMessage());
    }

    @Test void missingDependencyIncludesItsConsumers() {
        var error = assertThrows(MissingDependencyException.class, () -> configure().getComponent(Service.class));
        assertTrue(error.getMessage().contains("Root -> Branch -> Port"));
    }

    @Test void ambiguousDependencyIncludesItsConsumers() {
        var container = configure(First.class, Second.class);
        var error = assertThrows(AmbiguousComponentException.class, () -> container.getComponent(Service.class));
        assertTrue(error.getMessage().contains("Root -> Branch -> Port"));
    }

    @Test void unsatisfiedDependencyIncludesItsConsumer() {
        var container = configure(Restricted.class, First.class);
        var error = assertThrows(UnsatisfiedRequirementsException.class, () -> container.getComponent(Restricted.class));
        assertTrue(error.getMessage().contains("Restricted -> Port"));
    }

    @Test void failedConstructionPreservesCauseAndIsNeverCached() {
        var container = configure(Broken.class);
        for (int attempt = 0; attempt < 2; attempt++) {
            var error = assertThrows(ComponentInstantiationException.class, () -> container.getComponent(Service.class));
            assertTrue(error.getMessage().contains("Root -> Branch -> Broken"));
            assertInstanceOf(IllegalStateException.class, error.getCause());
            assertEquals("offline", error.getCause().getMessage());
        }
    }

    @Test void nullContractAndLateRegistrationAreRejected() {
        var container = configure(First.class);
        assertThrows(InvalidComponentException.class, () -> container.getComponent(null));
        assertInstanceOf(Root.class, container.getComponent(Service.class));
        assertThrows(InvalidComponentException.class, () -> container.register(Second.class));
    }
}
