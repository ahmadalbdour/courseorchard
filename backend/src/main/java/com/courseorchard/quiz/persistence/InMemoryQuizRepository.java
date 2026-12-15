package com.courseorchard.quiz.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.repository.QuizRepository;
import java.util.List;

public class InMemoryQuizRepository extends InMemoryRepository<Quiz> implements QuizRepository {

    @Override
    public List<Quiz> findByCourse(long courseId) {
        return items.values().stream().filter(q -> q.getCourseId() == courseId).toList();
    }
}
