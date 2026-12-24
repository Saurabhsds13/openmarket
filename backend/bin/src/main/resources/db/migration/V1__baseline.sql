-- V1: baseline.
-- Intentionally contains no tables. It proves that Flyway can connect and record a migration.
-- Conventions for all later migrations (see ADR 0010):
--   * One logical change per file, because MySQL does not roll back DDL.
--   * Tables use ENGINE=InnoDB and utf8mb4.
--   * Money is DECIMAL(19,2), prices DECIMAL(19,4), ids BINARY(16), timestamps DATETIME(6) in UTC.
--   * Never edit a migration after it is merged. Add a new one.
SELECT 1;
