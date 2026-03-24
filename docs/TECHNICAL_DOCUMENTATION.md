# Inventory Module — Technical Documentation

Complete reference for developers, stakeholders, and onboarding. *Aligned with the current codebase.*

---

## 1. Project Overview

### Name & artifact

- **Name:** `inventory-module`
- **Maven:** `com.dealer:inventory-module:1.0.0-SNAPSHOT`

### Description

REST API for **multi-tenant dealer and vehicle inventory**: each tenant’s data is isolated via `tenant_id` and the **`X-Tenant-Id`** header on tenant routes. Supports dealer CRUD, vehicle CRUD with dynamic filters, subscription-based vehicle queries (join to dealer), and a **global** admin aggregate of dealer counts by subscription tier.

### Target users / industry

- Internal developers and API consumers (dealership platforms, B2B inventory, back-office).
- Industry context: automotive / dealer inventory (generic domain model).

### Key features

- Multi-tenancy (`tenant_id` + `X-Tenant-Id` enforcement)
- RBAC: `USER` vs `GLOBAL_ADMIN`
- Layered design (controller → service → domain → repository)
- DTOs + mappers (entities not exposed in REST responses)
- JPA Specifications for vehicle listing
- SpringDoc OpenAPI, `@RestControllerAdvice` error JSON
- MockMvc acceptance tests

### Tech stack

| Layer | Technology |
|--------|------------|
| Backend | Java 17, Spring Boot 3.2.5 |
| API | Spring Web, SpringDoc OpenAPI 2.5 |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security, HTTP Basic, BCrypt |
| Validation | Jakarta Bean Validation |
| DB (local) | H2 in-memory |
| Build | Maven |
| Frontend | **None** (API-only) |

---

## 2. System Architecture

### Style

**Modular monolith:** one deployable Spring Boot application, **logical** modules by package (`controller`, `service`, `domain`, etc.). Not microservices.

### Components

| Component | Role |
|-----------|------|
| REST controllers | HTTP mapping, DTOs, status codes |
| Services | Use cases, tenant checks, `@Transactional` |
| Domain | JPA entities and enums |
| Repositories | Persistence; `VehicleSpecifications` for dynamic queries |
| Security | Filter chain + `TenantFilter` (MVC interceptor) + `TenantContext` |
| Database | H2 (dev); production should use PostgreSQL or similar |

### Data flow (Mermaid)

```mermaid
flowchart LR
  Client[HTTP Client]
  SEC[Security Filters]
  TEN[Tenant Interceptor]
  CTL[Controllers]
  SVC[Services]
  REPO[Repositories]
  DB[(Database)]

  Client --> SEC
  SEC --> TEN
  TEN --> CTL
  CTL --> SVC
  SVC --> REPO
  REPO --> DB
```

### Request flow (tenant APIs)

1. HTTP Basic → user roles loaded.
2. `TenantFilter` → requires `X-Tenant-Id` for `/dealers` and `/vehicles`, sets `TenantContext`.
3. Controller → service → repository with tenant-scoped logic.

---

## 3. Implementation Plan (Retrospective)

### Modules and responsibilities

| Package | Responsibility |
|---------|----------------|
| `domain` | `Dealer`, `Vehicle`, enums |
| `repository` | `DealerRepository`, `VehicleRepository`, `VehicleSpecifications`, `VehicleListCriteria` |
| `service` | `DealerService`, `VehicleService`, `AdminDealerService` |
| `dto` / `mapper` | API contracts and mapping |
| `security` | `SecurityConfig`, `Roles`, `TenantContext`, `TenantFilter` |
| `exception` | `GlobalExceptionHandler` and domain exceptions |
| `config` | `WebMvcConfig`, `OpenApiConfig` |

### Phases (as built)

1. Spring Boot + JPA + H2  
2. Entities and repositories  
3. Tenant interceptor + context + services  
4. Security (Basic + roles) + admin aggregate  
5. Vehicle Specifications + criteria + subscription join  
6. OpenAPI + acceptance tests  

### Scaling notes

- Scale **vertically** or run **multiple instances** behind a load balancer with a **shared database**; ensure tenant id remains consistent.
- Replace H2 with a **managed RDBMS** for production.

---

## 4. Database Design (ERD)

### Relationship

- **Dealer** (1) — (N) **Vehicle** via `vehicles.dealer_id` → `dealers.id`.

### Tables

**`dealers`**

| Column | Type | Notes |
|--------|------|--------|
| id | UUID | PK |
| tenant_id | VARCHAR(64) | NOT NULL, indexed |
| name | VARCHAR | NOT NULL |
| email | VARCHAR | NOT NULL |
| subscription_type | VARCHAR(32) | NOT NULL (BASIC, PREMIUM) |

**`vehicles`**

| Column | Type | Notes |
|--------|------|--------|
| id | UUID | PK |
| tenant_id | VARCHAR(64) | NOT NULL, indexed |
| dealer_id | UUID | NOT NULL, FK → dealers |
| model | VARCHAR | NOT NULL |
| price | DECIMAL(19,2) | NOT NULL |
| status | VARCHAR(32) | NOT NULL (AVAILABLE, SOLD) |

### ERD (Mermaid)

```mermaid
erDiagram
    DEALERS ||--o{ VEHICLES : owns
    DEALERS {
        uuid id PK
        string tenant_id
        string name
        string email
        string subscription_type
    }
    VEHICLES {
        uuid id PK
        string tenant_id
        uuid dealer_id FK
        string model
        decimal price
        string status
    }
```

---

## 5. API Specifications

**Base URL:** `http://localhost:8080` (configurable via `server.port` / `SERVER_PORT`).

**Authentication:** HTTP Basic (not JWT in this codebase).

