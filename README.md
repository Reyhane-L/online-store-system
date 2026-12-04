# Online Store System

A console online store written in Java 17: accounts, catalog, shopping cart, checkout,
simulated payment, order history, reviews and inventory management. Data is kept in memory and
there are no external dependencies.

## Team

| Name | Student ID | Responsibilities |
|---|---|---|
| _TODO_ | _TODO_ | _TODO_ |
| _TODO_ | _TODO_ | _TODO_ |

## Project structure

```
src/main/java/com/onlinestore/
  Main.java          entry point: configuration and start-up
  app/               composition root, console wiring, demo data
  cli/               console menus and output
  service/           use cases, access checks, gateway and notification interfaces and simulators
  service/dto/       data passed between the services and the console
  repository/        storage interfaces
  repository/memory/ in-memory implementations
  model/             entities, value objects, business rules, domain exceptions
src/test/java/       ScenarioCheck, a framework-free check of the business rules
docs/                design document, SOLID review, UML sources (docs/uml)
pom.xml              Maven build
```

The console depends on the services; the services depend on the domain model and on interfaces.
Only the `app` package chooses concrete storage and adapters.

## Run

Requires JDK 17 or newer and Maven.

```bash
mvn compile exec:java
# or
mvn package && java -jar target/online-store-1.0-SNAPSHOT.jar
```

In IntelliJ IDEA, open `pom.xml` as a project and run `com.onlinestore.Main`.

Demo administrator: `admin@shop.com` / `Admin123!` (override with the environment variables
`ONLINESTORE_ADMIN_EMAIL` and `ONLINESTORE_ADMIN_PASSWORD`). Four products and three categories
are created at start-up. Customers register from the guest menu. E-mails and SMS are simulated
and printed in the terminal.

## Check the business rules

```bash
mvn test-compile
java -ea -cp target/classes:target/test-classes com.onlinestore.ScenarioCheck
```

On Windows, separate the class path entries with `;` instead of `:`.

## Documentation

- [Design document](docs/design-document.md)
- [SOLID review](docs/solid-review.md)
- [UML sources](docs/uml/README.md)

## Git workflow

`main` holds stable versions and `develop` integrates the team's work. Each member has a
personal branch and creates feature branches from it. A feature branch is merged into the
personal branch by pull request, and the personal branch into `develop` by a pull request that
the other member reviews. Commit messages follow `<type>: <short summary>`.
