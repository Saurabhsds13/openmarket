package com.openmarket.instrument.domain;

/** Whether an instrument can currently be traded. Stored as text, so the database stays readable. */
public enum InstrumentStatus {
    /** Normal trading. */
    ACTIVE,
    /** Temporarily suspended. */
    HALTED,
    /** Permanently removed from trading. */
    DELISTED
}
