package com.courseorchard.course.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.CourseStatus;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.repository.CourseRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Courses in three tables: courses, lessons and course_prerequisites.
 * Saving a course writes all three in ONE transaction.
 */
public class JdbcCourseRepository implements CourseRepository {

    private static final String SELECT = "SELECT id, title, summary, level, instructor_id, status, price, created_at "
            + "FROM courses";
    private final Jdbc jdbc;

    public JdbcCourseRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Course save(Course course) {
        jdbc.inTransaction(() -> {
            if (course.isNew()) {
                long id = jdbc.insert("INSERT INTO courses (title, slug, summary, level, instructor_id, status, price, "
                                + "created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        course.getTitle(), course.getSlug(), course.getSummary(), course.getLevel(),
                        course.getInstructorId(), course.getStatus(), course.getPrice(), course.getCreatedAt());
                course.assignId(id);
            } else {
                jdbc.update("UPDATE courses SET title = ?, slug = ?, summary = ?, level = ?, status = ?, price = ? "
                                + "WHERE id = ?",
                        course.getTitle(), course.getSlug(), course.getSummary(), course.getLevel(),
                        course.getStatus(), course.getPrice(), course.getId());
            }
            for (Lesson lesson : course.getLessons()) {
                if (lesson.isNew()) {
                    lesson.assignId(jdbc.insert("INSERT INTO lessons (course_id, position, title, duration_minutes) "
                                    + "VALUES (?, ?, ?, ?)",
                            course.getId(), lesson.getPosition(), lesson.getTitle(), lesson.getDurationMinutes()));
                } else {
                    jdbc.update("UPDATE lessons SET title = ?, duration_minutes = ? WHERE id = ?",
                            lesson.getTitle(), lesson.getDurationMinutes(), lesson.getId());
                }
            }
            jdbc.update("DELETE FROM course_prerequisites WHERE course_id = ?", course.getId());
            for (long required : course.getPrerequisiteIds()) {
                jdbc.update("INSERT INTO course_prerequisites (course_id, required_course_id) VALUES (?, ?)",
                        course.getId(), required);
            }
        });
        return course;
    }

    @Override
    public Optional<Course> findById(long id) {
        return load(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Optional<Course> findBySlug(String slug) {
        return load(SELECT + " WHERE slug = ?", slug).stream().findFirst();
    }

    @Override
    public List<Course> findByInstructor(long instructorId) {
        return load(SELECT + " WHERE instructor_id = ? ORDER BY id", instructorId);
    }

    @Override
    public List<Course> findAll() {
        return load(SELECT + " ORDER BY id");
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM courses WHERE id = ?", id);     // lessons and prerequisites: ON DELETE CASCADE
    }

    /** Reads the course rows, then their lessons and prerequisites, and rebuilds each Course through its rules. */
    private List<Course> load(String sql, Object... params) {
        record Row(long id, String title, String summary, Level level, long instructorId, CourseStatus status,
                   java.math.BigDecimal price, java.time.Instant createdAt) {
        }
        List<Row> rows = jdbc.query(sql, rs -> new Row(rs.getLong("id"), rs.getString("title"),
                rs.getString("summary"), Level.valueOf(rs.getString("level")), rs.getLong("instructor_id"),
                CourseStatus.valueOf(rs.getString("status")), rs.getBigDecimal("price"),
                Jdbc.instant(rs, "created_at")), params);
        List<Course> result = new ArrayList<>();
        for (Row r : rows) {
            Course course = new Course(r.title(), r.summary(), r.level(), r.instructorId());
            course.assignId(r.id());
            course.changePrice(r.price());
            if (r.createdAt() != null) {
                course.markCreated(r.createdAt());
            }
            jdbc.query("SELECT id, title, duration_minutes FROM lessons WHERE course_id = ? ORDER BY position",
                    rs -> {
                        Lesson lesson = course.addLesson(rs.getString("title"), rs.getInt("duration_minutes"));
                        lesson.assignId(rs.getLong("id"));
                        return lesson;
                    }, r.id());
            jdbc.query("SELECT required_course_id FROM course_prerequisites WHERE course_id = ?",
                    rs -> rs.getLong(1), r.id()).forEach(course::addPrerequisite);
            if (r.status() == CourseStatus.PUBLISHED) {
                course.publish();
            } else if (r.status() == CourseStatus.ARCHIVED) {
                course.archive();
            }
            result.add(course);
        }
        return result;
    }
}
