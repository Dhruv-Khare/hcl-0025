# JWT Demo — Frontend (React 19 + Vite 8 + Tailwind CSS 4)

React single-page application consuming the JWT Demo Spring Boot API (`http://localhost:8080/api/v1`).

## Tech Stack

- **React:** 19.3.1 (uses React 19 `useActionState` and `useFormStatus`)
- **Build Tool:** Vite 8.3.5
- **Styling:** Tailwind CSS 4.3.3 (`@tailwindcss/vite`)
- **HTTP Client:** Axios 1.21.0
- **Linting:** ESLint 10

## Features & Source Files (`src/`)

- [`api.js`](./src/api.js) — Axios client (`baseURL: http://localhost:8080/api/v1`) that injects `Authorization: Bearer <token>` from `localStorage` and clears credentials on HTTP `401` (`auth-expired` event).
- [`AuthForm.jsx`](./src/AuthForm.jsx) — Sign In / Create Account toggle using `useActionState`.
- [`PostForm.jsx`](./src/PostForm.jsx) — Authenticated post creation form.
- [`SubmitButton.jsx`](./src/SubmitButton.jsx) — Reusable form submit button powered by `useFormStatus`.
- [`App.jsx`](./src/App.jsx) — Decodes the active JWT payload (`sub`, `exp`) in a live JWT Inspector card/modal, manages auth state, and provides a searchable public posts feed plus quick links to Swagger UI and H2 Console.

## Scripts

From `jwtDemo-main/frontend/`:

```bash
npm install
npm run dev      # Start Vite dev server on http://localhost:5173
npm run build    # Production build to dist/
npm run lint     # Run ESLint
npm run preview  # Preview production build
```
