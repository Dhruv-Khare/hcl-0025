# Day 6 Demo — Spring Boot Starter Skeleton

An initial Spring Boot Maven project (`com.example:demo`) created during Day 6 to introduce Spring Web MVC and Spring Data JPA project structure.

## Tech Stack

- **Java:** 21 (`<java.version>21</java.version>`)
- **Spring Boot:** 4.1.1 (`spring-boot-starter-parent`)
- **Dependencies:** `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`
- **Build Tool:** Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Project Structure

- `src/main/java/com/example/demo/DemoApplication.java` — `@SpringBootApplication` entry point
- `src/main/java/com/example/demo/Controller/` — Stubbed controller classes (`AdminController`, `FacultyController`, `StaffController`, `StudentController`)
- `src/main/java/com/example/demo/Services/StudentInterface.java` — Empty service interface placeholder
- `src/main/resources/application.properties` — Sets `spring.application.name=demo` (default port `8080`)

> **Note:** `spring-boot-starter-data-jpa` is declared in `pom.xml`, but no JDBC driver or `spring.datasource.*` configuration is defined yet in `application.properties`. Compilation works out of the box, while running the full application context requires configuring a datasource or H2 driver.

## Build

From `Day 6/demo`:

```powershell
.\mvnw.cmd clean compile
```
