package com.courseorchard.quiz.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.quiz.model.GradingMode;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.repository.QuizRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Quizzes in quizzes, questions and question_options. */
public class JdbcQuizRepository implements QuizRepository {

    private static final String SELECT = "SELECT id, course_id, title, pass_mark, grading_mode, created_at FROM quizzes";
    private final Jdbc jdbc;

    public JdbcQuizRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Quiz save(Quiz quiz) {
        jdbc.inTransaction(() -> {
            if (quiz.isNew()) {
                quiz.assignId(jdbc.insert("INSERT INTO quizzes (course_id, title, pass_mark, grading_mode, created_at) "
                                + "VALUES (?, ?, ?, ?, ?)",
                        quiz.getCourseId(), quiz.getTitle(), quiz.getPassMark(), quiz.getGradingMode(),
                        quiz.getCreatedAt()));
            } else {
                jdbc.update("UPDATE quizzes SET title = ?, grading_mode = ? WHERE id = ?",
                        quiz.getTitle(), quiz.getGradingMode(), quiz.getId());
            }
            // questions are values (records) without ids: replace them all
            jdbc.update("DELETE FROM questions WHERE quiz_id = ?", quiz.getId());
            int position = 0;
            for (Question q : quiz.getQuestions()) {
                long questionId = jdbc.insert("INSERT INTO questions (quiz_id, position, text, correct_index, points) "
                        + "VALUES (?, ?, ?, ?, ?)", quiz.getId(), position++, q.text(), q.correctIndex(), q.points());
                for (int o = 0; o < q.options().size(); o++) {
                    jdbc.update("INSERT INTO question_options (question_id, position, text) VALUES (?, ?, ?)",
                            questionId, o, q.options().get(o));
                }
            }
        });
        return quiz;
    }

    @Override
    public Optional<Quiz> findById(long id) {
        return load(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Quiz> findByCourse(long courseId) {
        return load(SELECT + " WHERE course_id = ? ORDER BY id", courseId);
    }

    @Override
    public List<Quiz> findAll() {
        return load(SELECT + " ORDER BY id");
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM quizzes WHERE id = ?", id);
    }

    private List<Quiz> load(String sql, Object... params) {
        record Row(long id, long courseId, String title, int passMark, GradingMode mode, Instant createdAt) {
        }
        List<Row> rows = jdbc.query(sql, rs -> new Row(rs.getLong("id"), rs.getLong("course_id"),
                rs.getString("title"), rs.getInt("pass_mark"), GradingMode.valueOf(rs.getString("grading_mode")),
                Jdbc.instant(rs, "created_at")), params);
        List<Quiz> result = new ArrayList<>();
        for (Row r : rows) {
            Quiz quiz = new Quiz(r.courseId(), r.title(), r.passMark());
            quiz.assignId(r.id());
            if (r.createdAt() != null) {
                quiz.markCreated(r.createdAt());
            }
            quiz.changeGradingMode(r.mode());
            record Q(long id, String text, int correct, int points) {
            }
            List<Q> questions = jdbc.query("SELECT id, text, correct_index, points FROM questions WHERE quiz_id = ? "
                    + "ORDER BY position", rs -> new Q(rs.getLong("id"), rs.getString("text"),
                    rs.getInt("correct_index"), rs.getInt("points")), r.id());
            for (Q q : questions) {
                List<String> options = jdbc.query("SELECT text FROM question_options WHERE question_id = ? "
                        + "ORDER BY position", rs -> rs.getString(1), q.id());
                quiz.addQuestion(new Question(q.text(), options, q.correct(), q.points()));
            }
            result.add(quiz);
        }
        return result;
    }
}
