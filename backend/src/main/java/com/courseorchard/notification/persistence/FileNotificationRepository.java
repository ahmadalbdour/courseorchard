package com.courseorchard.notification.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.notification.model.Notification;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/** Notifications in notifications.csv. */
public class FileNotificationRepository extends InMemoryNotificationRepository {

    private static final List<String> HEADER = List.of("id", "userId", "message", "read", "createdAt");
    private final Path file;

    public FileNotificationRepository(Path dataFolder) {
        this.file = dataFolder.resolve("notifications.csv");
        for (List<String> f : Csv.read(file)) {
            Notification n = new Notification(Long.parseLong(f.get(1)), f.get(2));
            n.assignId(Long.parseLong(f.get(0)));
            n.markCreated(Instant.parse(f.get(4)));
            if (Boolean.parseBoolean(f.get(3))) {
                n.markRead();
            }
            restore(n);
        }
    }

    @Override
    public Notification save(Notification notification) {
        Notification saved = super.save(notification);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        List<List<String>> rows = items.values().stream()
                .map(n -> List.of(String.valueOf(n.getId()), String.valueOf(n.getUserId()), n.getMessage(),
                        String.valueOf(n.isRead()), String.valueOf(n.getCreatedAt())))
                .toList();
        Csv.write(file, HEADER, rows);
    }
}
