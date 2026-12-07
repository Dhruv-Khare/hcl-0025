# JWT Demo — Full-Stack Authentication & Posts App

A full-stack demonstration of stateless **JWT (HMAC-SHA256)** authentication with **Spring Boot 4 + Spring Security**, **MySQL**, **OpenAPI/Swagger UI**, and a **React 19 + Vite 8 + Tailwind CSS 4** SPA featuring a live JWT Inspector.

## Architecture

- **[backend/](./backend/README.md)** — Spring Boot 4.1.2 (Java 27) REST API on port `8080` using `com.auth0:java-jwt`, BCrypt password hashing, Spring Data JPA, and Swagger UI.
- **[frontend/](./frontend/README.md)** — React 19 + Tailwind CSS 4 + Axios SPA on port `5173` with Sign In / Register forms, protected post creation, public feed search, and a decoded JWT payload inspector.
- **Database Compose files**:
  - [`docker-compose.mysql.yml`](./docker-compose.mysql.yml) — Standalone MySQL 8.4 (`dev-mysql`) exposed on host port `3307`.
  - [`docker-compose.postgres.yml`](./docker-compose.postgres.yml) — Standalone PostgreSQL 16 (`dev-postgres`) exposed on host port `5433` *(note: add a PostgreSQL JDBC driver to `backend/pom.xml` if switching to Postgres)*.
  - [`docker-compose.yml`](./docker-compose.yml) — Full-stack Compose topology draft (`mysql`, `backend`, `frontend`).

## Environment Configuration

Create a `.env` file in `jwtDemo-main/` (automatically loaded by `backend/src/main/resources/application.properties`):

```properties
MYSQL_ROOT_PASSWORD=your-root-password
MYSQL_DATABASE=jwtdemo
DB_URL=jdbc:mysql://localhost:3307/jwtdemo?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-db-password
JWT_SECRET=your-256-bit-secret
JWT_EXPIRATION_MS=3600000
```

## Quick Start (Local Development)

1. **Start MySQL** (from `jwtDemo-main/`):
   ```bash
   docker compose -f docker-compose.mysql.yml up -d
   ```
2. **Start Backend** (from `jwtDemo-main/backend/`):
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`.
3. **Start Frontend** (from `jwtDemo-main/frontend/`):
   ```bash
   npm install
   npm run dev
   ```
   Open `http://localhost:5173`.
