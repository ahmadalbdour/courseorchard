package com.courseorchard.practice.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.practice.model.Flashcard;
import com.courseorchard.practice.repository.FlashcardRepository;
import java.util.List;

public class InMemoryFlashcardRepository extends InMemoryRepository<Flashcard> implements FlashcardRepository {

    @Override
    public List<Flashcard> findByCourse(long courseId) {
        return items.values().stream().filter(f -> f.getCourseId() == courseId).toList();
    }
}
