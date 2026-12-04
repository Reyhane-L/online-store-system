# UML source and evidence

These PlantUML files describe the current implementation. They are source diagrams; no rendered
images or PDF are included at this stage.

| Diagram | Source evidence |
|---|---|
| Class | `src/main/java/com/onlinestore/model/**`; service dependencies and wiring in `service/ServiceRegistry.java`; integration ports in `service/PaymentGateway.java`, `service/NotificationSender.java`, and `service/NotificationFeed.java`. |
| Object | `src/test/java/com/onlinestore/ScenarioCheck.java`, especially `cartAndCheckoutAndPayment()` and the product update/snapshot check. Runtime-generated identifiers and gateway references are labelled as generated rather than fixed values. |
| Activity | `cli/CheckoutMenu.java`; `service/CheckoutService.java`; `service/PaymentService.java`; `model/cart/Cart.java`; `model/ordering/Order.java`; `service/SimulatedPaymentGateway.java`. |
| Component | Package layout and dependencies in `Main.java`, `cli/ConsoleApp.java`, `service/ServiceRegistry.java`, service implementations, and `service/dto/`. `NotificationFeed` is the CLI read-side port for queued simulated notifications. |
| Deployment | `pom.xml` (Java 17, JAR main class and Maven plugins), `README.md` (local run commands), `Main.java` (stdin/stdout and in-memory registry). Host operating system and physical deployment topology are unspecified. |

The deployment diagram intentionally models one local execution process. The payment gateway,
notification sender, and store shown inside it are current in-process implementations, not remote
infrastructure. The object diagram is a snapshot from the documented scenario runner; its IDs and
gateway references vary at runtime.
