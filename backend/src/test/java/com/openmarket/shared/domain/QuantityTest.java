package com.openmarket.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class QuantityTest {

    @Test
    void rejectsNegativeQuantity() {
        assertThatThrownBy(() -> Quantity.of(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allowsZero() {
        assertThat(Quantity.of(0).isZero()).isTrue();
        assertThat(Quantity.of(0).isPositive()).isFalse();
    }

    @Test
    void addsAndSubtracts() {
        assertThat(Quantity.of(40).plus(Quantity.of(60))).isEqualTo(Quantity.of(100));
        assertThat(Quantity.of(100).minus(Quantity.of(60))).isEqualTo(Quantity.of(40));
    }

    @Test
    void cannotSellMoreThanHeld() {
        assertThatThrownBy(() -> Quantity.of(10).minus(Quantity.of(11)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void detectsOverflowInsteadOfWrappingAround() {
        assertThatThrownBy(() -> Quantity.of(Long.MAX_VALUE).plus(Quantity.of(1)))
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void checksLotSizeMultiples() {
        assertThat(Quantity.of(100).isMultipleOf(1)).isTrue();
        assertThat(Quantity.of(100).isMultipleOf(25)).isTrue();
        assertThat(Quantity.of(101).isMultipleOf(25)).isFalse();
    }

    @Test
    void rejectsNonPositiveLotSize() {
        assertThatThrownBy(() -> Quantity.of(10).isMultipleOf(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
