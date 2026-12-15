package com.courseorchard.quiz.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import java.util.List;

public class InMemoryQuizAttemptRepository extends InMemoryRepository<QuizAttempt>
        implements QuizAttemptRepository {

    @Override
    public List<QuizAttempt> findByStudent(long studentId) {
        return items.values().stream().filter(a -> a.getStudentId() == studentId).toList();
    }

    @Override
    public List<QuizAttempt> findByQuiz(long quizId) {
        return items.values().stream().filter(a -> a.getQuizId() == quizId).toList();
    }
}
