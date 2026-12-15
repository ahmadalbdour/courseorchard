package com.courseorchard.course.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourseTest {

    private Course course;

    @BeforeEach                                   // a fresh course for every test
    void setUp() {
        course = new Course("Java from Zero", "Start here", Level.BEGINNER, 7);
    }

    @Test
    void aNewCourseIsADraft() {
        assertEquals(CourseStatus.DRAFT, course.getStatus());
    }

    @Test
    void cannotBePublishedWithoutLessons() {
        BusinessRuleException e = assertThrows(BusinessRuleException.class, course::publish);
        assertEquals("add at least one lesson before publishing", e.getMessage());
    }

    @Test
    void isPublishedOnceItHasALesson() {
        course.addLesson("Hello, Java", 15);
        course.publish();
        assertEquals(CourseStatus.PUBLISHED, course.getStatus());
    }

    @Test
    void itsInstructorAndAnAdminMayEditIt() {
        assertDoesNotThrow(() -> course.requireEditableBy(user(7, Role.INSTRUCTOR)));
        assertDoesNotThrow(() -> course.requireEditableBy(user(1, Role.ADMIN)));
    }

    @Test
    void anotherInstructorMayNot() {
        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> course.requireEditableBy(user(8, Role.INSTRUCTOR)));
        assertEquals("only the instructor of 'Java from Zero' can change it", e.getMessage());
    }

    private static User user(long id, Role role) {
        User u = new User("Test User", new Email("u" + id + "@example.com"), role);
        u.assignId(id);
        return u;
    }
}
