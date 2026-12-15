package com.courseorchard.course.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.CourseStatus;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.repository.CourseRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The promises of CourseRepository (4.6, Liskov), written ONCE.
 * Every implementation runs the same tests by extending this class.
 */
abstract class CourseRepositoryContract {

    protected CourseRepository repository;
    protected long instructorId;

    /** Each implementation provides a fresh repository and an existing instructor id. */
    protected abstract void prepare();

    @BeforeEach
    void setUp() {
        prepare();
    }

    private Course newCourse(String title) {
        Course course = new Course(title, "summary", Level.BEGINNER, instructorId);
        course.changePrice(new BigDecimal("19.99"));
        return course;
    }

    @Test
    void savingANewCourseGivesItAndItsLessonsIds() {
        Course course = newCourse("Java from Zero");
        course.addLesson("Hello, Java", 15);

        repository.save(course);

        assertNotNull(course.getId());
        assertNotNull(course.getLessons().get(0).getId());
    }

    @Test
    void aSavedCourseComesBackWithLessonsPrerequisitesAndStatus() {
        Course basics = repository.save(newCourse("Java from Zero"));
        Course sql = newCourse("SQL & Databases");
        sql.addLesson("Tables", 20);
        sql.addLesson("SELECT", 25);
        sql.addPrerequisite(basics.getId());
        sql.publish();
        repository.save(sql);

        Course loaded = repository.findBySlug("sql-databases").orElseThrow();

        assertEquals("SQL & Databases", loaded.getTitle());
        assertEquals(CourseStatus.PUBLISHED, loaded.getStatus());
        assertEquals(List.of("Tables", "SELECT"), loaded.getLessons().stream().map(l -> l.getTitle()).toList());
        assertEquals(45, loaded.totalMinutes());
        assertEquals(java.util.Set.of(basics.getId()), loaded.getPrerequisiteIds());
        assertEquals(0, new BigDecimal("19.99").compareTo(loaded.getPrice()));
    }

    @Test
    void changesAreSavedAgain() {
        Course course = repository.save(newCourse("Java from Zero"));
        course.addLesson("Hello, Java", 15);
        course.publish();

        repository.save(course);

        Course loaded = repository.findById(course.getId()).orElseThrow();
        assertEquals(CourseStatus.PUBLISHED, loaded.getStatus());
        assertEquals(1, loaded.getLessons().size());
    }

    @Test
    void findByInstructorAndDelete() {
        Course a = repository.save(newCourse("Java from Zero"));
        repository.save(newCourse("SQL & Databases"));

        assertEquals(2, repository.findByInstructor(instructorId).size());
        repository.deleteById(a.getId());
        assertTrue(repository.findById(a.getId()).isEmpty());
        assertEquals(1, repository.findAll().size());
    }
}
