# 04. Instrument module (securities master)

Status: done and merged. Automated tests: 28 (`InstrumentTest` 7, `InstrumentPersistenceTests` 9, `InstrumentServiceTest` 4, `InstrumentControllerTest` 4, `InstrumentApiIntegrationTests` 4).

Code: `backend/src/main/java/com/openmarket/instrument/`. Migrations: `V2__create_instruments.sql`, `V3__seed_instruments.sql`.

## Business concept

An **instrument** is a tradable security, here an equity. Before anyone can trade, the exchange publishes a list of what trades and under which rules.

| Field | Real market | OpenMarket |
|---|---|---|
| Symbol | Exchange code such as `RELIANCE` | Fictional, such as `DEMOTECH` |
| ISIN | 12-character international id | Fictional, starts with `ZZ` (not a valid country code) |
| Tick size | Smallest price step, typically ₹0.05 for equities | Stored per instrument |
| Lot size | Minimum trading unit, 1 for cash-market equities | Stored per instrument, default 1 |
| Status | Active, suspended, delisted | `ACTIVE`, `HALTED`, `DELISTED` |

Real-market details above are general knowledge and should be checked against exchange circulars before being relied on.

**Why the API is read-only.** Investors cannot create securities. The exchange lists them. So we seed five fictional instruments with a migration and expose only `GET`.

**Two-investor example.** Asha looks up `DEMOTECH` and sees tick size `0.0500`. She now knows ₹248.03 is not a valid price. The order module will enforce this later.

## Design

```
GET /api/v1/instruments/{symbol}
  → InstrumentController (api)             HTTP in, DTO out, no business logic
  → InstrumentService (application)        read-only transaction, normalises the symbol
  → InstrumentRepository (infrastructure)  Spring Data JPA → MySQL
  ← InstrumentResponse                     a DTO, never the entity
Errors → GlobalExceptionHandler → RFC 7807 ProblemDetail (404)
```

Key classes:

- `Instrument` (entity). Created only through `Instrument.list(...)`, which validates and normalises. The `protected` no-argument constructor exists for JPA only.
- `InstrumentStatus` is stored as text (`@Enumerated(EnumType.STRING)`).
- `@Version` on the entity enables optimistic locking.
- `InstrumentResponse` is a record. Decimals are strings.
- `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`, so standard Spring errors share the same format.

## Verify it yourself

Open http://localhost:8080/swagger-ui.html, or:

```powershell
curl http://localhost:8080/api/v1/instruments
curl http://localhost:8080/api/v1/instruments/demotech      # case-insensitive
curl -i http://localhost:8080/api/v1/instruments/NOSUCH     # 404, application/problem+json
```

## Terms

entity, repository, DTO, derived query, optimistic locking, `@Version`, `ProblemDetail`, RFC 7807, controller advice, read-only transaction, seed data.

## Interview questions

1. **Why return a DTO instead of the entity?**
   The entity is a persistence model. Exposing it leaks internal fields (`version`, timestamps), couples the API to the table design, and risks lazy-loading and serialisation problems. A DTO is a deliberate public contract.
2. **`@WebMvcTest` versus `@SpringBootTest`?**
   `@WebMvcTest` loads only the web layer (controllers, advice, converters) and needs mocks for services, so it is fast and needs no database. `@SpringBootTest` loads the whole context and catches wiring, configuration and database problems.
3. **What does `@Transactional(readOnly = true)` change?**
   It signals read-only intent. Hibernate can skip dirty checking, and the database or a routing data source can optimise or send the query to a replica. It does not by itself prevent writes in every setup.
4. **How does optimistic locking work?**
   A `@Version` column is included in every update (`UPDATE ... WHERE id = ? AND version = ?`). If another transaction changed the row first, zero rows match and Hibernate throws an `OptimisticLockException`. It suits low-contention data.
5. **Why `EnumType.STRING` and not `ORDINAL`?**
   Ordinals store positions, so reordering or inserting an enum constant silently changes the meaning of existing rows. Strings are stable and readable.
6. **Why a `protected` no-argument constructor on an entity?**
   JPA needs one to instantiate entities from rows. `protected` keeps application code from creating half-built objects, and the static factory enforces validation.
7. **How does Spring Data produce `findBySymbol`?**
   At startup it parses the method name (`findBy` + property `symbol`) and generates the query and implementation. No SQL is written by hand.
8. **Why return 404 as `application/problem+json`?**
   RFC 7807 defines one standard error shape (`type`, `title`, `status`, `detail`), so clients handle all errors the same way.
9. **Why is `equals` based on the id?**
   Two entity objects represent the same row if they share an id. Using all fields would break once a field changes.

## Exercise

Add `GET /api/v1/instruments?status=ACTIVE`. Decide whether the filter belongs in the controller, service or repository, and explain. Predict the response for `?status=BANKRUPT`, then check it.
