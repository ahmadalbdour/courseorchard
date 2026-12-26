# CourseOrchard

An online learning platform, built step by step in the book *Console to Cloud*.
Students enroll in courses, finish lessons, take quizzes and practice with flashcards;
instructors publish courses; admins keep it running.

Today CourseOrchard is a console application. Later chapters add a MySQL database (Chapter 6),
a REST API with Spring Boot (Chapter 8), a React website (Chapter 9), security (Chapter 10)
and cloud deployment (Chapter 11). The architecture is planned so that each step only **adds**.

## Requirements

- JDK 21 or newer (the book uses Java 25)
- Maven 3.9 or newer

## Build, test and run

```
cd backend
mvn clean verify                       # compile, run the tests, build target/courseorchard.jar
java -jar target/courseorchard.jar         # data is saved in backend/data/
java -jar target/courseorchard.jar --memory   # nothing is saved
java -jar target/courseorchard.jar --db       # MySQL (see below)
```

## Running with MySQL (from v0.10)

1. Create the database and a user (once), as `root` in the MySQL client:
   ```sql
   CREATE DATABASE courseorchard;
   CREATE USER 'courseorchard'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL ON courseorchard.* TO 'courseorchard'@'localhost';
   ```
2. Give the program the connection details through environment variables (never in the code):
   ```
   set COURSEORCHARD_DB_URL=jdbc:mysql://localhost:3306/courseorchard
   set COURSEORCHARD_DB_USER=courseorchard
   set COURSEORCHARD_DB_PASSWORD=choose-a-password
   ```
3. `java -jar target/courseorchard.jar --db` creates the tables on the first run
   (`src/main/resources/db/migration/V1..V4`).

Integration tests use H2, a small database inside the test JVM, so `mvn verify` needs no server.

The test coverage report is in `backend/target/site/jacoco/index.html`.

## The website (React, from v2.0)

v1.0 had static pages (tag `v1.0`). Since v2.0 `frontend/` is a React + TypeScript app built with Vite.
Start the REST API first (next section), then, in a second terminal (Node.js 24 LTS):

```
cd frontend
npm install                 # once: downloads React, Vite, TypeScript ... into node_modules/
npm run dev                 # http://localhost:5173 ; /api is forwarded to Spring on 8080
npm test                    # Vitest + Testing Library
npm run build               # type check + production files in dist/
```

Log in with an account (v2.5). In development the sample users (leah@, oliver@, rose@, sara@,
walter@example.com) get the password you put in `COURSEORCHARD_DEMO_PASSWORD`; new visitors register as students.

## The REST API (from v1.5)

Spring Boot 4.2 serves the same services over HTTP. Flyway creates or updates the MySQL tables at start-up
(the `V*.sql` files of v0.10) and the sample data is added on the first run.

```
cd backend
mvn -DskipTests package
set COURSEORCHARD_DB_URL=jdbc:mysql://localhost:3306/courseorchard
set COURSEORCHARD_DB_USER=courseorchard
set COURSEORCHARD_DB_PASSWORD=<your password>
set COURSEORCHARD_JWT_SECRET=<at least 32 random characters>     # signs the login tokens (v2.5)
set COURSEORCHARD_DEMO_PASSWORD=<a password for the sample users>  # development only, optional
java -jar target/courseorchard-api.jar          # http://localhost:8080
```

Try it: `curl http://localhost:8080/api/v1/courses` (public). Everything else needs a token from
`POST /api/v1/auth/login` (or `/auth/register`), sent as `Authorization: Bearer <token>` (v2.5).
Errors always come back as `application/problem+json`. The console program (`target/courseorchard.jar`) still works.

## Project structure

```
backend/src/main/java/com/courseorchard/
  user/ course/ enrollment/ quiz/ practice/ rating/ learningpath/ notification/
      model/        entities and rules
      repository/   storage interfaces
      persistence/  in-memory, CSV-file, JDBC and JPA (MySQL) implementations
      service/      use cases
      web/          REST controllers and their JSON records (v1.5)
  common/           shared helpers and exceptions
  console/          the console user interface
  config/           Spring wiring: ServiceConfig, transactions, CORS, start-up data (v1.5)
  CourseOrchardApplication.java            the Spring Boot entry point (v1.5)
backend/src/main/resources/            db/migration (Flyway), application.yml
backend/src/test/java/com/courseorchard/   unit tests (JUnit 6, Mockito 5), web and JPA slices, API tests
frontend/src/                          api/ (typed API calls), components/, features/<area>/ (pages),
                                       hooks/, lib/, routes/, styles/ (the design system of v1.0)
```

## Versions

Every step of the book is a Git tag: `v0.1` ... `v0.9`, `v0.10` (MySQL, JDBC, transactions), `v1.0` (the first web pages),
`v1.5` (the Spring Boot REST API, JPA and Flyway),
`v2.0` (the React + TypeScript frontend),
`v2.5` (this version: passwords with BCrypt, login with JWT, roles, brute-force protection).

## Everything with Docker (from v3.0)

Docker Desktop (or Docker Engine with Compose v2) is the only requirement: no JDK, Node or MySQL
on your machine. Three containers: `db` (MySQL 8.4), `api` (Spring Boot on Java 25), `web`
(nginx with the React build, forwarding `/api` to `api`).

```
cp .env.example .env          # then choose your own secrets; .env never goes to Git
docker compose up -d --build  # first build takes a few minutes
docker compose ps             # all three "healthy" / "Up"
open http://localhost:8088
docker compose logs -f api    # follow the API's log
docker compose down           # stop; the data stays in the db-data volume
docker compose down -v        # stop and delete the data
```

## CI

`.github/workflows/ci.yml` runs on every push and pull request: the backend tests on JDK 25,
the frontend lint, tests, build and audit, then builds the three images and smoke-tests them.
Dependabot (`.github/dependabot.yml`) opens a pull request when a dependency has a new version.

## Production (AWS)

`deploy/docker-compose.prod.yml` is added on top of `docker-compose.yml`: Amazon RDS instead of
the `db` container, HTTPS with Caddy, no sample passwords. Step by step: [deploy/AWS.md](deploy/AWS.md).

## License

The code is under the [MIT License](LICENSE). It belongs to the book *Console to Cloud* by Ahmad Al Bdour; the text of the book is not covered by this license.
