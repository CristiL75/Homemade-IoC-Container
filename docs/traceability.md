# Assignment traceability

| Professor's requirement | Implementation | Representative tests or review | Documentation |
|---|---|---|---|
| 1. Component creation and composition | `ComponentDescriptor`, `DependencyResolver` | `ContainerTest.constructor` | [Architecture](../README.md#framework-architecture), [constructors](../README.md#constructor-conventions) |
| 2. Component configuration | `ComponentRegistry`, `Component`, `Inject`, `Quality`, `Requires`, `Scope` | `AnnotationTest.registrationRejectsInvalidOffersAndRequirements` | [Registration](../README.md#configuration-and-registration) |
| 3. Client API | `IoCContainer` | `CoreApiTest.inheritedContractsShareOneProvider` | [Client example](../README.md#build-a-new-client) |
| 4. Implementation selection | `ComponentRegistry`, `ImplementationSelector` | `ContainerTest.priority`, `ContainerTest.tie`, `ContainerTest.missing` | [Selection](../README.md#implementation-selection) |
| 5. NFR handling | `ComponentDescriptor`, `ImplementationSelector` | `AnnotationTest.boundsAreInclusive`, `SelectionTest.eachConstraintAloneCanRejectAnOffer` | [Quality bounds](../README.md#non-functional-requirements) |
| 6. Transitive injection and failure reporting | `DependencyResolver` | `ContainerTest.fiveLevels`, `ResolutionTest.nestedCycleIncludesTheRootAndRepeatedNode` | [Resolution](../README.md#transitive-injection), [errors](../README.md#error-handling), [scopes](../README.md#component-lifecycles) |
| 7. Two independent applications | `SmartBmsApplication`, `OrderApplication` | `MonitoringTest.alarmsAndRecovery`, `OrderTest.bothProfilesShareInventoryAndStoreTheirOwnTotals` | [SmartBMS](../README.md#smartbms-demonstration), [orders](../README.md#order-management-system-demonstration) |
| 8. UML component diagrams | `SmartBmsApplication`, `HVACMonitoringService`, `OrderApplication`, `DefaultOrderService` | `MonitoringTest.gateways` and `OrderTest.checkout` check wiring. Manually compare diagram connections with registrations and constructor parameters. | [Diagrams and rendering](../README.md#uml-component-diagrams) |

## JUnit 5 scenario coverage

Run `mvn clean verify` from the project root. Each row identifies one representative test. The six-level graph follows Application -> Root -> Second -> Third -> Client -> Safe. An unrestricted lookup selects Fast, while the injected leaf must satisfy the quality constraints on Client.

| # | Scenario | Test |
|---|---|---|
| 1 | Registration | `ContainerTest.registration` |
| 2 | Constructor injection | `ContainerTest.constructor` |
| 3 | Interface resolution | `CoreApiTest.inheritedContractsShareOneProvider` |
| 4 | Transitive injection | `ContainerTest.sixLevelsResolveFromAnInterfaceWithAConstrainedLeaf` |
| 5 | NFR selection | `SelectionTest.eachParameterSelectsIndependentlyEvenAfterSingletonLookup` |
| 6 | Priority | `ContainerTest.priority` |
| 7 | Ambiguity | `SelectionTest.onlyTiedLeadersAppearInTheError` |
| 8 | Missing dependency | `ResolutionTest.missingDependencyIncludesItsConsumers` |
| 9 | Unsatisfied requirements | `SelectionTest.eachConstraintAloneCanRejectAnOffer` |
| 10 | Cycle detection | `ResolutionTest.nestedCycleIncludesTheRootAndRepeatedNode` |
| 11 | Singleton scope | `CoreApiTest.singletonCacheIsLocalToEachContainer` |
| 12 | Transient scope | `CoreApiTest.transientBranchesShareOnlyTheirSingletonDependency` |
| 13 | Invalid registration | `ContainerTest.rejectedRegistrationsLeaveTheRegistryUsable` |
| 14 | Invalid constructor | `ContainerTest.rejectsMultipleInjectConstructors` |
| 15 | SmartBMS integration | `MonitoringTest.alarmsAndRecovery` |
| 16 | Order integration | `OrderTest.bothProfilesShareInventoryAndStoreTheirOwnTotals` |
