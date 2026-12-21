package com.openmarket.instrument.domain;

import com.openmarket.shared.domain.ResourceNotFoundException;

public class InstrumentNotFoundException extends ResourceNotFoundException {

    public InstrumentNotFoundException(String symbol) {
        super("Instrument not found: " + symbol);
    }
}
