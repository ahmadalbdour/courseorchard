package com.courseorchard.notification.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.notification.model.Notification;
import com.courseorchard.notification.repository.NotificationRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Notifications in the table notifications. */
public class JdbcNotificationRepository implements NotificationRepository {

    private static final String SELECT = "SELECT id, user_id, message, is_read, created_at FROM notifications";
    private final Jdbc jdbc;

    public JdbcNotificationRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Notification save(Notification n) {
        if (n.isNew()) {
            n.assignId(jdbc.insert("INSERT INTO notifications (user_id, message, is_read, created_at) "
                    + "VALUES (?, ?, ?, ?)", n.getUserId(), n.getMessage(), n.isRead(), n.getCreatedAt()));
        } else {
            jdbc.update("UPDATE notifications SET is_read = ? WHERE id = ?", n.isRead(), n.getId());
        }
        return n;
    }

    @Override
    public Optional<Notification> findById(long id) {
        return jdbc.queryOne(SELECT + " WHERE id = ?", JdbcNotificationRepository::map, id);
    }

    @Override
    public List<Notification> findByUser(long userId) {
        return jdbc.query(SELECT + " WHERE user_id = ? ORDER BY id", JdbcNotificationRepository::map, userId);
    }

    @Override
    public List<Notification> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", JdbcNotificationRepository::map);
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM notifications WHERE id = ?", id);
    }

    private static Notification map(ResultSet rs) throws SQLException {
        Notification n = new Notification(rs.getLong("user_id"), rs.getString("message"));
        n.assignId(rs.getLong("id"));
        if (rs.getTimestamp("created_at") != null) {
            n.markCreated(Jdbc.instant(rs, "created_at"));
        }
        if (rs.getBoolean("is_read")) {
            n.markRead();
        }
        return n;
    }
}
