package com.courseorchard.user.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Use cases about users: register, find, list; since Chapter 10 also passwords, login and roles. */
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    /** BCrypt reads at most 72 bytes; longer passwords would be cut silently. */
    public static final int MIN_PASSWORD = 8;
    public static final int MAX_PASSWORD = 72;

    private final UserRepository users;
    private final Clock clock;
    private final PasswordHasher hasher;
    private final LoginAttempts attempts;

    public UserService(UserRepository users, Clock clock) {
        this(users, clock, PasswordHasher.none());              // the console has no passwords
    }

    public UserService(UserRepository users, Clock clock, PasswordHasher hasher) {
        this.users = users;
        this.clock = clock;
        this.hasher = hasher;
        this.attempts = new LoginAttempts(clock);
    }

    /** Self-registration on the website: always a STUDENT. The role never comes from the request. */
    public User registerStudent(String fullName, String emailText, String rawPassword) {
        checkPassword(rawPassword);
        User user = register(fullName, emailText, Role.STUDENT);
        user.changePasswordHash(hasher.hash(rawPassword));
        return users.save(user);
    }

    /** Returns the user when email and password match; the same exception for every failure. */
    public User authenticate(String emailText, String rawPassword) {
        if (attempts.isBlocked(emailText)) {
            log.warn("Login blocked after too many failures for {}", forLog(emailText));
            throw new TooManyLoginAttemptsException();          // brute force: stop guessing
        }
        try {
            User user = check(emailText, rawPassword);
            attempts.succeeded(emailText);
            return user;
        } catch (LoginFailedException e) {
            attempts.failed(emailText);
            log.warn("Failed login for {}", forLog(emailText));
            throw e;
        }
    }

    private User check(String emailText, String rawPassword) {
        Email email;
        try {
            email = new Email(emailText);
        } catch (BusinessRuleException e) {
            throw new LoginFailedException();
        }
        User user = users.findByEmail(email).orElse(null);
        if (user == null || user.getPasswordHash() == null) {
            hasher.matches(rawPassword, timingHash());   // same slow work: the time must not reveal the email
            throw new LoginFailedException();
        }
        if (!hasher.matches(rawPassword, user.getPasswordHash())) {
            throw new LoginFailedException();
        }
        return user;
    }

    public User setPassword(long userId, String rawPassword) {
        checkPassword(rawPassword);
        User user = getUser(userId);
        user.changePasswordHash(hasher.hash(rawPassword));
        return users.save(user);
    }

    /** Only an admin may change roles, and not their own (they could lock everybody out). */
    public User changeRole(long actorId, long userId, Role newRole) {
        User actor = getUser(actorId);
        if (actor.getRole() != Role.ADMIN) {
            throw new BusinessRuleException(actor.getFullName() + " is not an admin");
        }
        if (actorId == userId) {
            throw new BusinessRuleException("admins cannot change their own role");
        }
        User user = getUser(userId);
        user.changeRole(newRole);
        return users.save(user);
    }

    private String timingHash;

    private String timingHash() {
        if (timingHash == null) {
            timingHash = hasher.hash("not-a-real-password");
        }
        return timingHash;
    }

    private static void checkPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD) {
            throw new BusinessRuleException("the password needs at least " + MIN_PASSWORD + " characters");
        }
        if (rawPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_PASSWORD) {
            throw new BusinessRuleException("the password can have at most " + MAX_PASSWORD + " bytes");
        }
    }

    public User register(String fullName, String emailText, Role role) {
        Email email = new Email(emailText);
        if (users.findByEmail(email).isPresent()) {
            throw new BusinessRuleException("email already registered: " + email);
        }
        User user = new User(fullName, email, role);
        user.markCreated(clock.instant());
        return users.save(user);
    }

    public User getUser(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User", id));
    }

    public List<User> allUsers() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(User::getFullName))
                .toList();
    }

    /** CWE-117: user text in a log line must not create new lines or fake entries (A9 review). */
    static String forLog(String text) {
        if (text == null) {
            return "null";
        }
        String oneLine = text.replaceAll("\\p{Cntrl}", "_");
        return oneLine.length() > 80 ? oneLine.substring(0, 80) + "..." : oneLine;
    }
}
