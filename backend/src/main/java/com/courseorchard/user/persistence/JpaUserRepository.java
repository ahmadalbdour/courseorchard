package com.courseorchard.user.persistence;

import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

/** The fourth UserRepository (memory, files, JDBC, now JPA): translates between User and UserEntity. */
@Transactional
public class JpaUserRepository implements UserRepository {

    private final UserJpaRepository jpa;

    public JpaUserRepository(UserJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public User save(User user) {
        UserEntity e = user.isNew() ? new UserEntity() : jpa.findById(user.getId()).orElseGet(UserEntity::new);
        e.fullName = user.getFullName();
        e.email = user.getEmail().value();
        e.role = user.getRole().name();
        e.createdAt = user.getCreatedAt();
        e.passwordHash = user.getPasswordHash();
        UserEntity saved = jpa.save(e);
        if (user.isNew()) {
            user.assignId(saved.id);
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(long id) {
        return jpa.findById(id).map(JpaUserRepository::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(Email email) {
        return jpa.findByEmail(email.value()).map(JpaUserRepository::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return jpa.findAll().stream().map(JpaUserRepository::toDomain).toList();
    }

    @Override
    public void deleteById(long id) {
        jpa.deleteById(id);
    }

    static User toDomain(UserEntity e) {
        User user = new User(e.fullName, new Email(e.email), Role.valueOf(e.role));
        user.assignId(e.id);
        if (e.createdAt != null) {
            user.markCreated(e.createdAt);
        }
        user.restorePasswordHash(e.passwordHash);
        return user;
    }
}
