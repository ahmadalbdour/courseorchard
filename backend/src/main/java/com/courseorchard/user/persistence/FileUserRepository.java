package com.courseorchard.user.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/** Same as the in-memory repository, plus: loads users.csv at start and rewrites it after each change. */
public class FileUserRepository extends InMemoryUserRepository {

    private static final List<String> HEADER = List.of("id", "fullName", "email", "role", "createdAt");
    private final Path file;

    public FileUserRepository(Path dataFolder) {
        this.file = dataFolder.resolve("users.csv");
        for (List<String> f : Csv.read(file)) {
            User user = new User(f.get(1), new Email(f.get(2)), Role.valueOf(f.get(3)));
            user.assignId(Long.parseLong(f.get(0)));
            user.markCreated(Instant.parse(f.get(4)));
            restore(user);
        }
    }

    @Override
    public User save(User user) {
        User saved = super.save(user);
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
                .map(u -> List.of(String.valueOf(u.getId()), u.getFullName(), u.getEmail().value(),
                                  u.getRole().name(), String.valueOf(u.getCreatedAt())))
                .toList();
        Csv.write(file, HEADER, rows);
    }
}
