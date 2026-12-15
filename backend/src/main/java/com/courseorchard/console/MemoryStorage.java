package com.courseorchard.console;

import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.persistence.InMemoryEnrollmentRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.notification.persistence.InMemoryNotificationRepository;
import com.courseorchard.notification.repository.NotificationRepository;
import com.courseorchard.practice.persistence.InMemoryFlashcardRepository;
import com.courseorchard.practice.persistence.InMemoryPracticeCardRepository;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.repository.PracticeCardRepository;
import com.courseorchard.quiz.persistence.InMemoryQuizAttemptRepository;
import com.courseorchard.quiz.persistence.InMemoryQuizRepository;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.rating.persistence.InMemoryRatingRepository;
import com.courseorchard.rating.repository.RatingRepository;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import com.courseorchard.user.repository.UserRepository;

/** Everything in memory: fast, lost on exit (run with --memory). */
public class MemoryStorage implements Storage {

    @Override
    public UserRepository users() {
        return new InMemoryUserRepository();
    }

    @Override
    public CourseRepository courses() {
        return new InMemoryCourseRepository();
    }

    @Override
    public EnrollmentRepository enrollments() {
        return new InMemoryEnrollmentRepository();
    }

    @Override
    public QuizRepository quizzes() {
        return new InMemoryQuizRepository();
    }

    @Override
    public QuizAttemptRepository quizAttempts() {
        return new InMemoryQuizAttemptRepository();
    }

    @Override
    public NotificationRepository notifications() {
        return new InMemoryNotificationRepository();
    }

    @Override
    public FlashcardRepository flashcards() {
        return new InMemoryFlashcardRepository();
    }

    @Override
    public PracticeCardRepository practiceCards() {
        return new InMemoryPracticeCardRepository();
    }

    @Override
    public RatingRepository ratings() {
        return new InMemoryRatingRepository();
    }
}
