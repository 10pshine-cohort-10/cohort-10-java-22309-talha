# Backend

Spring Boot REST API.

## Requirements
- JDK 17+
- Maven 3.9+
- Microsoft SQL Server

## Environment
Set these variables in your local environment:

| Variable | Description |
|---|---|
| DB_URL | SQL Server JDBC URL |
| DB_USERNAME | SQL Server username |
| DB_PASSWORD | SQL Server password |
| SERVER_PORT | API port (default 8080) |

The default URL targets SQL Server on localhost:1433 and database `contact_management`. Adjust it to match your SQL Server instance and authentication configuration.

## Run
Apply `../database/schema.sql` first, then run:

```bash
mvn clean test
mvn spring-boot:run
```

Hibernate uses `ddl-auto: validate`; the application will not create or modify the database schema automatically.


## Authentication configuration

Set the following environment variables before starting the backend:

- `JWT_SECRET`: Base64-encoded random secret containing at least 32 bytes. Do not commit the real secret.
- `JWT_EXPIRATION_MINUTES`: Access-token lifetime in minutes (defaults to 60).
- `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`: SQL Server connection settings.

Authentication endpoints:

- `POST /api/auth/register` — create an account and return a bearer token.
- `POST /api/auth/login` — sign in using an email address or phone number and password.
- `GET /api/auth/profile` — get the signed-in account profile (Bearer token required).
- `PUT /api/auth/password` — change the signed-in account password (Bearer token required).

Send the access token on protected requests using `Authorization: Bearer <token>`.


Contact endpoints (all require a bearer token):

- `GET /api/contacts?search=&page=0&size=10` — list contacts with optional first/last-name search and pagination.
- `GET /api/contacts/{contactId}` — retrieve one contact and its email/phone details.
- `POST /api/contacts` — create a contact.
- `PUT /api/contacts/{contactId}` — replace a contact's details and labeled email/phone lists.
- `DELETE /api/contacts/{contactId}` — delete a contact.
