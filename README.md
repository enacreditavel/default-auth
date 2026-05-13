# default-auth

> **Default authentication module** — a reusable, ready-to-clone Auth foundation for Java/Spring Boot APIs built with **Domain-Driven Design**, Modular Monolith architecture, and RBAC security.

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
  - [Modular Monolith](#modular-monolith)
  - [Domain-Driven Design](#domain-driven-design)
  - [Layer Breakdown](#layer-breakdown)
- [Security Model](#security-model)
  - [RBAC — Role-Based Access Control](#rbac--role-based-access-control)
  - [JWT Authentication Flow](#jwt-authentication-flow)
- [Domain Model](#domain-model)
- [API Reference](#api-reference)
  - [Authentication](#authentication)
  - [Users](#users)
  - [Profiles](#profiles)
  - [Permissions](#permissions)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Getting Started](#getting-started)

---

## Overview

`default-auth` is a **template/model project** that provides a complete, production-ready authentication and authorization foundation for REST APIs. It is designed to be forked or cloned as the starting point of any new API built under the [Enalab](https://github.com/enalab) standards.

Key features:

- ✅ **Domain-Driven Design (DDD)** — rich domain model with Aggregates, Entities, Value Objects, and Repository ports
- ✅ **JWT-based stateless authentication** — no sessions, no state on the server
- ✅ **RBAC with fine-grained permissions** — `Permission → Profile → User` hierarchy
- ✅ **Modular Monolith** — clean separation between domain, application, and infrastructure within a single deployable unit
- ✅ **H2 in-memory database** — zero-config database for development and testing; swap for PostgreSQL/MySQL in production
- ✅ **Lombok** — reduces boilerplate with `@Builder`, `@Getter`, `@RequiredArgsConstructor`, etc.
- ✅ **BCrypt password encoding**

---

## Tech Stack

| Technology             | Version  | Role                                   |
|------------------------|----------|----------------------------------------|
| Java                   | 21       | Language                               |
| Spring Boot            | 4.0.3    | Application framework                  |
| Spring Security        | (Boot-managed) | Security & filter chain          |
| Spring Data JPA        | (Boot-managed) | Persistence abstraction          |
| H2 Database            | (Boot-managed) | In-memory database (dev/test)    |
| JJWT (jjwt-api/impl/jackson) | 0.12.6 | JWT generation & validation      |
| Lombok                 | (Boot-managed) | Code generation                  |
| Maven                  | Wrapper  | Build tool                             |

---

## Architecture

### Modular Monolith

The project follows the **Modular Monolith** pattern: the entire application is deployed as a single artifact, but the internal code is strictly organized into isolated modules with well-defined boundaries — exactly like a microservice, but without the network overhead.

```
default-auth (single deployable JAR)
└── auth  ← the auth module
    ├── domain          ← business rules & entities (no framework dependency)
    ├── application     ← use cases (orchestration layer)
    └── infrastructure  ← adapters: REST, JPA, security, exceptions
```

This structure allows the `auth` module to be extracted into a standalone microservice in the future with minimal effort.

### Domain-Driven Design

This project applies **DDD** tactical patterns to model the authentication domain. The design keeps business rules inside the domain layer and prevents any leakage of infrastructure concerns (JPA, Spring, HTTP) into the core model.

#### Bounded Context

The entire project represents a single **Bounded Context**: `auth`. All concepts — `User`, `Profile`, `Permission` — are defined and owned exclusively within this context. When integrating with other modules or services, data must cross context boundaries through well-defined output DTOs, never by sharing domain objects.

#### Aggregates & Aggregate Roots

The domain is organized around two **Aggregates**:

| Aggregate Root | Contains              | Invariant enforced                                           |
|----------------|-----------------------|--------------------------------------------------------------|
| `User`         | `Set<Profile>`        | Profiles are added/removed only through `User` methods       |
| `Profile`      | `Set<Permission>`     | Permissions are added/removed only through `Profile` methods |

`Permission` is a standalone entity referenced by `Profile` but not nested as a child aggregate — it has its own lifecycle managed via `PermissionRepository`.

#### Entities

Objects with a **distinct identity** that persists over time:

- **`User`** — identified by `UserId` (UUID). Holds credentials and a set of profiles.
- **`Profile`** — identified by `ProfileId` (UUID). Groups permissions under a named role.
- **`Permission`** — identified by `PermissionId` (UUID). A fine-grained authority token.

#### Value Objects

Immutable objects with **no identity of their own** — equality is based on their value:

- **`UserId`**, **`ProfileId`**, **`PermissionId`** — UUID-backed wrappers that enforce type safety and prevent accidental ID mismatches across aggregates (e.g., passing a `ProfileId` where a `UserId` is expected will fail at compile time).
- **`Permission`** itself is modelled as a Java `record`, which is inherently immutable and equality-by-value, fitting the Value Object concept.

#### Repository Pattern (Ports & Adapters)

Repository **interfaces** are declared in the `domain` layer — they are domain ports that express *what* persistence operations the domain needs, with no knowledge of *how* they are implemented:

```
domain/UserRepository.java          ← interface (port)
infrastructure/repository/UserRepositoryImpl.java  ← JPA adapter (implementation)
```

This keeps the domain layer completely free of Spring Data or any ORM dependency, following the **Dependency Inversion Principle**.

### Layer Breakdown

#### `domain` — The Heart of DDD
The core of the application. Contains pure Java business objects with **zero framework dependencies**. This is where all business rules live:

- **Aggregate Roots**: `User` (owns `Profile`s), `Profile` (owns `Permission`s)
- **Entities**: `User`, `Profile`, `Permission`
- **Value Objects**: `UserId`, `ProfileId`, `PermissionId`
- **Repository Ports**: `UserRepository`, `ProfileRepository`, `PermissionRepository` — domain-owned interfaces implemented by infrastructure adapters

#### `application` — Use Case Orchestration
Orchestrates business logic through **Use Cases** (also known as Application Services in DDD). Each use case is a single-responsibility class (e.g., `CreateUserUseCase`, `AddPermissionToProfileUseCase`). Contains:

- **Input objects** — data coming *into* the use case (command/query objects)
- **Output objects** — data going *out* of the use case (decoupled from HTTP DTOs)

Sub-packages per aggregate:
- `application/user/` — user management use cases
- `application/profile/` — profile management use cases
- `application/permission/` — permission management use cases

#### `infrastructure` — Adapters
Adapters that connect the domain/application to the outside world. **Nothing in `domain` or `application` depends on anything in this layer**:

| Sub-package         | Responsibility                                                              |
|---------------------|-----------------------------------------------------------------------------|
| `api/`              | REST controllers and HTTP request/response DTOs                             |
| `persistence/`      | JPA entity classes (mapped from domain objects — separate from domain model)|
| `repository/`       | JPA implementations of the domain repository interfaces (ports)             |
| `security/`         | Spring Security config, custom filters, `UserDetails` adapter, JWT utility  |
| `exception/`        | Custom exceptions and a global exception handler                            |

---

## Security Model

### RBAC — Role-Based Access Control

The security model follows a three-level hierarchy:

```
Permission  →  Profile  →  User
  (e.g., "USER_WRITE")   (e.g., "ADMIN")
```

- A **`Permission`** is a fine-grained authority string (e.g., `USER_READ`, `PROFILE_WRITE`, `PERMISSION_WRITE`).
- A **`Profile`** is a named role (e.g., `ADMIN`, `VIEWER`) that groups one or more permissions.
- A **`User`** can hold multiple profiles; their effective authorities are the union of all permissions across all their profiles.

**Endpoint protection** uses Spring Security's `@PreAuthorize` with SpEL expressions:

```java
@PreAuthorize("hasRole('USER_WRITE') or hasRole('HOMELANDER')")
```

> `HOMELANDER` is the **superuser** role — a special profile that bypasses all permission checks and has unrestricted access to every endpoint.

### JWT Authentication Flow

```
Client                           Server
  |                                |
  |-- POST /api/auth/login ------->|
  |   { username, password }       |
  |                                |-- Validates credentials (BCrypt)
  |                                |-- Generates JWT (HS256, 10h expiry)
  |                                |   Claims: sub (username), userID, roles
  |<-- 200 OK + Bearer <token> ----|
  |                                |
  |-- GET /api/v1/users ---------->|
  |   Authorization: Bearer <tok>  |
  |                                |-- JwtRequestFilter extracts & validates token
  |                                |-- Loads UserDetails, sets SecurityContext
  |<-- 200 OK + [...] -------------|
```

**Key components:**

| Class | Role |
|---|---|
| `CustomUsernamePasswordAuthenticationFilter` | Intercepts `POST /api/auth/login`, authenticates credentials, returns JWT |
| `JwtRequestFilter` | Intercepts every request, validates the Bearer token, populates the `SecurityContext` |
| `JwtUtil` | Generates and parses JWT tokens using HMAC-SHA256 |
| `CustomUserDetailsService` | Loads a `UserDetails` from the database by username |
| `CustomUserDetails` | Adapter between the domain `User` and Spring Security's `UserDetails` |
| `SecurityConfig` | Defines the filter chain: stateless sessions, CSRF disabled, public routes, filter order |

---

## Domain Model

The diagram below shows the **DDD Aggregate boundaries** and how the three domain objects relate to one another. Dashed borders indicate Aggregate Root status.

```
╔═════════════════════════╗         ╔═════════════════════════╗
║    «Aggregate Root»     ║         ║    «Aggregate Root»     ║
║          User           ║         ║         Profile         ║
║─────────────────────────║         ║─────────────────────────║
║ userId: UserId  «VO»    ║         ║ profileId: ProfileId«VO»║
║ username: String        ║         ║ name: String            ║
║ email: String           ║╌╌╌╌╌╌╌╌╌║ permissions: Set<Perm.> ║
║ password: String (hash) ║ assigns ║                         ║
║ name: String            ║ profile ║                         ║
║ createdAt: Instant      ║         ╚════════════╤════════════╝
║ profiles: Set<Profile>  ║                      │ references
╚═════════════════════════╝         ╔════════════▼════════════╗
                                    ║  «Entity / Value Object»║
                                    ║       Permission        ║
                                    ║─────────────────────────║
                                    ║ permissionId: PermId«VO»║
                                    ║ name: String            ║
                                    ╚═════════════════════════╝
```

### DDD Building Blocks in Use

| Concept | Class(es) | Notes |
|---|---|---|
| **Aggregate Root** | `User`, `Profile` | Only entry points for mutations within their aggregate |
| **Entity** | `User`, `Profile`, `Permission` | Each has a unique, stable identity (`*Id` value object) |
| **Value Object** | `UserId`, `ProfileId`, `PermissionId`, `Permission` | Immutable; equality by value, not reference |
| **Repository (Port)** | `UserRepository`, `ProfileRepository`, `PermissionRepository` | Interfaces in `domain`; implementations in `infrastructure` |
| **Use Case / Application Service** | `CreateUserUseCase`, `AddPermissionToProfileUseCase`, etc. | One class, one business operation |

All IDs are **UUID-backed value objects** (`UserId`, `ProfileId`, `PermissionId`) to enforce type safety and prevent accidental ID mismatches across aggregates.

---

## API Reference

All protected endpoints require the header:
```
Authorization: Bearer <jwt_token>
```

### Authentication

| Method | Endpoint          | Auth Required | Description                              |
|--------|-------------------|---------------|------------------------------------------|
| POST   | `/api/auth/login` | ❌ Public      | Authenticates a user and returns a JWT  |

**Request body:**
```json
{
  "username": "john.doe",
  "password": "s3cr3t"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```
The token is also returned in the `Authorization` response header.

---

### Users

Base path: `/api/v1/users`

| Method | Endpoint                        | Required Permission        | Description                    |
|--------|---------------------------------|----------------------------|--------------------------------|
| POST   | `/api/v1/users`                 | `USER_WRITE` / `HOMELANDER`| Create a new user              |
| GET    | `/api/v1/users`                 | `USER_WRITE` / `HOMELANDER`| List all users                 |
| PATCH  | `/api/v1/users/{id}/add-profile`| `USER_WRITE` / `HOMELANDER`| Assign a profile to a user     |
| PATCH  | `/api/v1/users/{id}/remove-profile` | `USER_WRITE` / `HOMELANDER` | Remove a profile from a user |

---

### Profiles

Base path: `/api/v1/profiles`

| Method | Endpoint                              | Required Permission          | Description                        |
|--------|---------------------------------------|------------------------------|------------------------------------|
| POST   | `/api/v1/profiles`                    | `PROFILE_WRITE` / `HOMELANDER` | Create a new profile             |
| GET    | `/api/v1/profiles`                    | `PROFILE_READ` / `HOMELANDER`  | List all profiles                |
| PATCH  | `/api/v1/profiles/{id}/add-permission`| `PROFILE_WRITE` / `HOMELANDER` | Assign a permission to a profile |
| PATCH  | `/api/v1/profiles/{id}/remove-permission` | `PROFILE_WRITE` / `HOMELANDER` | Remove a permission from a profile |
| DELETE | `/api/v1/profiles/{id}`               | `PROFILE_WRITE` / `HOMELANDER` | Delete a profile                 |

---

### Permissions

Base path: `/api/v1/permissions`

| Method | Endpoint                    | Required Permission              | Description                 |
|--------|-----------------------------|----------------------------------|-----------------------------|
| POST   | `/api/v1/permissions`       | `PERMISSION_WRITE` / `HOMELANDER`| Create a new permission     |
| GET    | `/api/v1/permissions`       | `PERMISSION_READ` / `HOMELANDER` | List all permissions        |
| DELETE | `/api/v1/permissions/{id}`  | `PERMISSION_WRITE` / `HOMELANDER`| Delete a permission by ID   |

---

## Project Structure

```
default-auth/
├── src/
│   ├── main/
│   │   ├── java/com/enalab/default_auth/
│   │   │   ├── DefaultAuthApplication.java           # Spring Boot entry point
│   │   │   └── auth/                                 # Auth module
│   │   │       ├── domain/                           # [DOMAIN LAYER]
│   │   │       │   ├── Permission.java               # Permission record (value object)
│   │   │       │   ├── PermissionId.java
│   │   │       │   ├── PermissionRepository.java     # Domain port (interface)
│   │   │       │   ├── Profile.java
│   │   │       │   ├── ProfileId.java
│   │   │       │   ├── ProfileRepository.java
│   │   │       │   ├── User.java
│   │   │       │   ├── UserId.java
│   │   │       │   └── UserRepository.java
│   │   │       ├── application/                      # [APPLICATION LAYER]
│   │   │       │   ├── permission/
│   │   │       │   │   ├── CreatePermissionUseCase.java
│   │   │       │   │   ├── DeletePermissionUseCase.java
│   │   │       │   │   ├── GetAllPermissionsUseCase.java
│   │   │       │   │   ├── input/CreatePermissionInput.java
│   │   │       │   │   └── output/PermissionOutput.java
│   │   │       │   ├── profile/
│   │   │       │   │   ├── AddPermissionToProfileUseCase.java
│   │   │       │   │   ├── CreateProfileUseCase.java
│   │   │       │   │   ├── DeleteProfileUseCase.java
│   │   │       │   │   ├── GetAllProfilesUseCase.java
│   │   │       │   │   ├── RemovePermissionFromProfileUseCase.java
│   │   │       │   │   ├── input/CreateProfileInput.java
│   │   │       │   │   └── output/ProfileOutput.java
│   │   │       │   └── user/
│   │   │       │       ├── AddProfileToUserUseCase.java
│   │   │       │       ├── CreateUserUseCase.java
│   │   │       │       ├── FindAllUsersUseCase.java
│   │   │       │       ├── RemoveProfileFromUserUseCase.java
│   │   │       │       ├── input/CreateUserInput.java
│   │   │       │       └── output/
│   │   │       │           ├── UserCompleteOutput.java
│   │   │       │           └── UserOutput.java
│   │   │       └── infrastructure/                   # [INFRASTRUCTURE LAYER]
│   │   │           ├── api/                          # REST controllers & HTTP DTOs
│   │   │           │   ├── PermissionController.java
│   │   │           │   ├── ProfileController.java
│   │   │           │   ├── UserController.java
│   │   │           │   └── dto/                      # HTTP request/response records
│   │   │           ├── exception/                    # Custom exceptions + global handler
│   │   │           ├── persistence/                  # JPA entity classes
│   │   │           ├── repository/                   # JPA repository implementations
│   │   │           └── secutiry/                     # Spring Security adapters
│   │   │               ├── CustomUserDetails.java
│   │   │               ├── CustomUserDetailsService.java
│   │   │               ├── CustomUsernamePasswordAuthenticationFilter.java
│   │   │               ├── SecurityConfig.java
│   │   │               └── jwt/
│   │   │                   ├── JwtRequestFilter.java
│   │   │                   └── JwtUtil.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
│       └── java/com/enalab/default_auth/
│           └── DefaultAuthApplicationTests.java
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Configuration

All configuration lives in `src/main/resources/application.yaml`.

```yaml
spring:
  application:
    name: default-auth
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driverClassName: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: update
      show-sql: true
  h2:
    console:
      enabled: true
      path: /h2-console

jwt:
  secret: <YourSuperSecretRandomBase64EncodedKeyHere>
```

> **⚠️ Important:** Replace `jwt.secret` with a strong, randomly generated Base64-encoded key before using this in any non-local environment.
> You can generate one with:
> ```bash
> openssl rand -base64 64
> ```

### Switching to a real database

Replace the H2 datasource with your database of choice. Example for PostgreSQL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mydb
    username: myuser
    password: mypassword
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate  # use 'update' only in dev
```

Add the corresponding driver dependency to `pom.xml`.

---

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the included `mvnw` wrapper)

### Running locally

```bash
# Clone the repository
git clone https://github.com/enalab/default-auth.git
cd default-auth

# Set your JWT secret in application.yaml, then run:
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

The H2 console is accessible at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:testdb`, user: `sa`, no password).

### Running tests

```bash
./mvnw test
```

### Building the JAR

```bash
./mvnw package -DskipTests
java -jar target/default-auth-0.0.1-SNAPSHOT.jar
```

---

> Made with ☕ by [Enalab](https://github.com/enalab)
