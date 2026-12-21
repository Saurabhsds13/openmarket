package com.openmarket.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * The price of one share. Positive, with at most 4 decimal places (matches NUMERIC(19,4)).
 *
 * <p>Whether a price is valid for a given instrument also depends on that instrument's tick size.
 * Use {@link #isMultipleOf(TickSize)}. A database CHECK cannot compare across tables,
 * so this rule is enforced in Java (see ADR 0004).
 */
public record Price(BigDecimal value) implements Comparable<Price> {

    public static final int SCALE = 4;

    public Price {
        Objects.requireNonNull(value, "value must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Price must be positive but was " + value.toPlainString());
        }
        if (value.stripTrailingZeros().scale() > SCALE) {
            throw new IllegalArgumentException(
                    "Price allows at most " + SCALE + " decimal places but was " + value.toPlainString());
        }
        value = value.setScale(SCALE, RoundingMode.UNNECESSARY);
    }

    public static Price of(String value) {
        Objects.requireNonNull(value, "value must not be null");
        return new Price(new BigDecimal(value));
    }

    /** True when this price is a whole number of tick steps, for example 248.05 with tick 0.05. */
    public boolean isMultipleOf(TickSize tickSize) {
        return value.remainder(tickSize.value()).signum() == 0;
    }

    /** The traded value of this many shares at this price, rounded to paise (HALF_UP). */
    public Money times(Quantity quantity) {
        return Money.ofRounded(value.multiply(BigDecimal.valueOf(quantity.value())));
    }

    @Override
    public int compareTo(Price other) {
        return value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }
}
