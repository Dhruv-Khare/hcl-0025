# HC HRMS — In-Memory Spring Boot API

A Spring Boot REST API (`com.abes.hchrms`) implementing a Controller -> Service -> Repository layered architecture with an in-memory `ArrayList<Employee>` store.

## Tech Stack

- **Java:** 27
- **Spring Boot:** 4.1.1
- **Dependencies:** `spring-boot-starter-webmvc`, `spring-boot-devtools`
- **Database:** None (in-memory `List<Employee>` inside `EmpRepoImp`)
- **Port:** `8080` (default)

## Structure

- `src/main/java/com/abes/hchrms/HchrmsApplication.java` — `@SpringBootApplication` entry point
- `src/main/java/com/abes/hchrms/controller/EmpController.java` — `@RestController` endpoints
- `src/main/java/com/abes/hchrms/EmpServiceImp.java` — `@Service` layer
- `src/main/java/com/abes/hchrms/entity/Employee.java` — `Employee` POJO (`emp_id`, `emp_name`, `designation`, `programmingStack`, `email`)
- `src/main/java/com/abes/hchrms/repository/EmpRepo.java` & `EmpRepoImp.java` — Repository interface and in-memory implementation (`deleteEmpById` and `updateEmp` are stubbed in the repository)

## REST Endpoints

| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Returns `"Welcome to HRMS Project!"`. |
| `GET` | `/addEmployee` | Adds a hardcoded sample `Employee` (`emp_id = 1`, `"John Doe"`). |
| `GET` | `/addEmployeeBulk` | Adds 3 sample `Employee` records (`emp_id` 1, 2, 3) to the in-memory list. |
| `GET` | `/getEmployee` | Returns all stored `Employee` objects (or `null` when empty). |
| `GET` | `/getEmployeeById/{emp_id}` | Looks up an `Employee` by `emp_id`. |

## Build & Run

From `hchrms/`:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
