# HCL Training Repository

A comprehensive full-stack Java, Spring Boot, SQL, React, and Microservices training repository documenting daily modules, Core Java & Spring Boot assessments, JWT authentication, Node.js unit testing, and a containerized **HRMS Microservices** platform deployed to AWS EC2 via GitHub Actions.

---

## Repository Overview

```mermaid
flowchart LR
    A["Core Java & OOPS<br/>(Day 1 – Day 5, Assessment, JavaPractice)"] --> B["SQL & Spring Core<br/>(SQL, Day 6 – Day 7)"]
    B --> C["Spring Boot & Persistence<br/>(hrms, hchrms, DB_integration, hclassessment2)"]
    C --> D["Security & Testing<br/>(jwtDemo-main, Testing-frontend)"]
    D --> E["Cloud-Native Microservices<br/>(hcl_microservices, microservices + AWS CI/CD)"]
```

---

## Repository Structure & Quick Navigation

| Module / Project | Category | Stack Highlights | Documentation |
| :--- | :--- | :--- | :--- |
| **[Day 1](./Day%201/)** | Core Java | Packages, access modifiers, overloaded constructors | [Day 1/README.md](./Day%201/README.md) |
| **[Day 2](./Day%202/)** | Core Java | OOPS, `super`, static counters, interfaces, multiple inheritance | [Day 2/README.md](./Day%202/README.md) |
| **[Day 3](./Day%203/)** | Core Java | Collections (`List`, `Stack`, `Queue`, `Deque`, `PriorityQueue`, `Set`, `Map`) | [Day 3/README.md](./Day%203/README.md) |
| **[Day 4](./Day%204/)** | Core Java | `@FunctionalInterface`, `Predicate`, lambdas, `Comparator`, `ListIterator` | [Day 4/README.md](./Day%204/README.md) |
| **[Day 5](./Day%205/)** | Core Java | Custom exceptions (`InvalidAgeException`), `try`/`catch`, Streams API | [Day 5/README.md](./Day%205/README.md) |
| **[Day 6](./Day%206/)** | Java & Spring Boot | Modern switch expressions + Spring Boot 4.1.1 skeleton (`demo/`) | [Day 6/README.md](./Day%206/README.md) · [demo/README.md](./Day%206/demo/README.md) |
| **[Day 7](./Day%207/)** | Design Patterns & Spring Core | Singleton pattern + Spring Framework 7.0.9 DI, scopes, lifecycle | [Day 7/README.md](./Day%207/README.md) · [SpringCoreFundamentals/README.md](./Day%207/SpringCoreFundamentals/README.md) |
| **[JavaPractice](./JavaPractice/)** | Core Java (JDK 25+/27) | `record` types, Stream analytics/sales pipelines, Collections | [JavaPractice/README.md](./JavaPractice/README.md) |
| **[Assessment](./Assessment/)** | Core Java Assessment | Library Management System OOPS model & exceptions (Java 8) | [Assessment/README.md](./Assessment/README.md) |
| **[SQL](./SQL/)** | Database (MySQL) | DDL, constraints, foreign keys, indexes, DQL queries | [SQL/README.md](./SQL/README.md) |
| **[DB_integration](./DB_integration/)** | Spring Boot + Flyway | Spring Boot 4.2.0, Flyway migrations (`users` table), MySQL, JPA | [DB_integration/README.md](./DB_integration/README.md) |
| **[hrms](./hrms/)** | Spring Boot Starter | Spring Boot 4.1.1 layered REST starter (`Controller` -> `Repository`) | [hrms/README.md](./hrms/README.md) |
| **[hchrms](./hchrms/)** | Spring Boot In-Memory API | Spring Boot 4.1.1 in-memory Employee CRUD endpoints | [hchrms/README.md](./hchrms/README.md) |
| **[hclassessment2](./hclassessment2/hclassessment2/)** | Spring Boot Assessment | Online Shopping Cart Customer CRUD API, validation, Mockito/MockMvc tests | [hclassessment2/README.md](./hclassessment2/hclassessment2/README.md) |
| **[jwtDemo-main](./jwtDemo-main/)** | Full-Stack JWT App | Spring Boot 4.1.2 + Spring Security + `java-jwt` + Swagger + React 19 + Tailwind 4 | [jwtDemo-main/README.md](./jwtDemo-main/README.md) |
| **[Testing-frontend](./Testing-frontend/)** | JavaScript / Node Testing | Testing notes + Node.js built-in `node:test` & `mock.fn` demo (`node-test/`) | [Testing-frontend/readme.md](./Testing-frontend/readme.md) · [node-test/README.md](./Testing-frontend/node-test/README.md) |
| **[hcl_microservices](./hcl_microservices/hrmspayroll/)** | Standalone Microservice | Early standalone `hrmspayroll` service (Eureka Client + OpenFeign + MySQL) | [hcl_microservices/hrmspayroll/README.md](./hcl_microservices/hrmspayroll/README.md) |
| **[microservices](./microservices/)** | Full-Stack Microservices | Eureka, API Gateway, Database Service, Payroll Service, React UI, Docker, AWS EC2 CI/CD | [microservices/README.md](./microservices/README.md) |
| **[certificates](./certificates/)** | Credentials | Core Java & Essential Java completion certificates (PDF) | [Certificates](#certificates) |

---

## Prerequisites

Depending on which module you run, install the corresponding tools:

- **Java JDK:** Projects target Java `8` (`Assessment`), `17` (`hclassessment2`), `21` (`Day 6/demo`), `22` (root `.idea` config), `25` (`hrmsdatabase`), and `27` (Spring Boot 4.x services & `JavaPractice`). Installing **JDK 27** covers modern modules cleanly.
- **Maven:** Included via Maven Wrapper (`mvnw` / `mvnw.cmd`) in all Spring Boot / Spring Core projects; standalone `mvn` is useful for `Assessment`.
- **Node.js & npm:** **Node.js 22+** (Node 23+ recommended for `Testing-frontend/node-test`).
- **MySQL 8.x & Docker / Docker Compose:** Required for database-backed Spring Boot projects, `jwtDemo-main`, and the `microservices` stack.

---

## Track Details

### 1. Core Java & Spring Fundamentals (`Day 1` – `Day 7`, `JavaPractice`, `Assessment`)
- **Root files**: [`Employee.java`](./Employee.java) is a shared POJO used by [`Day 4/Assignment1.java`](./Day%204/Assignment1.java) and [`Day 4/mycomparator.java`](./Day%204/mycomparator.java). [`HCL Training.iml`](./HCL%20Training.iml) configures the IntelliJ module (`Day 1`–`Day 3`, `Day 5`, `Day 7` as source roots; `Day 4` and `Day 6` excluded).
- **Daily progression**:
  - **Days 1–2**: Packages, access control, constructors, `static`, `super`, interfaces, polymorphism, multiple inheritance.
  - **Days 3–5**: Collections Framework, lambdas, functional interfaces, custom exceptions, and Java Streams.
  - **Day 6**: Java 14+ switch expressions and an initial Spring Boot 4.1.1 Maven skeleton (`Day 6/demo`).
  - **Day 7**: Singleton pattern (`SingleObjectClass`) and pure Spring Framework 7.0.9 IoC/DI (`SpringCoreFundamentals`: Constructor DI, Field DI, `@Primary`, `@Scope("prototype")`, `@PostConstruct`/`@PreDestroy`).
- **Practice & Assessment**:
  - [`JavaPractice`](./JavaPractice/README.md): Java `record`s and Stream pipelines (`EmployeeAnalytics`, `OrderSalesPipeline`) plus Collections exercises.
  - [`Assessment`](./Assessment/README.md): Library Management System domain model (`LibraryItem`, `Book`, `Dvd`, `Magazine`, `Member`, `Borrowable`, and custom `LibraryException` hierarchy).

### 2. SQL Training (`SQL/`)
- MySQL scripts covering `school_db` DDL/constraints/foreign keys/indexes ([`schoolDB.sql`](./SQL/schoolDB.sql)), `DQL` queries ([`DQL.sql`](./SQL/DQL.sql)), and `hcltraining_db` ([`hcltraining.sql`](./SQL/hcltraining.sql)). See [SQL/README.md](./SQL/README.md).

### 3. Standalone Spring Boot Projects
- **[`DB_integration`](./DB_integration/README.md)** (Spring Boot `4.2.0`, Port `8080`): MySQL + Flyway schema migrations (`V1__create_user_table.sql`) + JPA validation.
- **[`hrms`](./hrms/README.md)** (Spring Boot `4.1.1`, Port `8080`): Introductory `@RestController` -> `@Component` -> `@Repository` demo.
- **[`hchrms`](./hchrms/README.md)** (Spring Boot `4.1.1`, Port `8080`): In-memory `ArrayList<Employee>` HRMS REST endpoints.
- **[`hclassessment2`](./hclassessment2/hclassessment2/README.md)** (Spring Boot `4.1.2`, Java `17`, Port `8080`): MySQL-backed Customer CRUD API (`/api/customers`) with validation, `@RestControllerAdvice` error handling, and MockMvc + Mockito tests.
- **[`hcl_microservices/hrmspayroll`](./hcl_microservices/hrmspayroll/README.md)** (Spring Boot `4.2.0`, Port `8082`): Early standalone payroll microservice with Eureka Client & OpenFeign.

### 4. Full-Stack JWT Authentication Demo (`jwtDemo-main/`)
- **Backend ([`jwtDemo-main/backend`](./jwtDemo-main/backend/README.md))**: Spring Boot `4.1.2`, Spring Security (stateless), Auth0 `java-jwt` (`HMAC256`), BCrypt, MySQL, and Swagger UI (`http://localhost:8080/swagger-ui/index.html`).
- **Frontend ([`jwtDemo-main/frontend`](./jwtDemo-main/frontend/README.md))**: React `19.3.1`, Vite `8.3.5`, Tailwind CSS `4.3.3`, Axios (`http://localhost:5173`), featuring Sign In / Register forms, protected post creation, and a live JWT Inspector.
- **Docker Compose**: Includes [`docker-compose.mysql.yml`](./jwtDemo-main/docker-compose.mysql.yml) (port `3307`), [`docker-compose.postgres.yml`](./jwtDemo-main/docker-compose.postgres.yml) (port `5433`), and [`docker-compose.yml`](./jwtDemo-main/docker-compose.yml).

### 5. Frontend / Node.js Testing (`Testing-frontend/`)
- Testing methodology notes ([`Testing-frontend/readme.md`](./Testing-frontend/readme.md)) and an ESM unit testing & mocking demo ([`Testing-frontend/node-test/README.md`](./Testing-frontend/node-test/README.md)) using Node's native `node:test` and `node:assert`.

### 6. HRMS Microservices & AWS CI/CD (`microservices/`)
Production-oriented full-stack HRMS platform orchestrated via [`microservices/docker-compose.yml`](./microservices/docker-compose.yml) and deployed automatically to AWS EC2 via [`.github/workflows/deploy.yml`](./.github/workflows/deploy.yml):
- **[`hrmseurekaserver`](./microservices/hrmseurekaserver/README.md)** (`8761`): Netflix Eureka service discovery registry.
- **[`hrmsapigateway`](./microservices/hrmsapigateway/README.md)** (`8080`): Spring Cloud Gateway (WebMVC) routing `/v1/user/**` -> `hrmsDatabase` and `/api/payroll/**` -> `payroll-service`.
- **[`hrmsdatabase`](./microservices/hrmsdatabase/README.md)** (`8081`): Employee directory, login, and attendance tracking (`MySQL` `hrms_database`).
- **[`hrmspayroll`](./microservices/hrmspayroll/README.md)** (`8082`): Salary structures and monthly payroll calculation using **OpenFeign** to pull attendance counts from `hrmsDatabase` (`MySQL` `hrms_payroll`).
- **[`hcl-frontend`](./microservices/hrms_frontend/hcl-frontend/README.md)** (`80` in Docker/Nginx, `5173` in Vite): React `19.3.1` + Bootstrap 5 SPA for login, employees, attendance, and payroll management.

---

## Environment Variables & Secrets Hygiene

As configured in [`.gitignore`](./.gitignore), `.env` and `.env.*` files (except `.env.example`) are ignored by Git. Database-backed projects (`DB_integration`, `hclassessment2`, `hcl_microservices/hrmspayroll`, `jwtDemo-main`, `microservices/hrmsdatabase`, `microservices/hrmspayroll`) load local environment variables via `spring.config.import=optional:file:.env[.properties]`.

For Docker Compose deployment in `microservices/`, copy [`microservices/.env.example`](./microservices/.env.example) to `microservices/.env` and provide `RDS_ENDPOINT`, `DB_USERNAME`, and `DB_PASSWORD`.

---

## Certificates

Completion certificates included in [`certificates/`](./certificates/):
- [Java Basic Certificate](./certificates/java_basic%20certificate.pdf)
- [Java Beyond Basics Certificate](./certificates/java_beyond_basics_certificate.pdf)
- [Java Essential Certificate](./certificates/Java_essential_certificate.pdf)
