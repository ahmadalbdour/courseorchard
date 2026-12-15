package com.courseorchard.console;

import com.courseorchard.course.persistence.FileCourseRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.persistence.FileEnrollmentRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.notification.persistence.FileNotificationRepository;
import com.courseorchard.notification.repository.NotificationRepository;
import com.courseorchard.practice.persistence.FileFlashcardRepository;
import com.courseorchard.practice.persistence.FilePracticeCardRepository;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.repository.PracticeCardRepository;
import com.courseorchard.quiz.persistence.FileQuizAttemptRepository;
import com.courseorchard.quiz.persistence.FileQuizRepository;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.rating.persistence.FileRatingRepository;
import com.courseorchard.rating.repository.RatingRepository;
import com.courseorchard.user.persistence.FileUserRepository;
import com.courseorchard.user.repository.UserRepository;
import java.nio.file.Path;

/** Everything in CSV files in the data folder. */
public class FileStorage implements Storage {

    private final Path data;

    public FileStorage(Path data) {
        this.data = data;
    }

    @Override
    public UserRepository users() {
        return new FileUserRepository(data);
    }

    @Override
    public CourseRepository courses() {
        return new FileCourseRepository(data);
    }

    @Override
    public EnrollmentRepository enrollments() {
        return new FileEnrollmentRepository(data);
    }

    @Override
    public QuizRepository quizzes() {
        return new FileQuizRepository(data);
    }

    @Override
    public QuizAttemptRepository quizAttempts() {
        return new FileQuizAttemptRepository(data);
    }

    @Override
    public NotificationRepository notifications() {
        return new FileNotificationRepository(data);
    }

    @Override
    public FlashcardRepository flashcards() {
        return new FileFlashcardRepository(data);
    }

    @Override
    public PracticeCardRepository practiceCards() {
        return new FilePracticeCardRepository(data);
    }

    @Override
    public RatingRepository ratings() {
        return new FileRatingRepository(data);
    }
}
