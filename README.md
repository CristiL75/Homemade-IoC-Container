# Homemade IoC Container

This CBSE project explores how a framework can own component creation and select providers using non-functional requirements (NFRs). Two independent console applications use the same Java 21 library. All sensor values, quality scores, transactions and notifications are illustrative simulations.

## Build, test and run

Use JDK 21 and Maven 3.9.9. Check that `mvn -v` reports Java 21. From the project root in PowerShell, run

```powershell
mvn clean verify
java -cp "ioc-core/target/classes;smart-bms/target/classes" bms.SmartBmsApplication
java -cp "ioc-core/target/classes;order-system/target/classes" orders.OrderApplication
```

On Linux or macOS replace each classpath semicolon with a colon. Maven needs access to its dependencies on the first build. Verification runs JUnit 5 in all three modules. See each module's `target/surefire-reports` for details. Run `mvn clean` after the demo to remove build outputs.

## Project structure and architecture

- `ioc-core` contains the annotations, reflection code and exceptions in package `ioc`. It has no application dependencies.
- `smart-bms` and `order-system` each depend only on the core at runtime. Each module has production sources under `src/main/java` and tests under `src/test/java`.
- `diagrams` contains UML sources and exports. The [traceability matrix](docs/traceability.md) connects the assignment to code and tests.

Inversion of control moves object creation from the consumer into the framework. Constructor injection is how the framework supplies collaborators. Only the application entry point needs to know which classes are available.

`IoCContainer` exposes registration and lookup. `ComponentRegistry` stores one `ComponentDescriptor` per class. During registration the descriptor validates annotations and selects a constructor using reflection. It records each parameter type and its optional @Requires annotation in declaration order. The resolver reuses this immutable list on every lookup. At lookup the registry uses Java assignability to find providers, including inherited interfaces and superclasses. `ImplementationSelector` ranks eligible providers. `DependencyResolver` walks constructor parameters, creates dependencies first and invokes the constructor with those objects.

## Add an application

Save this example as Demo.java in a module that depends on the core.

```java
import ioc.*;

public class Demo {
    public interface Clock { long now(); }

    @Component(priority = 5)
    @Quality(latencyMs = 2)
    public static class LocalClock implements Clock {
        public long now() { return System.currentTimeMillis(); }
    }

    @Component
    public record Report(@Requires(maxLatencyMs = 10) Clock clock) {}

    public static void main(String[] args) {
        var container = new IoCContainer();
        container.register(LocalClock.class);
        container.register(Report.class);
        System.out.println(container.getComponent(Report.class).clock().now());
    }
}
```

Register public concrete annotated classes explicitly before the first lookup. Nested classes must be static. Use a single public constructor or mark exactly one public constructor with `@Inject` when declaring several. A sole declared constructor is accepted without the annotation if public. Every parameter is a dependency resolved by raw type. Use `@Requires` on each parameter independently. Registration order has no effect on ranking.

## Selection and quality

Both demos use illustrative configuration metadata for every @Quality score and @Requires threshold. None of these values come from real-world measurements. Registration rejects out-of-range values on the implementation or its selected constructor with InvalidComponentException.

| Offered by @Quality | Constraint in @Requires | Valid range | Default offer and limit |
|---|---|---|---|
| reliability | minReliability | 0-100 | 0 |
| security | minSecurity | 0-100 | 0 |
| performance | minPerformance | 0-100 | 0 |
| latencyMs | maxLatencyMs | nonnegative milliseconds | Integer.MAX_VALUE |
| cost | maxCost | nonnegative relative units | Integer.MAX_VALUE |

1. Find every registered implementation assignable to the requested type. An empty set raises `MissingDependencyException`.
2. Apply all five inclusive bounds together. Omitted constraints and top-level lookups are unrestricted. Missing offers use the conservative defaults above. If no candidate survives, raise `UnsatisfiedRequirementsException`.
3. Select the greatest signed integer priority, default 0. Only a tie at the highest eligible priority raises `AmbiguousComponentException`. There is no secondary score or registration-order tie breaker.
4. Resolve the winner recursively. A broken dependency in the winner propagates its error without retrying lower-ranked candidates.

### Independent constructor requirements

The application requests `container.getComponent(MonitoringService.class)`. During recursive construction the container evaluates each parameter separately, including repeated uses of the same interface. For example, the SmartBMS temperature service declares these parameters.

```java
@Requires(minReliability = 98) SensorGateway primary,
@Requires(maxLatencyMs = 20, minPerformance = 90) SensorGateway backup
```

A provider that fails even one bound is excluded regardless of priority. A score exactly on a bound qualifies. An unannotated provider can satisfy unrestricted parameters, but fails any positive minimum or maximum below Integer.MAX_VALUE for latency or cost. Negative priorities are valid, including Integer.MIN_VALUE. A tie among lower-ranked or excluded candidates has no effect. If a single implementation satisfies both parameters and wins both rankings, its scope determines whether the objects are shared. Selection always precedes the singleton cache lookup.

An ambiguity report names the tied leaders and their priority. An unsatisfied request reports the requested bounds and every compatible provider's offered quality. See `SelectionTest` for executable examples.

## Lifecycles, diagnostics and limits

