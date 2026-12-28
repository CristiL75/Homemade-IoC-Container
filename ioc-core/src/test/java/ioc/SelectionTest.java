package ioc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SelectionTest {
    public interface Gateway {}
    public interface Monitor {}

    @Component(priority = -1)
    @Quality(reliability = 98, security = 90, performance = 80, latencyMs = 100, cost = 5)
    public record Primary() implements Gateway {}

    @Component(priority = Integer.MIN_VALUE)
    @Quality(reliability = 95, security = 99, performance = 95, latencyMs = 10, cost = 2)
    public record Backup() implements Gateway {}

    @Component(priority = -1) public record Peer() implements Gateway {}
    @Component(priority = 0) public record Preferred() implements Gateway {}

    @Component
    public record DualMonitor(@Requires(minReliability = 98, maxLatencyMs = 100) Gateway reliable,
                              @Requires(maxLatencyMs = 10) Gateway fast) implements Monitor {}

    @Component public record Reliable(@Requires(minReliability = 99) Gateway gateway) implements Monitor {}
    @Component public record Secure(@Requires(minSecurity = 91) Gateway gateway) implements Monitor {}
    @Component public record Fast(@Requires(minPerformance = 81) Gateway gateway) implements Monitor {}
    @Component public record Responsive(@Requires(maxLatencyMs = 99) Gateway gateway) implements Monitor {}
    @Component public record Cheap(@Requires(maxCost = 4) Gateway gateway) implements Monitor {}

    private IoCContainer configure(Class<?>... types) {
        var container = new IoCContainer();
        for (var type : types) container.register(type);
        return container;
    }

    @Test void eachParameterSelectsIndependentlyEvenAfterSingletonLookup() {
        var container = configure(Primary.class, Backup.class, DualMonitor.class);
        var preferred = container.getComponent(Gateway.class);
        var monitor = assertInstanceOf(DualMonitor.class, container.getComponent(Monitor.class));
        assertSame(preferred, monitor.reliable());
        assertInstanceOf(Backup.class, monitor.fast());
    }

    @Test void eachConstraintAloneCanRejectAnOffer() {
        for (var consumer : new Class<?>[]{Reliable.class, Secure.class, Fast.class, Responsive.class, Cheap.class}) {
            var container = configure(consumer, Primary.class);
            var error = assertThrows(UnsatisfiedRequirementsException.class,
                    () -> container.getComponent(Monitor.class), consumer.getName());
            assertTrue(error.getMessage().contains(Gateway.class.getName()));
            assertTrue(error.getMessage().contains(Primary.class.getName()));
        }
    }

    @Test void lowerTiesAreIgnoredInEitherRegistrationOrder() {
        var first = configure(Preferred.class, Peer.class, Primary.class);
        var last = configure(Primary.class, Peer.class, Preferred.class);
        assertInstanceOf(Preferred.class, first.getComponent(Gateway.class));
        assertInstanceOf(Preferred.class, last.getComponent(Gateway.class));
    }

    @Test void onlyTiedLeadersAppearInTheError() {
        var container = configure(Backup.class, Primary.class, Peer.class);
        var error = assertThrows(AmbiguousComponentException.class, () -> container.getComponent(Gateway.class));
        assertTrue(error.getMessage().contains(Primary.class.getName()));
        assertTrue(error.getMessage().contains(Peer.class.getName()));
        assertFalse(error.getMessage().contains(Backup.class.getName()));
    }

    @Test void ineligibleLeaderCannotCreateATie() {
        var container = configure(Peer.class, Primary.class, Backup.class, DualMonitor.class);
        var monitor = assertInstanceOf(DualMonitor.class, container.getComponent(Monitor.class));
        assertInstanceOf(Primary.class, monitor.reliable());
    }
}
