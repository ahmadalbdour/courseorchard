package com.courseorchard.enrollment.service;

import com.courseorchard.course.model.Course;
import com.courseorchard.enrollment.model.Enrollment;

/** Wants to hear about learning events (Observer). Override only what you need. */
public interface EnrollmentListener {

    default void enrolled(Enrollment enrollment, Course course) {
    }

    default void lessonCompleted(Enrollment enrollment, Course course) {
    }

    default void courseCompleted(Enrollment enrollment, Course course) {
    }
}
