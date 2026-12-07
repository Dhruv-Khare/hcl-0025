# HCL Assessment 2 — Online Shopping Cart (Customer CRUD API)

Spring Boot REST API (`com.hcl:hclassessment2`) backed by MySQL and Spring Data JPA, featuring customer registration/CRUD endpoints, input validation, global exception handling, and Mockito/MockMvc unit tests.

## Tech Stack

- **Java:** 17
- **Spring Boot:** 4.1.2
- **Dependencies:** `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `mysql-connector-j`, `spring-boot-devtools`
- **Database:** MySQL (`onlineshoppingcart` schema, `ddl-auto=update`)
- **Port:** `8080` (default)

## Structure (`src/main/java/com/hcl/hclassessment2/`)

- `Controller/CustomerController.java` — `@RestController` at `/api/customers`
- `Entity/Customer.java` — `@Entity` mapped to table `customer` (`customerId`, `customerName`, unique `email` with `@JsonProperty("customerEmail")` alias, `password`, `city`, `mobile`)
  - *Note:* `Cart.java`, `Cartitem.java`, `CustomerOrder.java`, `OrderItem.java`, and `Product.java` also exist in `Entity/` as scaffolded plain Java classes without `@Entity` mappings.
- `Repository/CustomerRepository.java` — `JpaRepository<Customer, Long>` (`findByEmail`, `existsByEmail`)
- `Services/CustomerService.java` & `CustomerServiceImpl.java` — Validates non-blank `customerName`, unique `email`, and 10-digit `mobile` (`^\d{10}$`)
- `Exception/ResourceNotFoundException.java` & `GlobalExceptionHandler.java` — `@RestControllerAdvice` mapping `ResourceNotFoundException` -> `404`, `IllegalArgumentException` -> `400`, `Exception` -> `500`
- `src/test/java/com/hcl/hclassessment2/` — `CustomerControllerTest` (MockMvc + Mockito), `CustomerServiceTest` (Mockito), and `Hclassessment2ApplicationTests` (`@SpringBootTest`)

## REST Endpoints (`/api/customers`)

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/customers/register` | Register a new customer (`201 Created`). |
| `POST` | `/api/customers` | Alias to register a new customer (`201 Created`). |
| `GET` | `/api/customers` | List all customers (`200 OK`). |
| `GET` | `/api/customers/{id}` | Get customer by ID (`200 OK` or `404 Not Found`). |
| `PUT` | `/api/customers/{id}` | Update customer details (`200 OK`, `400`, or `404`). |
| `DELETE` | `/api/customers/{id}` | Delete customer by ID (`200 OK` or `404`). |

## Environment Configuration

Create a `.env` file in `hclassessment2/hclassessment2/`:

```properties
DB_URL=jdbc:mysql://localhost:3306/onlineshoppingcart?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your-password
```

## Build, Test & Run

From `hclassessment2/hclassessment2/`:

```powershell
# Run Mockito unit tests (no DB required)
.\mvnw.cmd test -Dtest=CustomerControllerTest,CustomerServiceTest

# Run full test suite & start app (requires MySQL + .env)
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
