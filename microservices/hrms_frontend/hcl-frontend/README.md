# HRMS Frontend (`hcl-frontend`)

React 19 single-page application for the HRMS Microservices platform, styled with Bootstrap 5 and served via Vite (dev) or Nginx (Docker).

## Tech Stack

- **React:** 19.3.1
- **Routing:** `react-router-dom` 7.18.4
- **UI Framework:** Bootstrap 5.3.8
- **Build Tool:** Vite 8.3.4
- **Production Server:** Nginx (`nginx:alpine` + `nginx.conf`)

## Pages & Components (`src/component/`)

- `Login.jsx` (`/login`) & `Registeration.jsx` (`/registeration`) — Employee login and registration (`localStorage` key `'user'`).
- `Dashboard.jsx` (`/dashboard`) — Role-aware HRMS dashboard.
- `Employees.jsx` (`/employees`) — Employee directory search and admin add/delete management.
- `Attendance.jsx` (`/attendance`) — Daily attendance check-in, monthly attendance summary, and record filtering.
- `Payroll.jsx` (`/payroll`) — Admin salary structure setup, OpenFeign auto-calculated or manual payroll generation, and payslip history.
- `Navbar.jsx` — Navigation bar with user role indicator and logout.

## API Routing & Proxying

`src/services/api.js` uses relative `/v1/user/*` and `/api/payroll/*` paths:
- **Local Dev (`vite.config.js`)**: Proxies `/v1` and `/api` to `http://127.0.0.1:8080` (`hrmsapigateway`).
- **Docker (`nginx.conf`)**: Serves the SPA on port `80` and reverse-proxies `/v1/` and `/api/` to `http://hrmsapigateway:8080`.

## Scripts

From `microservices/hrms_frontend/hcl-frontend/`:

```bash
npm install
npm run dev      # Start Vite dev server on http://localhost:5173
npm run build    # Build production bundle into dist/ (required before docker compose build)
npm run lint     # Run ESLint
npm run preview  # Preview production bundle
```
