package com.courseorchard.user.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.util.Optional;

public class InMemoryUserRepository extends InMemoryRepository<User> implements UserRepository {

    @Override
    public Optional<User> findByEmail(Email email) {
        return items.values().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst();
    }
}
