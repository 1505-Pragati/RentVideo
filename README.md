# RentVideo API

A Spring Boot REST API for user registration and video catalog management. The application stores data in MySQL and uses HTTP Basic authentication with BCrypt password hashing.

## Requirements

- Java 17 or newer
- MySQL 8.0 or newer

## MySQL setup

On Ubuntu, install and start the MySQL service:

```bash
sudo apt update
sudo apt install mysql-server
sudo systemctl enable --now mysql
sudo mysql
```

In the MySQL prompt, create a database and application user:

```sql
CREATE DATABASE rentvideo CHARACTER SET utf8mb4;
CREATE USER 'rentvideo_app'@'localhost' IDENTIFIED BY 'replace-with-a-strong-password';
GRANT ALL PRIVILEGES ON rentvideo.* TO 'rentvideo_app'@'localhost';
```

Exit the MySQL prompt with `exit`.

Set the connection password in the environment; credentials are not stored in the project:

```bash
export DB_PASSWORD='replace-with-the-password-you-set'
```

The default connection is `jdbc:mysql://localhost:3306/rentvideo` with username `rentvideo_app`. Override `DB_URL` and `DB_USERNAME` if your MySQL setup differs.

On this machine, the database and app account are already configured. Generated local DB and bootstrap admin credentials are stored in the ignored, owner-only `.env` file. Load them before starting the app:

```bash
set -a
. ./.env
set +a
./gradlew bootRun
```

## Create the initial administrator

Public registration defaults to `CUSTOMER`; unauthenticated callers cannot assign themselves `ADMIN`. To create the first administrator, configure the bootstrap account before starting the application:

```bash
export BOOTSTRAP_ADMIN_ENABLED=true
export BOOTSTRAP_ADMIN_EMAIL='admin@example.com'
export BOOTSTRAP_ADMIN_PASSWORD='choose-a-strong-unique-password'
export BOOTSTRAP_ADMIN_FIRST_NAME='Video'
export BOOTSTRAP_ADMIN_LAST_NAME='Administrator'
```

The account is created only if its email is not already registered. Its password is encoded with BCrypt. Once logged in, an ADMIN can also register another ADMIN through `POST /api/auth/register` by including `"role": "ADMIN"` and authenticating with the existing admin's Basic Auth credentials. Do not commit credentials or use example passwords outside local development.

## Run and test

```bash
./gradlew bootRun
```

The API listens on `http://localhost:8080`. OpenAPI documentation is available at `http://localhost:8080/swagger-ui/index.html`. Basic Auth sends credentials with each request; use HTTPS outside local development.

Tests use an in-memory H2 database and do not require a MySQL server:

```bash
./gradlew test
```

## Endpoints

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public for CUSTOMER; ADMIN Basic Auth for ADMIN | Register a user |
| POST | `/api/auth/login` | Basic Auth | Verify credentials and return the authenticated user |
| GET | `/api/videos/available` | CUSTOMER or ADMIN | List available videos |
| GET | `/api/videos` | ADMIN | List all videos |
| GET | `/api/videos/{id}` | ADMIN | Get a video |
| POST | `/api/videos` | ADMIN | Create a video |
| PUT | `/api/videos/{id}` | ADMIN | Replace video details |
| DELETE | `/api/videos/{id}` | ADMIN | Delete a video |

Use the registered email as the Basic Auth username. For example:

```bash
curl -u 'customer@example.com' http://localhost:8080/api/videos/available
```

With `curl`, providing only the username prompts for the password. Registration JSON uses `email`, `password`, `firstName`, and `lastName`; `role` may be omitted or set to `CUSTOMER`. Assigning `ADMIN` without ADMIN Basic Auth returns `403 Forbidden`.

Invalid input returns `400`, missing videos return `404`, duplicate email returns `409`, and unauthorized/forbidden requests return `401`/`403`.
