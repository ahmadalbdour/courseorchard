package com.courseorchard.rating.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.rating.model.CourseRating;
import com.courseorchard.rating.repository.RatingRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Course ratings in course_ratings (one per student and course: a UNIQUE constraint). */
public class JdbcRatingRepository implements RatingRepository {

    private static final String SELECT = "SELECT id, course_id, student_id, stars, comment, created_at "
            + "FROM course_ratings";
    private final Jdbc jdbc;

    public JdbcRatingRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public CourseRating save(CourseRating r) {
        if (r.isNew()) {
            r.assignId(jdbc.insert("INSERT INTO course_ratings (course_id, student_id, stars, comment, created_at) "
                    + "VALUES (?, ?, ?, ?, ?)", r.getCourseId(), r.getStudentId(), r.getStars(), r.getComment(),
                    r.getCreatedAt()));
        } else {
            jdbc.update("UPDATE course_ratings SET stars = ?, comment = ? WHERE id = ?",
                    r.getStars(), r.getComment(), r.getId());
        }
        return r;
    }

    @Override
    public Optional<CourseRating> findById(long id) {
        return jdbc.queryOne(SELECT + " WHERE id = ?", JdbcRatingRepository::map, id);
    }

    @Override
    public List<CourseRating> findByCourse(long courseId) {
        return jdbc.query(SELECT + " WHERE course_id = ? ORDER BY id", JdbcRatingRepository::map, courseId);
    }

    @Override
    public Optional<CourseRating> findByStudentAndCourse(long studentId, long courseId) {
        return jdbc.queryOne(SELECT + " WHERE student_id = ? AND course_id = ?", JdbcRatingRepository::map,
                studentId, courseId);
    }

    @Override
    public List<CourseRating> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", JdbcRatingRepository::map);
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM course_ratings WHERE id = ?", id);
    }

    private static CourseRating map(ResultSet rs) throws SQLException {
        CourseRating r = new CourseRating(rs.getLong("course_id"), rs.getLong("student_id"), rs.getInt("stars"),
                rs.getString("comment"));
        r.assignId(rs.getLong("id"));
        if (rs.getTimestamp("created_at") != null) {
            r.markCreated(Jdbc.instant(rs, "created_at"));
        }
        return r;
    }
}
