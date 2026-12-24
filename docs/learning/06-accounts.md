# 06. Investors, trading accounts and deposits

Status: **in progress.** Done: step 1 (tables, entities, repositories), step 2 (investor registration API) and step 3 (open and look up a trading account). Next: step 4 (deposits with idempotency). Automated tests: none yet (see the testing backlog in [roadmap.md](../roadmap.md)).

Code: `backend/src/main/java/com/openmarket/account/`. Migrations: `V4__create_investors.sql`, `V5__create_trading_accounts.sql`, `V6__create_account_cash_transactions.sql`.

## Business concept

| Actor or thing | Real market | OpenMarket |
|---|---|---|
| Investor | A person onboarded through KYC | A **fictional** name and email only (ADR 0008) |
| Trading account | The broker's record of the client's cash, used by the risk system before an order goes to the exchange | `trading_accounts` with a `cash_balance` |
| Deposit | The investor transfers money from a bank (UPI or net banking) to the broker, and the broker credits the account | `POST .../deposits` credits simulated rupees. No real money moves |

**Two-investor example.** Asha deposits ₹50,000.00 and Ravi deposits ₹10,000.00. Asha's phone times out and the app retries the deposit. Without protection she would have ₹1,00,000.00. With an **idempotency key** the retry returns the original result and her balance stays ₹50,000.00.

## Design decisions (approved)

| Decision | Choice |
|---|---|
| Replay: same key, same amount | Return the original result, HTTP 200 |
| First successful deposit | HTTP 201 |
| Same key, different amount | HTTP 409 |
| Two deposits racing on one account | `@Version` makes one fail with HTTP 409. The client retries with the same key |
| Maximum single deposit | ₹1,00,00,000.00 (a simulation rule, not a market rule) |
| Suspended investor or closed account | HTTP 422 |
| Time | Injected `Clock` |
| Money in JSON | Strings |

## Database

```mermaid
erDiagram
  INVESTORS ||--o{ TRADING_ACCOUNTS : owns
  TRADING_ACCOUNTS ||--o{ ACCOUNT_CASH_TRANSACTIONS : records
```

- `investors`: unique email, status check.
- `trading_accounts`: foreign key to investors, `CHECK (cash_balance >= 0)`, `CHECK (currency = 'INR')`.
- `account_cash_transactions`: append-only. `UNIQUE (account_id, idempotency_key)`, `CHECK (amount > 0)`, and `balance_after` on every row so the history always explains the balance.

Consistency: the balance update and the history insert happen in **one** `@Transactional` method, so both commit or neither does.

## Code notes

- `TradingAccount` stores `investorId` as a plain `UUID`, not a `@ManyToOne`. The foreign key still guards the relationship in the database, and Hibernate does not load an investor with every account.
- `CashTransaction` is `@Immutable` and has no `@Version`, because rows are never updated.
- `Investor.register(...)` trims the name, lower-cases the email, and validates both.

## Step 2: investor registration API

```
POST /api/v1/investors
  -> InvestorController   @Valid on RegisterInvestorRequest  -> 400 with field errors
  -> InvestorService      Investor.register(...) validates and normalises; existsByEmail -> 409
  -> saveAndFlush         UNIQUE(email) is the last guard when two requests race -> 409
  <- 201 Created, Location header, InvestorResponse
```

Files: `account/api/InvestorController`, `RegisterInvestorRequest`, `InvestorResponse`, `account/application/InvestorService`, `account/domain/EmailAlreadyRegisteredException`, `InvestorNotFoundException`, `shared/domain/DuplicateResourceException`, `InvalidRequestException`, `shared/infrastructure/ClockConfig`, and the extended `shared/api/GlobalExceptionHandler`.

How errors map:

| Situation | Status | Where it is decided |
|---|---|---|
| Blank name, malformed email, name over 100 characters | 400, with an `errors` object | Bean Validation annotations on the request record |
| Email that passes `@Email` but breaks the domain rule (for example `user@localhost`) | 400 | `Investor.register` throws, the service translates it to `InvalidRequestException` |
| Email already used | 409 | `existsByEmail` check, plus the unique constraint as a backstop |
| Unknown investor id | 404 | `InvestorNotFoundException` |
| Id that is not a UUID | 400 | Spring's standard type-mismatch handling |

Verified manually on a running app: 201 with `Location`, name trimmed, email lower-cased, 400 for both validation paths, 409 for a duplicate, 200 and 404 for lookups, 400 for a malformed id.

How to try it: open http://localhost:8080/swagger-ui.html, expand **Investors**, and register `asha@example.com`. Use fictional data only.
## Step 3: open a trading account

```
POST /api/v1/investors/{investorId}/accounts
  -> AccountController
  -> AccountService (@Transactional)   investor missing -> 404, investor not ACTIVE -> 422, else create
  -> TradingAccountRepository          FK fk_trading_accounts_investor backs the check in the database
  <- 201 Created, Location: /api/v1/accounts/{id}, AccountResponse (cashBalance is a string, "0.00")
GET /api/v1/accounts/{id}              200 or 404
```

Files: `account/api/AccountController`, `AccountResponse`, `account/application/AccountService`, `account/domain/InvestorNotActiveException`, `AccountNotFoundException`, `shared/domain/BusinessRuleViolationException`, and a 422 mapping in `GlobalExceptionHandler`.

Decisions:

