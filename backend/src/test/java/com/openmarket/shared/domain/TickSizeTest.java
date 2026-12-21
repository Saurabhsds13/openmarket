package com.openmarket.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TickSizeTest {

    @Test
    void normalisesToFourDecimalPlaces() {
        assertThat(TickSize.of("0.05").toString()).isEqualTo("0.0500");
    }

    @Test
    void rejectsZeroAndNegative() {
        assertThatThrownBy(() -> TickSize.of("0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TickSize.of("-0.05")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMoreThanFourDecimals() {
        assertThatThrownBy(() -> TickSize.of("0.00001")).isInstanceOf(IllegalArgumentException.class);
    }
}
