# Architecture Overview

OpenMarket is a **modular monolith**: one Spring Boot application, one PostgreSQL schema, and strict boundaries between business modules.

> Simulation only. Names such as NSE, BSE, demat and clearing corporation are educational references. There are no real integrations and no real money.

## Why a modular monolith

| Option | Benefit | Cost |
|---|---|---|
| Microservices | Independent deployment and scaling | Network failures, distributed transactions, much more operations work |
| Modular monolith | One transaction can span modules, easy to debug, simple to run | Boundaries must be enforced by discipline and tests |

A trading flow (place order, reserve cash, match, update ledger) needs consistency. In one process and one database it can use a single ACID transaction. We split a module into a service only when a specific problem justifies it, for example when the matching engine needs to scale independently of the API.

## Modules

| Module | Owns | Real-world counterpart | Sprint |
|---|---|---|---|
| `shared` | Money, Price, Quantity, error handling | none | 2 |
| `instrument` | Listed securities, tick size, lot size | Securities master on an exchange | 2 |
| `account` | Investors (fictional), trading accounts, cash | Broker's client and account records | 2 |
| `order` | Orders and their lifecycle | Order management system (OMS) at a broker | 3 |
| `risk` | Pre-trade checks, reservations | Broker risk management system (RMS) | 4 |
| `exchange` | Order book, matching | Exchange matching engine | 5 |
| `execution` | Trade records | Trade confirmations | 5 |
| `portfolio` | Holdings, average cost | Demat holdings view | 6 |
| `ledger` | Double-entry journal | Broker books of account | 6 |
| `settlement` | Obligations, batches | Clearing corporation and depositories | 7 |
| `identity` | Authentication | Login and user management | 10 |
| `notification` | Events to users | Contract notes, alerts | 9 |

A module's package is created in the sprint shown in the table. We do not create empty packages in advance.

## Layers inside a module

```
com.openmarket.<module>/
├── api/             controllers and request/response DTOs
├── application/     use-case services, transaction boundaries
├── domain/          entities, value objects, business rules
├── infrastructure/  JPA repositories and adapters
└── <Module>Api.java the only class other modules may call
```

Rules:
1. `api` calls `application`. `application` calls `domain` and `infrastructure`.
2. `domain` does not depend on Spring web or on `api`.
3. A module reaches another module only through its public `<Module>Api` class or through events.
4. A module never reads another module's tables. Each table has one owning module.

ArchUnit tests will enforce rules 1 to 4 in Sprint 2.

## Request flow (target design)

```mermaid
sequenceDiagram
  participant C as Client
  participant O as order
  participant R as risk
  participant E as exchange
  participant X as execution
  participant L as ledger
  C->>O: POST /orders (Idempotency-Key)
  O->>R: check and reserve funds or shares
  R-->>O: accepted or rejected
  O->>E: submit accepted order
  E->>X: record trade(s) from matches
  X->>L: post balanced journal entries
  X-->>O: update order fill status
```

Three ideas must stay separate:

| Concept | Meaning | Example |
|---|---|---|
| Acceptance | The system has validated and recorded the order | Order `ACCEPTED` |
| Execution | A match happened and a trade was recorded | 40 of 100 shares traded |
| Settlement | Cash and shares actually change hands, later | T+1 batch |

An accepted order is not an executed order. An executed trade is not a settled trade.

## Example with two investors

Asha places a limit **buy** for 100 shares of a fictional stock `DEMOTECH` at ₹250.00. Ravi places a limit **sell** for 60 shares at ₹248.00.

1. Both orders are accepted. Asha's ₹25,000.00 is reserved.
2. The exchange matches them. Ravi's sell is the resting order, so the trade prints at **₹248.00** for 60 shares (the resting order's price).
3. Asha's order is `PARTIALLY_FILLED` (60 of 100). Ravi's is `FILLED`.
4. The ledger records the cash and share movements as balanced entries.
5. On the next simulated business day (T+1), settlement finalises the obligations.

## Real market versus our simulation

| Topic | Real Indian market | OpenMarket |
|---|---|---|
| Order flow | Broker to exchange via trading members and connectivity | One in-process call |
| Matching | Exchange engine with many order types and market phases | Limit and market orders, price-time priority |
| Clearing | Clearing corporation novates trades and nets obligations | Simplified obligations per trade or batch |
| Settlement | T+1 for equities, with defined cut-offs and holidays | A simulated "next business day" rule |
| Holdings | Held in a depository (demat) | A holdings table |
| Investor data | KYC, PAN, bank details | Fictional name and email only |

Each simplification is recorded in an architecture decision record when it is introduced.

## Database approach

- One PostgreSQL schema. Logical table ownership per module.
- Flyway versioned migrations in `backend/src/main/resources/db/migration`.
- Precision (details finalised in the Sprint 1 schema design):

| Value | Java type | PostgreSQL | Notes |
|---|---|---|---|
| Money (INR) | `BigDecimal` | `NUMERIC(19,2)` | Scale 2 (paise) |
| Price | `BigDecimal` | `NUMERIC(19,4)` | Allows finer instruments later |
| Tick size | `BigDecimal` | `NUMERIC(9,4)` | Price must be a multiple of it |
| Quantity | `long` or `BigDecimal` scale 0 | `BIGINT` | Whole shares in the simulation |

These values are a proposal and are confirmed in the schema design task.
