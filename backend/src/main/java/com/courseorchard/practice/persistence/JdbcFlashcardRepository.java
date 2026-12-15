package com.courseorchard.practice.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.practice.model.Flashcard;
import com.courseorchard.practice.repository.FlashcardRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Flashcards in the table flashcards. */
public class JdbcFlashcardRepository implements FlashcardRepository {

    private static final String SELECT = "SELECT id, course_id, front, back, created_at FROM flashcards";
    private final Jdbc jdbc;

    public JdbcFlashcardRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Flashcard save(Flashcard card) {
        if (card.isNew()) {
            card.assignId(jdbc.insert("INSERT INTO flashcards (course_id, front, back, created_at) VALUES (?, ?, ?, ?)",
                    card.getCourseId(), card.getFront(), card.getBack(), card.getCreatedAt()));
        }
        return card;                                    // front and back never change
    }

    @Override
    public Optional<Flashcard> findById(long id) {
        return jdbc.queryOne(SELECT + " WHERE id = ?", JdbcFlashcardRepository::map, id);
    }

    @Override
    public List<Flashcard> findByCourse(long courseId) {
        return jdbc.query(SELECT + " WHERE course_id = ? ORDER BY id", JdbcFlashcardRepository::map, courseId);
    }

    @Override
    public List<Flashcard> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", JdbcFlashcardRepository::map);
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM flashcards WHERE id = ?", id);
    }

    private static Flashcard map(ResultSet rs) throws SQLException {
        Flashcard card = new Flashcard(rs.getLong("course_id"), rs.getString("front"), rs.getString("back"));
        card.assignId(rs.getLong("id"));
        if (rs.getTimestamp("created_at") != null) {
            card.markCreated(Jdbc.instant(rs, "created_at"));
        }
        return card;
    }
}
