package com.courseorchard.quiz.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.model.QuizResult;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Quiz attempts in quiz_attempts and quiz_attempt_answers. An attempt never changes once saved. */
public class JdbcQuizAttemptRepository implements QuizAttemptRepository {

    private static final String SELECT = "SELECT id, quiz_id, student_id, score, max_score, passed, created_at "
            + "FROM quiz_attempts";
    private final Jdbc jdbc;

    public JdbcQuizAttemptRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public QuizAttempt save(QuizAttempt a) {
        if (!a.isNew()) {
            return a;                                   // immutable: nothing to update
        }
        jdbc.inTransaction(() -> {
            QuizResult r = a.getResult();
            a.assignId(jdbc.insert("INSERT INTO quiz_attempts (quiz_id, student_id, score, max_score, passed, "
                            + "created_at) VALUES (?, ?, ?, ?, ?, ?)",
                    a.getQuizId(), a.getStudentId(), r.score(), r.maxScore(), r.passed(), a.getCreatedAt()));
            for (int i = 0; i < a.getAnswers().size(); i++) {
                jdbc.update("INSERT INTO quiz_attempt_answers (attempt_id, position, answer) VALUES (?, ?, ?)",
                        a.getId(), i, a.getAnswers().get(i));
            }
        });
        return a;
    }

    @Override
    public Optional<QuizAttempt> findById(long id) {
        return load(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<QuizAttempt> findByStudent(long studentId) {
        return load(SELECT + " WHERE student_id = ? ORDER BY id", studentId);
    }

    @Override
    public List<QuizAttempt> findByQuiz(long quizId) {
        return load(SELECT + " WHERE quiz_id = ? ORDER BY id", quizId);
    }

    @Override
    public List<QuizAttempt> findAll() {
        return load(SELECT + " ORDER BY id");
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM quiz_attempts WHERE id = ?", id);
    }

    private List<QuizAttempt> load(String sql, Object... params) {
        record Row(long id, long quizId, long studentId, QuizResult result, Instant createdAt) {
        }
        List<Row> rows = jdbc.query(sql, rs -> new Row(rs.getLong("id"), rs.getLong("quiz_id"),
                rs.getLong("student_id"), new QuizResult(rs.getInt("score"), rs.getInt("max_score"),
                rs.getBoolean("passed")), Jdbc.instant(rs, "created_at")), params);
        List<QuizAttempt> result = new ArrayList<>();
        for (Row r : rows) {
            List<Integer> answers = jdbc.query("SELECT answer FROM quiz_attempt_answers WHERE attempt_id = ? "
                    + "ORDER BY position", rs -> rs.getInt(1), r.id());
            QuizAttempt a = new QuizAttempt(r.quizId(), r.studentId(), answers, r.result());
            a.assignId(r.id());
            if (r.createdAt() != null) {
                a.markCreated(r.createdAt());
            }
            result.add(a);
        }
        return result;
    }
}
