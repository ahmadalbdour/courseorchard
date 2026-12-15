package com.courseorchard.quiz.model;

import java.util.List;

/** A wrong answer loses one point (guessing costs), skipping costs nothing; the score never goes below 0. */
public final class NegativeMarking implements GradingPolicy {

    @Override
    public QuizResult grade(List<Question> questions, List<Integer> answers, int passMark) {
        int score = 0;
        int max = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            max += q.points();
            int answer = answers.get(i);
            if (q.isCorrect(answer)) {
                score += q.points();
            } else if (answer >= 0) {
                score -= 1;
            }
        }
        score = Math.max(0, score);
        return new QuizResult(score, max, score * 100 >= passMark * max);
    }
}
