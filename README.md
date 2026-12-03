# msschool backend

Spring Boot REST API for the Mechara Secondary School management system.

## Render deployment

This repository is backend-only. The application source and Dockerfile are in `backend/`; configure the Render service root directory as `backend` and deploy it as a Docker web service.

Use Render PostgreSQL and set `SPRING_PROFILES_ACTIVE=render`, `DATABASE_URL`, `JWT_SECRET`, `SUPERADMIN_USERNAME`, `SUPERADMIN_PASSWORD`, and `CORS_ALLOWED_ORIGINS` in the service environment. Use a unique JWT secret with at least 32 bytes of entropy and a strong superadmin password. Flyway applies migrations on startup; the health endpoint is `/actuator/health`.

## Local development

Use `backend/.env.example` as a reference for local settings. Set the required environment variables, then run `mvn spring-boot:run` from `backend/`.
