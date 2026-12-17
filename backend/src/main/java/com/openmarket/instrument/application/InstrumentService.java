package com.openmarket.instrument.application;

import com.openmarket.instrument.domain.Instrument;
import com.openmarket.instrument.domain.InstrumentNotFoundException;
import com.openmarket.instrument.infrastructure.InstrumentRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read use cases for the securities master. */
@Service
@Transactional(readOnly = true)
public class InstrumentService {

    private final InstrumentRepository repository;

    public InstrumentService(InstrumentRepository repository) {
        this.repository = repository;
    }

    public List<Instrument> findAll() {
        return repository.findAll(Sort.by("symbol"));
    }

    /** Symbols are case-insensitive for callers, so "demotech" finds DEMOTECH. */
    public Instrument getBySymbol(String symbol) {
        String normalised = symbol.trim().toUpperCase(Locale.ROOT);
        return repository.findBySymbol(normalised)
                .orElseThrow(() -> new InstrumentNotFoundException(normalised));
    }
}
