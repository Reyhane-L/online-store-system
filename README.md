# Online Store – Phase 1, Part 2 (Domain model + Java implementation)

Java 17, Maven, in-memory storage, console (CLI) interface. No external dependencies.

## Run

```bash
mvn compile exec:java            # or: mvn package && java -jar target/online-store-1.0-SNAPSHOT.jar
```

In IntelliJ IDEA: open `pom.xml` as a project and run `com.onlinestore.Main`.
Demo administrator: `admin@shop.com` / `Admin123!`
(override with env vars `ONLINESTORE_ADMIN_EMAIL`, `ONLINESTORE_ADMIN_PASSWORD`).
Four demo products and three categories are seeded at start-up. Register customers from the
guest menu. E-mails / SMS are simulated and printed in the terminal (e.g. the reset token).

Scenario check of the business rules (BR-xx), no test framework needed:

```bash
mvn test-compile
java -ea -cp target/classes:target/test-classes com.onlinestore.ScenarioCheck
```

## Layers (dependencies point downwards only)

| Layer   | Package                       | Contents |
|---------|-------------------------------|----------|
| Main    | `com.onlinestore.Main`        | start-up, seed data |
| CLI     | `com.onlinestore.cli`         | `ConsoleApp`, 11 menus, `ConsoleIO`, `ViewPrinter`, `ErrorMessages`, `CliSession` |
| Service | `com.onlinestore.service(.dto)` | 13 use-case services, `AccessPolicy`, `InMemoryDatabase` (Map/List, not a layer), gateway/notification interfaces + simulators, DTO records, `ServiceRegistry` (manual DI) |
| Model   | `com.onlinestore.model.*`     | entities, value objects, enums, domain exceptions, business rules; depends on nothing else |

Model packages: `shared`, `account`, `address`, `catalog`, `cart`, `ordering`, `inventory`, `review`.

## Design notes

* **Aggregates** (`Account`, `AddressBook`, `Product`, `Cart`, `Order`) reference each other by
  typed `Id<T>` only. Mutators of inner entities (`CartItem`, `Address`, `Payment`) are
  package-private, so the root enforces every invariant.
* **Mutable types** document `AF`/`RI` and call `checkRep()` (active with `-ea`);
  immutable types are records with validation in the compact constructor.
* **Domain "notices"** are `DomainException` subclasses without UI text; `ErrorMessages`
  (CLI) turns them into messages.
* **Orders** copy item name/price and the shipping address (snapshots, BR-50).
  The final amount is fixed when the shipping address is attached; only a confirmed payment of
  exactly that amount makes the order `PAID`.
* **Assumptions** follow the "ambiguities" table of the design document (Q1–Q23): no automatic
  stock decrement or cart clearing after an order, currency USD, `UNPAID`/`PAID` only,
  "popular" = most ratings, a purchase = a paid order containing the product, etc.
* Small additions beyond the design document: `AuthenticationService.resolveRole`,
  `CheckoutService.listShippingAddresses`, and the `Texts`/`ContactGuard`/`Guard` helpers.
