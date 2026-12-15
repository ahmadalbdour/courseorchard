package com.courseorchard.quiz.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.model.QuizResult;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.util.List;

/** Use cases about quizzes: write them, take them, see the results. */
public class QuizService {

    private final QuizRepository quizzes;
    private final QuizAttemptRepository attempts;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final Clock clock;

    public QuizService(QuizRepository quizzes, QuizAttemptRepository attempts, CourseRepository courses,
                       EnrollmentRepository enrollments, UserRepository users, Clock clock) {
        this.quizzes = quizzes;
        this.attempts = attempts;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.clock = clock;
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
        Quiz quiz = getQuiz(quizId);
        boolean enrolled = enrollments.findByStudentAndCourse(studentId, quiz.getCourseId())
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .isPresent();
        if (!enrolled) {
            throw new BusinessRuleException("enroll in the course before taking its quiz");
        }
        QuizResult result = quiz.grade(answers);
        QuizAttempt attempt = new QuizAttempt(quizId, studentId, answers, result);
        attempt.markCreated(clock.instant());
        return attempts.save(attempt);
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
        if (course.getInstructorId() != actorId && actor.getRole() != Role.ADMIN) {
            throw new BusinessRuleException("only the instructor of '" + course.getTitle() + "' can change its quizzes");
        }
    }
}
