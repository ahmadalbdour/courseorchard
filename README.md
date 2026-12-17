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
mvn clean verify                       # compile, run 52 tests, build target/courseorchard.jar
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

## The website (from v1.0)

```
cd frontend
jwebserver -p 8000          # the small web server that comes with the JDK (18+)
```

Open http://127.0.0.1:8000/ . The pages read JSON from `frontend/mock-api/v1`, shaped exactly like the
future REST API; Chapter 8 switches `BASE_URL` in `frontend/js/api.js` to the real server.
Opening `index.html` as a file does not work: browsers only load JavaScript modules over HTTP.

## Project structure

```
backend/src/main/java/com/courseorchard/
  user/ course/ enrollment/ quiz/ practice/ rating/ learningpath/ notification/
      model/        entities and rules
      repository/   storage interfaces
      persistence/  in-memory, CSV-file and JDBC (MySQL) implementations
      service/      use cases
  common/           shared helpers and exceptions
  console/          the console user interface
backend/src/test/java/com/courseorchard/   unit tests (JUnit 6, Mockito 5)
frontend/                              HTML pages, css/ (design system), js/, mock-api/
```

## Versions

Every step of the book is a Git tag: `v0.1` ... `v0.9`, `v0.10` (MySQL, JDBC, transactions), `v1.0` (this version: the first web pages).
