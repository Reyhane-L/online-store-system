# SOLID Review — Current Implementation

## Review scope

Reviewed the Java source under `src/main/java/com/onlinestore`, focusing on class responsibilities,
extension points, inheritance, interface sizes, and dependencies between the CLI and service code.
The statements below distinguish clear findings from possible tradeoffs.

## Findings by principle

### Single Responsibility Principle (SRP)

**No clear violation identified.** `Main` chooses runtime configuration, seeds demo content, and
starts the CLI; `ServiceRegistry` wires services and provides bootstrap helpers. These have more
than one kind of operation, but both are startup/composition responsibilities in this small CLI.
Splitting them now would add structure without a demonstrated change pressure. The individual
services and menus are otherwise organized around specific use cases.

### Open/Closed Principle (OCP)

**No clear violation identified.** The payment and notification boundaries already use interfaces.
`PaymentService` branches on the two implemented `GatewayStatus` values (`CONFIRMED`, `DECLINED`),
which are the complete statuses in this simulation. Adding another status would require a change,
but no requirement for additional statuses or plug-in rules is present.

### Liskov Substitution Principle (LSP)

**No violation observed.** The inspected inheritance is primarily domain exception subclasses of
`DomainException`. The integration implementations implement small interfaces. No subclass
behavior contradicting its parent/interface contract was found.

### Interface Segregation Principle (ISP)

**No violation identified.** `PaymentGateway` and `NotificationSender` each expose one focused
operation. The CLI reads and clears queued notifications, which is not part of sending; that
read-side behavior is represented by a separate `NotificationFeed` interface after this refactor.

### Dependency Inversion Principle (DIP)

**Finding and change.** The CLI depended directly on `InMemoryNotificationSender` to display and
clear simulated messages. This coupled presentation classes to one concrete adapter. The change
adds `NotificationFeed` for that read-side contract. `InMemoryNotificationSender` now implements
both `NotificationSender` (send side) and `NotificationFeed` (CLI read side); `ConsoleApp`,
`AuthMenu`, `CheckoutMenu`, and `ViewPrinter` depend on `NotificationFeed`.

The use-case services still depend on concrete `InMemoryDatabase`. This is a potential storage
coupling if replaceable persistence becomes a requirement. The application is explicitly
in-memory today, and extracting repository ports for every map/list would be a broader persistence
design change without a current second implementation, so no such refactor was made.

## Changes implemented

- Added `service/NotificationFeed.java` with `getSent()` and `clear()` operations.
- Updated `InMemoryNotificationSender` to implement `NotificationFeed` as well as
  `NotificationSender`.
- Changed the CLI notification display path and `ServiceRegistry.notifications()` return type to
  the read-side interface.
- Updated the class and component UML sources to show the new interface and dependencies.

The outgoing notification flow and CLI display/clear behavior are intended to remain unchanged.

## Verification

The Maven verification command could not run because `mvn` is not installed and the repository has
no Maven wrapper. As an equivalent source-level check, all main and test Java files compiled with
`javac --release 17`, and the documented `ScenarioCheck` completed successfully: all 55 checks
passed. The classes were written under `/private/tmp`, not into the repository.
