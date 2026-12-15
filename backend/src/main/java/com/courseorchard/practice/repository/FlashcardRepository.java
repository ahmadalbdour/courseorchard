package com.courseorchard.practice.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.practice.model.Flashcard;
import java.util.List;

public interface FlashcardRepository extends Repository<Flashcard> {

    List<Flashcard> findByCourse(long courseId);
}
