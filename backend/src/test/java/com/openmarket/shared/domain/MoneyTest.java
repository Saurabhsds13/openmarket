package com.openmarket.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void normalisesToTwoDecimalPlaces() {
        assertThat(Money.of("10").toString()).isEqualTo("10.00");
        assertThat(Money.of("10.5").toString()).isEqualTo("10.50");
        assertThat(Money.of("10.500").toString()).isEqualTo("10.50");
    }

    @Test
    void equalValuesAreEqualRegardlessOfInputScale() {
        assertThat(Money.of("10")).isEqualTo(Money.of("10.00"));
        assertThat(Money.of("10")).hasSameHashCodeAs(Money.of("10.00"));
    }

    @Test
    void rejectsMoreThanTwoDecimalsInsteadOfRoundingSilently() {
        assertThatThrownBy(() -> Money.of("10.005"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at most 2 decimal places");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Money.of((BigDecimal) null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void roundsComputedValuesHalfUp() {
        assertThat(Money.ofRounded(new BigDecimal("10.005"))).isEqualTo(Money.of("10.01"));
        assertThat(Money.ofRounded(new BigDecimal("10.004"))).isEqualTo(Money.of("10.00"));
    }

    @Test
    void addsAndSubtractsExactly() {
        Money sum = Money.of("0.10").plus(Money.of("0.20"));
        assertThat(sum).isEqualTo(Money.of("0.30"));
        assertThat(Money.of("100.00").minus(Money.of("0.01"))).isEqualTo(Money.of("99.99"));
    }

    @Test
    void doubleArithmeticWouldHaveBeenWrongButMoneyIsExact() {
        // This is why float and double are forbidden for money.
        assertThat(0.1 + 0.2).isNotEqualTo(0.3);
        assertThat(Money.of("0.1").plus(Money.of("0.2"))).isEqualTo(Money.of("0.3"));
    }

    @Test
    void allowsNegativeValuesForProfitAndLoss() {
        Money loss = Money.of("5.00").minus(Money.of("8.00"));
        assertThat(loss).isEqualTo(Money.of("-3.00"));
        assertThat(loss.isNegative()).isTrue();
    }

    @Test
    void reportsSign() {
        assertThat(Money.ZERO.isZero()).isTrue();
        assertThat(Money.of("0.01").isPositive()).isTrue();
        assertThat(Money.of("-0.01").isNegative()).isTrue();
    }

    @Test
    void comparesByValueNotByScale() {
        assertThat(Money.of("2.00")).isGreaterThan(Money.of("1.99"));
        assertThat(Money.of("2")).isEqualByComparingTo(Money.of("2.00"));
    }
}
