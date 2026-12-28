# Event Booking — backend learning roadmap

Learning backend development from the fundamentals to a production-ready application, through one project —
an event ticket-booking system — that grows topic by topic.

## Principles

1. **Bottom-up.** Each layer is learned before the tool built on top of it: HTTP and Java before Spring,
   SQL and JDBC before JPA.
2. **Feel the pain before the tool.** Every tool solves a problem. We hit the problem first (JDBC boilerplate,
   installing Postgres by hand, wiring objects manually), then learn the tool that removes it.
3. **One project that grows.** Plain Java → plain HTTP server → Spring with in-memory data → database →
   transactions → security → Docker → deployed → scaled.

## How every topic runs

Concept → Why we need it → Alternatives → Internal working → Implementation → Configuration →
Practical example → Exercise → Evaluation → next topic **only** when the current one is understood.

---

## Phase 1 — How backends work (no frameworks)

| # | Topic | Focus |
| --- | --- | --- |
| 1 | How the web works | Client/server, what happens during an API call, HTTP methods, status codes, headers, JSON |
| 2 | Java for backend work | Interfaces, annotations, exceptions, collections, records, generics |
| 3 | Maven | Why build tools exist, `pom.xml`, dependencies, lifecycle; Maven vs Gradle |
| 4 | A backend with no framework | Plain-Java HTTP server returning events as JSON; routing and JSON by hand |

## Phase 2 — Databases

| # | Topic | Focus |
| --- | --- | --- |
| 5 | Relational databases & SQL | Tables, keys, joins, constraints, normalisation; design the booking schema |
| 6 | PostgreSQL, the traditional way | Native install, SQL client (the pain Docker later removes) |
| 7 | JDBC, properly | Connections, `PreparedStatement`, `ResultSet`, SQL injection, manual transactions |
| 8 | Connection pooling | Why a connection per request fails under load; HikariCP |

## Phase 3 — Spring fundamentals

| # | Topic | Focus |
| --- | --- | --- |
| 9 | IoC & Dependency Injection | Manual wiring vs the Spring container, beans |
| 10 | Spring Boot internals | Auto-configuration, starters, embedded Tomcat, startup; properties vs YAML |
| 11 | Layered architecture | Controller / service / repository; package-by-layer vs by-feature |

## Phase 4 — REST APIs

| # | Topic | Focus |
| --- | --- | --- |
| 12 | Spring MVC internals | `DispatcherServlet`, handler mapping, Jackson; MVC vs WebFlux |
| 13 | REST API design | Resources, URLs, status codes, DTOs vs entities |
| 14 | Validation & error handling | `@Valid`, global exception handling, consistent error responses |
| 15 | Testing basics | JUnit 5, Mockito, controller tests |

## Phase 5 — Persistence with Spring

| # | Topic | Focus |
| --- | --- | --- |
| 16 | Spring JDBC | `JdbcTemplate` |
| 17 | ORM | JPA vs Hibernate vs Spring Data; trade-offs against JDBC |
| 18 | Entities & relationships | Venue → Event → Seat, change tracking |
| 19 | N+1 & performance | Fetching strategies, indexes, query plans |
| 20 | Schema migrations | Flyway; why not auto-generated schemas in production |

## Phase 6 — Transactions & concurrency

| # | Topic | Focus |
| --- | --- | --- |
| 21 | Transactions in Spring | `@Transactional` proxies, rollback rules, self-invocation |
| 22 | Race conditions | Reproduce two users booking the last seat |
| 23 | Isolation & locking | Isolation levels, optimistic vs pessimistic locking |
| 24 | Booking lifecycle | Held → confirmed → cancelled; scheduled hold expiry |

## Phase 7 — Security, configuration, Docker

| # | Topic | Focus |
| --- | --- | --- |
| 25 | Authentication & authorization | Sessions vs tokens, password hashing |
| 26 | Spring Security & JWT | Filter chain, JWT, roles, CORS |
| 27 | Configuration & logging | Profiles, secrets, logging |
| 28 | Docker | Images, containers, volumes, Compose; Docker vs traditional deployment |
| 29 | Integration testing | Testcontainers |

## Phase 8 — Production readiness

| # | Topic | Focus |
| --- | --- | --- |
| 30 | CI/CD | GitHub Actions |
| 31 | Observability | Health checks, metrics, logs, tracing |
| 32 | Caching | Redis, invalidation |
| 33 | Calling other services | Payment provider, timeouts, retries, idempotency |
| 34 | Messaging | Kafka, async processing |
| 35 | Cloud deployment | Live app with a managed database |

## Phase 9 — Architecture & system design

| # | Topic | Focus |
| --- | --- | --- |
| 36 | Monolith vs microservices | When splitting helps and when it hurts |
| 37 | Scaling | Multiple instances, load balancing, database replicas |
| 38 | Design exercise | Flash-sale ticketing system, interview style |

## Phase 10 — UI (Angular)

After Phase 7. CORS, token storage and live seat updates only make sense with a real browser client.

---

## Fast track (from 2026-12-21)

