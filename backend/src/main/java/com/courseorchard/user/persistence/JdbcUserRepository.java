package com.courseorchard.user.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Users in the MySQL table users. */
public class JdbcUserRepository implements UserRepository {

    private static final String SELECT = "SELECT id, full_name, email, role, created_at, password_hash FROM users";
    private final Jdbc jdbc;

    public JdbcUserRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public User save(User user) {
        if (user.isNew()) {
            long id = jdbc.insert("INSERT INTO users (full_name, email, role, created_at, password_hash) "
                            + "VALUES (?, ?, ?, ?, ?)",
                    user.getFullName(), user.getEmail().value(), user.getRole(), user.getCreatedAt(),
                    user.getPasswordHash());
            user.assignId(id);
        } else {
            jdbc.update("UPDATE users SET full_name = ?, role = ?, password_hash = ? WHERE id = ?",
                    user.getFullName(), user.getRole(), user.getPasswordHash(), user.getId());
        }
        return user;
    }

    @Override
    public Optional<User> findById(long id) {
        return jdbc.queryOne(SELECT + " WHERE id = ?", JdbcUserRepository::map, id);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jdbc.queryOne(SELECT + " WHERE email = ?", JdbcUserRepository::map, email.value());
    }

    @Override
    public List<User> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", JdbcUserRepository::map);
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    private static User map(ResultSet rs) throws SQLException {
        User user = new User(rs.getString("full_name"), new Email(rs.getString("email")),
                Role.valueOf(rs.getString("role")));
        user.assignId(rs.getLong("id"));
        if (rs.getTimestamp("created_at") != null) {
            user.markCreated(Jdbc.instant(rs, "created_at"));
        }
        user.restorePasswordHash(rs.getString("password_hash"));
        return user;
    }
}
