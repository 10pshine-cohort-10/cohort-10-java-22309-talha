# Application Architecture

## Overview

The system has a React single-page frontend, a Spring Boot REST API, and Microsoft SQL Server.

```text
React UI
  | HTTPS / JSON
  v
Spring Boot REST API
  |-- Security / JWT filter
  |-- Controllers
  |-- Services (business rules)
  |-- Repositories (Spring Data JPA)
  v
SQL Server
```

## Backend Layers
- **Controller:** maps HTTP requests and responses; contains no business rules.
- **Service:** handles validation, authorization, and business workflows.
- **Repository:** database access through Spring Data JPA.
- **Entity:** persistence model.
- **DTO:** request and response models; entities are not exposed directly.
- **Exception:** domain exceptions and a global REST exception handler.
- **Security:** authentication, JWT validation, and access control.

## Data Ownership
Every contact belongs to one authenticated user. All contact queries and mutations must be scoped to that user. A user must never access another user's contact by guessing its ID.

Each contact has one-to-many relationships with labeled email addresses and phone numbers.

## Authentication
Registration accepts an email or phone number and a password. Passwords are stored as BCrypt hashes. Successful login issues a signed JWT; protected API requests use an Authorization Bearer token.

The initial logout flow clears client-side authentication state. Stateless JWTs are not automatically revocable; a denylist or refresh-token strategy can be added if required.

## API Conventions
- JSON request and response bodies.
- `/api/auth/**` for registration and login.
- `/api/contacts` for contact resources.
- `/api/profile` for authenticated user profile operations.
- Standard HTTP status codes and consistent error responses.
- Server-side search and pagination.

## Cross-Cutting Concerns
- SLF4J and Logback for operational logs; never log passwords or bearer tokens.
- Global exception handling for consistent client errors.
- JUnit and Mockito for unit and slice tests.
- SonarQube for static analysis and maintainability checks.
