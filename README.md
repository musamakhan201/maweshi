# Maweshi Backend

Spring Boot 3 backend for the Maweshi application.

## Stack

- Java 21
- Maven
- Spring Boot 3.4
- PostgreSQL
- Spring Web, Data JPA, Security, Validation
- Lombok
- JWT authentication

## Project Structure

```
src/main/java/com/maweshi/
├── config/        # Spring configuration (security, etc.)
├── controller/    # REST API endpoints
├── dto/           # Request/response objects
├── entity/        # JPA entities
├── exception/     # Global exception handling
├── mapper/        # Entity ↔ DTO mapping
├── repository/    # Spring Data JPA repositories
├── security/      # JWT filter, utilities, user principal
└── service/       # Business logic
```

## Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Database Setup

```sql
CREATE DATABASE maweshi;
```

## Configuration

Environment variables (defaults shown in `application.yml`):

| Variable | Default |
|----------|---------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/maweshi` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |
| `JWT_SECRET` | dev secret (change in production) |
| `JWT_EXPIRATION_MS` | `86400000` (24 hours) |
| `SERVER_PORT` | `8080` |
| `PORT` | Set by Render (overrides server port) |
| `DATABASE_URL` | Neon/Render Postgres connection string (auto-converted to JDBC) |
| `SPRING_PROFILES_ACTIVE` | `dev` locally, `prod` on Render |
| `CLOUDINARY_URL` | Required in production |
| `CORS_ALLOWED_ORIGINS` | Comma-separated web app origins |

## Run locally

```bash
cp .env.example .env
docker compose up postgres -d
export $(grep -v '^#' .env | xargs)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Swagger UI: http://localhost:8080/swagger-ui.html

Dev seed login: `test@maweshi.com` / `password123`

## Deploy to Render (with Neon Postgres)

This project uses **Neon** for PostgreSQL and **Render** for the API. Flyway migrations run automatically on startup.

### Step 1 — Set up Neon

1. Go to [neon.tech](https://neon.tech) and create a project (e.g. `maweshi`).
2. Open your project → **Dashboard** → **Connect**.
3. Copy the **Direct connection** string (not pooled). It looks like:
   ```
   postgresql://user:password@ep-xxxx.ap-southeast-1.aws.neon.tech/neondb?sslmode=require
   ```
4. Keep this string safe — you will paste it into Render as `DATABASE_URL`.

Use **Direct connection** for Spring Boot + Flyway. Avoid the pooler URL unless you know you need it.

### Step 2 — Push to GitHub

```bash
git add .
git commit -m "Prepare Render deployment with Neon Postgres"
git push origin main
```

### Step 3 — Create the Render web service

**Option A — Blueprint (recommended)**

1. [Render Dashboard](https://dashboard.render.com/) → **New** → **Blueprint**
2. Connect your GitHub repo
3. Render creates **maweshi-api** only (no Render Postgres)

**Option B — Manual**

1. **New** → **Web Service** → connect repo
2. Runtime: **Docker**
3. Health check path: `/actuator/health`

### Step 4 — Set environment variables

In **maweshi-api** → **Environment**, set:

| Variable | Value |
|----------|--------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | Your Neon **direct** connection string |
| `JWT_SECRET` | Generate a random string (32+ chars) or use Render’s **Generate** |
| `CLOUDINARY_URL` | Your Cloudinary URL |
| `OPENAI_API_KEY` | Your OpenAI key (for AI endpoints) |
| `CORS_ALLOWED_ORIGINS` | Your frontend URL(s), comma-separated |

Render sets `PORT` automatically. Do not set `SERVER_PORT` on Render.

### Step 5 — Deploy and verify

1. Click **Deploy** (or wait for auto-deploy).
2. Watch **Logs** — you should see Flyway migrations run (`Migrating schema...`).
3. Check health:
   ```bash
   curl https://<your-service>.onrender.com/actuator/health
   ```
   Expected: `{"status":"UP"}`

### Step 6 — Create your first user

Production has no seed data. Register via API:

```bash
curl -X POST https://<your-service>.onrender.com/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Usama Ali",
    "phoneNumber": "+923001234567",
    "email": "you@example.com",
    "password": "password123"
  }'
```

Save the `token` from the response for authenticated requests.

### Neon troubleshooting

| Issue | Fix |
|-------|-----|
| App fails to start / DB connection error | Use **Direct connection** string; confirm `sslmode=require` is present |
| Flyway migration errors | Check Neon **SQL Editor** — DB must be empty or already migrated |
| `JWT_SECRET` / `CLOUDINARY_URL` error on startup | Both are required in `prod` profile |
| Render free tier sleeps | First request after idle may take 30–60s |

### Production behavior

- Profile: `prod` (no dev seed data; Flyway migrations only)
- Swagger UI disabled
- PostgreSQL SSL required
- Graceful shutdown enabled
- JWT and Cloudinary validated on startup

### Manual Docker deploy

```bash
docker build -t maweshi-api .
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DATABASE_URL='postgresql://user:pass@ep-xxx.neon.tech/neondb?sslmode=require' \
  -e JWT_SECRET=your-strong-secret-min-32-chars \
  -e CLOUDINARY_URL=cloudinary://... \
  maweshi-api
```

## API Endpoints

### Auth (public)

- `POST /api/auth/register` — Create a new account
- `POST /api/auth/login` — Authenticate and receive a JWT

### Users (requires JWT)

- `GET /api/users` — List all users
- `GET /api/users/{id}` — Get user by ID

Send the JWT in the `Authorization` header:

```
Authorization: Bearer <token>
```

## Example

Register:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Doe",
    "phoneNumber": "+923001234567",
    "email": "jane@example.com",
    "password": "password123"
  }'
```

Login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "jane@example.com", "password": "password123"}'
```
