# ADR 0008: Fictional data and deferred authentication

- Status: Accepted
- Date: 2026-12-11

## Context

OpenMarket is public educational software. Storing real personal data would create privacy and legal risk. Authentication adds work that does not teach the trading domain.

## Decision

- Investor data is fictional: a name and an email. We do not collect or store PAN, Aadhaar, phone numbers, addresses or bank details, and we implement no real KYC.
- Authentication and authorisation are deferred to Sprint 10. Until then the API is open and must run only on a local machine or a trusted network.
- The README states that the project is a simulation and must not be used with real money or real personal data.

## Consequences

- Early sprints stay focused on the domain.
- Endpoints will gain access rules in Sprint 10, so controllers should not assume an anonymous caller forever.
- Do not deploy the API on the public internet before Sprint 10.