**Tenant header:** `X-Tenant-Id` — **required** on `/dealers` and `/vehicles` (missing → **400**). Omit for `/admin/**`.

### Dealers

| Method | Path | Body | Success |
|--------|------|------|---------|
| POST | `/dealers` | `DealerRequestDTO` | 201 + `DealerResponseDTO` |
| GET | `/dealers/{id}` | — | 200 + `DealerResponseDTO` |
| GET | `/dealers` | Query: `page`, `size`, `sort` | 200 + page of `DealerResponseDTO` |
| PATCH | `/dealers/{id}` | `DealerPatchRequestDTO` | 200 + `DealerResponseDTO` |
| DELETE | `/dealers/{id}` | — | 204 |

**Create body example:**

```json
{
  "name": "Acme Motors",
  "email": "sales@acme.com",
  "subscriptionType": "BASIC"
}
```

### Vehicles

| Method | Path | Body | Success |
|--------|------|------|---------|
| POST | `/vehicles` | `VehicleRequestDTO` | 201 + `VehicleResponseDTO` |
| GET | `/vehicles/{id}` | — | 200 + `VehicleResponseDTO` |
| GET | `/vehicles` | See query params below | 200 + page of `VehicleResponseDTO` |
| PATCH | `/vehicles/{id}` | `VehiclePatchRequestDTO` | 200 + `VehicleResponseDTO` |
| DELETE | `/vehicles/{id}` | — | 204 |

**List query params:** `model`, `status`, `priceMin`, `priceMax`, `subscription` (BASIC/PREMIUM), `page`, `size`, `sort`.  
If `priceMin` > `priceMax` when both set → **400**.

**Create body example:**

```json
{
  "dealerId": "550e8400-e29b-41d4-a716-446655440000",
  "model": "Sedan X",
  "price": 24999.99,
  "status": "AVAILABLE"
}
```

### Admin (GLOBAL_ADMIN only)

| Method | Path | Response |
|--------|------|----------|
| GET | `/admin/dealers/countBySubscription` | `{"BASIC": n, "PREMIUM": n}` |

**Scope:** **Global** across all tenants (documented in code and OpenAPI).

### Common status codes

| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 204 | No content (delete) |
| 400 | Bad request (tenant, validation, illegal argument) |
| 401 | Unauthorized (no/wrong Basic auth) |
| 403 | Forbidden (role or cross-tenant) |
| 404 | Resource not found |

### Error JSON

```json
{ "error": "Missing X-Tenant-Id header" }
```

Validation:

```json
{
  "error": "Validation failed",
  "fields": { "email": "must be a well-formed email address" }
}
```

---

## 6. Postman Collection

Import **`postman/Inventory-Module.postman_collection.json`** from this repository. Set variables: `baseUrl`, `tenantId`, and optionally `dealerId` / `vehicleId` after creating resources.

---

## 7. How to Use the Project

### Install & run

```bash
mvn spring-boot:run
```

(Run from the project root directory that contains `pom.xml`.)

### Maven commands

```bash
mvn clean compile
mvn test
mvn package
```

### Production (guidance)

- Use externalized config and a real database (e.g. PostgreSQL).
- Set `spring.jpa.hibernate.ddl-auto` to `validate` and use migrations (Flyway/Liquibase).
- Disable H2 console and restrict Swagger; replace in-memory users with IdP integration.

---

## 8. Project Structure

```
inventory-module/
├── README.md
├── docs/
│   └── TECHNICAL_DOCUMENTATION.md
├── postman/
│   └── Inventory-Module.postman_collection.json
├── pom.xml
├── .gitignore
└── src/
    ├── main/java/com/dealer/inventory/
    │   ├── InventoryApplication.java
    │   ├── config/
    │   ├── controller/
    │   ├── service/
    │   ├── domain/
    │   ├── repository/
    │   ├── dto/
    │   ├── mapper/
    │   ├── validation/
    │   ├── security/
    │   └── exception/
    ├── main/resources/application.yml
    └── test/java/com/dealer/inventory/
```

---

## 9. Security Considerations

| Topic | Implementation |
|--------|------------------|
| Authentication | HTTP Basic; BCrypt for dev passwords |
| Authorization | `SecurityFilterChain` + `@PreAuthorize`; roles `USER`, `GLOBAL_ADMIN` |
| Multi-tenancy | `X-Tenant-Id` + `TenantContext` + service/repository scoping |
| CSRF | Disabled for stateless REST |
| Session | Stateless |

**Production:** prefer OAuth2/JWT, HTTPS, secrets management, disable dev-only endpoints.

---

## 10. Deployment & Infrastructure

- **Hosting:** Any JVM-capable environment (VM, Kubernetes, PaaS). *No Dockerfile in repo by default.*
- **CI/CD:** Not included; add pipelines to run `mvn test` and publish artifacts or containers.
- **Configuration:** `application.yml` + environment variables / profiles.

---

## 11. Testing

| Aspect | Detail |
|--------|--------|
| Framework | JUnit 5, Spring Boot Test, MockMvc, `spring-security-test` |
| Main suite | `InventoryAcceptanceTest` — tenant 400, cross-tenant 403, admin access, filters, subscription query |

```bash
mvn test
```

---

## 12. Future Improvements

- OAuth2 / JWT; tenant claims in token instead of raw header only  
- PostgreSQL + schema migrations  
- Extended `GlobalExceptionHandler` for `HttpMessageNotReadableException`, path variable mismatches  
- Micrometer metrics, structured logging, distributed tracing  
- API rate limiting and versioning (`/api/v1`)  
- CI/CD pipeline and container image build  

---

*Last updated to match the `inventory-module` codebase.*
