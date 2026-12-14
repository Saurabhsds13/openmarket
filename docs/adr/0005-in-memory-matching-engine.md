# ADR 0005: In-memory matching engine

- Status: Accepted
- Date: 2026-12-11

## Context

Real exchange engines keep the order book in memory for speed. Our simulator needs deterministic price-time-priority matching, but must also avoid duplicate executions and inconsistent order states, and must recover after a restart.

## Decision

Keep one in-memory order book per instrument, rebuilt on startup from open orders in the database.

- Orders are persisted first. The book is derived state, never the source of truth.
- Matching for one instrument is processed one order at a time, so no two threads change the same book.
- Each execution is stored with a unique key derived from the pair of orders and a sequence, so a repeated match cannot be inserted twice.
- Order fill status and executions are written in the same database transaction.
- Order placement requires an idempotency key (Sprint 3).

Details are designed in Sprint 5.

## Alternatives considered

| Option | Why not |
|---|---|
| Match inside SQL queries | Slow and hard to reason about price-time priority. |
| Kafka or Redis for the book | Extra infrastructure before we have a scaling problem. |

## Consequences

- Fast and testable matching logic, with no database needed in unit tests.
- Restart recovery is a required feature with its own tests.
- One book per instrument is a single point of serialisation. Fine for a simulator. If it ever mattered, instruments could be partitioned across engines.
