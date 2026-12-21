package com.openmarket.shared.domain;

/**
 * A whole number of shares. Zero is allowed, because a holding can be sold down to nothing.
 * Rules such as "an order quantity must be positive" are checked where orders are validated.
 */
public record Quantity(long value) implements Comparable<Quantity> {

    public static final Quantity ZERO = new Quantity(0);

    public Quantity {
        if (value < 0) {
            throw new IllegalArgumentException("Quantity must not be negative but was " + value);
        }
    }

    public static Quantity of(long value) {
        return new Quantity(value);
    }

    public Quantity plus(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }

    /** Fails if the result would be negative, for example selling more shares than are held. */
    public Quantity minus(Quantity other) {
        return new Quantity(Math.subtractExact(value, other.value));
    }

    public boolean isZero() {
        return value == 0;
    }

    public boolean isPositive() {
        return value > 0;
    }

    /** True when this quantity is a whole number of lots. A lot size of 1 accepts any quantity. */
    public boolean isMultipleOf(int lotSize) {
        if (lotSize <= 0) {
            throw new IllegalArgumentException("Lot size must be positive but was " + lotSize);
        }
        return value % lotSize == 0;
    }

    @Override
    public int compareTo(Quantity other) {
        return Long.compare(value, other.value);
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
