package com.courseorchard.course.persistence;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.courseorchard.common.jdbc.DataAccessException;
import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.common.jdbc.TestDatabase;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.JdbcUserRepository;
import org.junit.jupiter.api.Test;

/** The same contract against a real SQL database (H2 in MySQL mode), plus what only a database adds. */
class JdbcCourseRepositoryTest extends CourseRepositoryContract {

    @Override
    protected void prepare() {
        Jdbc jdbc = new Jdbc(TestDatabase.create());
        User rose = new JdbcUserRepository(jdbc).save(
                new User("Rose Harper", new Email("rose@example.com"), Role.INSTRUCTOR));
        repository = new JdbcCourseRepository(jdbc);
        instructorId = rose.getId();
    }

    @Test
    void theDatabaseRefusesACourseOfAnUnknownInstructor() {
        Course orphan = new Course("Ghost Course", "summary", Level.BEGINNER, 999);

        DataAccessException e = assertThrows(DataAccessException.class, () -> repository.save(orphan));

        assertTrue(e.getMessage().toLowerCase().contains("fk_courses_instructor"));
    }
}
