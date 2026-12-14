# ADR 0001: Modular monolith in a single Maven module

- Status: Accepted
- Date: 2026-12-11

## Context

OpenMarket has many business areas (accounts, orders, risk, matching, ledger, settlement). A trade touches several of them and must stay consistent. We are one developer learning the domain, and we want to run the whole system with minimal setup.

## Decision

Build one Spring Boot application, deployed as one unit, with one Maven module. Business modules are Java packages under `com.openmarket`, for example `com.openmarket.account`. Each package has `api`, `application`, `domain` and `infrastructure` sub-packages.

## Alternatives considered

| Option | Why not |
|---|---|
| Microservices | A trade would need distributed transactions or sagas. Adds network failures, deployment and tracing work before we understand the domain. |
| Multi-module Maven build | Enforces boundaries at compile time, but adds build complexity. ArchUnit gives enough enforcement (see ADR 0002). |

## Consequences

- One ACID transaction can span modules, for example reserving cash and recording an order.
- Boundaries rely on discipline and tests, so ADR 0002 is essential.
- A module can be extracted into a service later if a concrete problem justifies it, for example the matching engine needing independent scaling. Clean module APIs and events make that possible.
