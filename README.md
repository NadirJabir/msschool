# msschool

Mechara Secondary School website and school-management system.

## Project structure

- `frontend/` — Vue 3, TypeScript, Vite, Tailwind CSS, Pinia, Vue Router, and vue-i18n.
- `backend/` — Spring Boot REST API with PostgreSQL, Flyway migrations, and role-based access control.

## Local development

Use the environment templates in `frontend/.env.example` and `backend/.env.example`. Set a private `JWT_SECRET` and a strong `SUPERADMIN_PASSWORD` before starting the backend.

## Render deployment

Deploy `backend/` as a Docker web service with the `render` Spring profile and a Render PostgreSQL `DATABASE_URL`. Set `JWT_SECRET`, `SUPERADMIN_USERNAME`, `SUPERADMIN_PASSWORD`, and `CORS_ALLOWED_ORIGINS` in the service environment.

Deploy `frontend/` as a static site, build with `npm ci && npm run build`, publish `dist/`, and set `VITE_API_BASE_URL` to the backend's public URL. Flyway applies database migrations on backend startup.
