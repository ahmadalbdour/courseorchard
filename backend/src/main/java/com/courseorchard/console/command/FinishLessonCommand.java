package com.courseorchard.console.command;

import com.courseorchard.enrollment.service.EnrollmentService;

/** "Mark lesson X of enrollment Y as finished", with its undo. */
public class FinishLessonCommand implements Command {

    private final EnrollmentService enrollments;
    private final long enrollmentId;
    private final long lessonId;

    public FinishLessonCommand(EnrollmentService enrollments, long enrollmentId, long lessonId) {
        this.enrollments = enrollments;
        this.enrollmentId = enrollmentId;
        this.lessonId = lessonId;
    }

    @Override
    public String description() {
        return "finish lesson #" + lessonId;
    }

    @Override
    public void execute() {
        enrollments.completeLesson(enrollmentId, lessonId);
    }

    @Override
    public void undo() {
        enrollments.undoLesson(enrollmentId, lessonId);
    }
}
