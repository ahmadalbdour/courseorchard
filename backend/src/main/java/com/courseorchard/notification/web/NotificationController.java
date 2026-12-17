package com.courseorchard.notification.web;

import com.courseorchard.notification.service.NotificationService;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    public record NotificationView(long id, String message, boolean read, Instant createdAt) { }

    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    // GET /api/v1/me/notifications  (newest first, as the service returns them)
    @GetMapping("/api/v1/me/notifications")
    public List<NotificationView> inbox(@RequestHeader("X-User-Id") long userId) {
        return notifications.inbox(userId).stream()
                .map(n -> new NotificationView(n.getId(), n.getMessage(), n.isRead(), n.getCreatedAt()))
                .toList();
    }
}
