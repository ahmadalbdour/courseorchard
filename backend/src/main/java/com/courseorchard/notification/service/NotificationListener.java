package com.courseorchard.notification.service;

import com.courseorchard.course.model.Course;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.service.EnrollmentListener;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.service.QuizListener;
import com.courseorchard.user.repository.UserRepository;

/** Turns learning events into notifications. The services do not know it exists (Observer). */
public class NotificationListener implements EnrollmentListener, QuizListener {

    private final NotificationService notifications;
    private final UserRepository users;

    public NotificationListener(NotificationService notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    @Override
    public void enrolled(Enrollment enrollment, Course course) {
        notifications.notify(enrollment.getStudentId(), "You enrolled in " + course.getTitle());
        String student = users.findById(enrollment.getStudentId()).map(u -> u.getFullName()).orElse("A student");
        notifications.notify(course.getInstructorId(), student + " joined " + course.getTitle());
    }

    @Override
    public void courseCompleted(Enrollment enrollment, Course course) {
        notifications.notify(enrollment.getStudentId(), "Congratulations, you finished " + course.getTitle());
    }

    @Override
    public void quizSubmitted(QuizAttempt attempt, Quiz quiz) {
        if (attempt.getResult().passed()) {
            notifications.notify(attempt.getStudentId(), "You passed " + quiz.getTitle());
        }
    }
}
