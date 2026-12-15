package com.courseorchard.notification.service;

import com.courseorchard.common.NotFoundException;
import com.courseorchard.notification.model.Notification;
import com.courseorchard.notification.repository.NotificationRepository;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Keeps notifications for each user and emails them in the background,
 * so the user never waits for the mail server.
 */
public class NotificationService implements AutoCloseable {

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final EmailSender emailSender;
    private final ExecutorService background;
    private final Clock clock;

    public NotificationService(NotificationRepository notifications, UserRepository users,
                               EmailSender emailSender, ExecutorService background, Clock clock) {
        this.notifications = notifications;
        this.users = users;
        this.emailSender = emailSender;
        this.background = background;
        this.clock = clock;
    }

    /** Saves the notification now (fast) and sends the email on another thread (slow). */
    public Notification notify(long userId, String message) {
        User user = users.findById(userId).orElseThrow(() -> new NotFoundException("User", userId));
        Notification notification = new Notification(userId, message);
        notification.markCreated(clock.instant());
        notifications.save(notification);
        String to = user.getEmail().value();
        background.submit(() -> emailSender.send(to, "CourseOrchard", message));
        return notification;
    }

    /** Newest first. */
    public List<Notification> inbox(long userId) {
        return notifications.findByUser(userId).stream()
                .sorted(Comparator.comparing(Notification::getCreatedAt).reversed())
                .toList();
    }

    public long unreadCount(long userId) {
        return notifications.findByUser(userId).stream().filter(n -> !n.isRead()).count();
    }

    public void markAllRead(long userId) {
        for (Notification n : notifications.findByUser(userId)) {
            if (!n.isRead()) {
                n.markRead();
                notifications.save(n);
            }
        }
    }

    /** Waits (a little) for emails still being sent, then stops the background threads. */
    @Override
    public void close() {
        background.shutdown();
        try {
            if (!background.awaitTermination(5, TimeUnit.SECONDS)) {
                background.shutdownNow();
            }
        } catch (InterruptedException e) {
            background.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
