package ioc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AnnotationTest {
    public interface Service {}
    @Component public record DefaultService() implements Service {}
    @Component public record Consumer(@Requires Service service) {}

    @Test void defaultsAllowAnUnratedProvider() {
        var descriptor = ComponentDescriptor.inspect(DefaultService.class);
        assertEquals(0, descriptor.config().priority());
        assertEquals(Scope.SINGLETON, descriptor.config().scope());
        var q = descriptor.quality();
        assertEquals(0, q.reliability());
        assertEquals(0, q.security());
        assertEquals(0, q.performance());
        assertEquals(Integer.MAX_VALUE, q.latencyMs());
        assertEquals(Integer.MAX_VALUE, q.cost());

        var container = new IoCContainer();
        container.register(DefaultService.class);
        container.register(Consumer.class);
        assertSame(container.getComponent(DefaultService.class), container.getComponent(Consumer.class).service());
    }

    @Component @Quality(reliability = 100, security = 100, performance = 100, latencyMs = 0, cost = 0)
    public record Best() implements Service {}
    @Component public record Strict(@Requires(minReliability = 100, minSecurity = 100,
            minPerformance = 100, maxLatencyMs = 0, maxCost = 0) Service service) {}

    @Test void boundsAreInclusive() {
        var container = new IoCContainer();
        container.register(Best.class);
        container.register(Strict.class);
        assertInstanceOf(Best.class, container.getComponent(Strict.class).service());
    }

    @Component @Quality(reliability = -1) public record Reliability() {}
    @Component @Quality(security = 101) public record Security() {}
    @Component @Quality(performance = -1) public record Performance() {}
    @Component @Quality(latencyMs = -1) public record Latency() {}
    @Component @Quality(cost = -1) public record Cost() {}
    @Component public record MinReliability(@Requires(minReliability = 101) Service service) {}
    @Component public record MinSecurity(@Requires(minSecurity = -1) Service service) {}
    @Component public record MinPerformance(@Requires(minPerformance = 101) Service service) {}
    @Component public record MaxLatency(@Requires(maxLatencyMs = -1) Service service) {}
    @Component public record MaxCost(@Requires(maxCost = -1) Service service) {}

    @Test void registrationRejectsInvalidOffersAndRequirements() {
        var container = new IoCContainer();
        for (var type : new Class<?>[]{Reliability.class, Security.class, Performance.class,
                Latency.class, Cost.class, MinReliability.class, MinSecurity.class,
                MinPerformance.class, MaxLatency.class, MaxCost.class}) {
            assertThrows(InvalidComponentException.class, () -> container.register(type), type.getName());
        }
    }
}
