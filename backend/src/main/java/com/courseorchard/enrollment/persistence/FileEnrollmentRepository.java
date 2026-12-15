package com.courseorchard.enrollment.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/** Enrollments in enrollments.csv. The completed lessons are one field: 3;7;9 */
public class FileEnrollmentRepository extends InMemoryEnrollmentRepository {

    private static final List<String> HEADER = List.of("id", "studentId", "courseId", "status",
            "createdAt", "completedAt", "completedLessonIds");
    private final Path file;

    public FileEnrollmentRepository(Path dataFolder) {
        this.file = dataFolder.resolve("enrollments.csv");
        for (List<String> f : Csv.read(file)) {
            Enrollment e = new Enrollment(Long.parseLong(f.get(1)), Long.parseLong(f.get(2)));
            e.assignId(Long.parseLong(f.get(0)));
            e.markCreated(Instant.parse(f.get(4)));
            EnrollmentStatus status = EnrollmentStatus.valueOf(f.get(3));
            List<Long> done = Csv.parseIds(f.get(6));
            Instant completedAt = f.get(5).isEmpty() ? null : Instant.parse(f.get(5));
            // Rebuild the state through the normal behavior of Enrollment
            int total = status == EnrollmentStatus.COMPLETED ? done.size() : Integer.MAX_VALUE;
            done.forEach(lessonId -> e.completeLesson(lessonId, total, completedAt));
            if (status == EnrollmentStatus.CANCELLED) {
                e.cancel();
            }
            restore(e);
        }
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        Enrollment saved = super.save(enrollment);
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
                .map(e -> List.of(String.valueOf(e.getId()), String.valueOf(e.getStudentId()),
                        String.valueOf(e.getCourseId()), e.getStatus().name(), String.valueOf(e.getCreatedAt()),
                        e.getCompletedAt() == null ? "" : e.getCompletedAt().toString(),
                        Csv.ids(e.getCompletedLessonIds())))
                .toList();
        Csv.write(file, HEADER, rows);
    }
}
