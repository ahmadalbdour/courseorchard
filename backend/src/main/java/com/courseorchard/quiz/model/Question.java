package com.courseorchard.quiz.model;

import com.courseorchard.common.BusinessRuleException;
import java.util.List;

/** A multiple-choice question. correctIndex starts at 0: the first option is 0. */
public record Question(String text, List<String> options, int correctIndex, int points) {

    public Question {
        if (text == null || text.isBlank()) {
            throw new BusinessRuleException("question text is required");
        }
        if (options == null || options.size() < 2 || options.size() > 6) {
            throw new BusinessRuleException("a question needs 2 to 6 options");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new BusinessRuleException("correct option must be one of the options");
        }
        if (points < 1 || points > 10) {
            throw new BusinessRuleException("points must be 1 to 10");
        }
        text = text.strip();
        options = List.copyOf(options);
    }

    public boolean isCorrect(int answer) {
        return answer == correctIndex;
    }
}
