package com.courseorchard.enrollment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.persistence.InMemoryEnrollmentRepository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Real in-memory repositories (fakes) + a fixed clock + a mock listener. No files, no console. */
class EnrollmentServiceTest {

    private final InMemoryUserRepository users = new InMemoryUserRepository();
    private final InMemoryCourseRepository courses = new InMemoryCourseRepository();
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-16T09:00:00Z"), ZoneOffset.UTC);
    private final EnrollmentListener listener = mock(EnrollmentListener.class);
    private EnrollmentService service;
    private User sara;
    private Course java;
    private Lesson first;
    private Lesson second;

    @BeforeEach
    void setUp() {
        service = new EnrollmentService(new InMemoryEnrollmentRepository(), courses, users, clock);
        service.addListener(listener);
        sara = users.save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT));
        java = new Course("Java from Zero", "Start here", Level.BEGINNER, 99);
        first = java.addLesson("Hello, Java", 15);
        second = java.addLesson("Variables", 20);
        java.publish();
        courses.save(java);
    }

    @Test
    void aStudentCanEnrollInAPublishedCourse() {
        Enrollment e = service.enroll(sara.getId(), java.getId());

        assertEquals(EnrollmentStatus.ACTIVE, e.getStatus());
        verify(listener).enrolled(e, java);              // the observers heard about it
    }

    @Test
    void aDraftCourseRefusesEnrollment() {
        Course draft = courses.save(new Course("Spring Boot", "Later", Level.ADVANCED, 99));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.enroll(sara.getId(), draft.getId()));

        assertEquals("'Spring Boot' is not open for enrollment", ex.getMessage());
        verify(listener, never()).enrolled(any(), any());
    }

    @Test
    void finishingTheLastLessonCompletesTheCourseAndNotifiesOnce() {
        Enrollment e = service.enroll(sara.getId(), java.getId());

        service.completeLesson(e.getId(), first.getId());
        service.completeLesson(e.getId(), second.getId());
        service.completeLesson(e.getId(), second.getId());     // again: no second "completed" event

        assertEquals(EnrollmentStatus.COMPLETED, service.getEnrollment(e.getId()).getStatus());
        verify(listener, times(1)).courseCompleted(any(), any());
        assertEquals("2/2 (100%)", service.progress(e.getId()).toString());
    }
}
