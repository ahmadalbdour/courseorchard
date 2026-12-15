package com.courseorchard.enrollment.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.courseorchard.common.jdbc.Database;
import com.courseorchard.common.jdbc.TestDatabase;
import com.courseorchard.console.JdbcStorage;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.service.EnrollmentListener;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import java.time.Clock;
import org.junit.jupiter.api.Test;

/** The real EnrollmentService on a real (H2) database: enrolling is all or nothing. */
class EnrollmentTransactionTest {

    @Test
    void ifAListenerFailsTheEnrollmentIsNotSaved() {
        Database database = TestDatabase.create();
        JdbcStorage storage = new JdbcStorage(database);
        long rose = storage.users().save(new User("Rose Harper", new Email("rose@example.com"),
                Role.INSTRUCTOR)).getId();
        long sara = storage.users().save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT)).getId();
        Course java = new Course("Java from Zero", "Start", Level.BEGINNER, rose);
        java.addLesson("Hello, Java", 15);
        java.publish();
        storage.courses().save(java);

        EnrollmentService service = new EnrollmentService(storage.enrollments(), storage.courses(),
                storage.users(), Clock.systemUTC(), storage.transactions());
        service.addListener(new EnrollmentListener() {
            @Override
            public void enrolled(Enrollment enrollment, Course course) {
                throw new IllegalStateException("notification table is down");
            }
        });

        assertThrows(IllegalStateException.class, () -> service.enroll(sara, java.getId()));

        assertTrue(storage.enrollments().findByStudent(sara).isEmpty());     // rolled back
        assertEquals(0, storage.enrollments().findAll().size());
    }
}
