package com.openmarket.instrument.domain;

import com.openmarket.shared.domain.Price;
import com.openmarket.shared.domain.TickSize;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * A tradable security (an equity in the first version). Simulation only: symbols and ISINs are fictional.
 */
@Entity
@Table(name = "instruments")
public class Instrument {

    private static final Pattern SYMBOL = Pattern.compile("[A-Z0-9&-]{1,20}");
    private static final Pattern ISIN = Pattern.compile("[A-Z0-9]{12}");

    @Id
    private UUID id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 12, columnDefinition = "char(12)")
    private String isin;

    @Column(name = "tick_size", nullable = false, precision = 9, scale = 4)
    private BigDecimal tickSize;

    @Column(name = "lot_size", nullable = false)
    private int lotSize;

    @Column(name = "previous_close", precision = 19, scale = 4)
    private BigDecimal previousClose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InstrumentStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    /** Required by JPA. Not for application code. */
    protected Instrument() {
    }

    private Instrument(String symbol, String name, String isin, TickSize tickSize, int lotSize,
                       Price previousClose, Instant now) {
        this.id = UUID.randomUUID();
        this.symbol = symbol;
        this.name = name;
        this.isin = isin;
        this.tickSize = tickSize.value();
        this.lotSize = lotSize;
        this.previousClose = previousClose == null ? null : previousClose.value();
        this.status = InstrumentStatus.ACTIVE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Lists a new instrument. The symbol is normalised to upper case. Invalid input throws
     * {@link IllegalArgumentException}, so an invalid instrument can never be created.
     *
     * @param isin          optional, 12 letters or digits, fictional
     * @param previousClose optional until a price has been seeded
     */
    public static Instrument list(String symbol, String name, String isin, TickSize tickSize, int lotSize,
                                  Price previousClose, Instant now) {
        Objects.requireNonNull(symbol, "symbol must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(tickSize, "tickSize must not be null");
        Objects.requireNonNull(now, "now must not be null");

        String normalisedSymbol = symbol.trim().toUpperCase(Locale.ROOT);
        if (!SYMBOL.matcher(normalisedSymbol).matches()) {
            throw new IllegalArgumentException(
                    "Symbol must be 1 to 20 characters of A-Z, 0-9, '&' or '-' but was '" + symbol + "'");
        }
        String trimmedName = name.trim();
        if (trimmedName.isEmpty() || trimmedName.length() > 100) {
            throw new IllegalArgumentException("Name must be 1 to 100 characters");
        }
        String normalisedIsin = isin == null ? null : isin.trim().toUpperCase(Locale.ROOT);
        if (normalisedIsin != null && !ISIN.matcher(normalisedIsin).matches()) {
            throw new IllegalArgumentException("ISIN must be 12 letters or digits but was '" + isin + "'");
        }
        if (lotSize <= 0) {
            throw new IllegalArgumentException("Lot size must be positive but was " + lotSize);
        }
        return new Instrument(normalisedSymbol, trimmedName, normalisedIsin, tickSize, lotSize, previousClose, now);
    }

    public UUID getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getIsin() {
        return isin;
    }

    public TickSize getTickSize() {
        return new TickSize(tickSize);
    }

    public int getLotSize() {
        return lotSize;
    }

    /** Empty until a previous close has been seeded. */
    public Optional<Price> getPreviousClose() {
        return Optional.ofNullable(previousClose).map(Price::new);
    }

    public InstrumentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Instrument other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
