package com.courseorchard.rating.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;

/** A student's opinion of a course: 1 to 5 stars and an optional comment. */
public final class CourseRating extends BaseEntity {

    private final long courseId;
    private final long studentId;
    private int stars;
    private String comment;

    public CourseRating(long courseId, long studentId, int stars, String comment) {
        this.courseId = courseId;
        this.studentId = studentId;
        change(stars, comment);
    }

    public void change(int newStars, String newComment) {
        if (newStars < 1 || newStars > 5) {
            throw new BusinessRuleException("stars must be 1 to 5");
        }
        this.stars = newStars;
        this.comment = newComment == null ? "" : newComment.strip();
    }

    public long getCourseId() {
        return courseId;
    }

    public long getStudentId() {
        return studentId;
    }

    public int getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }
}
