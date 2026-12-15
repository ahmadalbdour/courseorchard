package com.courseorchard.practice.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.practice.model.PracticeCard;
import java.util.List;
import java.util.Optional;

public interface PracticeCardRepository extends Repository<PracticeCard> {

    List<PracticeCard> findByStudent(long studentId);

    Optional<PracticeCard> findByStudentAndFlashcard(long studentId, long flashcardId);
}