The default SINGLETON scope caches each successfully constructed implementation once per container across contracts. TRANSIENT creates a fresh instance per resolution. A singleton retains any transient it received at construction. The first lookup with a non-null type freezes registration even when resolution fails. Create another container to change configuration.

### Recursive injection and errors

A lookup resolves constructor parameters in declaration order, then invokes the constructor with the resulting objects. For example, SmartBMS resolves MonitoringService -> TemperatureService -> SensorGateway -> CommunicationTransport. A transport is created before the gateway that needs it. Application code only registers classes and requests the root interface.

Each lookup tracks an ordered set of active implementation classes. A repeated class on the current path closes a cycle. The message includes the root, the entire path and the repeated class, for example `Root -> Branch -> Loop -> Branch`. Each branch leaves the path on success or failure, so sibling branches can share a dependency. Recursion has no configured depth limit. Very deep graphs can exhaust the JVM stack.

| Exception | When it occurs |
|---|---|
| `InvalidComponentException` | Invalid registration, inaccessible or ambiguous injection constructor, invalid quality metadata, late registration or null lookup type |
| `MissingDependencyException` | No registered class provides the requested type |
| `UnsatisfiedRequirementsException` | Compatible providers exist but all fail at least one bound |
| `AmbiguousComponentException` | Several eligible providers share the highest priority |
| `CircularDependencyException` | Resolution revisits an active implementation in either scope |
| `ComponentInstantiationException` | Reflection, class initialization or constructor invocation fails. Inspect `getCause()` for the underlying failure. |

Selection errors end the path at the unresolved contract. Construction errors end it at the selected implementation. Registration validates local metadata immediately. Graph errors surface when a lookup reaches the affected dependency. Failed instances never enter the singleton cache. Successfully created dependencies remain cached even if a parent fails.

Use one thread per container. There is no synchronization, classpath scanning, setter injection, generic type matching, scalar configuration binding or disposal callback. Compared with Spring or Guice, the project focuses on explicit registration and constructor injection with a small fixed quality policy. It omits proxy interception and advanced binding mechanisms.

## SmartBMS demonstration

Follow MonitoringService -> TemperatureService -> SensorGateway -> CommunicationTransport. The primary gateway needs reliability >=98, selecting Bacnet (99). The backup needs performance >=90 and latency <=20 ms, selecting Modbus (95 and 15 ms). The higher-priority generic simulator fails both profiles. Both adapters read synthetic AHU snapshots from the same simulated transport.

| Cycle | Simulated event | Monitoring result |
|---|---|---|
| 1 | Normal supply at 20 C | Save the baseline |
| 2 | BACnet times out and Modbus returns 30 C and 750 Pa | Save the backup sample and report high temperature and high duct pressure |
| 3 | Supply falls to 12 C, filter pressure drop reaches 280 Pa and the exhaust fan stops | Save the sample and report low temperature, dirty filter and fan failure |
| 4 | Both gateways time out | Report communication failure and skip storage |
| 5 | BACnet recovers | Save the normal reading |

The simulated alarm limits are a supply deviation greater than 5 C in either direction, duct pressure more than 100 Pa above target, filter differential above 200 Pa or either fan stopped. Both fans are expected to run during the demo. These are illustrative thresholds. All values, including valve positions, are simulated observations. The program sends no equipment commands and uses no network services.

Both repositories and both notification services qualify. The container selects in-memory storage (priority 10 versus 0 for file storage) and console notifications (1 versus 0 for simulated email). Four samples remain in memory until exit.

## Order demonstration

The application requests `OrderService` from the same container as SmartBMS uses, in a separate process. The container selects two payment providers independently for the constructor of `DefaultOrderService`. The client chooses a checkout profile through the interface. It never names a provider during checkout.

| Profile | Min security | Min performance | Max cost | Selected provider |
|---|---:|---:|---:|---|
| Standard | 95 | 85 | 5 | SimulatedCardPaymentService |
| Economy | 99 | 60 | 1 | SimulatedBankTransferService |

The illustrative card scores are 98 for security, 95 for performance and 4 for cost. Bank transfer scores 99, 65 and 1 respectively. Bank transfer has higher priority but falls below the standard performance minimum. Card payment exceeds the economy cost limit and falls below its security minimum.

Five notebooks are available at 450 cents each. Standard checkout reserves two and charges a simulated 900 cents. Economy checkout reserves one and charges a simulated 450 cents. Each checkout stores the order in memory before printing a simulated email. The final request for four exceeds the two remaining units and stops before payment, storage or notification.

Both applications provide optional file repositories. Increasing their priority above 10 enables append-only Reading.log or Order.log in the working directory. The demos have no durable inventory, rollback or real external services.

## UML component diagrams

Dashed arrows point to required interfaces. Solid lines connect providers to their interfaces. The entry point registers components and requests the root contract. Blue marks the entry point and container, green marks providers injected by the demo configuration, and amber marks registered alternatives. The primary and backup gateways are both injected, as are the standard and economy payment providers.

![SmartBMS](diagrams/smart-bms.svg)

![Orders](diagrams/order-system.svg)

PNG copies are alongside the SVGs. Regenerate with PlantUML 1.2025.4 using the embedded Smetana layout engine.

```sh
java -jar plantuml.jar -tpng diagrams
java -jar plantuml.jar -tsvg diagrams
```
