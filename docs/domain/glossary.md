# Domain Glossary

Terms are grouped by actor. "Real" describes the Indian equity cash market in general terms. "OpenMarket" describes our simplification. Real-market details are stated at a high level and can change with regulation, so check SEBI and exchange circulars before relying on them.

## Actors

| Term | Real | OpenMarket |
|---|---|---|
| Investor | A person or entity who buys and sells securities. | A fictional record (name, email). No KYC and no sensitive data. |
| Broker (trading member) | A SEBI-registered firm that places orders on the exchange on behalf of clients. It runs the order management and risk systems. | The `order`, `risk` and `account` modules together play the broker. |
| Exchange (NSE, BSE) | Runs the electronic order book and matches buy and sell orders. | The `exchange` module. A single fictional exchange. |
| Clearing corporation (NSCCL, ICCL) | Guarantees trades after matching and works out who owes what. | Part of the `settlement` module. |
| Depository (NSDL, CDSL) | Holds securities in electronic form. | A holdings table in `portfolio`. |
| Depository participant (DP) | The intermediary through which an investor accesses a depository. Often the broker. | Not modelled. |
| Regulator (SEBI) | Sets and enforces market rules. | Not modelled. We cite it only for context. |

## Accounts

| Term | Real | OpenMarket |
|---|---|---|
| Trading account | The account with a broker used to place orders and hold the cash ledger. | `trading_account` with a cash balance. |
| Demat account | Dematerialised account that holds shares electronically at a depository. | Folded into holdings. One trading account owns its holdings. |
| Client ID | The broker's identifier for the client. | The trading account id (UUID). |
| Funds / margin | Cash available for trading, possibly with leverage products. | Cash only. No leverage in the first version. |

## Instruments

| Term | Real | OpenMarket |
|---|---|---|
| Instrument / security | A tradable asset such as an equity share. | A row in `instrument`. Equities only. |
| Symbol | Short exchange code, for example `RELIANCE`. | A fictional symbol such as `DEMOTECH`. |
| ISIN | 12-character international security identifier. | An optional fictional value. |
| Tick size | Smallest allowed price step. For most equities it is ₹0.05. | Stored per instrument. An order price must be a multiple of it. |
| Lot size | Minimum trading unit. For cash-market equities it is 1 share. | Stored per instrument, default 1. |
| Price band / circuit limit | A daily limit on how far a price may move from the previous close. | Optional later. A band check belongs in `risk`. |
| Last traded price (LTP) | Price of the most recent trade. | Derived from the latest execution. |
| Previous close | Closing price of the previous trading day. | Seeded for each instrument. |

## Orders

| Term | Real | OpenMarket |
|---|---|---|
| Order | An instruction to buy or sell a quantity at stated terms. | An `order` record with a lifecycle. |
| Side | Buy or sell. | `BUY`, `SELL`. |
| Limit order | Trade only at the limit price or better. | Supported. |
| Market order | Trade immediately at the best available price. | Supported later in Sprint 5. |
| Stop-loss, bracket, GTT and similar | Conditional and advanced orders. | Out of scope. |
| Order validity | Day, IOC and others. | Day only at first. |
| Partial fill | Only part of the quantity has traded. | Supported in the domain model from the start. |
| Order status | Where the order is in its life, for example open, filled, cancelled. | See the lifecycle below. |
| Idempotency key | A client-supplied token that makes a repeated request a no-op. | Required on order placement from Sprint 3. |

### Order lifecycle (planned)

```mermaid
stateDiagram-v2
  [*] --> NEW
  NEW --> REJECTED: validation or risk fails
  NEW --> ACCEPTED: checks pass
  ACCEPTED --> PARTIALLY_FILLED: some quantity matched
  ACCEPTED --> FILLED: all quantity matched
  ACCEPTED --> CANCELLED
  PARTIALLY_FILLED --> FILLED
  PARTIALLY_FILLED --> CANCELLED: remainder cancelled
```

`ACCEPTED` means the system has recorded the order. It says nothing about execution.

## Matching

| Term | Real | OpenMarket |
|---|---|---|
| Order book | All open buy and sell orders for one instrument. | In-memory structure per instrument, rebuilt from the database on restart. |
| Bid / ask | Best buy price and best sell price. | Same. |
| Spread | Ask minus bid. | Derived. |
| Price-time priority | Better price first. At equal price, earlier order first. | Implemented in Sprint 5. |
| Resting order | An order already waiting in the book. | Same. |
| Aggressor (taker) | The incoming order that triggers a match. | Same. |
| Trade price | Normally the price of the resting order. | Same. |
| Execution / trade | A recorded match between a buy and a sell. | `execution` record. Each links one buy order and one sell order. |
| Market phases | Pre-open, continuous trading and closing. Continuous trading runs about 09:15 to 15:30 IST. | A single continuous session, with a simulated clock. |

## Money and accounting

| Term | Real | OpenMarket |
|---|---|---|
| Brokerage and statutory charges | Fees, taxes and levies on each trade, such as STT and GST. | Not in the first version. A simple fee may come with the ledger. |
| Reservation (blocked funds) | The broker blocks cash or shares when an order is placed. | Done in `risk` in Sprint 4. |
| Ledger | The broker's books of account. | Append-only double-entry journal. |
| Double entry | Every transaction has equal debits and credits. | A transaction's entries must sum to zero. |
| Reconciliation | Comparing two records that should agree. | Ledger totals against account balances. |
| Realised / unrealised P&L | Profit from closed positions and from open ones. | Computed in `portfolio`. |

## Clearing and settlement

| Term | Real | OpenMarket |
|---|---|---|
| Clearing | Confirming trades and calculating each member's obligations. | Simplified. Obligations are generated from executions. |
| Novation | The clearing corporation becomes the counterparty to both sides of a trade. | Not modelled. Stated as a documented difference. |
| Netting | Offsetting a member's buys and sells in the same security. | Optional later. |
| Settlement cycle | Equities settle on T+1, where T is the trade day. | Simulated as "next business day". |
| Pay-in / pay-out | Members deliver cash and securities to the clearing corporation, which then pays out to the other side. | Both collapse into one atomic settlement step. |
| Settlement failure | A seller cannot deliver, which is handled by the clearing corporation (for example auctions). | Out of scope. Sprint 4 prevents it by reserving shares. |
| Contract note | The broker's document confirming the day's trades. | May appear as a notification in Sprint 9. |

## Technical terms used in this project

| Term | Meaning |
|---|---|
| Modular monolith | One deployable application split into modules with enforced boundaries. |
| ACID transaction | Atomic, consistent, isolated and durable database transaction. |
| Optimistic locking | A version column detects concurrent updates, and the later writer fails. |
| Idempotent operation | Repeating the operation gives the same result as doing it once. |
| Append-only | Rows are inserted, never updated or deleted. Corrections are new rows. |
| Value object | An immutable object defined by its values, such as `Money`. |
| Aggregate | A cluster of objects changed together as one consistency unit, such as an order with its fills. |
