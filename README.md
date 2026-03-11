# Chakray REST API

**Author:** Boris Ramírez
**Stack:** Java 21 · Spring Boot 3.2 · Maven 3.9 · Docker

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Install Docker](#install-docker)
3. [Run with Docker (recommended)](#run-with-docker-recommended)
4. [Run locally without Docker](#run-locally-without-docker)
5. [API Reference](#api-reference)
6. [Running Tests](#running-tests)
7. [Swagger UI](#swagger-ui)

---

## Prerequisites

| Tool | Minimum Version | Check |
|------|----------------|-------|
| Docker | 20.x | `docker --version` |
| Docker Compose | 2.x (bundled with Docker Desktop) | `docker compose version` |
| Java JDK *(only if running locally)* | 21 | `java --version` |
| Maven *(only if running locally)* | 3.6.3 | `mvn --version` |

---

## Install Docker

### Ubuntu / Debian

```bash
# Remove old versions
sudo apt-get remove -y docker docker-engine docker.io containerd runc

# Install dependencies
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release

# Add Docker's official GPG key
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# Add the repository
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
  https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Install Docker Engine + Compose plugin
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# Allow running Docker without sudo (re-login after this)
sudo usermod -aG docker $USER
newgrp docker

# Verify
docker --version
docker compose version
```

### macOS

Download and install **Docker Desktop** from:
https://www.docker.com/products/docker-desktop/

### Windows

Download and install **Docker Desktop** (includes WSL2 backend) from:
https://www.docker.com/products/docker-desktop/

---

## Run with Docker (recommended)

No Java or Maven needed — Docker handles everything.

```bash
# 1. Clone or unzip the project
cd chakray-api

# 2. Build the image
docker build -t chakray-api:1.0.0 .

# 3. Start the container
docker compose up
```

The API will be available at **http://localhost:8080**

### Useful Docker commands

```bash
# Run in background
docker compose up -d

# View logs
docker compose logs -f

# Stop the container
docker compose down

# Rebuild after code changes
docker compose up --build
```

---

## Run locally without Docker

> Requires Java 21 and Maven 3.6.3+ installed on your machine.

### Install Java 21 (Ubuntu)

```bash
sudo apt-get update
sudo apt-get install -y openjdk-21-jdk
java --version
```

### Install Maven (Ubuntu)

```bash
sudo apt-get install -y maven
mvn --version
```

### Start the application

```bash
cd chakray-api
mvn spring-boot:run
```

The API will be available at **http://localhost:8080**

---

## API Reference

Base URL: `http://localhost:8080`

---

### GET /users — List all users

Returns all users. `password` is never included in the response.

```
GET http://localhost:8080/users
```

**Response 200**
```json
[
  {
    "id": "a30095db-dae7-46d3-b712-e4e53451f79c",
    "email": "user1@mail.com",
    "name": "user1",
    "phone": "+1 55 555 555 55",
    "tax_id": "AARR990101XXX",
    "created_at": "01-01-2026 00:00",
    "addresses": [
      { "id": 1, "name": "workaddress", "street": "street No. 1", "country_code": "UK" },
      { "id": 2, "name": "homeaddress", "street": "street No. 2", "country_code": "AU" }
    ]
  }
]
```

---

### GET /users?sortedBy= — List users sorted

Accepted values: `email` · `id` · `name` · `phone` · `tax_id` · `created_at`

```
GET http://localhost:8080/users?sortedBy=email
GET http://localhost:8080/users?sortedBy=name
GET http://localhost:8080/users?sortedBy=tax_id
GET http://localhost:8080/users?sortedBy=created_at
```

---

### GET /users?filter= — List users filtered

Format: `field+operator+value`
In URL encoding, `+` = space, so `name+co+user` is parsed as `name co user`.

| Operator | Meaning | Example |
|----------|---------|---------|
| `co` | contains | `name+co+user` |
| `eq` | equals | `tax_id+eq+AARR990101XXX` |
| `sw` | starts with | `phone+sw+%2B1` |
| `ew` | ends with | `email+ew+mail.com` |

```
GET http://localhost:8080/users?filter=name+co+user
GET http://localhost:8080/users?filter=email+ew+mail.com
GET http://localhost:8080/users?filter=tax_id+eq+AARR990101XXX
GET http://localhost:8080/users?filter=phone+sw++1
```

You can combine both parameters:
```
GET http://localhost:8080/users?filter=name+co+user&sortedBy=email
```

---

### POST /users — Create a user

```
POST http://localhost:8080/users
Content-Type: application/json
```

**Request body**
```json
{
  "email": "newuser@mail.com",
  "name": "New User",
  "phone": "+52 55 123 456 78",
  "password": "mySecretPassword",
  "tax_id": "RABM850101ABC",
  "addresses": [
    {
      "id": 1,
      "name": "home",
      "street": "Main St. 42",
      "country_code": "MX"
    }
  ]
}
```

> `id` is optional — a UUID is generated automatically if omitted.
> `addresses` is optional.
> `password` is stored encrypted (AES-256) and never returned.

**Response 201**
```json
{
  "id": "93bb19a0-df9e-488a-8714-91b4132ac3a4",
  "email": "newuser@mail.com",
  "name": "New User",
  "phone": "+52 55 123 456 78",
  "tax_id": "RABM850101ABC",
  "created_at": "11-03-2026 22:11",
  "addresses": [...]
}
```

**Validation errors 400**
```json
{
  "errors": {
    "taxId": "Invalid RFC format. Expected: 3-4 letters + 6 digits (YYMMDD) + 3 alphanumeric chars",
    "phone": "Invalid phone number. Must contain exactly 10 digits."
  }
}
```

---

### PATCH /users/{id} — Update a user

Only the fields you send will be updated. All fields are optional.

```
PATCH http://localhost:8080/users/{id}
Content-Type: application/json
```

**Request body** (any subset of fields)
```json
{
  "name": "Updated Name",
  "email": "updated@mail.com"
}
```

**Response 200** — returns the full updated user object.

**Response 404**
```json
{ "error": "User not found" }
```

---

### DELETE /users/{id} — Delete a user

```
DELETE http://localhost:8080/users/{id}
```

**Response 204** — no body.

**Response 404**
```json
{ "error": "User not found" }
```

---

### POST /login — Authenticate

Uses `tax_id` (RFC) as the username.

```
POST http://localhost:8080/login
Content-Type: application/json
```

**Request body**
```json
{
  "tax_id": "AARR990101XXX",
  "password": "7c4a8d09ca3762af61e59520943dc26494f8941b"
}
```

> The default password for the 3 seed users is the SHA-1 string:
> `7c4a8d09ca3762af61e59520943dc26494f8941b`

**Response 200**
```json
{
  "success": true,
  "message": "Login successful",
  "user_id": "a30095db-dae7-46d3-b712-e4e53451f79c",
  "tax_id": "AARR990101XXX",
  "name": "user1",
  "email": "user1@mail.com"
}
```

**Response 401**
```json
{ "error": "Invalid credentials" }
```

---

## Seed Data

Three users are pre-loaded on startup:

| name | email | tax_id | password (plaintext sent to /login) |
|------|-------|--------|--------------------------------------|
| user1 | user1@mail.com | AARR990101XXX | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user2 | user2@mail.com | BBRR990202YYY | `7c4a8d09ca3762af61e59520943dc26494f8941b` |
| user3 | user3@mail.com | CCRR990303ZZZ | `7c4a8d09ca3762af61e59520943dc26494f8941b` |

---

## Validation Rules

### tax_id (RFC format)
- Pattern: `^[A-ZÑ&]{3,4}\d{6}[A-Z0-9]{3}$`
- 3–4 uppercase letters, followed by 6 digits (YYMMDD), followed by 3 alphanumeric chars.
- Examples: `AARR990101XXX`, `AAR990101XX1`
- Must be **unique** across all users.

### phone (AndresFormat)
- Core local number must be **exactly 10 digits**.
- Optional country code prefix: `+` followed by 1–3 digits (e.g. `+1`, `+52`, `+999`).
- Spaces and hyphens are allowed as separators.
- Valid examples: `5512345678` · `+1 55 555 555 55` · `+52-55-1234-5678`

---

## Running Tests

### With Docker (no Java or Maven required)

```bash
# Move into the project folder first
cd chakray-api

# Run all tests
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn test

# Run only controller tests (HTTP layer – MockMvc)
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn test -Dtest=UserControllerTest

# Run only service tests (business logic – SpringBootTest)
docker run --rm -v $(pwd):/app -w /app maven:3.9.6-eclipse-temurin-21 mvn test -Dtest=UserServiceTest
```

### With Maven installed locally

> Requires Java 21 and Maven 3.6.3+

```bash
# Run all tests
mvn test

# Run only controller tests
mvn test -Dtest=UserControllerTest

# Run only service tests
mvn test -Dtest=UserServiceTest
```

### Expected output

```
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Test class | Tests | Description |
|---|---|---|
| `UserControllerTest` | 8 | HTTP layer – endpoints, status codes, response body |
| `UserServiceTest` | 14 | Business logic – CRUD, filters, sorting, validations |

---

## Swagger UI

Interactive API documentation available at:

```
http://localhost:8080/swagger-ui.html
```

Raw OpenAPI JSON:

```
http://localhost:8080/api-docs
```

---

## Project Structure

```
chakray-api/
├── Dockerfile                  # Multi-stage build (Maven → JRE Alpine)
├── docker-compose.yml
├── pom.xml
└── src/
    ├── main/java/com/chakray/api/
    │   ├── ChakrayApiApplication.java
    │   ├── config/             OpenApiConfig.java
    │   ├── controller/         UserController.java · AuthController.java
    │   ├── dto/                CreateUserRequest · PatchUserRequest · LoginRequest/Response
    │   ├── exception/          GlobalExceptionHandler.java
    │   ├── model/              User.java · Address.java
    │   ├── service/            UserService.java · AuthService.java
    │   ├── util/               CryptoUtil.java (AES-256)
    │   └── validation/         @Rfc · @AndresPhone annotations + validators
    ├── main/resources/
    │   └── application.properties
    └── test/java/com/chakray/api/
        ├── UserControllerTest.java   (MockMvc – HTTP layer)
        └── UserServiceTest.java      (Spring context – business logic)
```
