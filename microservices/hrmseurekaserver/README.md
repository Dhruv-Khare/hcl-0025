# HRMS Eureka Server (`hrmseurekaserver`)

Netflix Eureka service registry for the HRMS microservices platform.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0 (`spring-cloud-starter-netflix-eureka-server`)
- **Port:** `8761`

## Configuration (`application.properties`)

- `spring.application.name=hrmseurekaserver`
- `server.port=8761`
- `eureka.client.register-with-eureka=false`
- `eureka.client.fetch-registry=false`
- Entry point: `HrmseurekaserverApplication.java` (`@EnableEurekaServer`)

## Build & Run

```powershell
# Local
.\mvnw.cmd spring-boot:run

# Package JAR for Docker (Dockerfile copies target/*.jar)
.\mvnw.cmd package -DskipTests
```

Dashboard URL: `http://localhost:8761`
