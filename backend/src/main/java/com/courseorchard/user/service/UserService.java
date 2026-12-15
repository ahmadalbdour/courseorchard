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

/** Use cases about users: register, find, list. */
public class UserService {

    private final UserRepository users;
    private final Clock clock;

    public UserService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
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
}
