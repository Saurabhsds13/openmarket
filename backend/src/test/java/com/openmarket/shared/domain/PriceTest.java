package com.openmarket.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PriceTest {

    private static final TickSize TICK = TickSize.of("0.05");

    @Test
    void normalisesToFourDecimalPlaces() {
        assertThat(Price.of("248").toString()).isEqualTo("248.0000");
        assertThat(Price.of("248.05").toString()).isEqualTo("248.0500");
    }

    @Test
    void rejectsZeroAndNegativePrices() {
        assertThatThrownBy(() -> Price.of("0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Price.of("-1.00")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMoreThanFourDecimals() {
        assertThatThrownBy(() -> Price.of("1.00001"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at most 4 decimal places");
    }

    @Test
    void acceptsPricesThatAreMultiplesOfTheTickSize() {
        assertThat(Price.of("248.00").isMultipleOf(TICK)).isTrue();
        assertThat(Price.of("248.05").isMultipleOf(TICK)).isTrue();
        assertThat(Price.of("0.05").isMultipleOf(TICK)).isTrue();
    }

    @Test
    void rejectsPricesThatAreNotMultiplesOfTheTickSize() {
        assertThat(Price.of("248.03").isMultipleOf(TICK)).isFalse();
        assertThat(Price.of("248.0125").isMultipleOf(TICK)).isFalse();
    }

    @Test
    void multipliesByQuantityToGiveMoney() {
        // The Asha and Ravi example: 60 shares at 248.00
        assertThat(Price.of("248.00").times(Quantity.of(60))).isEqualTo(Money.of("14880.00"));
    }

    @Test
    void roundsTradeValueHalfUpToPaise() {
        // 248.0125 x 60 = 14880.75 exactly. 0.0125 x 2 = 0.025, which rounds to 0.03.
        assertThat(Price.of("248.0125").times(Quantity.of(60))).isEqualTo(Money.of("14880.75"));
        assertThat(Price.of("0.0125").times(Quantity.of(2))).isEqualTo(Money.of("0.03"));
    }

    @Test
    void zeroQuantityGivesZeroMoney() {
        assertThat(Price.of("248.00").times(Quantity.ZERO)).isEqualTo(Money.ZERO);
    }

    @Test
    void comparesByValue() {
        assertThat(Price.of("250")).isGreaterThan(Price.of("248.00"));
        assertThat(Price.of("250")).isEqualByComparingTo(Price.of("250.0000"));
    }
}
