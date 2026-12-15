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
mvn clean verify                       # compile, run 37 tests, build target/courseorchard.jar
java -jar target/courseorchard.jar         # data is saved in backend/data/
java -jar target/courseorchard.jar --memory   # nothing is saved
```

The test coverage report is in `backend/target/site/jacoco/index.html`.

## Project structure

```
backend/src/main/java/com/courseorchard/
  user/ course/ enrollment/ quiz/ practice/ rating/ learningpath/ notification/
      model/        entities and rules
      repository/   storage interfaces
      persistence/  in-memory and CSV-file implementations
      service/      use cases
  common/           shared helpers and exceptions
  console/          the console user interface
backend/src/test/java/com/courseorchard/   unit tests (JUnit 6, Mockito 5)
```

## Versions

Every step of the book is a Git tag: `v0.1` ... `v0.8`, `v0.9` (this version: Maven, tests, README).
