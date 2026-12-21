package com.openmarket.instrument.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openmarket.instrument.domain.Instrument;
import com.openmarket.instrument.domain.InstrumentNotFoundException;
import com.openmarket.instrument.infrastructure.InstrumentRepository;
import com.openmarket.shared.domain.Price;
import com.openmarket.shared.domain.TickSize;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class InstrumentServiceTest {

    @Mock
    private InstrumentRepository repository;

    private static Instrument demoTech() {
        return Instrument.list("DEMOTECH", "Demo Technologies Ltd", null, TickSize.of("0.05"), 1,
                Price.of("248.00"), Instant.parse("2026-01-05T04:00:00Z"));
    }

    @Test
    void findsAnInstrumentBySymbol() {
        Instrument demoTech = demoTech();
        when(repository.findBySymbol("DEMOTECH")).thenReturn(Optional.of(demoTech));

        Instrument found = new InstrumentService(repository).getBySymbol("DEMOTECH");

        assertThat(found).isSameAs(demoTech);
    }

    @Test
    void treatsSymbolsAsCaseInsensitiveAndTrimsWhitespace() {
        when(repository.findBySymbol("DEMOTECH")).thenReturn(Optional.of(demoTech()));

        new InstrumentService(repository).getBySymbol("  demotech ");

        verify(repository).findBySymbol("DEMOTECH");
    }

    @Test
    void throwsNotFoundForAnUnknownSymbol() {
        when(repository.findBySymbol("NOSUCH")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new InstrumentService(repository).getBySymbol("nosuch"))
                .isInstanceOf(InstrumentNotFoundException.class)
                .hasMessage("Instrument not found: NOSUCH");
    }

    @Test
    void listsAllInstrumentsSortedBySymbol() {
        when(repository.findAll(Sort.by("symbol"))).thenReturn(List.of(demoTech()));

        assertThat(new InstrumentService(repository).findAll()).hasSize(1);
    }
}