- `GET /api/v1/accounts/{id}` was moved here from step 4, so the `Location` header points at a real endpoint.
- An investor may hold several accounts. There is no limit.
- Opening an account has no idempotency key. A retried request creates a second empty account, which is harmless at a zero balance. Deposits, which move money, do use the key.
- A suspended investor gets **422**, not 409. The request is valid and the state is not going to fix itself by retrying, so it is a business-rule failure.

Verified manually on a running app: 201 with `Location` and `"cashBalance":"0.00"`, a second account for the same investor (201), 404 for an unknown investor and an unknown account, `GET` through the `Location` URL (200), and 422 after setting the investor to `SUSPENDED` in SQL. There is no API to suspend an investor yet.

How to try it: in Swagger UI register an investor, copy the returned `id`, and call `POST /api/v1/investors/{investorId}/accounts`.
## Verify it yourself (step 1)

```sql
USE openmarket;
SELECT table_name, constraint_name, constraint_type
FROM information_schema.table_constraints
WHERE table_schema = 'openmarket'
  AND table_name IN ('investors', 'trading_accounts', 'account_cash_transactions')
ORDER BY table_name, constraint_type;
```

Expect primary keys, two foreign keys, two unique keys and eight `CHECK` constraints.

## Terms

idempotency, idempotency key, replay, append-only, optimistic locking, pessimistic locking, aggregate, immutable entity, foreign key.

## Interview questions

1. **What is idempotency, and why do financial APIs need it?**
   An operation is idempotent if repeating it has the same effect as doing it once. Networks time out and clients retry, so without it a retry could credit or debit twice. The client sends a unique key and the server remembers the result.
2. **How do you implement an idempotent deposit?**
   Look up an earlier transaction with the same `(account, key)`. If found and the amount matches, return it. If the amount differs, return 409. Otherwise apply the deposit and store the key in the same transaction. A unique constraint on `(account_id, idempotency_key)` backs this up.
3. **Two requests with the same key arrive at the same instant. What happens?**
   Both may pass the lookup. The first insert wins. The second violates the unique constraint, its transaction rolls back, and the service re-reads the stored transaction and returns it as a replay. The database constraint is the final guard, not the Java check.
4. **Optimistic or pessimistic locking for the balance?**
   Optimistic (`@Version`) assumes conflicts are rare, takes no locks, and makes the loser fail and retry. Pessimistic (`SELECT ... FOR UPDATE`) blocks others and suits high contention, but holds locks and interacts with the isolation level. Deposits to one account are rare enough for optimistic locking, and retries are safe because of the idempotency key.
5. **Why keep a `balance_after` column on every cash transaction?**
   It makes the history self-explaining and lets you check that the account balance equals the last row, which is a simple reconciliation.
6. **Why is the cash history append-only?**
   An audit trail that can be edited is not an audit trail. Corrections are new rows, never updates.
7. **Why return 409 for a version conflict and 422 for a suspended investor?**
   409 means the request conflicts with the current state and may succeed if retried. 422 means the request is understood but breaks a business rule, so retrying is pointless.
8. **Why a plain `UUID` reference instead of `@ManyToOne`?**
   It keeps aggregates small and avoids loading or proxying related entities. The database foreign key still enforces integrity.

9. **Why check `existsByEmail` and also rely on the unique constraint?**
   The check gives a clear message in the normal case. But two simultaneous requests can both pass it, so the database constraint is what truly guarantees uniqueness. The service catches the constraint violation and returns the same 409.
10. **Where should validation live: annotations, domain, or database?**
    All three, for different reasons. Bean Validation rejects malformed input at the edge with field-level messages. The domain object protects its own invariants so it can never be built invalid. The database constraints protect the data even if application code has a bug.
11. **Why translate `IllegalArgumentException` into `InvalidRequestException` in the service?**
    A global mapping of every `IllegalArgumentException` to 400 would also expose messages from unrelated library errors. Translating only where we know the source keeps the response deliberate and our exception types meaningful.
12. **What does `@Valid` do, and what happens when it fails?**
    It triggers Bean Validation on the request body. On failure Spring throws `MethodArgumentNotValidException` before the controller method runs, and our handler turns it into a 400 problem response with an `errors` map.
13. **Why return 201 with a `Location` header?**
    201 says a resource was created, and `Location` tells the client where to fetch it. It is the standard REST contract for `POST` that creates something.
14. **Why inject a `Clock` instead of calling `Instant.now()`?**
    A fixed or controllable clock makes time-dependent code testable and lets the simulated business day be controlled later.

15. **Why 404 for an unknown investor, but 422 for a suspended one?**
    404 means the thing you referred to does not exist. 422 means it exists and the request is understood, but a business rule forbids it. Clients handle them differently: a 404 is usually a wrong id, a 422 needs a human or a state change.
16. **Why does a `POST` that creates something need no idempotency key here, while a deposit does?**
    A duplicate empty account has no financial effect. A duplicate deposit moves money. Add idempotency where a repeat causes harm.
17. **Why does the service check `investor.isActive()` when the foreign key already protects the link?**
    The foreign key only proves the investor exists. Whether an existing investor may open an account is a business rule, so it lives in the service or domain.

## Exercise

In Workbench, try inserting a `trading_accounts` row with `cash_balance = -1`, then one with a nonexistent `investor_id`. Compare which constraint rejects each, and the error code.
