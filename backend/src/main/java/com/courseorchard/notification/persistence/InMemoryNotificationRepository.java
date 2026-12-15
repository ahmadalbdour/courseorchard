package com.courseorchard.notification.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.notification.model.Notification;
import com.courseorchard.notification.repository.NotificationRepository;
import java.util.List;

public class InMemoryNotificationRepository extends InMemoryRepository<Notification>
        implements NotificationRepository {

    @Override
    public List<Notification> findByUser(long userId) {
        return items.values().stream().filter(n -> n.getUserId() == userId).toList();
    }
}
