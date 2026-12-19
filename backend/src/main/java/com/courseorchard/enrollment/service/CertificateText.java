package com.courseorchard.enrollment.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.course.model.Course;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.user.model.User;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Builds the text of a completion certificate. */
public final class CertificateText {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final int WIDTH = 50;

    private CertificateText() {
    }

    public static String of(User student, Course course, Enrollment enrollment, ZoneId zone) {
        if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            throw new BusinessRuleException("a certificate needs a completed course");
        }
        if (!belongsTo(enrollment, student, course)) {
            throw new BusinessRuleException("this enrollment belongs to another student or course");
        }
        String date = DATE.format(enrollment.getCompletedAt().atZone(zone));
        String line = "=".repeat(WIDTH);
        return String.join(System.lineSeparator(),
                line,
                center("CERTIFICATE OF COMPLETION"),
                "",
                center("This certifies that"),
                center(student.getFullName()),
                center("has completed the course"),
                center(course.getTitle()),
                center(course.getLessons().size() + " lessons - " + course.totalMinutes() + " minutes"),
                "",
                center("Completed on " + date),
                line);
    }

    private static boolean belongsTo(Enrollment enrollment, User student, Course course) {
        return student.getId() != null && student.getId() == enrollment.getStudentId()
                && course.getId() != null && course.getId() == enrollment.getCourseId();
    }

    private static String center(String text) {
        int pad = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(pad) + text;
    }
}
