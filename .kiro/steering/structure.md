---
inclusion: always
---

# Repository and module structure

## Repository layout

```
openmarket/
├── backend/          Maven project (Spring Boot)
├── frontend/         React app (from Sprint 8)
├── docs/             roadmap, architecture, adr, domain
├── infra/            Docker and deployment files
├── .github/workflows CI
└── .kiro/            steering and specs
```

Create a folder only in the sprint that needs it.

## Backend packages

Root package: `com.openmarket`. One package per business module, named in the singular: `shared`, `instrument`, `account`, `order`, `risk`, `exchange`, `execution`, `portfolio`, `ledger`, `settlement`, `notification`, `identity`.

Inside each module:

```
api/             controllers, request and response DTOs
application/     use-case services, @Transactional boundaries
domain/          entities, value objects, business rules
infrastructure/  JPA repositories and adapters
<Module>Api.java the only class other modules may call
```

## Dependency rules (enforced by ArchUnit, see ADR 0002)

1. `api` calls `application`. `application` calls `domain` and `infrastructure`.
2. `domain` does not depend on `api` or Spring web.
3. A module uses another module only through its public `<Module>Api` class or through events.
4. A module never accesses another module's `infrastructure` package or tables.

## Branches and commits

- Default branch: `main`. Work on short branches such as `feature/...`, `docs/...`, `chore/...`.
- Conventional commit messages: `feat:`, `fix:`, `docs:`, `test:`, `chore:`, `refactor:`.
- One reviewable task per branch. List files changed and the build or test commands in each hand-off.
