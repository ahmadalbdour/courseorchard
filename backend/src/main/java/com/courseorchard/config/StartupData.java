package com.courseorchard.config;

import com.courseorchard.console.DemoData;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.notification.service.NotificationListener;
import com.courseorchard.notification.service.NotificationService;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.service.PracticeService;
import com.courseorchard.quiz.service.QuizService;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.user.repository.UserRepository;
import com.courseorchard.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Runs once after start-up, in the same order as ConsoleApp: sample data first, then the listeners. */
@Component
@Profile("!test")
public class StartupData implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupData.class);

    private final UserService users;
    private final CourseService courses;
    private final EnrollmentService enrollments;
    private final QuizService quizzes;
    private final PracticeService practice;
    private final RatingService ratings;
    private final NotificationService notifications;
    private final UserRepository userRepository;
    private final FlashcardRepository flashcards;
    private final String demoPassword;

    public StartupData(UserService users, CourseService courses, EnrollmentService enrollments, QuizService quizzes,
                       PracticeService practice, RatingService ratings, NotificationService notifications,
                       UserRepository userRepository, FlashcardRepository flashcards,
                       @Value("${courseorchard.demo.password:}") String demoPassword) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.quizzes = quizzes;
        this.practice = practice;
        this.ratings = ratings;
        this.notifications = notifications;
        this.userRepository = userRepository;
        this.flashcards = flashcards;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.allUsers().isEmpty()) {
            DemoData.seed(users, courses, enrollments, quizzes);
        }
        if (flashcards.findAll().isEmpty()) {
            DemoData.seedSmartFeatures(users, courses, enrollments, practice, ratings);
        }
        if (!demoPassword.isBlank()) {             // development only: sample users get a password to log in
            users.allUsers().stream().filter(u -> u.getPasswordHash() == null)
                    .forEach(u -> users.setPassword(u.getId(), demoPassword));
        }
        NotificationListener notifier = new NotificationListener(notifications, userRepository);   // Observer (4.11)
        enrollments.addListener(notifier);
        quizzes.addListener(notifier);
        log.info("CourseOrchard is ready: {} users, {} published courses", users.allUsers().size(),
                courses.catalog().size());
    }
}
