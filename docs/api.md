# API reference

The live, always-accurate reference is generated from the code:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI document: http://localhost:8080/v3/api-docs

Run the application first (see [database-setup.md](database-setup.md) and the README).

This page records the conventions and the endpoints that exist today.

## Conventions

| Topic | Rule |
|---|---|
| Base path | `/api/v1` |
| Money, prices, tick sizes | JSON **strings**, for example `"248.0000"` (ADR 0004) |
| Quantities | JSON integers |
| Timestamps | ISO 8601, UTC |
| Errors | RFC 7807 `application/problem+json` with `status`, `title`, `detail` |
| Idempotency | Operations that change money take an `Idempotency-Key` header (from the deposit endpoint onward) |
| Authentication | None until Sprint 10. Run the API only on a local or trusted network (ADR 0008) |

## Status codes used

| Code | Meaning |
|---|---|
| 200 | OK, or an idempotent replay of an earlier request |
| 201 | Created |
| 400 | Malformed request or failed validation |
| 404 | Resource not found |
| 409 | Conflict: duplicate, reused idempotency key with a different request, or version conflict |
| 422 | Request understood but a business rule forbids it |

## Endpoints today

| Method and path | Purpose |
|---|---|
| `GET /api/v1/instruments` | List instruments, sorted by symbol |
| `GET /api/v1/instruments/{symbol}` | One instrument. The symbol is case-insensitive. 404 if unknown |
| `POST /api/v1/investors` | Register a fictional investor. 201 with a `Location` header, 400 invalid, 409 duplicate email |
| `GET /api/v1/investors/{id}` | One investor. 404 if unknown, 400 if the id is not a UUID |
| `GET /actuator/health` | Health (liveness and readiness) |

## Example

```
GET /api/v1/instruments/demotech
200 OK
{
  "id": "d47cc4c9-fa1a-11f1-b157-2800af6ddb41",
  "symbol": "DEMOTECH",
  "name": "Demo Technologies Ltd",
  "isin": "ZZDEMO000012",
  "tickSize": "0.0500",
  "lotSize": 1,
  "previousClose": "248.0000",
  "status": "ACTIVE"
}
```

```
GET /api/v1/instruments/NOSUCH
404 Not Found   Content-Type: application/problem+json
{"detail":"Instrument not found: NOSUCH","status":404,"title":"Resource not found"}
```

```
POST /api/v1/investors
{"fullName":"Asha Rao","email":"Asha@Example.com"}

201 Created   Location: /api/v1/investors/b6b026b2-a4a7-4c49-840b-1f21e3fd7ce4
{"id":"b6b026b2-...","fullName":"Asha Rao","email":"asha@example.com","status":"ACTIVE","createdAt":"2026-12-24T08:59:40.956425Z"}
```

Validation failure (400). The `errors` object maps each bad field to a message:

```
{"detail":"One or more fields are invalid","status":400,"title":"Validation failed",
 "errors":{"fullName":"must not be blank","email":"must be a well-formed email address"}}
```

Duplicate email (409):

```
{"detail":"An investor with this email is already registered: asha@example.com","status":409,"title":"Conflict"}
```
## Planned (Sprint 2)

`POST /api/v1/investors/{id}/accounts`, `POST /api/v1/accounts/{id}/deposits`, `GET /api/v1/accounts/{id}`.
