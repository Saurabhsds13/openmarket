# ADR 0002: ArchUnit enforces module boundaries

- Status: Accepted
- Date: 2026-12-11

## Context

In a single Maven module, any class can import any other. Without checks the monolith turns into a tangle (a "big ball of mud").

## Decision

Use ArchUnit tests, run with the normal unit tests, to enforce these rules:

1. `api` depends on `application`. `application` depends on `domain` and `infrastructure`.
2. `domain` does not depend on `api` or on Spring web classes.
3. A module may use another module only through that module's public `<Module>Api` class or through events.
4. No module accesses another module's `infrastructure` package or tables.

A broken rule fails the build.

## Alternatives considered

| Option | Why not |
|---|---|
| Spring Modulith | Capable, but it hides rules behind conventions. Explicit ArchUnit rules are better for learning. |
| Code review only | Does not scale and is easy to forget. |

## Consequences

- Rules are readable Java code, so they double as documentation.
- A new module needs its package added to the rules.
- ArchUnit checks imports, not SQL. Table ownership is kept by convention and review.
