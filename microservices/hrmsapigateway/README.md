# HRMS API Gateway (`hrmsapigateway`)

Spring Cloud Gateway (WebMVC) acting as the single backend entry point for the HRMS platform, using Eureka discovery and Spring Cloud LoadBalancer.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0 (`spring-cloud-starter-gateway-server-webmvc`, `spring-cloud-starter-loadbalancer`, `spring-cloud-starter-netflix-eureka-client`)
- **Port:** `8080`

## Gateway Routes (`application.properties`)

| Route ID | Target Service | Path Predicate |
| :--- | :--- | :--- |
| `hrmsDatabase` | `lb://hrmsDatabase` | `/v1/user/**` |
| `payroll-service` | `lb://payroll-service` | `/api/payroll/**` |

- Discovery locator enabled (`lower-case-service-id=true`).
- Eureka URL configurable via `EUREKA_URI` (defaults to `http://localhost:8761/eureka/`).

## Build & Run

```powershell
# Local
.\mvnw.cmd spring-boot:run

# Package JAR for Docker (Dockerfile copies target/*.jar)
.\mvnw.cmd package -DskipTests
```
