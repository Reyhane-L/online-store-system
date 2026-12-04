# Online Store System — Design Document

## Team

| Name | Student ID |
|---|---|
| _TODO_ | _TODO_ |
| _TODO_ | _TODO_ |

**Repository:** https://github.com/Reyhane-L/online-store-system

**Division of responsibilities:** _TODO_

## 1. Introduction

The system is a console online store written in Java 17. Guests browse and search the catalog.
Customers register, manage their profile and addresses, fill a cart, place an order, pay through
a simulated gateway and review products they bought. An administrator manages products and stock
and views all orders. Data is held in memory and messages are simulated.

## 2. Class diagram

_Insert the four rendered images: domain, services, DTOs, console UI
(`docs/uml/class-diagram-*.puml`)._

The domain model protects its own rules. The services depend on repository, gateway and
notification interfaces, and the `app` package connects them to implementations.

## 3. Object diagram

_Insert `docs/uml/object-diagram.puml`._

A moment in the test scenario: a paid order with one failed and one confirmed payment. The order
keeps the old product name and price although the product was edited afterwards.

## 4. Activity diagram

_Insert `docs/uml/activity-diagram.puml`._

Checkout and payment, including a missing address, a declined payment and a wrong amount.

## 5. Component diagram

_Insert `docs/uml/component-diagram.puml`._

## 6. Deployment diagram

_Insert `docs/uml/deployment-diagram.puml`._

The whole application runs as one Java process on the user's computer.

## 7. SOLID refactoring

- **Single Responsibility:** start-up data, console wiring, menus and message display are now
  separate classes.
- **Open/Closed:** error texts and main menus are added by registration instead of editing
  conditional logic.
- **Liskov Substitution:** no violation was found; services rely only on interface contracts.
- **Interface Segregation:** one storage object that exposed everything was replaced by small
  repository interfaces.
- **Dependency Inversion:** services and menus depend on interfaces; implementations are chosen
  in one place.

Details are in `docs/solid-review.md`.
