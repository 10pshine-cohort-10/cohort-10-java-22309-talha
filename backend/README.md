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
