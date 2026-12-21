package com.openmarket.instrument;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.openmarket.instrument.domain.Instrument;
import com.openmarket.instrument.domain.InstrumentStatus;
import com.openmarket.instrument.infrastructure.InstrumentRepository;
import com.openmarket.shared.domain.Price;
import com.openmarket.shared.domain.TickSize;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs against the real MySQL database. {@code @Transactional} makes Spring roll back
 * each test, so no test data stays behind.
 */
@SpringBootTest
@Transactional
class InstrumentPersistenceTests {

    private static final Instant NOW = Instant.parse("2026-01-05T04:00:00.123456Z");
    private static final TickSize TICK = TickSize.of("0.05");

    private final InstrumentRepository repository;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbc;

    @Autowired
    InstrumentPersistenceTests(InstrumentRepository repository, EntityManager entityManager, JdbcTemplate jdbc) {
        this.repository = repository;
        this.entityManager = entityManager;
        this.jdbc = jdbc;
    }

    private Instrument newInstrument(String symbol, String isin) {
        return Instrument.list(symbol, "Test Company", isin, TICK, 1, Price.of("248.00"), NOW);
    }

    /** Forces a database round trip so we read what MySQL stored, not Hibernate's cached object. */
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void savesAndReloadsAnInstrumentWithExactValues() {
        Instrument saved = repository.save(newInstrument("TESTCO1", "INTEST000001"));
        flushAndClear();

        Instrument loaded = repository.findById(saved.getId()).orElseThrow();

        assertThat(loaded.getId()).isEqualTo(saved.getId());
        assertThat(loaded.getSymbol()).isEqualTo("TESTCO1");
        assertThat(loaded.getIsin()).isEqualTo("INTEST000001");
        assertThat(loaded.getTickSize()).isEqualTo(TICK);
        assertThat(loaded.getLotSize()).isEqualTo(1);
        assertThat(loaded.getPreviousClose()).contains(Price.of("248.00"));
        assertThat(loaded.getStatus()).isEqualTo(InstrumentStatus.ACTIVE);
        assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
        assertThat(loaded.getVersion()).isZero();
    }

    @Test
    void findsAnInstrumentBySymbol() {
        repository.save(newInstrument("TESTCO2", null));
        flushAndClear();

        assertThat(repository.findBySymbol("TESTCO2")).isPresent();
        assertThat(repository.existsBySymbol("TESTCO2")).isTrue();
        assertThat(repository.findBySymbol("NOSUCH")).isEmpty();
    }

    @Test
    void databaseRejectsDuplicateSymbols() {
        repository.saveAndFlush(newInstrument("TESTCO3", null));

        assertThatThrownBy(() -> repository.saveAndFlush(newInstrument("TESTCO3", null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsDuplicateIsins() {
        repository.saveAndFlush(newInstrument("TESTCO4", "INTEST000004"));

        assertThatThrownBy(() -> repository.saveAndFlush(newInstrument("TESTCO5", "INTEST000004")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseAllowsSeveralInstrumentsWithoutAnIsin() {
        repository.saveAndFlush(newInstrument("TESTCO6", null));
        repository.saveAndFlush(newInstrument("TESTCO7", null));

        assertThat(repository.existsBySymbol("TESTCO7")).isTrue();
    }

    // The tests below bypass Java and insert raw rows, to prove the database CHECK constraints
    // are enforced even if application code has a bug (ADR 0010, rule 6).

    private void insertRaw(String symbol, String tickSize, int lotSize, String status) {
        jdbc.update("""
                INSERT INTO instruments
                  (id, symbol, name, tick_size, lot_size, status, created_at, updated_at, version)
                VALUES (UUID_TO_BIN(UUID()), ?, 'Raw Co', ?, ?, ?, NOW(6), NOW(6), 0)
                """, symbol, tickSize, lotSize, status);
    }

    /**
     * MySQL reports a violated CHECK as error 3819. Spring has no specific mapping for it, so it surfaces as
     * UncategorizedSQLException. Naming the constraint proves the intended rule fired, not some other error.
     */
    private static void assertCheckViolation(
            org.assertj.core.api.ThrowableAssert.ThrowingCallable action, String constraintName) {
        assertThatThrownBy(action)
                .isInstanceOf(UncategorizedSQLException.class)
                .hasMessageContaining("error code [3819]")
                .hasMessageContaining(constraintName);
    }

    @Test
    void databaseAcceptsAValidRawRow() {        insertRaw("RAWOK", "0.0500", 1, "ACTIVE");

        assertThat(repository.existsBySymbol("RAWOK")).isTrue();
    }

    @Test
    void databaseRejectsZeroTickSize() {
        assertCheckViolation(() -> insertRaw("RAWTICK", "0.0000", 1, "ACTIVE"), "ck_instruments_tick_size");
    }

    @Test
    void databaseRejectsZeroLotSize() {
        assertCheckViolation(() -> insertRaw("RAWLOT", "0.0500", 0, "ACTIVE"), "ck_instruments_lot_size");
    }

    @Test
    void databaseRejectsAnUnknownStatus() {
        assertCheckViolation(() -> insertRaw("RAWSTAT", "0.0500", 1, "BANKRUPT"), "ck_instruments_status");
    }
}
