package com.courseorchard.notification.service;

import com.courseorchard.course.model.Course;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.service.EnrollmentListener;

/** Tells a student when they pass the middle of a course (Observer, like NotificationListener). */
public class MilestoneListener implements EnrollmentListener {

    private final NotificationService notifications;

    public MilestoneListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @Override
    public void lessonCompleted(Enrollment enrollment, Course course) {
        int total = course.getLessons().size();
        int done = enrollment.progress(total).done();
        boolean halfNow = done * 2 >= total;
        boolean halfBefore = (done - 1) * 2 >= total;
        if (halfNow && !halfBefore && done < total) {
            notifications.notify(enrollment.getStudentId(), "You are halfway through " + course.getTitle());
        }
    }
}
