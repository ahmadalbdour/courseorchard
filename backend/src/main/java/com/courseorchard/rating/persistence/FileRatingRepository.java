package com.courseorchard.rating.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.rating.model.CourseRating;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/** Ratings in ratings.csv. */
public class FileRatingRepository extends InMemoryRatingRepository {

    private static final List<String> HEADER = List.of("id", "courseId", "studentId", "stars", "comment", "createdAt");
    private final Path file;

    public FileRatingRepository(Path dataFolder) {
        this.file = dataFolder.resolve("ratings.csv");
        for (List<String> f : Csv.read(file)) {
            CourseRating r = new CourseRating(Long.parseLong(f.get(1)), Long.parseLong(f.get(2)),
                    Integer.parseInt(f.get(3)), f.get(4));
            r.assignId(Long.parseLong(f.get(0)));
            r.markCreated(Instant.parse(f.get(5)));
            restore(r);
        }
    }

    @Override
    public CourseRating save(CourseRating rating) {
        CourseRating saved = super.save(rating);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        Csv.write(file, HEADER, items.values().stream()
                .map(r -> List.of(String.valueOf(r.getId()), String.valueOf(r.getCourseId()),
                        String.valueOf(r.getStudentId()), String.valueOf(r.getStars()), r.getComment(),
                        String.valueOf(r.getCreatedAt())))
                .toList());
    }
}
