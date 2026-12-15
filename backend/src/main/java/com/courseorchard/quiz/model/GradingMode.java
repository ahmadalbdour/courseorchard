package com.courseorchard.quiz.model;

/** The grading rules an instructor can choose for a quiz. Each mode knows its policy object. */
public enum GradingMode {
    STANDARD(new StandardGrading()),
    NEGATIVE_MARKING(new NegativeMarking());

    private final GradingPolicy policy;

    GradingMode(GradingPolicy policy) {
        this.policy = policy;
    }

    public GradingPolicy policy() {
        return policy;
    }
}
