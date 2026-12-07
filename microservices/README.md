# HRMS Microservices Platform

A full-stack **Human Resource Management System (HRMS)** built on a Spring Cloud microservices architecture with React, Nginx, Docker Compose, MySQL (AWS RDS), and automated GitHub Actions deployment to AWS EC2.

## Architecture

```mermaid
flowchart LR
    User["Browser / Client"] -->|"HTTP :80 (Docker) / :5173 (Vite)"| FE["hcl-frontend (React 19 + Nginx)"]
    FE -->|"/v1/** & /api/**"| GW["hrmsapigateway (:8080)"]
    GW -->|"lb://hrmsDatabase (/v1/user/**)"| DB["hrmsdatabase (:8081)"]
    GW -->|"lb://payroll-service (/api/payroll/**)"| PAY["hrmspayroll (:8082)"]
    PAY -->|"OpenFeign (lb://hrmsDatabase)"| DB
    DB -->|"JPA / MySQL"| RDS1[("hrms_database")]
    PAY -->|"JPA / MySQL"| RDS2[("hrms_payroll")]
    GW -.->|"Service Discovery"| EUR["hrmseurekaserver (:8761)"]
    DB -.->|"Register"| EUR
    PAY -.->|"Register"| EUR
```

## Services Overview

| Service | Spring App Name | Port | Role | README |
| :--- | :--- | :--- | :--- | :--- |
| **Eureka Server** | `hrmseurekaserver` | `8761` | Service registry and discovery server | [hrmseurekaserver/README.md](./hrmseurekaserver/README.md) |
| **API Gateway** | `hrmsapigateway` | `8080` | Spring Cloud Gateway (WebMVC) routing `/v1/user/**` and `/api/payroll/**` | [hrmsapigateway/README.md](./hrmsapigateway/README.md) |
| **HRMS Database** | `hrmsdatabase` | `8081` | Employee directory, authentication, and attendance tracking (`MySQL`) | [hrmsdatabase/README.md](./hrmsdatabase/README.md) |
| **HRMS Payroll** | `payroll-service` | `8082` | Salary structures, payroll computation, and OpenFeign attendance integration | [hrmspayroll/README.md](./hrmspayroll/README.md) |
| **HRMS Frontend** | *(React SPA)* | `80` / `5173` | React 19 + Bootstrap 5 UI served via Nginx (Docker) or Vite (dev) | [hcl-frontend/README.md](./hrms_frontend/hcl-frontend/README.md) |

## Environment Setup (Docker Compose)

1. Copy [`.env.example`](./.env.example) to `.env` inside `microservices/`:
   ```properties
   RDS_ENDPOINT=your-rds-endpoint.region.rds.amazonaws.com
   DB_USERNAME=admin
   DB_PASSWORD=your-strong-password
   ```
2. Pre-build the artifacts before building Docker images (the Dockerfiles copy pre-built `target/*.jar` and `dist/`):
   - **Frontend** (from `microservices/hrms_frontend/hcl-frontend/`):
     ```bash
     npm ci
     npm run build
     ```
   - **Backend services** (for each of `hrmseurekaserver`, `hrmsapigateway`, `hrmsdatabase`, `hrmspayroll`):
     ```powershell
     .\mvnw.cmd package -DskipTests
     ```
3. Start the entire stack from `microservices/`:
   ```bash
   docker compose up -d --build
   ```
   - **Web UI:** `http://localhost` (port `80`)
   - **Eureka Dashboard:** `http://localhost:8761`

## Local Development (Without Docker)

1. Ensure MySQL is running locally and configure `.env` inside `hrmsdatabase/` and `hrmspayroll/` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).
2. Start backend services in order:
   1. `hrmseurekaserver` (`8761`)
   2. `hrmsdatabase` (`8081`) & `hrmspayroll` (`8082`)
   3. `hrmsapigateway` (`8080`)
3. Start the React dev server (from `microservices/hrms_frontend/hcl-frontend/`):
   ```bash
   npm install
   npm run dev
   ```
   Vite runs on `http://localhost:5173` and proxies `/v1` and `/api` to `http://127.0.0.1:8080`.

## CI/CD Pipeline

[`.github/workflows/deploy.yml`](../.github/workflows/deploy.yml) automates deployment on pushes to `main` touching `microservices/**` (or manual `workflow_dispatch`):
1. Builds the React bundle with Node 22 (`npm ci && npm run build`).
2. Packages all 4 Spring Boot JARs with Temurin Java 27 (`./mvnw package -DskipTests`).
3. Bundles `docker-compose.yml`, Dockerfiles, JARs, `nginx.conf`, and `dist/` into `deploy.tar.gz`.
4. Uploads via SCP to AWS EC2 (`EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY` secrets) and runs `sudo docker compose up -d --build`.
