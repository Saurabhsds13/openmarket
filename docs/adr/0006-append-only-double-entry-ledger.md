# ADR 0006: Append-only double-entry ledger

- Status: Accepted
- Date: 2026-12-11

## Context

Changing a balance without a record makes it impossible to explain how money moved. Financial systems need an audit trail and a way to detect errors.

## Decision

From Sprint 6 the ledger is an append-only journal in double-entry form.

- A ledger transaction holds two or more entries. Total debits must equal total credits, checked in the domain and tested.
- Entries are inserted and never updated or deleted. A mistake is corrected with a reversing transaction.
- Balances are derived from entries. Stored balances are caches and are reconciled against the ledger.

Until Sprint 6, `account_cash_transactions` provides append-only history for cash deposits. Its fate is decided in an ADR at the start of Sprint 6.

## Alternatives considered

| Option | Why not |
|---|---|
| Single-entry balances | No built-in error detection and a weaker audit trail. |
| Event sourcing everything | More machinery than we need. |

## Consequences

- Strong auditability and a built-in consistency check.
- More tables and more care when posting. Each business event must define its entries.
