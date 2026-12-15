package com.courseorchard.console;

import com.courseorchard.common.TransactionRunner;
import com.courseorchard.common.jdbc.Database;
import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.common.jdbc.JdbcTransactionRunner;
import com.courseorchard.course.persistence.JdbcCourseRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.persistence.JdbcEnrollmentRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.notification.persistence.JdbcNotificationRepository;
import com.courseorchard.notification.repository.NotificationRepository;
import com.courseorchard.practice.persistence.JdbcFlashcardRepository;
import com.courseorchard.practice.persistence.JdbcPracticeCardRepository;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.repository.PracticeCardRepository;
import com.courseorchard.quiz.persistence.JdbcQuizAttemptRepository;
import com.courseorchard.quiz.persistence.JdbcQuizRepository;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.rating.persistence.JdbcRatingRepository;
import com.courseorchard.rating.repository.RatingRepository;
import com.courseorchard.user.persistence.JdbcUserRepository;
import com.courseorchard.user.repository.UserRepository;

/** The third family of repositories (4.9): all of them in a MySQL database. Added in v0.10; nothing else moved. */
public final class JdbcStorage implements Storage {

    private final Jdbc jdbc;

    public JdbcStorage(Database database) {
        this.jdbc = new Jdbc(database);
    }

    @Override
    public TransactionRunner transactions() {
        return new JdbcTransactionRunner(jdbc.database());
    }

    @Override public UserRepository users()                     { return new JdbcUserRepository(jdbc); }
    @Override public CourseRepository courses()                 { return new JdbcCourseRepository(jdbc); }
    @Override public EnrollmentRepository enrollments()         { return new JdbcEnrollmentRepository(jdbc); }
    @Override public QuizRepository quizzes()                   { return new JdbcQuizRepository(jdbc); }
    @Override public QuizAttemptRepository quizAttempts()       { return new JdbcQuizAttemptRepository(jdbc); }
    @Override public NotificationRepository notifications()     { return new JdbcNotificationRepository(jdbc); }
    @Override public FlashcardRepository flashcards()           { return new JdbcFlashcardRepository(jdbc); }
    @Override public PracticeCardRepository practiceCards()     { return new JdbcPracticeCardRepository(jdbc); }
    @Override public RatingRepository ratings()                 { return new JdbcRatingRepository(jdbc); }
}
