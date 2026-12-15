package com.courseorchard.enrollment.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.jdbc.DataAccessException;
import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.common.jdbc.TestDatabase;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.JdbcCourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.JdbcUserRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcEnrollmentRepositoryTest {

    private JdbcEnrollmentRepository enrollments;
    private long saraId;
    private Course java;

    @BeforeEach
    void setUp() {
        Jdbc jdbc = new Jdbc(TestDatabase.create());
        JdbcUserRepository users = new JdbcUserRepository(jdbc);
        long roseId = users.save(new User("Rose Harper", new Email("rose@example.com"), Role.INSTRUCTOR)).getId();
        saraId = users.save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT)).getId();
        java = new Course("Java from Zero", "Start", Level.BEGINNER, roseId);
        java.addLesson("Hello, Java", 15);
        java.addLesson("Variables", 20);
        new JdbcCourseRepository(jdbc).save(java);
        enrollments = new JdbcEnrollmentRepository(jdbc);
    }

    @Test
    void finishedLessonsAndCompletionSurviveARoundTrip() {
        Enrollment e = enrollments.save(new Enrollment(saraId, java.getId()));
        Instant now = Instant.parse("2026-12-16T09:00:00Z");
        for (var lesson : java.getLessons()) {
            e.completeLesson(lesson.getId(), 2, now);
        }
        enrollments.save(e);

        Enrollment loaded = enrollments.findByStudentAndCourse(saraId, java.getId()).orElseThrow();

        assertEquals(EnrollmentStatus.COMPLETED, loaded.getStatus());
        assertEquals(2, loaded.getCompletedLessonIds().size());
        assertEquals(now, loaded.getCompletedAt());
    }

    @Test
    void theDatabaseRefusesASecondEnrollmentInTheSameCourse() {
        enrollments.save(new Enrollment(saraId, java.getId()));

        assertThrows(DataAccessException.class, () -> enrollments.save(new Enrollment(saraId, java.getId())));
    }
}
