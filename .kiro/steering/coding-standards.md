---
inclusion: fileMatch
fileMatchPattern: "backend/**/*.{java,sql,properties,xml}"
---

# Backend coding standards

## Java

- Java 21. Readable, production-style code with meaningful names.
- Constructor injection only. No field injection.
- Entities are never returned from controllers. Use DTOs (records are fine).
- Validate incoming requests with Bean Validation (`@Valid`, `@NotNull`, `@Positive` and similar).
- Keep business rules in the domain or application layer, never in controllers.
- Keep methods small and focused. Avoid premature abstraction.
- Comments explain non-obvious decisions, not what the code obviously does.
- Value objects (`Money`, `Price`, `Quantity`) are immutable.

## Errors

- One `@RestControllerAdvice` returns RFC 7807 `ProblemDetail`.
- Use appropriate status codes: 400 validation, 404 not found, 409 conflict or duplicate, 422 business-rule violation.
- Never leak stack traces or SQL in responses.

## Transactions and concurrency

- `@Transactional` on application services, not on controllers or repositories.
- Balance changes and their history rows happen in one transaction.
- Optimistic locking with `@Version`. Handle `OptimisticLockingFailureException` explicitly.
- Idempotent endpoints take an `Idempotency-Key` header.

## Persistence

- JPA entities map to Flyway-created tables. `ddl-auto=validate`.
- Use parameterised queries only.

## Configuration

- Use `application.properties` (not YAML) for Spring configuration. Environment-specific files are `application-<profile>.properties`.
- Secrets never go in these files. Read them from environment variables.
- Map `NUMERIC` columns to `BigDecimal` with explicit `precision` and `scale`.

## Testing

- Unit tests with JUnit 5, Mockito and AssertJ for domain and application logic.
- Integration tests (Testcontainers PostgreSQL) for repositories and APIs once Docker is available.
- Every feature has positive, negative and edge-case tests.
- ArchUnit tests guard module boundaries.
- Never report tests as passing unless they were run.
- Test names describe behaviour, for example `rejectsDepositWithZeroAmount`.
