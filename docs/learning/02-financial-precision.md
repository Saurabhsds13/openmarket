# 02. Financial precision: Money, Price, TickSize, Quantity

Status: done and merged. Automated tests: `MoneyTest`, `PriceTest`, `QuantityTest`, `TickSizeTest` (29 unit tests, no Spring, no database).

Code: `backend/src/main/java/com/openmarket/shared/domain/`. Decision record: [ADR 0004](../adr/0004-financial-precision-and-rounding.md).

## Business concept

Four kinds of number look alike but follow different rules.

| Kind | Example | Rule |
|---|---|---|
| Money | ₹14,880.00 | Exactly 2 decimals (paise) |
| Price | ₹248.0500 | Positive, up to 4 decimals, a multiple of the instrument's tick size |
| Tick size | ₹0.05 | The smallest allowed price step |
| Quantity | 60 shares | A whole number |

Real exchanges reject an order priced at ₹248.03 when the tick is ₹0.05. In our example, 60 shares at ₹248.00 is exactly ₹14,880.00.

**Our simulation:** the same four concepts, but INR only, whole shares only, and a lot size of 1 for the sample instruments.

## Design

- Each type is a Java `record`: immutable, with `equals` and `hashCode` built in.
- The **compact constructor** validates and normalises, so an invalid value can never exist.
- Input with too many decimals is **rejected**, never silently rounded. `Money.of("10.005")` throws.
- The only rounding point is `Money.ofRounded(...)`, using `HALF_UP` to 2 decimals. `Price.times(Quantity)` uses it.
- `Price.isMultipleOf(TickSize)` enforces the tick rule in Java, because a database `CHECK` cannot compare against another table.
- `Quantity` uses `Math.addExact` and `subtractExact`, so overflow throws instead of wrapping around.

## Verify it yourself

```powershell
mvn -f backend test -Dtest="MoneyTest,PriceTest,QuantityTest,TickSizeTest"
```

Read `MoneyTest.doubleArithmeticWouldHaveBeenWrongButMoneyIsExact`. It shows `0.1 + 0.2 != 0.3` in `double`, and `Money` getting it right.

## Terms

value object, record, compact constructor, scale, precision, `RoundingMode.HALF_UP`, `RoundingMode.UNNECESSARY`, tick size, lot size, overflow.

## Interview questions

1. **Why not use `double` for money?**
   `double` is binary floating point and cannot represent most decimal fractions exactly. `0.1 + 0.2` gives `0.30000000000000004`. Small errors accumulate and break reconciliation. Use `BigDecimal` (or integer minor units).
2. **Why does `new BigDecimal("2.0").equals(new BigDecimal("2.00"))` return false?**
   `BigDecimal.equals` compares value **and scale**. Use `compareTo` for numeric comparison, or normalise the scale at construction as `Money` does.
3. **Why create `BigDecimal` from a `String`, not a `double`?**
   `new BigDecimal(0.1)` captures the inexact binary value of the double (0.1000000000000000055...). `new BigDecimal("0.1")` or `BigDecimal.valueOf(0.1)` gives exactly 0.1.
4. **What does a record's compact constructor do?**
   It runs before the fields are assigned, so you can validate or reassign the parameters. It is the right place to enforce invariants and normalise scale.
5. **Why reject extra decimals instead of rounding?**
   Silent rounding hides client bugs and moves money without anyone noticing. Rounding is a business decision, so it happens in one named place, for computed results only.
6. **HALF_UP or HALF_EVEN (banker's rounding)?**
   HALF_UP is what most people expect (10.005 becomes 10.01). HALF_EVEN rounds ties to the nearest even digit, which removes upward bias when summing many rounded values. We chose HALF_UP for simplicity and recorded it in ADR 0004. Revisit it if rounding ever matters at scale.
7. **Why can't the tick-size rule be a database `CHECK`?**
   It compares an order's price with a value in the `instruments` table. A `CHECK` constraint can only see columns of its own row. So Java enforces it and a test must prove it.
8. **Why are money values strings in JSON?**
   JavaScript parses JSON numbers as doubles and can lose precision. A string such as `"14880.00"` survives intact.

## Exercise

Write down what `Price.of("0.0001").times(Quantity.of(1))` returns and why. Then work out what `Money.ofRounded(new BigDecimal("0.005"))` returns under HALF_UP and under HALF_EVEN. Run it to check.
