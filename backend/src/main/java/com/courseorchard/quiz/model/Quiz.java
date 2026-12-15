package com.courseorchard.quiz.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A quiz at the end of a course. passMark is the percent needed to pass, for example 60. */
public final class Quiz extends BaseEntity {

    private final long courseId;
    private String title;
    private final int passMark;
    private final List<Question> questions = new ArrayList<>();

    public Quiz(long courseId, String title, int passMark) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("quiz title is required");
        }
        if (passMark < 1 || passMark > 100) {
            throw new BusinessRuleException("pass mark must be 1 to 100 percent");
        }
        this.courseId = courseId;
        this.title = title.strip();
        this.passMark = passMark;
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }

    /** answers.get(i) is the option chosen for question i; -1 means "skipped". */
    public QuizResult grade(List<Integer> answers) {
        if (questions.isEmpty()) {
            throw new BusinessRuleException("this quiz has no questions yet");
        }
        if (answers.size() != questions.size()) {
            throw new BusinessRuleException("expected " + questions.size() + " answers, got " + answers.size());
        }
        int score = 0;
        int max = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            max += q.points();
            if (q.isCorrect(answers.get(i))) {
                score += q.points();
            }
        }
        boolean passed = score * 100 >= passMark * max;
        return new QuizResult(score, max, passed);
    }

    public long getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public int getPassMark() {
        return passMark;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }
}
