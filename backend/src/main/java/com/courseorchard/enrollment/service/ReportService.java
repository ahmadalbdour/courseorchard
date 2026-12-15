package com.courseorchard.enrollment.service;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/** Numbers for admins and instructors, computed with streams. */
public class ReportService {

    /** One line of the course report. */
    public record CourseStats(String title, long enrolled, long completed, int completionPercent,
                              OptionalDouble averageQuizPercent) {
    }

    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final QuizRepository quizzes;
    private final QuizAttemptRepository attempts;

    public ReportService(CourseRepository courses, EnrollmentRepository enrollments,
                         QuizRepository quizzes, QuizAttemptRepository attempts) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.quizzes = quizzes;
        this.attempts = attempts;
    }

    /** Every published course with its numbers, most enrolled first. */
    public List<CourseStats> courseStats() {
        Map<Long, List<Enrollment>> byCourse = enrollments.findAll().stream()
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(Enrollment::getCourseId));
        return courses.findAll().stream()
                .filter(Course::isPublished)
                .map(c -> {
                    List<Enrollment> list = byCourse.getOrDefault(c.getId(), List.of());
                    long done = list.stream().filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED).count();
                    int rate = list.isEmpty() ? 0 : (int) (done * 100 / list.size());
                    return new CourseStats(c.getTitle(), list.size(), done, rate, averageQuizPercent(c.getId()));
                })
                .sorted(Comparator.comparingLong(CourseStats::enrolled).reversed()
                        .thenComparing(CourseStats::title))
                .toList();
    }

    /** Average result of all attempts on all quizzes of a course, or empty if nobody took one. */
    public OptionalDouble averageQuizPercent(long courseId) {
        List<Long> quizIds = quizzes.findByCourse(courseId).stream().map(Quiz::getId).toList();
        return attempts.findAll().stream()
                .filter(a -> quizIds.contains(a.getQuizId()))
                .mapToInt(a -> a.getResult().percent())
                .average();
    }

    /** How many students are in each status: ACTIVE=12, COMPLETED=3, ... */
    public Map<EnrollmentStatus, Long> enrollmentsByStatus() {
        return enrollments.findAll().stream()
                .collect(Collectors.groupingBy(Enrollment::getStatus, Collectors.counting()));
    }

    /** All attempts, best result first. */
    public List<QuizAttempt> bestAttempts(int limit) {
        return attempts.findAll().stream()
                .sorted(Comparator.comparingInt((QuizAttempt a) -> a.getResult().percent()).reversed())
                .limit(limit)
                .toList();
    }
}
