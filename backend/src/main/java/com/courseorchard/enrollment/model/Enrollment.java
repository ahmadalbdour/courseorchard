package com.courseorchard.enrollment.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** A student taking a course, and which lessons they finished. */
public final class Enrollment extends BaseEntity {

    private final long studentId;
    private final long courseId;
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;
    private final Set<Long> completedLessonIds = new LinkedHashSet<>();
    private Instant completedAt;

    public Enrollment(long studentId, long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    /**
     * Marks a lesson as done. When the last lesson is done the enrollment is COMPLETED.
     * Completing the same lesson twice is allowed and changes nothing.
     */
    public void completeLesson(long lessonId, int totalLessons, Instant now) {
        if (status == EnrollmentStatus.CANCELLED) {
            throw new BusinessRuleException("this enrollment was cancelled");
        }
        completedLessonIds.add(lessonId);
        if (status == EnrollmentStatus.ACTIVE && completedLessonIds.size() >= totalLessons) {
            status = EnrollmentStatus.COMPLETED;
            completedAt = now;
        }
    }

    /** Takes back a lesson marked by mistake. A completed course becomes active again. */
    public void undoLesson(long lessonId) {
        if (!completedLessonIds.remove(lessonId)) {
            throw new BusinessRuleException("lesson " + lessonId + " was not marked as finished");
        }
        if (status == EnrollmentStatus.COMPLETED) {
            status = EnrollmentStatus.ACTIVE;
            completedAt = null;
        }
    }

    public void cancel() {
        if (status != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException("only an active enrollment can be cancelled");
        }
        status = EnrollmentStatus.CANCELLED;
    }

    /** A student who cancelled can come back and keep the lessons already done. */
    public void reactivate() {
        if (status != EnrollmentStatus.CANCELLED) {
            throw new BusinessRuleException("already enrolled in this course");
        }
        status = EnrollmentStatus.ACTIVE;
    }

    public Progress progress(int totalLessons) {
        return new Progress(Math.min(completedLessonIds.size(), totalLessons), totalLessons);
    }

    public boolean hasCompleted(long lessonId) {
        return completedLessonIds.contains(lessonId);
    }

    public long getStudentId() {
        return studentId;
    }

    public long getCourseId() {
        return courseId;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public Set<Long> getCompletedLessonIds() {
        return Collections.unmodifiableSet(completedLessonIds);
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
