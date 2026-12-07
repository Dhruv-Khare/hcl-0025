# JWT Demo — Backend (Spring Boot + Spring Security + JWT)

Spring Boot 4.1.2 REST API implementing stateless JWT authentication (`HS256` via `com.auth0:java-jwt`), BCrypt password hashing, Spring Data JPA persistence, and Swagger/OpenAPI 3 documentation.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.1.2 (`webmvc`, `security`, `data-jpa`, `validation`, `devtools`)
- **JWT:** `com.auth0:java-jwt` 4.6.2
- **OpenAPI:** `springdoc-openapi-starter-webmvc-ui` 3.2.0
- **Database:** MySQL (`mysql-connector-j`; H2 test/console dependencies included)
- **Port:** `8080`

## Security & Authentication Flow

1. `POST /api/v1/auth/register` hashes the password with `BCryptPasswordEncoder` and saves a `User` (`users` table).
2. `POST /api/v1/auth/login` verifies credentials and returns an HS256-signed JWT (`sub` = username, `exp` = `app.jwt.expiration-ms`).
3. `JwtAuthFilter` (`OncePerRequestFilter`) extracts `Authorization: Bearer <token>`, validates the signature/expiry via `JwtService`, and populates `SecurityContextHolder`.
4. `SecurityConfig` configures stateless sessions, CORS for `http://localhost:5173`, `401 Unauthorized` entry point, public access to `/api/v1/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/h2-console/**`, and `GET /api/v1/posts/**`, while requiring authentication for `POST /api/v1/posts/**`.

## API Endpoints

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Public | Redirects to `/swagger-ui/index.html`. |
| `POST` | `/api/v1/auth/register` | Public | Register user (`username`, `password`). |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and return `{ token, username }`. |
| `GET` | `/api/v1/posts` | Public | List all posts ordered newest first. |
| `POST` | `/api/v1/posts` | Bearer JWT | Create a post (`title`, `content`; `author` taken from JWT principal). |

## Run & Test

From `jwtDemo-main/backend/` (with MySQL running and `../.env` configured):

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```
