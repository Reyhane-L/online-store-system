# UML sources

PlantUML sources for the refactored code. Render them with the PlantUML plugin of IntelliJ IDEA
or VS Code and export each one as PNG or SVG.

| Diagram | File | Based on |
|---|---|---|
| Class (domain) | `class-diagram-domain.puml` | `model/**` |
| Class (services) | `class-diagram-services.puml` | `Main`, `app`, `service`, `repository/**` |
| Class (DTOs) | `class-diagram-dto.puml` | `service/dto` |
| Class (console UI) | `class-diagram-cli.puml` | `cli` |
| Object | `object-diagram.puml` | `ScenarioCheck.cartAndCheckoutAndPayment()` after the product update |
| Activity | `activity-diagram.puml` | `CheckoutMenu`, `CheckoutService`, `PaymentService`, `Order` |
| Component | `component-diagram.puml` | package dependencies and `app/ServiceRegistry` |
| Deployment | `deployment-diagram.puml` | `pom.xml`, `Main` |

The class diagram is split into four files to stay readable. Together they declare every
top-level type under `src/main/java`. They list fields and public methods; constructors and
record accessors are left out. A type marked `<<external>>` is detailed in another of the four
files. Object ids and gateway references are generated at run time.
