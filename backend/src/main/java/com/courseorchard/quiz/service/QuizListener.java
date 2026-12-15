package com.courseorchard.quiz.service;

import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;

/** Wants to hear about quiz results (Observer). */
public interface QuizListener {

    void quizSubmitted(QuizAttempt attempt, Quiz quiz);
}
