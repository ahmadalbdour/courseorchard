package com.courseorchard.course.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;

/** One lesson inside a course. Lessons are created by Course.addLesson(...). */
public final class Lesson extends BaseEntity {

    private final int position;
    private String title;
    private int durationMinutes;

    Lesson(int position, String title, int durationMinutes) {
        this.position = position;
        this.title = checkTitle(title);
        this.durationMinutes = checkMinutes(durationMinutes);
    }

    public void rename(String newTitle) {
        this.title = checkTitle(newTitle);
    }

    public void changeDuration(int minutes) {
        this.durationMinutes = checkMinutes(minutes);
    }

    private static String checkTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("lesson title is required");
        }
        return title.strip();
    }

    private static int checkMinutes(int minutes) {
        if (minutes < 1 || minutes > 600) {
            throw new BusinessRuleException("lesson duration must be 1 to 600 minutes");
        }
        return minutes;
    }

    public int getPosition() {
        return position;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public String toString() {
        return position + ". " + title + " (" + durationMinutes + " min)";
    }
}