Goal: the skills of a backend developer with ~2 years' experience, as fast as possible.
Each session: one short idea → Claude builds it into the app → you run one command → one review question
(sometimes "find the bug"). Interview questions for the topic come at the end of each session.

| Session | Topics | What you'll be able to say in an interview |
| --- | --- | --- |
| 1 | 16 Spring JDBC (finish) | "JdbcTemplate removes JDBC boilerplate; RowMapper maps rows" |
| 2 | 17–18 JPA, Hibernate, entities | "Entity vs DTO, Spring Data repositories, how Hibernate tracks changes" |
| 3 | 19–20 N+1, indexes, Flyway | "How I find and fix slow queries; why migrations, not ddl-auto" |
| 4 | 15 Testing | "Unit tests with Mockito, controller tests with @WebMvcTest" |
| 5 | 21 Transactions | "How @Transactional works (proxies), rollback rules, self-invocation trap" |
| 6 | 22–23 Race conditions & locking | "Two users, one seat: optimistic vs pessimistic locking" |
| 7 | 24 Booking lifecycle | "Held → confirmed → cancelled, scheduled expiry" |
| 8 | 25–26 Auth, Spring Security, JWT | "Filter chain, password hashing, JWT, roles, CORS" |
| 9 | 27 Config & logging | "Profiles, secrets, structured logs" |
| 10 | 28–29 Docker & Testcontainers | "Dockerfile, Compose, real-database tests" |
| 11 | 30 CI/CD | "GitHub Actions: build, test, image on every push" |
| 12 | 31–32 Observability & caching | "Health, metrics, tracing; Redis cache and invalidation" |
| 13 | 33–34 Other services & Kafka | "Timeouts, retries, idempotency; async with Kafka" |
| 14 | 35 Cloud deploy | "Live app with a managed database" |
| 15 | 36–38 System design | "Monolith vs microservices, scaling, flash-sale design" |
| UI | Angular | After session 8 (security), so login and CORS are real |

## Progress

| Topic | Status |
| --- | --- |
| 1 — How the web works | Done |
| 2 — Java for backend work | Done (demos in `fundamentals/topic02`) |
| 3 — Maven | Done (demos in `fundamentals/topic03`) |
| 4 — A backend with no framework | Done (demos in `fundamentals/topic04`) |
| 5 — Relational databases & SQL | Done (scripts in `fundamentals/topic05`) |
| 6 — PostgreSQL, the traditional way | Skipped (Postgres 15 already installed natively; optional scripts in `fundamentals/topic06`) |
| 7 — JDBC, properly | Part 1 taught (connections, ResultSet, SQL injection; demo in `fundamentals/topic07`, not yet run); transactions deferred |
| 8 — Connection pooling | Deferred (HikariCP is already used by the app) |
| 9 — IoC & Dependency Injection | Done (demos in `fundamentals/topic09`) |
| 10 — Spring Boot internals | Done (app runs against local Postgres; password via `DB_PASSWORD`) |
| 11 — Layered architecture | Done (`event` feature package: controller → service → repository) |
| 12 — Spring MVC internals | Done (`venue` feature added as the your-turn task) |
| 13 — REST API design | Done (DTOs, `POST /events` → 201 + Location, `?city=` filter) |
| 14 — Validation & error handling | Done (`@Valid` DTOs, `GlobalExceptionHandler` with problem+json, `POST /venues`) |
| 15 — Testing basics | Done (Mockito unit tests for `EventService`, `@WebMvcTest` for `EventController`) |
| 16 — Spring JDBC | Done (JdbcTemplate repositories on Postgres, Flyway V1/V2) |
| 17–18 — ORM, entities & relationships | Done (Venue/Event entities, `@ManyToOne`, Spring Data repositories, response DTOs) |
| 19–20 — N+1, indexes, migrations | Done (`join fetch` 5 → 1 query, Flyway V3 indexes, `ddl-auto=validate`) |
| 21 — Transactions | Done (booking feature, Flyway V4, `@Transactional` on `book()`: ghost seats demo 87 → 98) |
| 22–23 — Race conditions & locking | Done (last-seat race demo, pessimistic lock via `findByIdForUpdate`) |
| 24 — Booking lifecycle | Done (PENDING/CONFIRMED/CANCELLED/EXPIRED, Flyway V5, confirm and cancel endpoints, `@Scheduled` expiry job) |
| 25–26 — Auth, Spring Security & JWT | Done (register/login, BCrypt, HS256 JWT via `JWT_SECRET`, CUSTOMER/ADMIN roles, booking owners, CORS, Flyway V6) |
| 27 — Configuration & logging | Done (`dev` and `prod` profiles, request ids with MDC, log levels, JSON logs in prod) |
| 28–29 — Docker & Testcontainers | Done (multi-stage Dockerfile, Compose with health check and `.env`, last-seat test on a real Postgres) |
| UI — Angular | In progress (`ui/` folder, port 4300: events page with search and city filter, CORS, login/register, JWT interceptor, booking with countdown, my bookings) |
