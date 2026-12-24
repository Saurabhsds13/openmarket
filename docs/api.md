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

## Planned (Sprint 2)

`POST /api/v1/investors`, `GET /api/v1/investors/{id}`, `POST /api/v1/investors/{id}/accounts`, `POST /api/v1/accounts/{id}/deposits`, `GET /api/v1/accounts/{id}`.
