package com.courseorchard.quiz.model;

import java.util.List;

/** How a quiz turns answers into a score: one interface, several interchangeable rules (Strategy). */
public interface GradingPolicy {

    QuizResult grade(List<Question> questions, List<Integer> answers, int passMark);
}
