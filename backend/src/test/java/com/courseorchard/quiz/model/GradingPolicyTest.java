package com.courseorchard.quiz.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GradingPolicyTest {

    // three questions worth 1, 1 and 2 points; the right options are 1, 0 and 1
    private final List<Question> questions = List.of(
            new Question("Which command compiles Hello.java?", List.of("java", "javac", "run"), 1, 1),
            new Question("Which type holds a whole number?", List.of("int", "String", "boolean"), 0, 1),
            new Question("What does void mean?", List.of("zero", "nothing", "null"), 1, 2));

    @Nested
    @DisplayName("STANDARD")
    class Standard {
        private final GradingPolicy policy = new StandardGrading();

        @Test
        void allRightGivesFullMarks() {
            QuizResult r = policy.grade(questions, List.of(1, 0, 1), 60);
            assertAll(
                    () -> assertEquals(4, r.score()),
                    () -> assertEquals(4, r.maxScore()),
                    () -> assertTrue(r.passed()));
        }

        @Test
        void aWrongAnswerSimplyScoresNothing() {
            QuizResult r = policy.grade(questions, List.of(1, 0, 0), 60);
            assertEquals(2, r.score());
            assertFalse(r.passed());           // 50% < 60%
        }
    }

    @Nested
    @DisplayName("NEGATIVE_MARKING")
    class Negative {
        private final GradingPolicy policy = new NegativeMarking();

        @Test
        void aWrongAnswerCostsOnePoint() {
            assertEquals(1, policy.grade(questions, List.of(1, 0, 0), 60).score());
        }

        @Test
        void skippingCostsNothing() {
            assertEquals(2, policy.grade(questions, List.of(1, 0, -1), 60).score());
        }

        @Test
        void theScoreNeverGoesBelowZero() {
            assertEquals(0, policy.grade(questions, List.of(0, 1, 0), 60).score());
        }
    }
}
