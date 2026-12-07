# HRMS Database Service (`hrmsdatabase`)

Core employee management, login authentication, and attendance tracking microservice backed by MySQL and registered with Eureka.

## Tech Stack

- **Java:** 25 (`pom.xml`) / packaged on `eclipse-temurin:27-jre-alpine` (`Dockerfile`)
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0 (`spring-cloud-starter-netflix-eureka-client`)
- **Dependencies:** `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`, `mysql-connector-j`, `springdoc-openapi-starter-webmvc-ui:2.8.13`
- **Database:** MySQL (`hrms_database` schema)
- **Port:** `8081` (`spring.application.name=hrmsdatabase`)

## Entities & Startup Seed

- **`Employee` (`employee`)**: `empid` (`emp_id` PK), `emp_name`, `email`, `designation`, `stack`, `password`, `role` (defaults to `"EMPLOYEE"`).
  - On startup, a `CommandLineRunner` in `HrmsdatabaseApplication.java` seeds a default admin (`empid=1`, `email="admin@hrms.com"`, `role="ADMIN"`) if `empid=1` does not exist.
- **`Attendance` (`attendance`)**: `attendanceId`, `employee` (`@ManyToOne` FK `empid`), `attendancedate`, `inTime`, `outTime`, `comment`.

## REST Endpoints

### Employee Controller (`/v1/user`)
| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/v1/user/` | Service health check (`"HRMS Backend is running!"`). |
| `POST` | `/v1/user/addemp` | Create or update an employee. |
| `GET` | `/v1/user/getall` | List all employees. |
| `GET` | `/v1/user/getbyid/{empid}` | Get employee by ID. |
| `DELETE` | `/v1/user/deletebyid/{empid}` | Delete employee by ID. |
| `DELETE` | `/v1/user/deleteall` | Delete all employees. |
| `POST` | `/v1/user/login` | Login with query params `empid` and `password`. |

### Attendance Controller (`/v1/user/attendance`)
| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/v1/user/attendance/markattendance` | Mark today's attendance (prevents duplicate entry per day). |
| `GET` | `/v1/user/attendance/employee/{empid}` | Get attendance records for an employee (alias: `/getbyemp/{empid}`). |
| `GET` | `/v1/user/attendance/all` | Get all attendance records (alias: `/getall`). |
| `GET` | `/v1/user/attendance/getbyid/{id}` | Get attendance record by ID. |
| `GET` | `/v1/user/attendance/employee/{empId}/monthly` | Monthly present-day count (`month`, `year` query params) consumed by `hrmspayroll` via OpenFeign. |

## Environment Configuration

For local runs, create `.env` in `microservices/hrmsdatabase/`:

```properties
DB_URL=jdbc:mysql://localhost:3306/hrms_database?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-password
```

## Build & Run

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd package -DskipTests
```
