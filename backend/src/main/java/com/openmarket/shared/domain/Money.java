package com.openmarket.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * An amount of Indian rupees, always held with exactly 2 decimal places (paise).
 *
 * <p>Input with more than 2 significant decimals is rejected, never silently rounded.
 * The only place rounding happens is {@link #ofRounded(BigDecimal)}, used for computed results
 * such as price x quantity (see ADR 0004).
 *
 * <p>Negative values are allowed because profit and loss can be negative. Rules such as
 * "a cash balance cannot be negative" belong to the account, not to this type.
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    public static final int SCALE = 2;
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.stripTrailingZeros().scale() > SCALE) {
            throw new IllegalArgumentException(
                    "Money allows at most " + SCALE + " decimal places but was " + amount.toPlainString());
        }
        amount = amount.setScale(SCALE, RoundingMode.UNNECESSARY);
    }

    public static Money of(String value) {
        Objects.requireNonNull(value, "value must not be null");
        return new Money(new BigDecimal(value));
    }

    public static Money of(BigDecimal value) {
        return new Money(value);
    }

    /** Rounds a computed value to paise using HALF_UP. The single rounding point for money. */
    public static Money ofRounded(BigDecimal computed) {
        Objects.requireNonNull(computed, "computed must not be null");
        return new Money(computed.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    /** Plain text such as "14880.00". This is also the form used in JSON. */
    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
