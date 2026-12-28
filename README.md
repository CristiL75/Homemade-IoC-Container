# Homemade IoC Container

SmartBMS monitors a simulated air handling unit (AHU). The Order Management System reserves stock and processes simulated payments. Each console application creates its own instance of the same Java 21 container. Neither application needs a third-party dependency injection framework.

[Run the demos](#build-and-run) | [Build a new client](#build-a-new-client) | [Run tests](#testing) | [Check assignment coverage](#requirements-traceability)

## Assignment objectives

The Component-Based Software Engineering (CBSE) assignment asks how a framework can assemble components from their contracts. This project demonstrates three decisions a container makes.

- Which implementation satisfies a requested interface and its non-functional requirements (NFRs)?
- In what order should the framework construct dependencies, and when can it reuse an instance?
- How can a developer diagnose a missing, ambiguous or circular dependency?

The two applications demonstrate reuse across domains. The UML diagrams show which components can collaborate through each interface.

## Build and run

Use JDK 21 and Maven 3.9.9. Check that `mvn -v` reports Java 21. From the project root in PowerShell, run

```powershell
mvn clean verify
java -cp "ioc-core/target/classes;smart-bms/target/classes" bms.SmartBmsApplication
java -cp "ioc-core/target/classes;order-system/target/classes" orders.OrderApplication
```

On Linux or macOS replace each classpath semicolon with a colon. Maven needs access to its dependencies on the first build. Verification runs JUnit 5 in all three modules. See each module's `target/surefire-reports` for details. Run `mvn clean` after the demo to remove build outputs.

For Linux and macOS, the equivalent launch commands after the Maven build are

```sh
java -cp "ioc-core/target/classes:smart-bms/target/classes" bms.SmartBmsApplication
java -cp "ioc-core/target/classes:order-system/target/classes" orders.OrderApplication
```

## Project structure

```text
homemade-ioc/
  pom.xml          Maven parent and reactor build
  ioc-core/        Container, annotations and framework tests
  smart-bms/       AHU monitoring application and integration tests
  order-system/    Checkout application and integration tests
  diagrams/        PlantUML, SVG and PNG files
  docs/            Requirements and test coverage
```

Each Maven module keeps Java sources in `src/main/java` and JUnit tests in `src/test/java`. Both application modules depend on `ioc-core`. The core has no runtime dependency on either application.

## Inversion of control and dependency injection

Inversion of control (IoC) gives the framework responsibility for creating and connecting components. Dependency injection (DI) is the mechanism the framework uses to supply those connections. For example, `DefaultOrderService` declares two `PaymentService` parameters. The container selects a provider for each and passes both objects into the constructor. The service can then process orders without looking up payment implementations.

## Framework architecture

| Class | Responsibility |
|---|---|
| `IoCContainer` | Expose `register` and `getComponent` and freeze registration on first lookup |
| `ComponentRegistry` | Store registrations and find classes assignable to a requested contract |
| `ComponentDescriptor` | Validate annotations and use reflection to capture a constructor and its ordered parameter metadata |
| `ImplementationSelector` | Filter by quality requirements and rank remaining providers by priority |
| `DependencyResolver` | Track the active path, construct dependencies and cache singleton instances |

## Configuration and registration

Apply `@Component` to a public concrete implementation. Register each implementation once before the first lookup. Nested implementations must be static. The registry infers the provided types from the Java class, including superclasses and inherited interfaces. A client requests a contract with `getComponent(Contract.class)`. The container also supports concrete class lookups.

`@Component(priority = 5, scope = Scope.TRANSIENT)` assigns priority 5 and requests a fresh instance per resolution. The defaults are priority 0 and `Scope.SINGLETON`. Use `@Quality` on the implementation to describe what it offers.

### Constructor conventions

A single declared constructor must be public and needs no annotation. If the class declares multiple constructors, mark exactly one public constructor with `@Inject`. Every parameter is a required dependency resolved by its raw Java type. Put `@Requires` on individual parameters to narrow their eligible providers.

## Build a new client

After building the project, save this standalone example as `Demo.java` in the project root. It requests a report through an interface and lets the container supply a clock.

```java
import ioc.*;

public class Demo {
    public interface Clock { long now(); }
    public interface Report { long timestamp(); }

    @Component(priority = 5)
    @Quality(latencyMs = 2)
    public static class LocalClock implements Clock {
        public long now() { return System.currentTimeMillis(); }
    }

    @Component
    public static class ClockReport implements Report {
        private final Clock clock;

        @Inject
        public ClockReport(@Requires(maxLatencyMs = 10) Clock clock) {
            this.clock = clock;
        }

        public long timestamp() { return clock.now(); }
    }

    public static void main(String[] args) {
        var container = new IoCContainer();
        container.register(LocalClock.class);
        container.register(ClockReport.class);
        Report report = container.getComponent(Report.class);
        System.out.println(report.timestamp());
    }
}
```

Run the source file with Java 21.

```sh
java -cp ioc-core/target/classes Demo.java
```

The output is a Unix timestamp in milliseconds. Change `maxLatencyMs` to 1 and run again to see `UnsatisfiedRequirementsException`. The clock advertises an illustrative latency of 2 ms.

## Non-functional requirements

Both demos use illustrative configuration metadata for every @Quality score and @Requires threshold. None of these values come from real-world measurements. Registration rejects out-of-range values on the implementation or its selected constructor with InvalidComponentException.

| Offered by @Quality | Constraint in @Requires | Valid range | Default offer and limit |
|---|---|---|---|
| reliability | minReliability | 0-100 | 0 |
| security | minSecurity | 0-100 | 0 |
| performance | minPerformance | 0-100 | 0 |
| latencyMs | maxLatencyMs | nonnegative milliseconds | Integer.MAX_VALUE |
| cost | maxCost | nonnegative relative units | Integer.MAX_VALUE |

## Implementation selection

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

A provider that fails even one bound is excluded regardless of priority. A score exactly on a bound qualifies. A provider without `@Quality` can satisfy unrestricted parameters, but fails any positive minimum or maximum below Integer.MAX_VALUE for latency or cost. Negative priorities are valid, including Integer.MIN_VALUE. A tie among lower-ranked or excluded candidates has no effect. If a single implementation satisfies both parameters and wins both rankings, its scope determines whether the objects are shared. Selection always precedes the singleton cache lookup.

An ambiguity report names the tied leaders and their priority. An unsatisfied request reports the requested bounds and every compatible provider's offered quality. See `SelectionTest` for executable examples.

## Component lifecycles

The default SINGLETON scope caches each successfully constructed implementation once per container across contracts. TRANSIENT creates a fresh instance per resolution. A singleton retains any transient it received at construction. The first lookup with a non-null type freezes registration even when resolution fails. Create another container to change configuration.

## Transitive injection

A lookup resolves constructor parameters in declaration order, then invokes the constructor with the resulting objects. For example, SmartBMS resolves MonitoringService -> TemperatureService -> SensorGateway -> CommunicationTransport. A transport is created before the gateway that needs it. Application code only registers classes and requests the root interface.

Each lookup tracks an ordered set of active implementation classes. A repeated class on the current path closes a cycle. The message includes the root, the entire path and the repeated class, for example `Root -> Branch -> Loop -> Branch`. Each branch leaves the path on success or failure, so sibling branches can share a dependency. Recursion has no configured depth limit. Very deep graphs can exhaust the JVM stack.

## Error handling

| Exception | When it occurs |
|---|---|
| `InvalidComponentException` | Invalid registration, inaccessible or ambiguous injection constructor, invalid quality metadata, late registration or null lookup type |
| `MissingDependencyException` | No registered class provides the requested type |
| `UnsatisfiedRequirementsException` | Compatible providers exist but all fail at least one bound |
| `AmbiguousComponentException` | Several eligible providers share the highest priority |
| `CircularDependencyException` | Resolution revisits an active implementation in either scope |
| `ComponentInstantiationException` | Reflection, class initialization or constructor invocation fails. Inspect `getCause()` for the underlying failure. |

Selection errors end the path at the unresolved contract. Construction errors end it at the selected implementation. Registration validates local metadata immediately. Graph errors surface when a lookup reaches the affected dependency. Failed instances never enter the singleton cache. Successfully created dependencies remain cached even if a parent fails.

## SmartBMS demonstration

Follow MonitoringService -> TemperatureService -> SensorGateway -> CommunicationTransport. The primary gateway needs reliability >=98, selecting BACnet (99). The backup needs performance >=90 and latency <=20 ms, selecting Modbus (95 and 15 ms). The higher-priority generic simulator fails both profiles. Both adapters read synthetic AHU snapshots from the same simulated transport.

| Cycle | Simulated event | Monitoring result |
|---|---|---|
| 1 | Normal supply at 20 C | Save the baseline |
| 2 | BACnet times out and Modbus returns 30 C and 750 Pa | Save the backup sample and report high temperature and high duct pressure |
| 3 | Supply falls to 12 C, filter pressure drop reaches 280 Pa and the exhaust fan stops | Save the sample and report low temperature, dirty filter and fan failure |
| 4 | Both gateways time out | Report communication failure and skip storage |
| 5 | BACnet recovers | Save the normal reading |

The simulated alarm limits are a supply deviation greater than 5 C in either direction, duct pressure more than 100 Pa above target, filter differential above 200 Pa or either fan stopped. Both fans are expected to run during the demo. These are illustrative thresholds. All values, including valve positions, are simulated observations. The program sends no equipment commands and uses no network services.

Both repositories and both notification services qualify. The container selects in-memory storage (priority 10 versus 0 for file storage) and console notifications (1 versus 0 for simulated email). Four samples remain in memory until exit.

## Order Management System demonstration

The application requests `OrderService` from its own instance of `IoCContainer`. The container selects two payment providers independently for the constructor of `DefaultOrderService`. The client chooses a checkout profile through the interface. It never names a provider during checkout.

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

[SmartBMS source](diagrams/smart-bms.puml) and [PNG](diagrams/smart-bms.png) | [Order source](diagrams/order-system.puml) and [PNG](diagrams/order-system.png)

Place the PlantUML JAR in the project root as `plantuml.jar`. Regenerate with PlantUML 1.2025.4 using the embedded Smetana layout engine.

```sh
java -jar plantuml.jar -tpng diagrams
java -jar plantuml.jar -tsvg diagrams
```

## Testing

Run `mvn clean verify` at the project root to compile all modules and run the JUnit 5 suite. Check the reactor summary for `BUILD SUCCESS` and inspect each module's `target/surefire-reports` for failures, errors and skipped tests. The following commands run narrower checks.

```sh
mvn -pl ioc-core -Dtest=SelectionTest test
mvn -pl smart-bms -am test
mvn -pl order-system -am test
```

The `-am` option builds the required core module too. Core tests cover registration, selection, object lifetimes, errors and a six-level dependency graph. SmartBMS tests exercise gateway failover, alarms and recovery. Order tests check both payment profiles and confirm that rejected orders have no payment, storage or notification side effects. See the [16 test scenarios](docs/traceability.md#junit-5-scenario-coverage).

## Known limitations

- Use each container from one thread. Registration, resolution and the singleton cache are unsynchronized. Singleton scope provides no thread-safety guarantee for a component.
- Registration is explicit. There is no package scanning, configuration file loader, field injection, setter injection or automatic scalar binding.
- Resolution uses raw classes. For example, `List<String>` and `List<Integer>` have the same raw type. There is no automatic collection of all matching providers.
- The JVM stack limits recursive depth. Components have no automatic disposal callbacks. The demos use simulated data and do not implement transaction rollback.

## Comparison with existing containers

All three approaches separate the code using a service from the code that supplies it. Their configuration and selection mechanisms differ.

| Concern | Homemade container | Spring IoC | Guice |
|---|---|---|---|
| Configuration | Explicit registration of annotated classes | Bean definitions, Java configuration or component scanning | Modules and bindings |
| Selecting a provider | Inclusive NFR bounds followed by priority | Type matching with qualifiers and primary candidates | Binding keys based on type and optional qualifier |
| Injection | Constructors | Constructors, methods and fields | Constructors, methods and fields |
| Lifecycle | Singleton per container or transient per resolution | Singleton, prototype and additional scopes | Unscoped bindings, singletons and custom scopes |

The fixed quality policy makes selection easy to demonstrate. For example, a latency limit can exclude a higher-priority gateway without changing the monitoring service's code.

## Requirements traceability

| Professor's requirement | Implementation | Representative tests or review | Documentation |
|---|---|---|---|
| 1. Component creation and composition | `ComponentDescriptor`, `DependencyResolver` | `ContainerTest.constructor` | [Architecture](#framework-architecture), [constructors](#constructor-conventions) |
| 2. Component configuration | `ComponentRegistry`, `Component`, `Inject`, `Quality`, `Requires`, `Scope` | `AnnotationTest.registrationRejectsInvalidOffersAndRequirements` | [Registration](#configuration-and-registration) |
| 3. Client API | `IoCContainer` | `CoreApiTest.inheritedContractsShareOneProvider` | [Client example](#build-a-new-client) |
| 4. Implementation selection | `ComponentRegistry`, `ImplementationSelector` | `ContainerTest.priority`, `ContainerTest.tie`, `ContainerTest.missing` | [Selection](#implementation-selection) |
| 5. NFR handling | `ComponentDescriptor`, `ImplementationSelector` | `AnnotationTest.boundsAreInclusive`, `SelectionTest.eachConstraintAloneCanRejectAnOffer` | [Quality bounds](#non-functional-requirements) |
| 6. Transitive injection and failure reporting | `DependencyResolver` | `ContainerTest.fiveLevels`, `ResolutionTest.nestedCycleIncludesTheRootAndRepeatedNode` | [Resolution](#transitive-injection), [errors](#error-handling), [scopes](#component-lifecycles) |
| 7. Two independent applications | `SmartBmsApplication`, `OrderApplication` | `MonitoringTest.alarmsAndRecovery`, `OrderTest.bothProfilesShareInventoryAndStoreTheirOwnTotals` | [SmartBMS](#smartbms-demonstration), [orders](#order-management-system-demonstration) |
| 8. UML component diagrams | `SmartBmsApplication`, `HVACMonitoringService`, `OrderApplication`, `DefaultOrderService` | `MonitoringTest.gateways` and `OrderTest.checkout` check wiring. Manually compare diagram connections with registrations and constructor parameters. | [Diagrams and rendering](#uml-component-diagrams) |
