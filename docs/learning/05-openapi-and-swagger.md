# 05. API documentation: OpenAPI and Swagger UI

Status: done and merged. Automated tests: none yet (see the testing backlog in [roadmap.md](../roadmap.md)).

Code: `shared/api/OpenApiConfig.java`, annotations on `InstrumentController`. Dependency: `springdoc-openapi-starter-webmvc-ui` 3.3.0.

## Concepts

- **OpenAPI** is a machine-readable description of an HTTP API: paths, parameters, request and response shapes. It is served at `/v3/api-docs`.
- **Swagger UI** is a web page that renders that description and lets you call the endpoints. It is at `/swagger-ui.html`.
- **springdoc** builds the description from the code (controllers, DTO records, annotations), so the documentation cannot drift from the implementation. Annotations such as `@Operation` and `@Tag` only add human-readable text.
- Our spec shows decimals as `string`, matching the rule in ADR 0004.

The same spec can later generate TypeScript types for the React frontend (Sprint 8).

## Verify it yourself

1. `mvn -f backend spring-boot:run`
2. Open http://localhost:8080/swagger-ui.html
3. Expand `GET /api/v1/instruments/{symbol}`, click **Try it out**, enter `demotech`, click **Execute**.

## Terms

OpenAPI, Swagger UI, code-first, contract-first, schema, operation.

## Interview questions

1. **What is the difference between OpenAPI and Swagger UI?**
   OpenAPI is the specification (a JSON or YAML document). Swagger UI is one tool that displays it and sends test requests.
2. **Code-first or contract-first?**
   Code-first generates the spec from the implementation (what we do), which is quick and stays accurate. Contract-first writes the spec first and generates stubs or clients, which suits teams that agree an interface before building. Both are valid.
3. **Why pin the springdoc version?**
   The Spring Boot parent does not manage it, and springdoc releases track specific Boot lines. 3.3.0 is built on Boot 4.2.0.
4. **What should never be exposed on a public API page?**
   Internal-only endpoints, and anything unauthenticated that changes data. Before Sprint 10 (authentication) the API must run only locally or on a trusted network (ADR 0008).

## Exercise

Add an `@Schema(description = ..., example = ...)` to each field of `InstrumentResponse` and see how the page changes.
