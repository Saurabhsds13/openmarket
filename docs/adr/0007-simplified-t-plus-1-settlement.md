# ADR 0007: Simplified T+1 settlement

- Status: Accepted
- Date: 2026-12-11

## Context

Indian equities settle on a T+1 cycle, with clearing corporations and depositories involved. The real process includes novation, netting, pay-in and pay-out, cut-off times, holidays and failure handling.

## Decision

Simulate T+1 as a rule: obligations created from executions on business day T settle on the next simulated business day. Settlement moves cash and shares in one atomic step and marks the obligation `SETTLED`.

Documented differences from the real market:

- No novation. There is no central counterparty.
- No netting in the first version.
- No separate pay-in and pay-out.
- No settlement failures or auctions. Share reservation (Sprint 4) prevents failed delivery.
- No holiday calendar at first. A configurable simulated clock decides the business day.

## Consequences

- Students see the idea of delayed settlement without the full process.
- We must never present this as how real settlement works. Documents and UI describe it as a simulation.
- Real-market details are verified against official sources before they are written into documentation.
