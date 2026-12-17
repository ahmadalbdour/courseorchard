package com.courseorchard.course.persistence;

import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.JpaUserRepository;
import com.courseorchard.user.persistence.UserJpaRepository;
import com.courseorchard.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * The fourth implementation runs the SAME contract as memory, files and JDBC (4.6, 6.10).
 * @DataJpaTest starts only JPA, Flyway and the database: no web, no services.
 * The adapters are Spring beans here, exactly as in ServiceConfig: their @Transactional only works on beans.
 */
@DataJpaTest(properties = "spring.datasource.url=jdbc:h2:mem:jpa-contract;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)    // keep our H2 + Flyway
@ActiveProfiles("test")
@Import(JpaCourseRepositoryTest.Adapters.class)
class JpaCourseRepositoryTest extends CourseRepositoryContract {

    @TestConfiguration
    static class Adapters {
        @Bean
        CourseRepository courseRepository(CourseJpaRepository jpa) {
            return new JpaCourseRepository(jpa);
        }

        @Bean
        UserRepository userRepository(UserJpaRepository jpa) {
            return new JpaUserRepository(jpa);
        }
    }

    @Autowired
    CourseRepository courses;

    @Autowired
    UserRepository users;

    @Autowired
    JdbcTemplate sql;

    @Override
    protected void prepare() {
        // the contract's test methods live in a parent class without @Transactional: nothing rolls back,
        // so every test starts by emptying the tables it uses
        sql.update("DELETE FROM course_prerequisites");
        sql.update("DELETE FROM lessons");
        sql.update("DELETE FROM courses");
        sql.update("DELETE FROM users");
        User rose = users.save(new User("Rose Harper", new Email("rose@example.com"), Role.INSTRUCTOR));
        repository = courses;
        instructorId = rose.getId();
    }
}
