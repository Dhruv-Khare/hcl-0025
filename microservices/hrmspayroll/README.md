# HRMS Payroll Service (`hrmspayroll`)

Payroll and salary structure microservice (`payroll-service`) using Spring Data JPA, Eureka discovery, and **OpenFeign** to query monthly attendance from `hrmsdatabase`.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0 (`spring-cloud-starter-netflix-eureka-client`, `spring-cloud-starter-openfeign`)
- **Database:** MySQL (`hrms_payroll` schema; H2 console/runtime also included)
- **Port:** `8082`

## Entities & Calculation Logic

- **`SalaryStructure` (`salary_structure`)**: `id`, `employeeId` (unique), `basicSalary`, `hra`, `otherAllowance`, `pf`, `esi`.
- **`Payroll` (`payroll`)**: `id`, `employeeId`, `month`, `year` (unique `(employee_id, month, year)`), `totalWorkingDays`, `presentDays`, `absentDays`, `grossSalary`, `absentDeduction`, `pf`, `esi`, `netSalary`, `calculatedAt`.
- **Formula**:
  - `grossSalary = basicSalary + hra + otherAllowance`
  - `perDaySalary = grossSalary / totalWorkingDays` (`HALF_UP`, scale 2)
  - `absentDeduction = perDaySalary * absentDays`
  - `netSalary = grossSalary - absentDeduction - pf - esi`

## Inter-Service Communication

`AttendanceClient` (`@FeignClient(name = "hrmsDatabase")`) calls `GET /v1/user/attendance/employee/{empId}/monthly?month={month}&year={year}` to retrieve `presentDays` automatically when generating payroll from attendance.

## REST Endpoints (`/api/payroll`)

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/payroll/structure` | Create an employee's `SalaryStructure`. |
| `GET` | `/api/payroll/structure/{employeeId}` | Fetch an employee's `SalaryStructure`. |
| `POST` | `/api/payroll/calculate` | Calculate & save payroll manually (`employeeId`, `month`, `year`, `totalWorkingDays`, `presentDays`). |
| `POST` | `/api/payroll/calculate-from-attendance` | Fetch `presentDays` from `hrmsDatabase` via OpenFeign and calculate/save payroll (`empId`, `month`, `year`, `totalWorkingDays`). |
| `GET` | `/api/payroll/history/{employeeId}` | Get payroll history for an employee. |

## Environment Configuration

For local runs, create `.env` in `microservices/hrmspayroll/`:

```properties
DB_URL=jdbc:mysql://localhost:3306/hrms_payroll?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-password
```

## Build & Run

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd package -DskipTests
```
