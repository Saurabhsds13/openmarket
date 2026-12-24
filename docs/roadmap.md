# OpenMarket Roadmap

This file is the single source of truth for sprint scope and agreed decisions. Change it only with explicit approval.

## Agreed decisions

| # | Decision |
|---|---|
| 1 | Modular monolith. One Spring Boot application, one deployable. |
| 2 | Single Maven module. Packages are organised by business domain. |
| 3 | ArchUnit tests enforce module boundaries. |
| 4 | Java 21, Spring Boot 4.2.x (see ADR 0009), MySQL (ADR 0010), Flyway. |
| 5 | One MySQL schema. Each table is logically owned by one business module. |
| 6 | `BigDecimal` in Java and `DECIMAL` in MySQL. Never `float` or `double`. Money, prices, tick sizes and quantities have separate precision rules. |
| 7 | Monetary values are strings in JSON. |
| 8 | In-memory matching engine, designed for persistence, concurrency, idempotency and restart recovery. No duplicate executions. |
| 9 | Append-only double-entry ledger. Every transaction balances. |
| 10 | T+1 settlement is a simplified simulation rule. Differences from real markets are documented. |
| 11 | Fictional investor data only. No real KYC and no sensitive personal data. |
| 12 | Authentication is deferred to Sprint 10. |
| 13 | Default branch is `main`. License is MIT. |
| 14 | Testcontainers is added once Docker is installed. |
| 15 | No Redis, Kafka, Kubernetes or microservices until a specific problem justifies them. |

## Sprints

| Sprint | Goal | Scope | Status |
|---|---|---|---|
| 1 | Foundation | Repository structure, business and architecture documentation, initial schema design, domain understanding | Done |
| 2 | Backend foundation | Java 21 and Spring Boot, Maven, MySQL and Docker Compose, Flyway, health endpoint, instrument module, account module, first API and integration tests | In progress |
| 3 | Order management | Order domain model, buy and sell APIs, validation, lifecycle and status transitions, idempotency foundations | Planned |
| 4 | Risk and balance reservation | Available cash and quantity checks, reservation of funds and holdings, rejection scenarios | Planned |
| 5 | Exchange simulator | Price-time priority, matching engine, partial fills, execution records, matching tests | Planned |
| 6 | Portfolio and ledger | Cash movements, holdings updates, double-entry ledger, reconciliation | Planned |
| 7 | Clearing and settlement | Settlement obligations, batches, simulated lifecycle | Planned |
| 8 | Frontend | React and TypeScript, dashboard, instruments, order entry, order book, order history, portfolio | Planned |
| 9 | Real-time and observability | WebSocket updates, market event simulation, metrics, logs, dashboards | Planned |
| 10 | Engineering maturity | Security, performance and concurrency testing, CI/CD, architecture documentation, demo | Planned |

## Sprint 1 checklist

- [x] Repository hygiene: `.gitignore`, `.editorconfig`, `LICENSE`, `README.md`
- [x] Roadmap and architecture overview
- [x] Domain glossary and a walkthrough of an Indian equity trade
- [x] Initial schema design for the Sprint 2 tables (approved)
- [x] Architecture decision records for the agreed decisions
- [x] Kiro steering files

## Sprint 2 progress

- [x] Spring Boot 4.2 skeleton and health endpoint
- [x] `Money`, `Price`, `TickSize`, `Quantity`
- [x] MySQL, Flyway and JPA configuration
- [x] Instrument module with a read-only API and seed data
- [x] OpenAPI and Swagger UI
- [x] Account tables, entities and repositories (step 1)
- [x] Investor registration API (step 2)
- [ ] Open a trading account (step 3)
- [ ] Deposits with idempotency and account lookup (step 4)
- [ ] ArchUnit module-boundary tests
- [ ] Docker Compose and Testcontainers (blocked until Docker Desktop is installed)

## Testing backlog

The owner chose to build Sprint 2 features first and test them manually, then add automated tests later. Everything below has no automated test yet. Each item must be written before Sprint 3 starts.

| Area | Tests still to write |
|---|---|
| Architecture | ArchUnit rules from ADR 0002 |
| OpenAPI | Spec is served and lists the instrument paths |
| Account domain | `Investor.register` validation, `TradingAccount.open` |
| Account persistence | Save and reload, unique email, `CHECK` constraints, foreign key |
| Investor API | Registration, validation errors (400), duplicate email (409) |
| Open account | Active investor succeeds, suspended investor gets 422 |
| Deposits | Success, replay, same key with another amount, limit, closed account, concurrent deposits |
| Test database | A separate `openmarket_test` database, or Testcontainers once Docker exists |

Tests that exist today: 63, covering the skeleton, the money types, the database foundation and the instrument module.
## Prerequisites by sprint

| Need | First required in | Status |
|---|---|---|
| JDK 21 | Sprint 2 | Available (`JAVA_HOME` points to `jdk-21.0.10`) |
| Maven 3.9+ | Sprint 2 | Available (3.9.11) |
| MySQL 8 | Sprint 2 | Available locally (8.0.46, service `MySQL80`) |
| Docker Desktop | Sprint 2 (Compose, Testcontainers) | Not installed. Owner installs later. Compose file and Testcontainers tests are written but cannot run until then |
| Node 20+ | Sprint 8 | Available (22.x) |
