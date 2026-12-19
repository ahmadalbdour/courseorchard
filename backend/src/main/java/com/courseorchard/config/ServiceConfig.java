package com.courseorchard.config;

import com.courseorchard.common.TransactionRunner;
import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.course.persistence.CourseJpaRepository;
import com.courseorchard.course.persistence.JpaCourseRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.persistence.JdbcEnrollmentRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.learningpath.service.LearningPathService;
import com.courseorchard.notification.delivery.ConsoleEmailSender;
import com.courseorchard.notification.service.EmailSender;
import com.courseorchard.notification.delivery.RetryingEmailSender;
import com.courseorchard.notification.persistence.JdbcNotificationRepository;
import com.courseorchard.notification.service.NotificationService;
import com.courseorchard.practice.persistence.JdbcFlashcardRepository;
import com.courseorchard.practice.persistence.JdbcPracticeCardRepository;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.service.PracticeService;
import com.courseorchard.quiz.persistence.JdbcQuizAttemptRepository;
import com.courseorchard.quiz.persistence.JdbcQuizRepository;
import com.courseorchard.quiz.service.QuizService;
import com.courseorchard.rating.persistence.JdbcRatingRepository;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.user.persistence.JpaUserRepository;
import com.courseorchard.user.persistence.UserJpaRepository;
import com.courseorchard.user.repository.UserRepository;
import com.courseorchard.user.service.UserService;
import com.courseorchard.stats.persistence.JdbcStatsQuery;
import com.courseorchard.stats.repository.StatsQuery;
import com.courseorchard.stats.service.StatsService;
import java.time.Clock;
import java.util.concurrent.Executors;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * The composition root for the web: the same job ConsoleApp.main does, written as @Bean methods.
 * Every service is created with new and the same constructor the console uses.
 * The services themselves carry no Spring annotation (plan, section 4.1).
 */
@Configuration
public class ServiceConfig {

    // ---- infrastructure --------------------------------------------------------------
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    Jdbc jdbc(DataSource dataSource, PlatformTransactionManager transactionManager) {
        return new Jdbc(new SpringDatabase(dataSource, transactionManager));
    }

    @Bean
    TransactionRunner transactionRunner(PlatformTransactionManager transactionManager) {
        return new SpringTransactionRunner(transactionManager);
    }

    // ---- repositories: JPA for users and courses, the Chapter 6 JDBC adapters for the rest ----
    @Bean
    UserRepository userRepository(UserJpaRepository jpa) {
        return new JpaUserRepository(jpa);
    }

    @Bean
    CourseRepository courseRepository(CourseJpaRepository jpa) {
        return new JpaCourseRepository(jpa);
    }

    @Bean
    EnrollmentRepository enrollmentRepository(Jdbc jdbc) {
        return new JdbcEnrollmentRepository(jdbc);
    }

    @Bean
    FlashcardRepository flashcardRepository(Jdbc jdbc) {
        return new JdbcFlashcardRepository(jdbc);
    }

    // ---- services: exactly the constructors of ConsoleApp ----------------------------------
    @Bean
    UserService userService(UserRepository users, Clock clock) {
        return new UserService(users, clock);
    }

    @Bean
    CourseService courseService(CourseRepository courses, UserRepository users, Clock clock) {
        return new CourseService(courses, users, clock);
    }

    @Bean
    EnrollmentService enrollmentService(EnrollmentRepository enrollments, CourseRepository courses,
                                        UserRepository users, Clock clock, TransactionRunner transactions) {
        return new EnrollmentService(enrollments, courses, users, clock, transactions);
    }

    @Bean
    QuizService quizService(Jdbc jdbc, CourseRepository courses, EnrollmentRepository enrollments,
                            UserRepository users, Clock clock, TransactionRunner transactions) {
        return new QuizService(new JdbcQuizRepository(jdbc), new JdbcQuizAttemptRepository(jdbc), courses,
                enrollments, users, clock, transactions);
    }

    @Bean
    NotificationService notificationService(Jdbc jdbc, UserRepository users, Clock clock) {
        EmailSender email = new RetryingEmailSender(new ConsoleEmailSender(200), 3);            // Decorator (4.10)
        return new NotificationService(new JdbcNotificationRepository(jdbc), users, email,
                Executors.newVirtualThreadPerTaskExecutor(), clock);                 // close() runs at shutdown
    }

    @Bean
    PracticeService practiceService(FlashcardRepository flashcards, Jdbc jdbc, CourseRepository courses,
                                    EnrollmentRepository enrollments, UserRepository users, Clock clock) {
        return new PracticeService(flashcards, new JdbcPracticeCardRepository(jdbc), courses, enrollments, users,
                clock);
    }

    @Bean
    RatingService ratingService(Jdbc jdbc, EnrollmentRepository enrollments, CourseRepository courses,
                                Clock clock) {
        return new RatingService(new JdbcRatingRepository(jdbc), enrollments, courses, clock);
    }

    @Bean
    LearningPathService learningPathService(CourseRepository courses, EnrollmentRepository enrollments) {
        return new LearningPathService(courses, enrollments);
    }

    // ---- A7: home page numbers ----------------------------------------------------------
    @Bean
    StatsQuery statsQuery(Jdbc jdbc) {
        return new JdbcStatsQuery(jdbc);
    }

    @Bean
    StatsService statsService(StatsQuery query) {
        return new StatsService(query);
    }
}
