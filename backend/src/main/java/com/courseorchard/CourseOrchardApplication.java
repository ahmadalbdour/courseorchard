package com.courseorchard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Chapter 8: the second entry point. ConsoleApp still works; this one serves the same services over HTTP.
 * Run: mvn spring-boot:run   or   java -jar target/courseorchard-api.jar
 */
@SpringBootApplication
public class CourseOrchardApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseOrchardApplication.class, args);
    }
}
