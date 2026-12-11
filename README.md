# OpenMarket

An educational stock-market ecosystem and exchange simulator inspired by the Indian stock market.

> **Simulation only.** OpenMarket never executes real financial transactions, never connects to a real exchange or broker, and uses fictional investor data only. Nothing here is investment advice.

## What it simulates

Investors, trading accounts, stocks, buy/sell orders, pre-trade risk checks, exchange matching, executions, portfolios, a double-entry ledger, and clearing and T+1 settlement (a simplified rule, not a replica of real market processes).

## Technology

| Area | Stack |
|---|---|
| Backend | Java 21, Spring Boot, Maven, Spring Data JPA, PostgreSQL, Flyway, JUnit 5, Mockito, Testcontainers, ArchUnit |
| Frontend | React, TypeScript, Vite, Tailwind CSS |
| Infrastructure | Docker Compose, GitHub Actions, OpenAPI, Spring Boot Actuator |

## Architecture in one paragraph

A modular monolith: one Spring Boot application and one PostgreSQL schema, split into business modules (identity, accounts, instruments, orders, risk, matching, trades, portfolio, ledger, settlement). Modules communicate only through public interfaces and events, and ArchUnit tests enforce this.

## Financial precision rules

- `BigDecimal` in Java and `NUMERIC` in PostgreSQL. Never `float` or `double`.
- Money, prices, tick sizes and quantities each have their own precision rules.
- Monetary values are strings in JSON.

## Roadmap

| Sprint | Goal | Status |
|---|---|---|
| 1 | Foundation | In progress |
| 2 | Investors and accounts | Planned |
| 3 | Instruments | Planned |
| 4 | Orders | Planned |
| 5 | Risk checks and reservations | Planned |
| 6 | Matching engine | Planned |
| 7 | Trades, portfolio and P&L | Planned |
| 8 | Double-entry ledger | Planned |
| 9 | Clearing and T+1 settlement | Planned |
| 10 | Frontend dashboard | Planned |
| 11 | Market-data simulator | Planned |
| 12 | Authentication and hardening | Planned |

## License

MIT. See [LICENSE](LICENSE).
