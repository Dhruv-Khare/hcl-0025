# HRMS — Spring Boot REST Starter

An introductory Spring Boot REST API project (`com.abes.hrms`) demonstrating layered dependency injection (`Controller` -> `Model/Component` -> `Repository` interface & implementation).

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.1.1
- **Dependencies:** `spring-boot-starter-webmvc`, `spring-boot-devtools`
- **Database:** None (stateless / hardcoded computations)
- **Port:** `8080` (default)

## Structure

- `src/main/java/com/abes/hrms/HrmsApplication.java` — `@SpringBootApplication` entry point
- `src/main/java/com/abes/hrms/controller/EmployeeController.java` — `@RestController` exposing demo endpoints
- `src/main/java/com/abes/hrms/model/DemoEmployee.java` — `@Component` delegating to `EmpRepoImplementation`
- `src/main/java/com/abes/hrms/repository/EmpRepo.java` & `EmpRepoImplementation.java` — `@Repository` interface and implementation

## REST Endpoints

| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Returns an HTML welcome banner (`Welcome to the HRMS!`). |
| `GET` | `/add` | Calls `demoEmployee.add(50, 100)` (`150`). |
| `GET` | `/sqrt` | Calls `demoEmployee.squareRoot()` (`Math.sqrt(190)`). |
| `GET` | `/empdata` | Returns `"Employee Data"`. |
| `GET` | `/gtn` | Calls `demoEmployee.greaterNumber(400, 600)` (`600`). |

## Build & Run

From `hrms/`:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
