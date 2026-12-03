# Mechara Secondary School

School website and management system.

## Project structure

- `backend/` — Spring Boot REST API, PostgreSQL configuration, and Flyway migrations.
- `frontend/` — Vue 3, TypeScript, and Vite application.

## Deploy on Render

Create a Render PostgreSQL database and deploy two services from this repository:

1. **Backend Web Service:** use the Docker runtime, set Root Directory to `backend`, and Dockerfile Path to `./Dockerfile`. Set `SPRING_PROFILES_ACTIVE=render`, `DATABASE_URL` to the database's Internal Database URL, a unique `JWT_SECRET`, `SUPERADMIN_USERNAME`, a strong `SUPERADMIN_PASSWORD`, and `CORS_ALLOWED_ORIGINS` to the frontend's exact public URL. Flyway applies migrations on startup; the health endpoint is `/actuator/health`.
2. **Frontend Static Site:** set Root Directory to `frontend`, build command to `npm ci && npm run build`, and publish directory to `dist`. Set `VITE_API_BASE_URL` to the backend's public URL. Add a `/*` → `/index.html` rewrite for Vue Router.

## Local development

Use `backend/.env.example` and `frontend/.env.example` as references. Keep real credentials in local environment files and never commit them.
