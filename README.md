# Inventory Module

Multi-tenant **dealer and vehicle inventory** REST API built with **Spring Boot 3** and **Java 17**. Data is isolated per tenant using `tenant_id` on records and the **`X-Tenant-Id`** HTTP header on tenant-scoped routes.

## Features

- Multi-tenancy with mandatory `X-Tenant-Id` for `/dealers` and `/vehicles`
- Role-based access: **`USER`** (tenant APIs) and **`GLOBAL_ADMIN`** (tenant + admin APIs)
- Clean layering: controller → service → domain → repository, DTOs and mappers
- JPA **Specifications** for filtered vehicle queries (including join to dealer for `subscription`)
- OpenAPI 3 / Swagger UI, global JSON exception handling, acceptance tests

## Tech Stack

| Layer | Technology |
|--------|------------|
| Runtime | Java 17, Spring Boot 3.2.5 |
| API | Spring Web, SpringDoc OpenAPI |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security (HTTP Basic), BCrypt |
| Database (dev) | H2 in-memory |
| Build | Maven |

## Quick Start

### Prerequisites

- JDK 17
- Maven 3.8+

### Run

From the repository root (this folder):

```bash
mvn spring-boot:run
```

- **API base:** `http://localhost:8080`
- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Dev credentials (HTTP Basic)

| Username | Password | Roles |
|----------|----------|--------|
| `user` | `password` | USER |
| `admin` | `password` | GLOBAL_ADMIN, USER |

For `/dealers` and `/vehicles`, add header: **`X-Tenant-Id: your-tenant-id`**.

### Tests

```bash
mvn test
```

## Documentation

| Document | Description |
|----------|-------------|
| [docs/TECHNICAL_DOCUMENTATION.md](docs/TECHNICAL_DOCUMENTATION.md) | Full architecture, ERD, API tables, security, testing, roadmap |
| [postman/Inventory-Module.postman_collection.json](postman/Inventory-Module.postman_collection.json) | Postman Collection v2.1 (import into Postman) |

## Project Layout

```
src/main/java/com/dealer/inventory/
├── InventoryApplication.java
├── config/          # WebMvc, OpenAPI
├── controller/      # REST endpoints
├── service/
├── domain/          # JPA entities + enums
├── repository/      # Spring Data + Specifications
├── dto/             # Request/response DTOs
├── mapper/
├── validation/
├── security/        # SecurityConfig, tenant enforcement
└── exception/       # GlobalExceptionHandler
```

## License

Proprietary / use as needed for your organization.
