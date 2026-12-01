# BookSphere: Library Management System (backend)

REST API for a full-stack library app, built with Java 17 and Spring Boot. It manages books, authors, categories, users and loans, with JWT authentication and role-based access for readers and admins. The React frontend is in [Library-Management-System-Frontend](https://github.com/anupa87/Library-Management-System-Frontend).

![CI](https://github.com/anupa87/Library-Management-System-Backend/actions/workflows/ci.yml/badge.svg)

![Admin dashboard](https://raw.githubusercontent.com/anupa87/Library-Management-System-Frontend/main/docs/screenshots/admin-dashboard.png)

## Tech stack

- Java 17, Spring Boot 3.4 (Web, Data JPA, Security)
- PostgreSQL 16, Hibernate
- JWT (jjwt) for stateless authentication, BCrypt password hashing
- JUnit 5 and MockMvc tests on an in-memory H2 database
- Docker, docker compose, GitHub Actions

```
React frontend ──HTTP/JSON + JWT──► Spring Security filter chain ──► Controllers ──► Services ──► JPA repositories ──► PostgreSQL
                                     (JwtFilter, role rules)
```

## Access rules

| Who | Can |
| --- | --- |
| Anyone | browse books, authors and categories; sign up; log in |
| Reader | borrow and return books, see **their own** loans, view and edit **their own** profile |
| Admin | everything above, plus manage the catalogue and all users and loans |

Sign-up always creates a reader. Only a signed-in admin can create another admin, and the first admin comes from environment variables.

## Run it locally

Requires Docker.

```bash
cp .env.example .env              # then set your own passwords and JWT secret
docker compose up --build         # Postgres + API on http://localhost:8080
./scripts/seed-demo-data.sh       # optional: sample categories, authors and books
```

Then start the [frontend](https://github.com/anupa87/Library-Management-System-Frontend) and log in with `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

To work on the code, run only the database with `docker compose up db`, then run the app from your IDE or with `mvn spring-boot:run`, with the variables from `.env` set and `DB_USER=library`.

### Configuration

| Variable | Purpose |
| --- | --- |
| `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | signing key for tokens, at least 32 characters (required) |
| `CORS_ALLOWED_ORIGINS` | comma-separated frontend URLs (default `http://localhost:5173`) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | creates the first admin on startup if it doesn't exist |

## API

All routes are under `/api/v1`. Send `Authorization: Bearer <token>` from `POST /login`.

| Method | Path | Access |
| --- | --- | --- |
| POST | `/signup`, `/login` | public |
| GET | `/books`, `/books/{id}`, `/authors`, `/categories` | public |
| POST, PUT, DELETE | `/books`, `/authors`, `/categories` | admin |
| GET, POST | `/users` | admin |
| GET, PUT | `/users/{id}` | that user or admin |
| DELETE | `/users/{id}` | admin |
| POST | `/transactions/borrow` (body: `{ "bookId" }`) | signed in, borrows for the caller |
| GET | `/transactions` | own loans, or all for admins |
| PUT | `/transactions/{id}/return` | the borrower or admin |

Borrowing a book that's already on loan, or deleting a record that's still referenced (such as a book with loan history), returns `409 Conflict`.

## Tests

```bash
mvn verify
```

The tests check the access rules end to end: sign-up can't create an admin, a missing or invalid token gets `401`, readers can't manage users or books, and readers can only see or return their own loans. CI runs them on every push and pull request, then builds the Docker image.

## Background

I built this during a full-stack bootcamp in 2023 and finished it in 2026. That pass closed security gaps in sign-up and role checks, moved secrets to configuration, scoped loans to the borrower, upgraded Spring Boot, and added tests, CI and docker compose.
