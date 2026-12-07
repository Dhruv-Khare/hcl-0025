# Spring Core Fundamentals

A Maven project demonstrating core Spring IoC container concepts without Spring Boot—covering Java-based configuration, component scanning, dependency injection styles, bean scopes, and lifecycle callbacks.

## Tech Stack

- **Java:** 27 (`<maven.compiler.release>27</maven.compiler.release>`)
- **Spring Context:** `org.springframework:spring-context:7.0.9`
- **Annotations:** `jakarta.annotation:jakarta.annotation-api:3.0.0`
- **Build Tool:** Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Modules & Packages (`src/main/java/`)

| Package | Main Class | Concepts Demonstrated |
| :--- | :--- | :--- |
| `in.demo` | `in.demo.Main` | `@Configuration`, `@Bean`, default **singleton** bean scope verified with `hashCode()`. |
| `in.demo.ConstructorDI` | `in.demo.ConstructorDI.Main` | Constructor-based Dependency Injection (`AppConfig` wiring `Address` into `Employee`). |
| `in.demo.FieldDi` | `in.demo.FieldDi.Main` | `@ComponentScan` with field-level `@Autowired` injection (`Employees` -> `Address`) and `context.close()`. |
| `in.demo.SetterDi` | *(placeholder)* | Empty `Address.java` placeholder for setter DI exercises. |
| `in.demo.hrms` & `SalaryPack` | `in.demo.hrms.Main` | Multi-bean Java config wiring `Employee`, `Address`, `Department`, and `Salary` (`BasicSalary` + `DaSalary` + `HrSalary`). |
| `in.demo.notificationService` | `in.demo.notificationService.Main` | `@Primary` (`EmailService` vs `WhatsappService`), `@Scope("prototype")` on `Student`, `@PostConstruct` / `@PreDestroy` lifecycle hooks, and Java 25+ compact `main`. |

## Build & Run

From `Day 7/SpringCoreFundamentals` (requires JDK 27):

```powershell
.\mvnw.cmd compile
```

To run any of the `Main` classes via Maven Exec plugin or `java` with compiled classpath:

```powershell
.\mvnw.cmd exec:java -Dexec.mainClass="in.demo.hrms.Main"
```

Replace `in.demo.hrms.Main` with `in.demo.Main`, `in.demo.ConstructorDI.Main`, `in.demo.FieldDi.Main`, or `in.demo.notificationService.Main`.
