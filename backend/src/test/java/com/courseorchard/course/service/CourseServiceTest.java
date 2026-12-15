package com.courseorchard.course.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourseServiceTest {

    private final InMemoryUserRepository users = new InMemoryUserRepository();
    private CourseService service;
    private User rose;
    private User oliver;

    @BeforeEach
    void setUp() {
        service = new CourseService(new InMemoryCourseRepository(), users, Clock.systemUTC());
        rose = users.save(new User("Rose Harper", new Email("rose@example.com"), Role.INSTRUCTOR));
        oliver = users.save(new User("Oliver Scott", new Email("oliver@example.com"), Role.INSTRUCTOR));
    }

    private Course published(String title) {
        Course c = service.createCourse(rose.getId(), title, "summary", Level.BEGINNER, BigDecimal.ZERO);
        service.addLesson(rose.getId(), c.getId(), "Lesson 1", 10);
        return service.publish(rose.getId(), c.getId());
    }

    @Test
    void twoCoursesCannotShareTheSameAddress() {
        published("Java from Zero");
        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> service.createCourse(
                rose.getId(), "Java from zero!", "again", Level.BEGINNER, BigDecimal.ZERO));
        assertEquals("a course with the address 'java-from-zero' already exists", e.getMessage());
    }

    @Test
    void onlyItsInstructorCanPublishACourse() {
        Course draft = service.createCourse(rose.getId(), "SQL & Databases", "tables", Level.BEGINNER, BigDecimal.ZERO);
        assertThrows(BusinessRuleException.class, () -> service.publish(oliver.getId(), draft.getId()));
    }

    @Test
    void suggestFindsPublishedCoursesByAnyTitleWord() {
        published("Java from Zero");
        published("Spring Boot with Java");
        published("SQL & Databases");

        List<String> titles = service.suggest("jav", 10).stream().map(Course::getTitle).toList();

        assertEquals(List.of("Java from Zero", "Spring Boot with Java"), titles);
    }
}
