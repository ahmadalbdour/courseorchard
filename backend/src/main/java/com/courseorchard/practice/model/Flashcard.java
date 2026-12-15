package com.courseorchard.practice.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;

/** A revision card written by the instructor: a question on the front, the answer on the back. */
public final class Flashcard extends BaseEntity {

    private final long courseId;
    private final String front;
    private final String back;

    public Flashcard(long courseId, String front, String back) {
        if (front == null || front.isBlank() || back == null || back.isBlank()) {
            throw new BusinessRuleException("a flashcard needs a front and a back");
        }
        this.courseId = courseId;
        this.front = front.strip();
        this.back = back.strip();
    }

    public long getCourseId() {
        return courseId;
    }

    public String getFront() {
        return front;
    }

    public String getBack() {
        return back;
    }
}
