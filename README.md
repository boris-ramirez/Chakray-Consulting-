# Chakray REST API

**Author:** Boris Ramírez
**Stack:** Java 21 · Spring Boot 3.2 · Maven 3.9 · Docker

---

## Prerequisites

| Tool | Version |
|------|---------|
| Docker | 20.x+ |
| Docker Compose | 2.x+ |
| Java JDK *(solo sin Docker)* | 21 |
| Maven *(solo sin Docker)* | 3.6.3+ |

---

## Run with Docker (recommended)

```bash
cd chakray-api

# Build and start
docker compose up --build

# Run in background
docker compose up --build -d

# Stop
docker compose down
```

API disponible en: **http://localhost:8080**

---

## Run locally (without Docker)

```bash
cd chakray-api
mvn spring-boot:run
```

---

## Running Tests

### With Docker
```bash
cd chakray-api
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn test
```

### With Maven
```bash
mvn test
```

**Expected output:**
```
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS
```

---

## API Reference

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users` | List all users |
| GET | `/users?sortedBy=email` | Sort by: `email` · `id` · `name` · `phone` · `tax_id` · `created_at` |
| GET | `/users?filter=name+co+user` | Filter — operators: `co` `eq` `sw` `ew` |
| POST | `/users` | Create user |
| PATCH | `/users/{id}` | Partial update |
| DELETE | `/users/{id}` | Delete user |
| POST | `/login` | Authenticate (username = `tax_id`) |

### Filter examples

```
GET /users?filter=name+co+user          # name contains "user"
GET /users?filter=email+ew+mail.com     # email ends with "mail.com"
GET /users?filter=tax_id+eq+AARR990101XXX
GET /users?filter=name+co+user&sortedBy=email
```

### POST /users — body

```json
{
  "email": "newuser@mail.com",
  "name": "New User",
  "phone": "+52 55 123 456 78",
  "password": "mySecretPassword",
  "tax_id": "RABM850101ABC"
}
```

### POST /login — body

```json
{
  "tax_id": "AARR990101XXX",
  "password": "7c4a8d09ca3762af61e59520943dc26494f8941b"
}
```

---

## Seed Data

| name | email | tax_id | password |
|------|-------|--------|----------|
| user1 | user1@mail.com | AARR990101XXX | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user2 | user2@mail.com | BBRR990202YYY | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user3 | user3@mail.com | CCRR990303ZZZ | `7c4a8d09ca3762af61e59520943dc26494f8941b` |

---

## Swagger UI

```
http://localhost:8080/swagger-ui.html
```
