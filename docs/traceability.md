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
