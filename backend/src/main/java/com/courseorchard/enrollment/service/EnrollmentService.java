package com.courseorchard.enrollment.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.common.TransactionRunner;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.model.Progress;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Use cases about learning: enroll, complete lessons, follow progress. */
public class EnrollmentService {

    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final UserRepository users;
    private final Clock clock;
    private final TransactionRunner transactions;
    private final List<EnrollmentListener> listeners = new ArrayList<>();

    public EnrollmentService(EnrollmentRepository enrollments, CourseRepository courses,
                             UserRepository users, Clock clock) {
        this(enrollments, courses, users, clock, TransactionRunner.none());
    }

    /** Added in v0.10: with a database, enrolling and finishing a lesson each run as one transaction. */
    public EnrollmentService(EnrollmentRepository enrollments, CourseRepository courses,
                             UserRepository users, Clock clock, TransactionRunner transactions) {
        this.enrollments = enrollments;
        this.courses = courses;
        this.users = users;
        this.clock = clock;
        this.transactions = transactions;
    }

    /** Observer: anyone interested registers once; the service tells all of them. */
    public void addListener(EnrollmentListener listener) {
        listeners.add(listener);
    }

    public Enrollment enroll(long studentId, long courseId) {
        return transactions.inTransaction(() -> doEnroll(studentId, courseId));
    }

    private Enrollment doEnroll(long studentId, long courseId) {
        User student = users.findById(studentId).orElseThrow(() -> new NotFoundException("User", studentId));
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("only students can enroll");
        }
        Course course = getCourse(courseId);
        if (!course.isPublished()) {
            throw new BusinessRuleException("'" + course.getTitle() + "' is not open for enrollment");
        }
        Optional<Enrollment> existing = enrollments.findByStudentAndCourse(studentId, courseId);
        if (existing.isPresent()) {
            Enrollment enrollment = existing.get();
            enrollment.reactivate();                       // throws if not cancelled
            enrollments.save(enrollment);
            listeners.forEach(l -> l.enrolled(enrollment, course));
            return enrollment;
        }
        Enrollment enrollment = new Enrollment(studentId, courseId);
        enrollment.markCreated(clock.instant());
        enrollments.save(enrollment);
        listeners.forEach(l -> l.enrolled(enrollment, course));
        return enrollment;
    }

    public Enrollment completeLesson(long enrollmentId, long lessonId) {
        return transactions.inTransaction(() -> doCompleteLesson(enrollmentId, lessonId));
    }

    private Enrollment doCompleteLesson(long enrollmentId, long lessonId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        Course course = getCourse(enrollment.getCourseId());
        course.findLesson(lessonId).orElseThrow(() -> new NotFoundException("Lesson", lessonId));
        boolean wasCompleted = enrollment.getStatus() == EnrollmentStatus.COMPLETED;
        enrollment.completeLesson(lessonId, course.getLessons().size(), clock.instant());
        enrollments.save(enrollment);
        if (!wasCompleted && enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            listeners.forEach(l -> l.courseCompleted(enrollment, course));
        }
        return enrollment;
    }

    public Enrollment undoLesson(long enrollmentId, long lessonId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        enrollment.undoLesson(lessonId);
        return enrollments.save(enrollment);
    }

    public void cancel(long enrollmentId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        enrollment.cancel();
        enrollments.save(enrollment);
    }

    public Progress progress(long enrollmentId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        return enrollment.progress(getCourse(enrollment.getCourseId()).getLessons().size());
    }

    public List<Enrollment> myLearning(long studentId) {
        return enrollments.findByStudent(studentId);
    }

    public Enrollment getEnrollment(long id) {
        return enrollments.findById(id).orElseThrow(() -> new NotFoundException("Enrollment", id));
    }

    private Course getCourse(long courseId) {
        return courses.findById(courseId).orElseThrow(() -> new NotFoundException("Course", courseId));
    }
}
