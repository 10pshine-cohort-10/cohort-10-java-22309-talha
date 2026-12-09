# Contact Management System

A full-stack contact management application built with Spring Boot, React.js, and Microsoft SQL Server.

## Technology Stack
- Java 17, Spring Boot, Maven
- Spring Data JPA, Hibernate, Microsoft SQL Server
- Spring Security, JWT, BCrypt
- React 19, Vite
- JUnit 5, Mockito
- SLF4J, Logback, SonarQube, Git

## Implemented Features
- Account registration using an email address or phone number
- Login using email or phone number and password
- JWT-based stateless authentication and BCrypt password hashing
- Protected account profile and password-change endpoints
- Contact create, read, update, and delete operations
- Multiple labeled email addresses and phone numbers per contact
- Search contacts by first or last name and server-side pagination
- User-scoped contact access to prevent cross-account data access
- Responsive React sign-in, registration, and contacts dashboard
- Contact detail view and create/edit dialog

## Repository Layout
- `backend/` — Spring Boot REST API
- `frontend/` — React application
- `database/` — SQL Server schema and seed notes
- `docs/` — architecture and development documentation

## Prerequisites
- JDK 17+
- Maven 3.9+
- Node.js 20+ and npm
- Microsoft SQL Server
- Git

## Local Setup

### 1. Database
Create a SQL Server database named `contact_management` and apply `database/schema.sql`.

### 2. Backend
Configure the environment variables documented in `backend/README.md`. At minimum, set:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` — Base64-encoded random secret containing at least 32 bytes

Then run:

```bash
cd backend
mvn spring-boot:run
```

The API defaults to `http://localhost:8080`. Hibernate validates the existing schema and does not create or alter tables.

### 3. Frontend
In a separate terminal:

```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

The Vite development server defaults to `http://localhost:5173`. Set `VITE_API_BASE_URL` in `frontend/.env` if the backend API uses a different address.

## API Overview
All protected endpoints require `Authorization: Bearer <token>`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register and receive an access token |
| POST | `/api/auth/login` | Sign in using email or phone |
| GET | `/api/auth/profile` | Retrieve the current account |
| PUT | `/api/auth/password` | Change account password |
| GET | `/api/contacts` | Search and paginate contacts |
| GET | `/api/contacts/{contactId}` | Retrieve a contact |
| POST | `/api/contacts` | Create a contact |
| PUT | `/api/contacts/{contactId}` | Update a contact |
| DELETE | `/api/contacts/{contactId}` | Delete a contact |

See `backend/README.md` for configuration and API details and `frontend/README.md` for frontend-specific instructions.

## Development and Verification
See `docs/development-plan.md` for the implementation roadmap and `docs/architecture.md` for the system design.

Automated tests are present in the backend source tree, but the build and test suite have not yet been executed in this development session. Do not treat the current code as verified until `mvn clean test` and `npm run build` have completed successfully.

## Security Notes
- Never commit real database credentials or JWT secrets.
- Use a strong, randomly generated JWT secret outside test environments.
- Contact endpoints are scoped to the authenticated account.
