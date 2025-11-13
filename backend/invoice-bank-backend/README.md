# Invoice & Bank Sync Backend

Spring Boot backend application for electronic invoice management and bank synchronization.

## Prerequisites

- Java 17+
- Maven 3.9+
- PostgreSQL 15+

## Configuration

Update `src/main/resources/application.yml` with your database credentials:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/invoice_bank_db
    username: postgres
    password: postgres
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on http://localhost:8080

## API Documentation

Once running, access Swagger UI at:
http://localhost:8080/api/swagger-ui.html

## Database Migrations

Flyway automatically runs migrations on startup. Migrations are located in:
`src/main/resources/db/migration/`

## Building

```bash
mvn clean package
```

The JAR file will be in `target/invoice-bank-backend-1.0.0.jar`

## Testing

```bash
mvn test
```

## Default Users

See main README.md for default credentials.

