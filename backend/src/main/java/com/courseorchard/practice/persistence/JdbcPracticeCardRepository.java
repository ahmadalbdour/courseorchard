package com.courseorchard.practice.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.practice.model.PracticeCard;
import com.courseorchard.practice.repository.PracticeCardRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Each student's Leitner box and due date for a flashcard, in practice_cards. */
public class JdbcPracticeCardRepository implements PracticeCardRepository {

    private static final String SELECT = "SELECT id, student_id, flashcard_id, box, due_date, created_at "
            + "FROM practice_cards";
    private final Jdbc jdbc;

    public JdbcPracticeCardRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public PracticeCard save(PracticeCard card) {
        if (card.isNew()) {
            card.assignId(jdbc.insert("INSERT INTO practice_cards (student_id, flashcard_id, box, due_date, "
                            + "created_at) VALUES (?, ?, ?, ?, ?)",
                    card.getStudentId(), card.getFlashcardId(), card.getBox(), card.getDueDate(),
                    card.getCreatedAt()));
        } else {
            jdbc.update("UPDATE practice_cards SET box = ?, due_date = ? WHERE id = ?",
                    card.getBox(), card.getDueDate(), card.getId());
        }
        return card;
    }

    @Override
    public Optional<PracticeCard> findById(long id) {
        return jdbc.queryOne(SELECT + " WHERE id = ?", JdbcPracticeCardRepository::map, id);
    }

    @Override
    public List<PracticeCard> findByStudent(long studentId) {
        return jdbc.query(SELECT + " WHERE student_id = ? ORDER BY id", JdbcPracticeCardRepository::map, studentId);
    }

    @Override
    public Optional<PracticeCard> findByStudentAndFlashcard(long studentId, long flashcardId) {
        return jdbc.queryOne(SELECT + " WHERE student_id = ? AND flashcard_id = ?", JdbcPracticeCardRepository::map,
                studentId, flashcardId);
    }

    @Override
    public List<PracticeCard> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", JdbcPracticeCardRepository::map);
    }

    @Override
    public void deleteById(long id) {
        jdbc.update("DELETE FROM practice_cards WHERE id = ?", id);
    }

    private static PracticeCard map(ResultSet rs) throws SQLException {
        PracticeCard card = new PracticeCard(rs.getLong("student_id"), rs.getLong("flashcard_id"),
                rs.getDate("due_date").toLocalDate());
        card.assignId(rs.getLong("id"));
        card.restoreState(rs.getInt("box"), rs.getDate("due_date").toLocalDate());
        if (rs.getTimestamp("created_at") != null) {
            card.markCreated(Jdbc.instant(rs, "created_at"));
        }
        return card;
    }
}
