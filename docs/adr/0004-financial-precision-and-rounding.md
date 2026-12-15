# ADR 0004: Financial precision and rounding

- Status: Accepted. The database-specific parts are superseded by [ADR 0010](0010-use-mysql.md).
- Date: 2026-12-11

## Context

Binary floating point cannot represent values such as 0.10 exactly. Errors in money are bugs that auditors notice. Money, prices, tick sizes and quantities behave differently, so one shared "decimal" type is not enough.

## Decision

| Value | Java | PostgreSQL | Rule |
|---|---|---|---|
| Money (INR) | `BigDecimal` | `NUMERIC(19,2)` | Scale 2 |
| Price | `BigDecimal` | `NUMERIC(19,4)` | Positive multiple of the tick size |
| Tick size | `BigDecimal` | `NUMERIC(9,4)` | Positive |
| Quantity | `long` | `BIGINT` | Whole shares, multiple of lot size |
| Currency | `String` | `CHAR(3)` | `INR` only for now |

- `float` and `double` are never used for financial values.
- Rounding happens in one place, the `Money` value object, using `RoundingMode.HALF_UP` to 2 decimals.
- JSON carries money, price and tick size as strings. Quantity is a number.
- The tick-size rule is enforced in Java and tested, because a `CHECK` cannot compare across tables.

## Alternatives considered

| Option | Why not |
|---|---|
| Money as integer paise | Avoids scale mistakes, but makes prices and display conversion awkward. `BigDecimal` is more readable for learning. |
| `double` | Inexact. Prohibited. |
| JSON numbers for money | JavaScript parses them as doubles and loses precision. |

## Consequences

- Distinct types (`Money`, `Price`, `Quantity`) stop mixing up units at compile time.
- `BigDecimal` equality depends on scale, so we compare with `compareTo` and normalise scale at construction.
- Introducing a tick smaller than 0.01 would make rounding matter. Revisit this ADR then.
