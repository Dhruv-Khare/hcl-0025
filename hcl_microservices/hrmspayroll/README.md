# HCL Microservices — Standalone Payroll Service (`hrmspayroll`)

Standalone prototype of the HRMS Payroll microservice (`payroll-service`) using Spring Boot, Spring Data JPA, Netflix Eureka Client, and OpenFeign. *(See [`microservices/hrmspayroll`](../../microservices/hrmspayroll/README.md) for the containerized version deployed in the full HRMS stack.)*

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0 (`spring-cloud-starter-netflix-eureka-client`, `spring-cloud-starter-openfeign`)
- **Database:** MySQL (`hrms_payroll` schema; H2 console/runtime also on classpath)
- **Port:** `8082`

## Entities & Tables

- **`SalaryStructure` (`salary_structure`)**: `id`, `employeeId` (unique), `basicSalary`, `hra`, `otherAllowance`, `pf`, `esi`.
- **`Payroll` (`payroll`)**: `id`, `employeeId`, `month`, `year` (unique `(employee_id, month, year)`), `totalWorkingDays`, `presentDays`, `absentDays`, `grossSalary`, `absentDeduction`, `pf`, `esi`, `netSalary`, `calculatedAt`.

## Inter-Service Integration

- Registers with Eureka at `http://localhost:8761/eureka/`.
- `AttendanceClient` (`@FeignClient(name = "hrmsDatabase")`) calls `GET /v1/user/attendance/employee/{empId}/monthly?month=&year=` to fetch `presentDays` automatically.

## REST Endpoints (`/api/payroll`)

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/payroll/structure` | Create a `SalaryStructure` for an employee. |
| `GET` | `/api/payroll/structure/{employeeId}` | Fetch an employee's salary structure. |
| `POST` | `/api/payroll/calculate` | Calculate & save payroll using query params (`employeeId`, `month`, `year`, `totalWorkingDays`, `presentDays`). |
| `POST` | `/api/payroll/calculate-from-attendance` | Fetch `presentDays` from `hrmsDatabase` via OpenFeign and calculate/save payroll (`empId`, `month`, `year`, `totalWorkingDays`). |
| `GET` | `/api/payroll/history/{employeeId}` | Retrieve payroll history for an employee. |

## Environment Configuration

Create `.env` in `hcl_microservices/hrmspayroll/`:

```properties
DB_URL=jdbc:mysql://localhost:3306/hrms_payroll?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-password
```

## Build & Run

From `hcl_microservices/hrmspayroll/`:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
