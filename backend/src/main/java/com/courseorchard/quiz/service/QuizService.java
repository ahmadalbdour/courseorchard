package com.courseorchard.quiz.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.common.TransactionRunner;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.quiz.model.GradingMode;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.model.QuizResult;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/** Use cases about quizzes: write them, take them, see the results. */
public class QuizService {

    private final QuizRepository quizzes;
    private final QuizAttemptRepository attempts;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final Clock clock;
    private final TransactionRunner transactions;
    /** How many times a student may submit the same quiz (added with TDD in Chapter 5). */
    public static final int MAX_ATTEMPTS = 3;

    private final List<QuizListener> listeners = new ArrayList<>();

    public QuizService(QuizRepository quizzes, QuizAttemptRepository attempts, CourseRepository courses,
                       EnrollmentRepository enrollments, UserRepository users, Clock clock) {
        this(quizzes, attempts, courses, enrollments, users, clock, TransactionRunner.none());
    }

    /** Added in v0.10: counting the attempts and saving the new one happen in one transaction. */
    public QuizService(QuizRepository quizzes, QuizAttemptRepository attempts, CourseRepository courses,
                       EnrollmentRepository enrollments, UserRepository users, Clock clock,
                       TransactionRunner transactions) {
        this.quizzes = quizzes;
        this.attempts = attempts;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.clock = clock;
        this.transactions = transactions;
    }

    public void addListener(QuizListener listener) {
        listeners.add(listener);
    }

    public Quiz changeGradingMode(long actorId, long quizId, GradingMode mode) {
        Quiz quiz = getQuiz(quizId);
        Course course = courses.findById(quiz.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course", quiz.getCourseId()));
        course.requireEditableBy(users.findById(actorId).orElseThrow(() -> new NotFoundException("User", actorId)));
        quiz.changeGradingMode(mode);
        return quizzes.save(quiz);
    }

    public Quiz createQuiz(long actorId, long courseId, String title, int passMark) {
        Course course = courses.findById(courseId).orElseThrow(() -> new NotFoundException("Course", courseId));
        requireInstructorOf(actorId, course);
        Quiz quiz = new Quiz(courseId, title, passMark);
        quiz.markCreated(clock.instant());
        return quizzes.save(quiz);
    }

    public Quiz addQuestion(long actorId, long quizId, Question question) {
        Quiz quiz = getQuiz(quizId);
        Course course = courses.findById(quiz.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course", quiz.getCourseId()));
        requireInstructorOf(actorId, course);
        quiz.addQuestion(question);
        return quizzes.save(quiz);
    }

    /** Grades the answers and keeps the attempt. Only students enrolled in the course may submit. */
    public QuizAttempt submit(long studentId, long quizId, List<Integer> answers) {
        return transactions.inTransaction(() -> doSubmit(studentId, quizId, answers));
    }

    private QuizAttempt doSubmit(long studentId, long quizId, List<Integer> answers) {
        Quiz quiz = getQuiz(quizId);
        boolean enrolled = enrollments.findByStudentAndCourse(studentId, quiz.getCourseId())
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .isPresent();
        if (!enrolled) {
            throw new BusinessRuleException("enroll in the course before taking its quiz");
        }
        if (attemptsUsed(studentId, quizId) >= MAX_ATTEMPTS) {
            throw new BusinessRuleException("no attempts left for '" + quiz.getTitle() + "' (maximum " + MAX_ATTEMPTS + ")");
        }
        QuizResult result = quiz.grade(answers);
        QuizAttempt attempt = new QuizAttempt(quizId, studentId, answers, result);
        attempt.markCreated(clock.instant());
        attempts.save(attempt);
        listeners.forEach(l -> l.quizSubmitted(attempt, quiz));
        return attempt;
    }

    private long attemptsUsed(long studentId, long quizId) {
        return attempts.findByQuiz(quizId).stream().filter(a -> a.getStudentId() == studentId).count();
    }

    public List<Quiz> quizzesOf(long courseId) {
        return quizzes.findByCourse(courseId);
    }

    public List<QuizAttempt> attemptsOf(long studentId) {
        return attempts.findByStudent(studentId);
    }

    public Quiz getQuiz(long id) {
        return quizzes.findById(id).orElseThrow(() -> new NotFoundException("Quiz", id));
    }

    private void requireInstructorOf(long actorId, Course course) {
        User actor = users.findById(actorId).orElseThrow(() -> new NotFoundException("User", actorId));
        course.requireEditableBy(actor);
    }
}
