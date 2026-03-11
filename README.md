# chakray-api

REST API built with Java 21 · Spring Boot 3.2 · Maven · Docker.

---

## Quick start

```bash
git clone <repo-url>
cd chakray-api
docker compose up --build
```

> API running at `http://localhost:8080`

---

## Requirements

| | Minimum |
|---|---|
| Docker | 20.x |
| Docker Compose | 2.x |
| Java *(local only)* | 21 |
| Maven *(local only)* | 3.6.3 |

---

## Running

```bash
# Docker (recommended)
docker compose up --build -d
docker compose logs -f
docker compose down

# Local
mvn spring-boot:run
```

---

## Tests

```bash
# Docker
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn test

# Local
mvn test
```

```
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS
```

---

## Endpoints

```
GET    /users                   List users
GET    /users?sortedBy=         Sort by email | id | name | phone | tax_id | created_at
GET    /users?filter=           Filter (see below)
POST   /users                   Create user
PATCH  /users/{id}              Partial update
DELETE /users/{id}              Delete user
POST   /login                   Authenticate
```

### Filter syntax

```
/users?filter=<field>+<op>+<value>

op: co (contains) | eq (equals) | sw (starts with) | ew (ends with)
```

```bash
GET /users?filter=name+co+user
GET /users?filter=email+ew+mail.com
GET /users?filter=tax_id+eq+AARR990101XXX
GET /users?filter=name+co+user&sortedBy=email
```

### POST /users

```json
{
  "email": "user@mail.com",
  "name": "New User",
  "phone": "+52 55 123 456 78",
  "password": "secret",
  "tax_id": "RABM850101ABC",
  "addresses": [
    { "id": 1, "name": "home", "street": "Main St. 42", "country_code": "MX" }
  ]
}
```

### POST /login

```json
{ "tax_id": "AARR990101XXX", "password": "7c4a8d09ca3762af61e59520943dc26494f8941b" }
```

---

## Validation

| Field | Rule |
|---|---|
| `tax_id` | RFC format: `^[A-ZÑ&]{3,4}\d{6}[A-Z0-9]{3}$` · must be unique |
| `phone` | 10 digits core · optional country code `+1`–`+999` · spaces/hyphens allowed |
| `password` | Stored AES-256 encrypted · never returned in responses |
| `created_at` | Auto-generated · Madagascar time (UTC+3) · format `dd-MM-yyyy HH:mm` |

---

## Seed data

| name | tax_id | password |
|---|---|---|
| user1 | `AARR990101XXX` | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user2 | `BBRR990202YYY` | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user3 | `CCRR990303ZZZ` | `7c4a8d09ca3762af61e59520943dc26494f8941b` |

---

## Docs

```
http://localhost:8080/swagger-ui.html
http://localhost:8080/api-docs
```
