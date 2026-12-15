package com.courseorchard.practice.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.practice.model.PracticeCard;
import com.courseorchard.practice.repository.PracticeCardRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryPracticeCardRepository extends InMemoryRepository<PracticeCard>
        implements PracticeCardRepository {

    @Override
    public List<PracticeCard> findByStudent(long studentId) {
        return items.values().stream().filter(c -> c.getStudentId() == studentId).toList();
    }

    @Override
    public Optional<PracticeCard> findByStudentAndFlashcard(long studentId, long flashcardId) {
        return items.values().stream()
                .filter(c -> c.getStudentId() == studentId && c.getFlashcardId() == flashcardId)
                .findFirst();
    }
}
