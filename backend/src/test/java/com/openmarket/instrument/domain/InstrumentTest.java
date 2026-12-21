package com.openmarket.instrument.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.openmarket.shared.domain.Price;
import com.openmarket.shared.domain.TickSize;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class InstrumentTest {

    private static final Instant NOW = Instant.parse("2026-01-05T04:00:00Z");
    private static final TickSize TICK = TickSize.of("0.05");

    private static Instrument sample(String symbol, String isin, int lotSize) {
        return Instrument.list(symbol, "Demo Technologies", isin, TICK, lotSize, Price.of("248.00"), NOW);
    }

    @Test
    void listsAnActiveInstrumentWithAGeneratedId() {
        Instrument instrument = sample("DEMOTECH", "INDEMO000012", 1);

        assertThat(instrument.getId()).isNotNull();
        assertThat(instrument.getStatus()).isEqualTo(InstrumentStatus.ACTIVE);
        assertThat(instrument.getCreatedAt()).isEqualTo(NOW);
        assertThat(instrument.getUpdatedAt()).isEqualTo(NOW);
        assertThat(instrument.getTickSize()).isEqualTo(TICK);
        assertThat(instrument.getPreviousClose()).contains(Price.of("248.00"));
    }

    @Test
    void normalisesSymbolAndIsinToUpperCaseAndTrimsWhitespace() {
        Instrument instrument = sample("  demotech ", "indemo000012", 1);

        assertThat(instrument.getSymbol()).isEqualTo("DEMOTECH");
        assertThat(instrument.getIsin()).isEqualTo("INDEMO000012");
    }

    @Test
    void allowsMissingIsinAndMissingPreviousClose() {
        Instrument instrument = Instrument.list("NOCLOSE", "No Close Ltd", null, TICK, 1, null, NOW);

        assertThat(instrument.getIsin()).isNull();
        assertThat(instrument.getPreviousClose()).isEmpty();
    }

    @Test
    void rejectsInvalidSymbols() {
        assertThatThrownBy(() -> sample("", null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> sample("HAS SPACE", null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> sample("A".repeat(21), null, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsIsinThatIsNotTwelveAlphanumericCharacters() {
        assertThatThrownBy(() -> sample("ABC", "SHORT", 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> sample("ABC", "INDEMO00001!", 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonPositiveLotSize() {
        assertThatThrownBy(() -> sample("ABC", null, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> sample("ABC", null, -5)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> Instrument.list("ABC", "   ", null, TICK, 1, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
