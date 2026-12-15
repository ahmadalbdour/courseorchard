package com.courseorchard.quiz.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.quiz.model.Quiz;
import java.util.List;

public interface QuizRepository extends Repository<Quiz> {

    List<Quiz> findByCourse(long courseId);
}
