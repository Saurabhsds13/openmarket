# 01. Foundation and the Spring Boot skeleton

Status: done and merged. Automated tests: `OpenMarketApplicationTests` (context loads, health endpoint is UP).

## What we built

- A clean repository: `.gitignore`, `.editorconfig`, MIT `LICENSE`, `README.md`.
- Architecture documents and ADRs 0001 to 0010 (see [docs/adr](../adr/README.md)).
- A Maven project (`backend/pom.xml`) on Java 21 and Spring Boot 4.2.0.
- `OpenMarketApplication`, `application.properties`, and `/actuator/health`.

## Concepts

**Modular monolith (ADR 0001).** One deployable application, split into business modules with enforced boundaries. A trade touches accounts, orders, risk, ledger and settlement. In one process and one database, those steps can share one ACID transaction. With microservices they would need distributed transactions or sagas. We extract a module into a service only when a concrete problem justifies it, such as the matching engine needing independent scaling.

**Spring Boot parent POM.** `spring-boot-starter-parent` manages the versions of hundreds of libraries that are tested together. That is why most dependencies in our `pom.xml` have no `<version>`.

**Starters.** A starter is a dependency bundle. `spring-boot-starter-webmvc` brings Spring MVC, Tomcat and Jackson. In Boot 4 the old name `spring-boot-starter-web` is deprecated in favour of `webmvc` (we confirmed this from the starter's own POM).

**`@SpringBootApplication`** combines `@SpringBootConfiguration`, `@EnableAutoConfiguration` and `@ComponentScan`. The component scan starts at the annotated class's package (`com.openmarket`) and goes downward, so every module package is found automatically.

**Actuator.** Operational endpoints. We expose only `health` and `info`, because endpoints such as `env`, `heapdump` and `beans` can leak secrets and internals.

**ADRs.** Short records of one decision each, with alternatives and consequences. They are never deleted. A changed decision gets a new ADR that supersedes the old one (ADR 0009 changed "Boot 3.x" to "Boot 4.2.x", ADR 0010 changed PostgreSQL to MySQL).

**Git workflow.** One small branch per task, a pull request into `main`, a merge commit (not squash) so history stays readable, and the branch deleted afterwards.

## Verify it yourself

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.10"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -f backend spring-boot:run
# in another terminal
curl http://localhost:8080/actuator/health      # {"groups":["liveness","readiness"],"status":"UP"}
```

## Terms

modular monolith, starter, BOM / parent POM, auto-configuration, component scan, Actuator, ADR, merge commit.

## Interview questions

1. **What does `@SpringBootApplication` do?**
   It is a shortcut for three annotations: `@SpringBootConfiguration` (marks a configuration class), `@EnableAutoConfiguration` (configures beans based on the classpath and properties) and `@ComponentScan` (finds `@Component`, `@Service`, `@RestController` and similar from this package downward).
2. **Why do the dependencies have no version numbers?**
   The parent POM imports Spring Boot's dependency management, which pins a compatible set of versions. Libraries it does not manage (springdoc here) need an explicit version.
3. **Why expose only `health` and `info`?**
   Every exposed endpoint is attack surface. Some reveal configuration, environment values, thread dumps or heap dumps.
4. **Modular monolith or microservices? When would you split?**
   Start with the monolith for consistency, simple debugging and easy local runs. Split when a module needs independent scaling, release cadence, technology or team ownership, and its boundary is already clean. Splitting adds network failure, versioning and distributed data problems.
5. **What is an ADR and why are they never deleted?**
   A record of a significant decision with its context and trade-offs. Old ones stay as history, and a changed decision supersedes them, so a future reader can see why something was chosen and why it changed.
6. **What is the difference between `@SpringBootTest` and a plain JUnit test?**
   `@SpringBootTest` starts the application context (beans, configuration, and a database if configured). A plain test starts nothing and is much faster. Use the plain one for domain logic.

## Exercise

Add `info.app.name=OpenMarket` to `application.properties`, then call `/actuator/info`. If it stays empty, find the Boot 4 property that enables `info` contributors, and explain what you found.
