package com.courseorchard.notification.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.notification.model.Notification;
import java.util.List;

public interface NotificationRepository extends Repository<Notification> {

    List<Notification> findByUser(long userId);
}
