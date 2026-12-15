package com.courseorchard.console;

import com.courseorchard.common.TransactionRunner;
import com.courseorchard.user.repository.UserRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.notification.repository.NotificationRepository;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.repository.PracticeCardRepository;
import com.courseorchard.rating.repository.RatingRepository;

/**
 * Abstract Factory: creates a whole family of repositories that belong together
 * (all in memory, or all in files). main() picks the family once.
 */
public interface Storage {

    UserRepository users();

    CourseRepository courses();

    EnrollmentRepository enrollments();

    QuizRepository quizzes();

    QuizAttemptRepository quizAttempts();

    NotificationRepository notifications();

    FlashcardRepository flashcards();

    PracticeCardRepository practiceCards();

    RatingRepository ratings();

    /** Added in v0.10. Memory and files have no transactions; JdbcStorage returns a real one. */
    default TransactionRunner transactions() {
        return TransactionRunner.none();
    }
}
