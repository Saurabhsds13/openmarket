# ADR 0009: Use Spring Boot 4.2.x

- Status: Accepted
- Date: 2026-12-12

## Context

Early planning documents said "Spring Boot 3.x". That was written before checking current releases. When Sprint 2 began, the support dates (endoflife.date) were:

| Line | Open-source support ends |
|---|---|
| 3.5 | 2026-06-30 (ended) |
| 4.0 | 2026-12-31 |
| 4.1 | 2027-07-31 |
| 4.2 | 2027-12-31 |

All of these run on Java 21. Boot 4.2.0 was released in November 2026.

## Decision

Use Spring Boot **4.2.x** on Java 21. This supersedes the "3.x" wording in the roadmap and steering files.

Compatibility checked before deciding:

- springdoc-openapi 3.3.0 is built on Spring Boot 4.2.0.
- Testcontainers 2.0.x is available, and Boot 4 manages the 2.x line.
- ArchUnit 1.5.x has no dependency on the Spring Boot version.

## Alternatives considered

| Option | Why not |
|---|---|
| Boot 3.5.x | Matches more tutorials, but open-source support has ended. A new project should not start on an unsupported line. |
| Boot 4.1.x | Supported until mid-2027, with no advantage over 4.2. |

## Consequences

- We learn the current Spring generation: Spring Framework 7, Hibernate 7, Jackson 3.
- Boot 4 reorganised its modules and starters. Many online examples target Boot 3 and may need adapting. When an example does not work, check the Boot 4 migration guide first.
- Use the versions managed by the Boot parent POM wherever possible. Pin a version only for a library Boot does not manage, and record why.
- Revisit this ADR when Boot 4.2 nears the end of support (2027-12-31).
