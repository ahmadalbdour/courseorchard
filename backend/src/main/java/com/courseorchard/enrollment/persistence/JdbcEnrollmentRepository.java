package com.courseorchard.enrollment.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Enrollments in the tables enrollments and enrollment_completed_lessons. */
public class JdbcEnrollmentRepository implements EnrollmentRepository {

    private static final String SELECT = "SELECT id, student_id, course_id, status, created_at, completed_at "
            + "FROM enrollments";
    private final Jdbc jdbc;

    public JdbcEnrollmentRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Enrollment save(Enrollment e) {
        jdbc.inTransaction(() -> {
            if (e.isNew()) {
                e.assignId(jdbc.insert("INSERT INTO enrollments (student_id, course_id, status, created_at, "
                                + "completed_at) VALUES (?, ?, ?, ?, ?)",
                        e.getStudentId(), e.getCourseId(), e.getStatus(), e.getCreatedAt(), e.getCompletedAt()));
            } else {
                jdbc.update("UPDATE enrollments SET status = ?, completed_at = ? WHERE id = ?",
                        e.getStatus(), e.getCompletedAt(), e.getId());
            }
            jdbc.update("DELETE FROM enrollment_completed_lessons WHERE enrollment_id = ?", e.getId());
            int seq = 0;
            for (long lessonId : e.getCompletedLessonIds()) {
                jdbc.update("INSERT INTO enrollment_completed_lessons (enrollment_id, lesson_id, seq) VALUES (?, ?, ?)",
                        e.getId(), lessonId, seq++);
            }
        });
        return e;
    }

    @Override
    public Optional<Enrollment> findById(long id) {
        return load(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Optional<Enrollment> findByStudentAndCourse(long studentId, long courseId) {
        return load(SELECT + " WHERE student_id = ? AND course_id = ?", studentId, courseId).stream().findFirst();
    }

    @Override
    public List<Enrollment> findByStudent(long studentId) {
        return load(SELECT + " WHERE student_id = ? ORDER BY id", studentId);
    }

    @Override
    public List<Enrollment> findByCourse(long courseId) {
        return load(SELECT + " WHERE course_id = ? ORDER BY id", courseId);
    }

    @Override
    public List<Enrollment> findAll() {
        return load(SELECT + " ORDER BY id");
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM enrollments WHERE id = ?", id);
    }

    private List<Enrollment> load(String sql, Object... params) {
        record Row(long id, long studentId, long courseId, EnrollmentStatus status, Instant createdAt,
                   Instant completedAt) {
        }
        List<Row> rows = jdbc.query(sql, rs -> new Row(rs.getLong("id"), rs.getLong("student_id"),
                rs.getLong("course_id"), EnrollmentStatus.valueOf(rs.getString("status")),
                Jdbc.instant(rs, "created_at"), Jdbc.instant(rs, "completed_at")), params);
        List<Enrollment> result = new ArrayList<>();
        for (Row r : rows) {
            Enrollment e = new Enrollment(r.studentId(), r.courseId());
            e.assignId(r.id());
            if (r.createdAt() != null) {
                e.markCreated(r.createdAt());
            }
            List<Long> done = jdbc.query("SELECT lesson_id FROM enrollment_completed_lessons WHERE enrollment_id = ? "
                    + "ORDER BY seq", rs -> rs.getLong(1), r.id());
            // rebuild the state through Enrollment's own rules, like FileEnrollmentRepository (P5)
            int total = r.status() == EnrollmentStatus.COMPLETED ? done.size() : Integer.MAX_VALUE;
            done.forEach(lessonId -> e.completeLesson(lessonId, total, r.completedAt()));
            if (r.status() == EnrollmentStatus.CANCELLED) {
                e.cancel();
            }
            result.add(e);
        }
        return result;
    }
}
