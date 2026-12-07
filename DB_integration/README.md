# DB Integration (Spring Boot + Flyway + MySQL)

Spring Boot project demonstrating database schema versioning with **Flyway**, **Spring Data JPA** validation (`ddl-auto=validate`), and environment-based MySQL configuration.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.2.0
- **Dependencies:** `spring-boot-starter-data-jpa`, `spring-boot-starter-flyway`, `flyway-mysql`, `spring-boot-starter-webmvc`, `mysql-connector-j`, `spring-boot-devtools`
- **Database:** MySQL (`db_integration` schema)
- **Port:** `8080`

## Project Structure

- `src/main/java/com/example/DB_integration/DbIntegrationApplication.java` — `@SpringBootApplication` entry point
- `src/main/resources/db/migration/V1__create_user_table.sql` — Flyway `V1` migration creating the `users` table (`id`, `name`, `email` unique, `password`, `created_at`, `updated_at`)
- `src/main/resources/application.properties` — Imports `.env`, enables Flyway (`baseline-on-migrate=true`), and sets `spring.jpa.hibernate.ddl-auto=validate`
- `src/test/java/com/example/DB_integration/DbIntegrationApplicationTests.java` — Spring Boot `contextLoads` test

## Environment Configuration

Create a `.env` file in `DB_integration/` (excluded from Git):

```properties
DB_URL=jdbc:mysql://localhost:3306/db_integration?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-password
```

## Build & Run

From `DB_integration/` (requires MySQL running):

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
