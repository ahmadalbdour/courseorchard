package com.courseorchard.quiz.model;

import com.courseorchard.common.BaseEntity;
import java.util.List;

/** One student's submitted answers to a quiz, and the result. */
public final class QuizAttempt extends BaseEntity {

    private final long quizId;
    private final long studentId;
    private final List<Integer> answers;
    private final QuizResult result;

    public QuizAttempt(long quizId, long studentId, List<Integer> answers, QuizResult result) {
        this.quizId = quizId;
        this.studentId = studentId;
        this.answers = List.copyOf(answers);
        this.result = result;
    }

    public long getQuizId() {
        return quizId;
    }

    public long getStudentId() {
        return studentId;
    }

    public List<Integer> getAnswers() {
        return answers;
    }

    public QuizResult getResult() {
        return result;
    }
}
