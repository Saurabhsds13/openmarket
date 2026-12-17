package com.openmarket.instrument.infrastructure;

import com.openmarket.instrument.domain.Instrument;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data generates the implementation at startup from the method names. */
public interface InstrumentRepository extends JpaRepository<Instrument, UUID> {

    Optional<Instrument> findBySymbol(String symbol);

    boolean existsBySymbol(String symbol);
}
