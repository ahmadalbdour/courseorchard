# CourseOrchard API image (Chapter 11). Two stages: build with Maven + JDK, run with a JRE only.

# ---- stage 1: build the jar ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY pom.xml .
# download the dependencies first: this layer is reused until pom.xml changes
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline
COPY src ./src
# the tests run in CI (Chapter 11.7); the image only packages what CI has tested
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

# ---- stage 2: the image that runs ----
FROM eclipse-temurin:25-jre
WORKDIR /app
# never run as root inside the container
RUN groupadd --system courseorchard && useradd --system --gid courseorchard courseorchard
# curl, for the health check in docker-compose.yml (the JRE image does not include it)
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /src/target/courseorchard-api.jar app.jar
USER courseorchard
EXPOSE 8080
# use up to 75% of the container's memory limit for the heap
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
