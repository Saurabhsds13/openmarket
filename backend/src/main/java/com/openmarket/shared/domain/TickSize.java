package com.openmarket.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * The smallest allowed price step of an instrument, for example 0.05 for most Indian equities.
 * Positive, with at most 4 decimal places (matches NUMERIC(9,4) in the database).
 */
public record TickSize(BigDecimal value) {

    public static final int SCALE = 4;

    public TickSize {
        Objects.requireNonNull(value, "value must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Tick size must be positive but was " + value.toPlainString());
        }
        if (value.stripTrailingZeros().scale() > SCALE) {
            throw new IllegalArgumentException(
                    "Tick size allows at most " + SCALE + " decimal places but was " + value.toPlainString());
        }
        value = value.setScale(SCALE, RoundingMode.UNNECESSARY);
    }

    public static TickSize of(String value) {
        Objects.requireNonNull(value, "value must not be null");
        return new TickSize(new BigDecimal(value));
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }
}
