package com.courseorchard.quiz.model;

import java.util.List;

/** A right answer earns its points; a wrong or skipped one earns nothing. */
public final class StandardGrading implements GradingPolicy {

    @Override
    public QuizResult grade(List<Question> questions, List<Integer> answers, int passMark) {
        int score = 0;
        int max = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            max += q.points();
            if (q.isCorrect(answers.get(i))) {
                score += q.points();
            }
        }
        return new QuizResult(score, max, score * 100 >= passMark * max);
    }
}
