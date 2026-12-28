# Assignment traceability

| Requirement | Implementation | Verification | Guide |
|---|---|---|---|
| 1. Component creation and composition | ComponentDescriptor, DependencyResolver | ContainerTest.constructor, invalidConstructor | README architecture and example |
| 2. Configuration | Component, Inject, Quality, Requires, Scope, ComponentRegistry | ContainerTest.registration, invalidRegistration | README selection table |
| 3. Client API | IoCContainer | ContainerTest.registration, MonitoringTest.gateways | README example |
| 4. Implementation selection | ImplementationSelector | ContainerTest.priority, tie, missing | README selection steps |
| 5. NFR handling | ImplementationSelector, ComponentDescriptor | ContainerTest.constraints, unsatisfied, MonitoringTest.gateways | README quality and demos |
| 6. Transitive injection | DependencyResolver | ContainerTest.fiveLevels, cycle, singleton, transientScope | README lifecycles and diagnostics |
| 7. Generic framework | SmartBmsApplication, OrderApplication | MonitoringTest.alarmsAndRecovery, OrderTest.checkout | README demonstrations |
| 8. Component diagrams | Both application registration lists and constructor contracts | Compare registered providers and required interfaces with rendered diagrams during review | [SmartBMS](../diagrams/smart-bms.puml) and [Orders](../diagrams/order-system.puml) |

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
