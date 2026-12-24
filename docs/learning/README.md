# Learning notes

One note per feature. Each note covers the business concept, our simplified simulation, the design, how to verify it yourself, terms, **interview questions with model answers**, and an exercise.

How to use them: read a note, try to answer each interview question aloud before reading the answer, then do the exercise.

| Note | Topic | Status |
|---|---|---|
| [01](01-foundation-and-spring-boot.md) | Modular monolith, Spring Boot skeleton, Actuator, ADRs, Git workflow | Done |
| [02](02-financial-precision.md) | `Money`, `Price`, `TickSize`, `Quantity`, `BigDecimal`, rounding | Done |
| [03](03-database-flyway-mysql.md) | MySQL, Flyway, JPA, secrets in environment variables | Done |
| [04](04-instrument-module.md) | Securities master: entity, repository, service, controller, DTO, errors | Done |
| [05](05-openapi-and-swagger.md) | OpenAPI and Swagger UI | Done |
| [06](06-accounts.md) | Investors, trading accounts, deposits, idempotency | In progress |

Related: [glossary](../domain/glossary.md), [equity trade walkthrough](../domain/equity-trade-walkthrough.md), [architecture overview](../architecture/overview.md), [ADRs](../adr/README.md), [API reference](../api.md).

When a feature changes, update its note in the same pull request. Features that have no automated tests yet are tracked in the testing backlog in [roadmap.md](../roadmap.md).
