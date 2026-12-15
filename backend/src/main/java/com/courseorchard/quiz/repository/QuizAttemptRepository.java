package com.courseorchard.quiz.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.quiz.model.QuizAttempt;
import java.util.List;

public interface QuizAttemptRepository extends Repository<QuizAttempt> {

    List<QuizAttempt> findByStudent(long studentId);

    List<QuizAttempt> findByQuiz(long quizId);
}
