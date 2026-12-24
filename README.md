# OpenMarket

An educational stock-market ecosystem and exchange simulator inspired by the Indian stock market.

> **Simulation only.** OpenMarket never executes real financial transactions, never connects to a real exchange or broker, and uses fictional investor data only. Nothing here is investment advice.

## What it simulates

Investors, trading accounts, stocks, buy/sell orders, pre-trade risk checks, exchange matching, executions, portfolios, a double-entry ledger, and clearing and T+1 settlement (a simplified rule, not a replica of real market processes).

## Technology

| Area | Stack |
|---|---|
| Backend | Java 21, Spring Boot, Maven, Spring Data JPA, MySQL, Flyway, JUnit 5, Mockito, Testcontainers, ArchUnit |
| Frontend | React, TypeScript, Vite, Tailwind CSS |
| Infrastructure | Docker Compose, GitHub Actions, OpenAPI, Spring Boot Actuator |

## Architecture in one paragraph

A modular monolith: one Spring Boot application and one MySQL schema, split into business modules (identity, accounts, instruments, orders, risk, matching, trades, portfolio, ledger, settlement). Modules communicate only through public interfaces and events, and ArchUnit tests enforce this.

## Getting started

1. Install JDK 21 and Maven 3.9+, and make sure `JAVA_HOME` points to JDK 21.
2. Set up the local MySQL database: [docs/database-setup.md](docs/database-setup.md).
3. Run the tests: `mvn -f backend test`.

## Financial precision rules

- `BigDecimal` in Java and `DECIMAL` in MySQL. Never `float` or `double`.
- Money, prices, tick sizes and quantities each have their own precision rules.
- Monetary values are strings in JSON.

## Roadmap

| Sprint | Goal | Status |
|---|---|---|
| 1 | Foundation | Done |
| 2 | Backend foundation, instruments and accounts | In progress |
| 3 | Order management | Planned |
| 4 | Risk and balance reservation | Planned |
| 5 | Exchange simulator | Planned |
| 6 | Portfolio and ledger | Planned |
| 7 | Clearing and settlement | Planned |
| 8 | Frontend | Planned |
| 9 | Real-time simulation and observability | Planned |
| 10 | Engineering maturity, including security | Planned |

Details and agreed decisions: [docs/roadmap.md](docs/roadmap.md). Architecture: [docs/architecture/overview.md](docs/architecture/overview.md). Learning notes with interview questions: [docs/learning](docs/learning/README.md). API reference: [docs/api.md](docs/api.md).

## License

MIT. See [LICENSE](LICENSE).
