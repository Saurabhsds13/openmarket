package com.openmarket;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Checks the assumptions from ADR 0010 against the real MySQL server the tests run on.
 * Needs a reachable database and the OPENMARKET_DB_PASSWORD environment variable.
 */
@SpringBootTest
class DatabaseFoundationTests {

    private final JdbcTemplate jdbc;

    @Autowired
    DatabaseFoundationTests(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Test
    void connectsToTheOpenMarketDatabase() {
        String database = jdbc.queryForObject("SELECT DATABASE()", String.class);
        assertThat(database).isEqualTo("openmarket");
    }

    @Test
    void flywayAppliedTheBaselineMigration() {
        Boolean success = jdbc.queryForObject(
                "SELECT success FROM flyway_schema_history WHERE version = '1'", Boolean.class);
        assertThat(success).isTrue();
    }

    @Test
    void serverSupportsEnforcedCheckConstraints() {
        // CHECK constraints are enforced from 8.0.16 (ADR 0010, rule 6).
        String version = jdbc.queryForObject("SELECT VERSION()", String.class);
        String[] parts = version.split("[.-]");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        int patch = Integer.parseInt(parts[2]);
        boolean supported = major > 8 || (major == 8 && (minor > 0 || patch >= 16));
        assertThat(supported).as("MySQL version %s", version).isTrue();
    }

    @Test
    void strictSqlModeIsOn() {
        // Strict mode makes out-of-range values fail instead of being silently truncated (ADR 0010, rule 5).
        String sqlMode = jdbc.queryForObject("SELECT @@SESSION.sql_mode", String.class);
        assertThat(sqlMode).contains("STRICT_TRANS_TABLES");
    }
}
