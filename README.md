# Contact Management System

A full-stack contact management application built with Spring Boot, React.js, and Microsoft SQL Server.

## Technology Stack
- Java 17, Spring Boot, Maven
- Spring Data JPA, Hibernate, Microsoft SQL Server
- Spring Security, JWT, BCrypt
- React.js, Vite
- JUnit 5, Mockito
- SLF4J, Logback, SonarQube, Git

## Planned Features
- Registration by email or phone; secure login, logout, and password change
- JWT-protected API and BCrypt password hashing
- Contact CRUD with multiple labeled email addresses and phone numbers
- Search by first and last name; server-side pagination
- Contact details, user profile, and responsive dashboard
- Global exception handling, logging, automated tests, and SonarQube analysis
- Optional CSV import/export

## Repository Layout
- `backend/` — Spring Boot REST API
- `frontend/` — React application
- `database/` — SQL Server schema and seed notes
- `docs/` — architecture and development documentation

## Prerequisites
JDK 17+, Maven 3.9+, Node.js 20+, npm, Microsoft SQL Server, and Git.

## Local Setup
1. Create a SQL Server database named `contact_management`.
2. Apply `database/schema.sql`.
3. Configure the variables described in `backend/README.md`.
4. In `backend/`, run `mvn spring-boot:run`.
5. In `frontend/`, run `npm install` and then `npm run dev`.

Hibernate is configured to validate the schema rather than create or alter tables. Never commit local credentials or JWT secrets.

## Development Status
The repository foundation is being established first. Feature work will proceed incrementally: persistence, authentication, contact APIs, React screens, tests, and code-quality analysis. See `docs/development-plan.md`.
