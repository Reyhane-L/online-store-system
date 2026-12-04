# SOLID review and refactoring

## Changes

| Principle | Problem found | Change |
|---|---|---|
| Single Responsibility | `ServiceRegistry` wired services and also created the administrator and categories. `ConsoleApp` wired every menu, ran the loop and handled three role menus. `ViewPrinter` formatted views and also consumed the notification queue. | `BootstrapService` and `DemoDataSeeder` create start-up data. `ConsoleAppFactory` wires the console, `MainMenu` shows one menu and `ConsoleApp` only runs the loop. `NotificationInbox` shows and clears messages. |
| Open/Closed | `ErrorMessages` was a chain of `instanceof` checks. `ConsoleApp` had one hard-coded method per role. | Error texts are registered in an `ErrorCatalog` whose lookup does not change. Main menus are `MainMenu` objects built from a list of options. A new error or menu is added by a registration. |
| Liskov Substitution | No violation found. | Services use only the contracts of the repository, gateway and notification interfaces, and save entities after changing them, so a storage implementation that copies data can replace the in-memory one. |
| Interface Segregation | Every service received `InMemoryDatabase` and could reach all collections. | One small repository interface per kind of data; each service receives only those it uses. The gateway simulator is a separate interface from `PaymentGateway`, and `NotificationFeed` from `NotificationSender`. |
| Dependency Inversion | Services depended on the concrete `InMemoryDatabase`. `CheckoutMenu` depended on `SimulatedPaymentGateway`. | Services depend on repository interfaces and `CheckoutMenu` on `GatewaySimulator`. Concrete classes are chosen in the `app` package. |

An earlier step of this refactoring had already introduced `NotificationFeed`, so that the
console no longer depends on `InMemoryNotificationSender`.

## Limits

- Services still use the concrete classes `AccessPolicy` and `AccountLookup`. They hold rules
  rather than infrastructure and have a single implementation.
- `PaymentService` switches over `GatewayStatus`, a closed set of two values.
- Registering a new error text still means adding a line in `ErrorMessages`.
- The in-memory repositories have no transactions; a persistent implementation would need them.

## Verification

- Main and test sources compile with `javac --release 17` (JDK 21).
- `ScenarioCheck` passes all 55 checks.
- A scripted customer and administrator session produced the same output before and after the
  refactoring, after masking generated ids, references and times.
- The Maven commands were not run in the review environment.
