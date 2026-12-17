package com.openmarket.instrument.api;

import com.openmarket.instrument.domain.Instrument;
import com.openmarket.instrument.domain.InstrumentStatus;
import java.util.UUID;

/**
 * The JSON representation of an instrument. Decimal values are strings, never JSON numbers,
 * so no client can lose precision by parsing them as floating point (ADR 0004).
 */
public record InstrumentResponse(
        UUID id,
        String symbol,
        String name,
        String isin,
        String tickSize,
        int lotSize,
        String previousClose,
        InstrumentStatus status) {

    public static InstrumentResponse from(Instrument instrument) {
        return new InstrumentResponse(
                instrument.getId(),
                instrument.getSymbol(),
                instrument.getName(),
                instrument.getIsin(),
                instrument.getTickSize().toString(),
                instrument.getLotSize(),
                instrument.getPreviousClose().map(Object::toString).orElse(null),
                instrument.getStatus());
    }
}
