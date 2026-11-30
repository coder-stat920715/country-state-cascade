# Country-State Cascade — Backend Microservices Architecture (`Spring Boot`)

> **Repository Path:** [`country-state-cascade/backend`](https://github.com/coder-stat920715/country-state-cascade/tree/master/backend)  
> **Parent Architecture:** [`country-state-cascade`](https://github.com/coder-stat920715/country-state-cascade)

A distributed, cloud-native **Spring Boot & Spring Cloud** microservices backend engineered to serve sub-15ms hierarchical geographical data (`Country` $\rightarrow$ `State` $\rightarrow$ `City`) using **API Gateway routing**, **Eureka Service Discovery**, **Redis read-aside caching**, and **Spring Data JPA**.

---

## Table of Contents

1. [Visual Blueprints & Architecture Diagrams](#1-visual-blueprints--architecture-diagrams)
2. [Backend HLD & LLD: The C4 Model (Levels of Abstraction)](#2-backend-hld--lld-the-c4-model-levels-of-abstraction)
   - [Level 1: System Context Diagram](#level-1-system-context-diagram)
   - [Level 2: Container Diagram (Microservices Topology)](#level-2-container-diagram-microservices-topology)
   - [Level 3: Component Diagram (Location Microservice Internals)](#level-3-component-diagram-location-microservice-internals)
   - [Level 4: Code / Class Diagram (LLD)](#level-4-code--class-diagram-lld)
3. [Backend Microservice Components: The 6 Core Parameters](#3-backend-microservice-components-the-6-core-parameters)
   - [Component 1: API Gateway (`Spring Cloud Gateway`)](#component-1-api-gateway-spring-cloud-gateway)
   - [Component 2: Service Discovery (`Netflix Eureka Server`)](#component-2-service-discovery-netflix-eureka-server)
   - [Component 3: Location Domain Microservice (`Spring Boot`)](#component-3-location-domain-microservice-spring-boot)
   - [Component 4: Distributed Cache & RDBMS Layer (`Redis + PostgreSQL/MySQL`)](#component-4-distributed-cache--rdbms-layer-redis--postgresqlmysql)
4. [End-to-End Backend Execution Workflow & API Reference](#4-end-to-end-backend-execution-workflow--api-reference)
   - [Microservice Startup & Registration Sequence](#microservice-startup--registration-sequence)
   - [Request Processing, Cache-Aside & Fallback Flow](#request-processing-cache-aside--fallback-flow)
   - [Complete REST API Endpoint Specification](#complete-rest-api-endpoint-specification)
5. [Java & Microservices Design Patterns Implemented](#5-java--microservices-design-patterns-implemented)

---

## 1. Visual Blueprints & Architecture Diagrams

All architectural diagrams and flowcharts reside in the root [`/images`](../images) directory and are linked via relative paths (`../images/...`) so they display directly in GitHub when viewing the `backend/` folder.

### End-to-End System Architecture Context
![System Architecture Overview](../images/Page_1.jpg)

### Microservices Topology & Data Flow
![Microservices Data Flow](../images/Page_2.jpg)

### Frontend-to-Backend Cascading Integration Flow
![End-to-End Cascade Workflow](../images/Page_3.jpg)

---

## 2. Backend HLD & LLD: The C4 Model (Levels of Abstraction)

### Level 1: System Context Diagram
Illustrates the boundary of the backend platform and its interactions with the Angular SPA client and external ISO reference feeds.

```mermaid
C4Context
    title Level 1: System Context - Country-State Cascade Backend

    Person(webClient, "Angular SPA / API Consumer", "Requests hierarchical Country -> State -> City datasets via REST/JSON.")
    System(backendPlatform, "Country-State Cascade Backend", "Spring Cloud microservices ecosystem providing low-latency location lookups and master data management.")
    System_Ext(isoFeed, "ISO-3166 Reference Sync", "External standardized country and subdivision code dataset.")

    Rel(webClient, backendPlatform, "Consumes versioned REST APIs", "HTTPS / JSON")
    Rel(backendPlatform, isoFeed, "Synchronizes ISO standard codes", "HTTPS / Batch")
```

### Level 2: Container Diagram (Microservices Topology)
Zooms into the runtime microservices, registry, cache, and relational database containers (complementing [Page 2](../images/Page_2.jpg)).

```mermaid
C4Container
    title Level 2: Container Diagram - Spring Cloud Microservices

    System_Ext(angularSpa, "Angular SPA", "Frontend Browser Client")

    Container_Boundary(backendBoundary, "Backend Microservices Cluster") {
        Container(apiGateway, "API Gateway", "Spring Cloud Gateway (Netty)", "Single entry point handling CORS, rate limiting, JWT auth, and dynamic routing.")
        Container(eurekaServer, "Service Registry", "Netflix Eureka", "Maintains live service instances and health status heartbeats.")
        Container(locationService, "Location Microservice", "Java 17+, Spring Boot 3.x", "Executes domain business logic, DTO mapping, and @Cacheable operations.")
        ContainerDb(redisCache, "Distributed Cache", "Redis 7.x", "In-memory key-value store caching country and state hierarchies.")
        ContainerDb(primaryDb, "Relational Database", "PostgreSQL / MySQL", "ACID-compliant storage for Country, State, and City tables.")
    }

    Rel(angularSpa, apiGateway, "Sends API requests", "REST / JSON")
    Rel(apiGateway, eurekaServer, "Fetches active service registry", "HTTP")
    Rel(apiGateway, locationService, "Load-balances /api/v1/** traffic", "HTTP / REST")
    Rel(locationService, eurekaServer, "Registers & sends 30s heartbeats", "HTTP")
    Rel(locationService, redisCache, "Reads/Writes cached DTO lists", "RESP / TCP")
    Rel(locationService, primaryDb, "Executes indexed JPA queries", "JDBC / TCP")
```

### Level 3: Component Diagram (Location Microservice Internals)
Breaks down the internal layered architecture inside the **Location Microservice**.

```mermaid
C4Component
    title Level 3: Component Diagram - Location Microservice

    Container_Ext(gateway, "API Gateway", "Spring Cloud Gateway")
    ContainerDb(redis, "Redis Cache", "In-Memory Store")
    ContainerDb(db, "Relational Database", "PostgreSQL / MySQL")

    Container_Boundary(locService, "Location Microservice (Spring Boot)") {
        Component(restController, "LocationRestController", "@RestController", "Handles HTTP mapping, Jakarta Bean Validation, and wraps responses in ApiResponse<T>.")
        Component(adviceHandler, "GlobalExceptionHandler", "@RestControllerAdvice", "Catches ResourceNotFoundException & validation errors; returns RFC 7807 ProblemDetail.")
        Component(cascadeService, "LocationCascadeServiceImpl", "@Service", "Implements @Cacheable read-aside logic, @CacheEvict writes, and transactional boundaries.")
        Component(dtoMapper, "LocationMapper", "MapStruct / Builder", "Transforms JPA entities into lightweight, cycle-free DTOs.")
        Component(jpaRepos, "Country / State / City Repositories", "Spring Data JPA", "Executes parameterized JPQL queries with foreign-key indexes.")
    }

    Rel(gateway, restController, "Routes HTTP requests", "JSON")
    Rel(restController, cascadeService, "Delegates business calls")
    Rel(restController, adviceHandler, "Delegates thrown exceptions")
    Rel(cascadeService, dtoMapper, "Converts Entities <-> DTOs")
    Rel(cascadeService, redis, "Reads/Evicts cache entries", "Spring Cache")
    Rel(cascadeService, jpaRepos, "Queries database on cache miss")
    Rel(jpaRepos, db, "Executes SQL over HikariCP", "JDBC")
```

### Level 4: Code / Class Diagram (LLD)
Represents the Low-Level Design (LLD) JPA entity model, bidirectional relationships, DTO projections, and service interfaces.

```mermaid
classDiagram
    class Country {
        -Long id
        -String isoCode
        -String name
        -String phoneCode
        -List~State~ states
    }

    class State {
        -Long id
        -String stateCode
        -String name
        -Country country
        -List~City~ cities
    }

    class City {
        -Long id
        -String name
        -State state
    }

    class ApiResponse~T~ {
        -boolean success
        -String message
        -T data
        -Instant timestamp
    }

    class LocationRestController {
        -LocationCascadeService locationService
        +getAllCountries() ResponseEntity~ApiResponse~List~CountryDTO~~~
        +getStatesByCountry(Long countryId) ResponseEntity~ApiResponse~List~StateDTO~~~
        +getCitiesByState(Long stateId) ResponseEntity~ApiResponse~List~CityDTO~~~
        +createState(Long countryId, StateRequest req) ResponseEntity~ApiResponse~StateDTO~~
    }

    class LocationCascadeService {
        <<interface>>
        +getAllCountries() List~CountryDTO~
        +getStatesByCountryId(Long countryId) List~StateDTO~
        +getCitiesByStateId(Long stateId) List~CityDTO~
        +createState(Long countryId, StateRequest req) StateDTO
    }

    class LocationCascadeServiceImpl {
        -CountryRepository countryRepository
        -StateRepository stateRepository
        -CityRepository cityRepository
        -LocationMapper locationMapper
        +getAllCountries() List~CountryDTO~
        +getStatesByCountryId(Long countryId) List~StateDTO~
        +getCitiesByStateId(Long stateId) List~CityDTO~
        +createState(Long countryId, StateRequest req) StateDTO
    }

    Country "1" *-- "many" State : OneToMany (FetchType.LAZY)
    State "1" *-- "many" City : OneToMany (FetchType.LAZY)
    LocationRestController --> LocationCascadeService : injects
    LocationRestController --> ApiResponse : wraps output
    LocationCascadeServiceImpl ..|> LocationCascadeService : implements
```

---

## 3. Backend Microservice Components: The 6 Core Parameters

### Component 1: API Gateway (`Spring Cloud Gateway`)

1. **Primary Purpose & Key Responsibilities**
   - Serves as the single external entry point for all incoming Angular frontend traffic.
   - Centralizes CORS preflight (`OPTIONS`) handling, token-bucket rate limiting, JWT authentication filter verification, path predicates (`/api/v1/**`), and dynamic service discovery load balancing (`lb://LOCATION-SERVICE`).
2. **Measuring Success (KPIs)**
   - **Gateway Routing Overhead:** $< 5\text{ ms}$ at p99.
   - **Upstream Timeout / 504 Rate:** $< 0.01\%$.
   - **Rate-Limiter Accuracy:** $100\%$ throttling of abusive burst traffic above configured RPS limits.
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `Incoming HTTP` $\rightarrow$ `Netty Event Loop` $\rightarrow$ `CORS & RateLimit Filters` $\rightarrow$ `Spring Cloud LoadBalancer` $\rightarrow$ `Location Service Instance`.
   - **Response Times:** $8\text{–}20\text{ ms}$ end-to-end when downstream hits Redis cache.
   - **Failure Impact:** **Critical.** Total loss of external API ingress if all Gateway nodes fail. Mitigated via multi-AZ stateless replicas behind a cloud Load Balancer and **Resilience4j Circuit Breakers**.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Spring Cloud Gateway, Project Reactor (Non-blocking Netty), Redis `RequestRateLimiter`, Resilience4j.
   - **Advantages:** Event-loop concurrency handles high connection counts with low memory; prevents duplicate CORS headers across microservices.
   - **Limitations:** Strictly reactive—any accidental blocking thread call inside a custom filter degrades throughput across all routes.
5. **Scalability & Performance Targets**
   - **Auto-Scaling:** Horizontally scales from $2$ to $16$ stateless pods when CPU exceeds $65\%$.
   - **Throughput Target:** $5,000+\text{ requests/sec}$ per Gateway node.
6. **Security, Reliability & Compliance**
   - **Security:** Enforces strict `Access-Control-Allow-Origin` whitelisting, strips internal routing headers, and injects `X-Frame-Options: DENY` and `Strict-Transport-Security`.
   - **Reliability:** Circuit breaker opens automatically when downstream error rate exceeds $50\%$ over a 10-second sliding window.

---

### Component 2: Service Discovery (`Netflix Eureka Server`)

1. **Primary Purpose & Key Responsibilities**
   - Provides dynamic service registration and discovery so the API Gateway resolves healthy `LOCATION-SERVICE` instances without hardcoded IP addresses.
2. **Measuring Success (KPIs)**
   - **Instance Registration Time:** $< 3\text{ seconds}$ after Spring Boot context initialization.
   - **Heartbeat Success Rate:** $> 99.9\%$ across 30-second intervals.
   - **Dead Instance Eviction Latency:** $< 60\text{ seconds}$.
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** Microservices send `POST /eureka/apps/LOCATION-SERVICE` on boot and `PUT` heartbeats every $30\text{s}$; Gateway polls registry deltas every $30\text{s}$.
   - **Response Times:** $< 2\text{ ms}$ (in-memory registry lookup).
   - **Failure Impact:** **Low-to-Moderate.** Existing clients retain a local cached copy of the registry and continue routing traffic uninterrupted during temporary Eureka outages.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Spring Cloud Netflix Eureka Server & Client.
   - **Advantages:** Built-in **Self-Preservation Mode** prevents catastrophic mass eviction during transient network partitions.
   - **Limitations:** Eventual consistency introduces a brief ($30\text{–}60\text{s}$) propagation delay when spinning up or tearing down pods.
5. **Scalability & Performance Targets**
   - **Cluster Topology:** Peer-aware 2-node or 3-node Eureka cluster across availability zones for high availability.
6. **Security, Reliability & Compliance**
   - **Security:** Secured with HTTP Basic Authentication over TLS and isolated within private VPC subnets (never exposed to public internet).

---

### Component 3: Location Domain Microservice (`Spring Boot`)

1. **Primary Purpose & Key Responsibilities**
   - Implements the core domain model (`Country` $\rightarrow$ `State` $\rightarrow$ `City`), enforces hierarchical referential integrity, projects entities into cycle-free DTOs, and serves high-speed cascading queries.
2. **Measuring Success (KPIs)**
   - **p95 Read Latency:** $< 15\text{ ms}$ (cache hit) / $< 50\text{ ms}$ (cache miss).
   - **Cache Hit Ratio:** $> 95\%$ for `/countries` and `/countries/{id}/states`.
   - **Service Uptime:** $99.95\%$.
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `Controller` $\rightarrow$ `Service (@Cacheable)` $\rightarrow$ `[Redis Hit: return DTO]` / `[Redis Miss: JPA Repository -> DB -> MapStruct -> Populate Redis -> return DTO]`.
   - **Response Times:** $5\text{–}15\text{ ms}$ (cached), $20\text{–}50\text{ ms}$ (uncached).
   - **Failure Impact:** **High.** Blocks cascading dropdown population on the frontend. Mitigated by running multiple active instances behind Eureka + API Gateway load balancing.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Java 17/21, Spring Boot 3.x, Spring Data JPA / Hibernate, MapStruct, Lombok, Jakarta Bean Validation, Spring Cache.
   - **Advantages:** `FetchType.LAZY` combined with direct DTO projection completely eliminates Hibernate `LazyInitializationException` and $N+1$ query bottlenecks.
   - **Limitations:** Administrative mutations (`POST`/`PUT`/`DELETE`) require deterministic `@CacheEvict` key management to prevent stale reads.
5. **Scalability & Performance Targets**
   - **Connection Pool Tuning:** HikariCP configured with `maximum-pool-size=20`, `minimum-idle=5`, and `connection-timeout=3000ms`.
   - **Throughput Target:** $2,500\text{ RPS}$ per microservice instance.
6. **Security, Reliability & Compliance**
   - **Security:** Parameterized JPQL queries prevent SQL injection; `@Valid` + `@Positive` annotations reject malformed IDs; `@PreAuthorize("hasRole('ADMIN')")` protects write endpoints.
   - **Reliability:** Configured with `server.shutdown=graceful` and Spring Boot Actuator `/actuator/health/readiness` probes.
   - **Compliance:** Standardizes location records to **ISO 3166-1** (countries) and **ISO 3166-2** (states/provinces).

---

### Component 4: Distributed Cache & RDBMS Layer (`Redis + PostgreSQL/MySQL`)

1. **Primary Purpose & Key Responsibilities**
   - **Redis:** Serves serialized country and state collections from RAM for sub-millisecond read latency.
   - **RDBMS:** Persists normalized `country`, `state`, and `city` tables with strict foreign-key constraints (`ON DELETE RESTRICT`).
2. **Measuring Success (KPIs)**
   - **Redis GET Latency:** $< 1\text{ ms}$.
   - **RDBMS Indexed Query Time:** $< 10\text{ ms}$.
   - **Database CPU / Connection Saturation:** $< 70\%$ under peak traffic.
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** Read-aside pattern on `GET` endpoints; write-through + cache-eviction on `POST/PUT/DELETE`.
   - **Failure Impact:** If Redis becomes unreachable, a custom `CacheErrorHandler` logs a warning and falls back transparently to the RDBMS without failing the user request.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Redis 7.x (`GenericJackson2JsonRedisSerializer`), PostgreSQL 15+ / MySQL 8, Flyway database migrations.
   - **Advantages:** Geographical reference data is read-heavy ($99.9\%$ reads vs. $0.1\%$ writes), making Redis caching extraordinarily effective.
   - **Limitations:** Requires explicit TTL policies (e.g., `24h`) to ensure eventual memory reclamation.
5. **Scalability & Performance Targets**
   - **Indexing Strategy:** Dedicated B-Tree indexes on `state(country_id)` and `city(state_id)` plus unique index on `country(iso_code)` guarantee $O(\log N)$ lookups.
6. **Security, Reliability & Compliance**
   - **Security:** TLS-encrypted connections, Redis `AUTH` password enforcement, and least-privilege DB credentials injected via environment secrets.
   - **Reliability:** Automated daily database backups with Point-in-Time Recovery (PITR) and Redis Append-Only File (AOF) persistence.

---

## 4. End-to-End Backend Execution Workflow & API Reference

### Microservice Startup & Registration Sequence

1. **Infrastructure Boot:** PostgreSQL/MySQL and Redis start and pass health checks. Flyway executes versioned SQL schema and seed migrations (`V1__init_schema.sql`, `V2__seed_countries_states.sql`).
2. **Service Registry Boot:** Eureka Server initializes on port `8761`.
3. **Location Microservice Boot:** Initializes HikariCP connection pool, binds `RedisCacheManager`, and registers with Eureka as `LOCATION-SERVICE`.
4. **API Gateway Boot:** Connects to Eureka, fetches the routing table, and exposes port `8080` to the Angular frontend.

### Request Processing, Cache-Aside & Fallback Flow

```text
[1] Angular sends: GET /api/v1/countries/101/states
       │
       ▼
[2] API Gateway validates CORS & Rate Limit -> Load-balances to LOCATION-SERVICE
       │
       ▼
[3] LocationRestController validates @Positive countryId = 101
       │
       ▼
[4] LocationCascadeServiceImpl checks @Cacheable(value = "statesByCountry", key = "#countryId")
       │
       ├──► [CACHE HIT]  Redis returns serialized List<StateDTO> in ~1ms
       │
       └──► [CACHE MISS] StateRepository executes:
                         SELECT s FROM State s WHERE s.country.id = :countryId ORDER BY s.name ASC
                         -> MapStruct maps entities to List<StateDTO>
                         -> Redis stores result with 24h TTL
       │
       ▼
[5] Controller wraps DTOs in standardized ApiResponse<List<StateDTO>> (HTTP 200 OK)
```

### Complete REST API Endpoint Specification

| HTTP Method | Endpoint Path | Cache Strategy | Description & Use Case | Success / Error Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| **`GET`** | `/api/v1/countries` | `@Cacheable("countries")` | Fetches all countries sorted alphabetically for initial UI load | `200 OK` |
| **`GET`** | `/api/v1/countries/{countryId}/states` | `@Cacheable("statesByCountry")` | Fetches all states belonging to a selected country | `200 OK`, `404 Not Found` |
| **`GET`** | `/api/v1/states/{stateId}/cities` | `@Cacheable("citiesByState")` | Fetches all cities belonging to a selected state | `200 OK`, `404 Not Found` |
| **`POST`** | `/api/v1/countries` | `@CacheEvict("countries", allEntries=true)` | Admin endpoint to add a new country | `201 Created`, `400 Bad Request`, `409 Conflict` |
| **`POST`** | `/api/v1/countries/{countryId}/states` | `@CacheEvict("statesByCountry", key="#countryId")` | Admin endpoint to add a state under a country | `201 Created`, `404 Not Found` |
| **`POST`** | `/api/v1/states/{stateId}/cities` | `@CacheEvict("citiesByState", key="#stateId")` | Admin endpoint to add a city under a state | `201 Created`, `404 Not Found` |

---

## 5. Java & Microservices Design Patterns Implemented

### Java & Spring Boot Patterns
1. **DTO (Data Transfer Object) & Mapper Pattern:** Decouples internal JPA persistence entities (`Country`, `State`, `City`) from external JSON contracts (`CountryDTO`, `StateDTO`, `CityDTO`), preventing infinite JSON recursion and over-fetching.
2. **Repository Pattern (`Spring Data JPA`):** Abstracts SQL persistence behind clean domain interfaces (`CountryRepository`, `StateRepository`, `CityRepository`).
3. **Proxy / AOP Pattern (`@Cacheable`, `@Transactional`, `@PreAuthorize`):** Spring dynamically weaves caching, transaction boundaries, and security checks without polluting core Java business methods.
4. **Global Exception Handling Pattern (`@RestControllerAdvice`):** Centralizes exception-to-HTTP mapping into standardized RFC 7807 `ProblemDetail` responses.
5. **Builder Pattern:** Used for constructing immutable `ApiResponse<T>` envelopes and DTOs cleanly.

### Microservices & Distributed System Patterns
1. **API Gateway Pattern (`Spring Cloud Gateway`):** Single ingress point consolidating routing, CORS, security, and rate limiting.
2. **Service Registry & Discovery Pattern (`Netflix Eureka`):** Dynamic registration and heartbeat-based health tracking for elastic scaling.
3. **Cache-Aside (Lazy Loading) Pattern (`Spring Cache + Redis`):** Loads data into Redis on demand upon cache miss and evicts selectively upon write operations.
4. **Circuit Breaker & Graceful Degradation Pattern (`Resilience4j`):** Isolates downstream faults and falls back cleanly when Redis or downstream instances experience transient spikes.
5. **Database-per-Service Pattern:** Encapsulates location tables exclusively within the Location Microservice's schema boundary.