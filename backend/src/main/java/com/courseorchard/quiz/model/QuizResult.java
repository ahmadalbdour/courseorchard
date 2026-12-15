package com.courseorchard.quiz.model;

/** The outcome of grading: 7 of 10 points, 70%, passed or not. */
public record QuizResult(int score, int maxScore, boolean passed) {

    public int percent() {
        return maxScore == 0 ? 0 : score * 100 / maxScore;
    }

    @Override
    public String toString() {
        return score + "/" + maxScore + " (" + percent() + "%) " + (passed ? "PASSED" : "NOT PASSED");
    }
}
