# Walkthrough: One Equity Trade

This document follows one trade from order to settlement. It first describes how an Indian cash-market equity trade works in general terms, then shows what OpenMarket does differently.

Real-market descriptions are simplified and may not match every rule or exception. Verify details against SEBI and exchange circulars before depending on them. Everything about OpenMarket is a simulation.

## Cast

- **Asha**, a buyer, with ₹50,000.00 in her trading account.
- **Ravi**, a seller, who holds 200 shares of the fictional stock `DEMOTECH`.
- **Broker**, which provides both of them with trading accounts.
- **Exchange**, which matches orders.
- **Clearing corporation** and **depository**, which handle settlement.

## Stage by stage

### 1. Order entry

| | Real market | OpenMarket |
|---|---|---|
| What happens | Asha enters a limit buy for 100 `DEMOTECH` at ₹250.00 in her broker's app. | She calls `POST /api/v1/orders`. |
| Module | Broker's order management system | `order` |

### 2. Pre-trade risk check

| | Real market | OpenMarket |
|---|---|---|
| What happens | The broker's risk system checks that Asha has enough funds, the price is inside the allowed band, and the instrument is tradable. It blocks the funds. | `risk` checks cash against 100 × ₹250.00 = ₹25,000.00, then reserves that amount. Ravi's sell reserves 60 shares. |
| Failure outcome | Order rejected before reaching the exchange. | Order status `REJECTED` with a reason. |

### 3. Order accepted

The order is sent to the exchange and acknowledged. In OpenMarket this is status `ACCEPTED`. **No trade has happened.**

### 4. Matching

Ravi has placed a limit sell for 60 shares at ₹248.00, and it is resting in the book.

```
SELL side (asks)           BUY side (bids)
60 @ 248.00  <- Ravi       100 @ 250.00 <- Asha (incoming)
```

Asha's bid of 250.00 is at or above Ravi's ask of 248.00, so they cross.

| Rule | Result |
|---|---|
| Trade price | ₹248.00 (the resting order's price). |
| Trade quantity | min(100, 60) = 60 shares. |
| Asha's order | `PARTIALLY_FILLED`, 60 of 100 filled. The remaining 40 rest in the book at ₹250.00. |
| Ravi's order | `FILLED`. |

In the real market, the exchange sends trade confirmations to both brokers. In OpenMarket, `exchange` creates one `execution` record linking both orders. A unique constraint prevents the same match from being recorded twice.

### 5. Ledger and holdings (OpenMarket, same transaction as the execution)

The trade value is 60 × ₹248.00 = ₹14,880.00.

These entries are from the **broker's books**. Client cash is money the broker owes to the client, so it is a liability. Paying out a liability is a debit. The illustrative entries below show only the cash leg for Asha.

| Account | Debit | Credit |
|---|---|---|
| Asha cash | ₹14,880.00 | |
| Clearing (pending) | | ₹14,880.00 |

Asha's reserved amount drops by the traded part of the reservation, and the unused part of the reserve (60 × ₹2.00 = ₹120.00 price improvement) is released. Shares move into a pending state until settlement.

The exact account structure is designed in Sprint 6.

### 6. Clearing

| | Real market | OpenMarket |
|---|---|---|
| What happens | The clearing corporation takes over as counterparty to both sides (novation) and calculates each member's net obligation. | `settlement` creates an obligation from each execution. No novation. |

### 7. Settlement (T+1)

| | Real market | OpenMarket |
|---|---|---|
| Timing | The next business day after the trade (T+1). Funds and securities move through pay-in and pay-out. | A simulated next business day. |
| Result | Shares are credited to Asha's demat account. Funds reach Ravi's side. | One atomic step moves 60 shares to Asha and ₹14,880.00 to Ravi, then marks the obligation `SETTLED`. |
| Failure | A seller may fail to deliver, which leads to an auction. | Not modelled. Share reservation prevents it. |

## What the trade shows

1. **Order status is not trade history.** The order says `PARTIALLY_FILLED`. The execution table holds the facts of each match. If they disagree, the executions are the evidence.
2. **Reserve before you trade.** Blocking funds first means Asha can never trade money she does not have.
3. **Idempotency matters.** If Asha's app retries the request because of a timeout, the idempotency key prevents a second order and a second block of funds.
4. **Price improvement is real money.** Asha was willing to pay ₹250.00 and paid ₹248.00.

## Simplifications at a glance

| Real | OpenMarket |
|---|---|
| Exchange, clearing corporation and depository are separate organisations | One application, separate modules |
| Novation and netting | Not modelled |
| Brokerage, STT, GST and other charges | Not in the first version |
| Multiple order types, market phases, circuit breakers | Limit and market orders, one continuous session |
| Settlement failures and auctions | Not modelled |
| Real KYC | Fictional investor data |

## Check your understanding

1. Asha's order is `ACCEPTED`. Has she bought any shares? Why not?
2. At what price does the trade happen if Ravi's sell was entered *after* Asha's buy was already resting?
3. Why does the ledger record the cash movement against a clearing account instead of directly to Ravi?
