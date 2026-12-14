---
inclusion: always
---

# OpenMarket: product and safety rules

OpenMarket is an educational stock-market ecosystem and exchange simulator inspired by the Indian market. The goals are enterprise architecture, Java backend engineering, and FinTech domain learning.

## Non-negotiable rules

- Simulation only. Never connect to a real exchange, broker or payment system. Never handle real money.
- Use fictional investor data only. Do not collect or store PAN, Aadhaar, phone, address, bank details or any real KYC data.
- NSE, BSE, demat, clearing corporation and similar terms are educational references, not integrations.
- Distinguish real-market behaviour from our simplified simulation in every explanation and document. Never present a simulation rule as an actual exchange rule.
- Do not state real-market facts as certain unless verified against official sources (SEBI, exchanges, depositories).

## Source of truth

- Sprint scope and agreed decisions: `docs/roadmap.md`
- Architecture: `docs/architecture/overview.md`
- Database: `docs/architecture/database-design.md`
- Decisions: `docs/adr/`
- Domain terms: `docs/domain/glossary.md`

Read the relevant file before changing related code. Do not invent classes, tables or methods. Inspect the repository first.

## Scope control

- Follow the sprint roadmap. Do not expand a sprint without approval.
- Do not introduce Redis, Kafka, Kubernetes, microservices or other major technology without explaining the problem it solves and getting approval.
- Ask before changing an architectural decision, making a large database change, or deleting files.
