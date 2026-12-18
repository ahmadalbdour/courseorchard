package com.courseorchard.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.config.BcryptPasswordHasher;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import com.courseorchard.user.service.LoginAttempts;
import com.courseorchard.user.service.LoginFailedException;
import com.courseorchard.user.service.TooManyLoginAttemptsException;
import com.courseorchard.user.service.UserService;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Passwords and roles, without Spring: plain JUnit with the real BCrypt hasher. */
class UserServiceSecurityTest {

    private final UserService users = new UserService(new InMemoryUserRepository(), Clock.systemUTC(),
            new BcryptPasswordHasher(new BCryptPasswordEncoder()));

    @Test
    void thePasswordIsStoredOnlyAsAHash() {
        User sara = users.registerStudent("Sara Fox", "sara@example.com", "correct-horse-1");

        assertNotEquals("correct-horse-1", sara.getPasswordHash());
        assertEquals("$2a$10$", sara.getPasswordHash().substring(0, 7));     // BCrypt, cost 10
        assertEquals(Role.STUDENT, sara.getRole());
    }

    @Test
    void theSamePasswordGivesADifferentHashEachTime() {
        User a = users.registerStudent("Sara Fox", "a@example.com", "same-password-1");
        User b = users.registerStudent("Oliver King", "b@example.com", "same-password-1");

        assertNotEquals(a.getPasswordHash(), b.getPasswordHash());           // a random salt in each hash
    }

    @Test
    void loginChecksThePassword() {
        users.registerStudent("Sara Fox", "sara@example.com", "correct-horse-1");

        assertEquals("Sara Fox", users.authenticate("SARA@example.com", "correct-horse-1").getFullName());
        assertThrows(LoginFailedException.class, () -> users.authenticate("sara@example.com", "wrong-horse-1"));
        assertThrows(LoginFailedException.class, () -> users.authenticate("nobody@example.com", "x"));
    }

    @Test
    void passwordsMustBe8To72Bytes() {
        assertThrows(BusinessRuleException.class, () -> users.registerStudent("Sara Fox", "s@example.com", "short"));
        assertThrows(BusinessRuleException.class,
                () -> users.registerStudent("Sara Fox", "t@example.com", "x".repeat(73)));
    }

    @Test
    void onlyAnAdminChangesRolesAndNotTheirOwn() {
        User admin = users.register("Leah Harper", "leah@example.com", Role.ADMIN);
        User sara = users.registerStudent("Sara Fox", "sara@example.com", "correct-horse-1");

        assertThrows(BusinessRuleException.class, () -> users.changeRole(sara.getId(), sara.getId(), Role.ADMIN));
        assertThrows(BusinessRuleException.class, () -> users.changeRole(admin.getId(), admin.getId(), Role.STUDENT));
        assertEquals(Role.INSTRUCTOR, users.changeRole(admin.getId(), sara.getId(), Role.INSTRUCTOR).getRole());
    }

    @Test
    void afterFiveWrongPasswordsEvenTheRightOneIsRefused() {
        users.registerStudent("Sara Fox", "sara@example.com", "correct-horse-1");
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            assertThrows(LoginFailedException.class, () -> users.authenticate("sara@example.com", "guess"));
        }

        assertThrows(TooManyLoginAttemptsException.class,
                () -> users.authenticate("sara@example.com", "correct-horse-1"));
    }
}
