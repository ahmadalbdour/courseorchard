package com.courseorchard.course.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.Slugs;

/** A course an instructor teaches on CourseOrchard. */
public final class Course extends BaseEntity {

    private String title;
    private String slug;
    private String summary;
    private Level level;
    private final long instructorId;
    private CourseStatus status = CourseStatus.DRAFT;   // every course starts as a draft

    public Course(String title, String summary, Level level, long instructorId) {
        rename(title);
        changeSummary(summary);
        changeLevel(level);
        this.instructorId = instructorId;
    }

    /** A new title also gives the course a new address (slug). */
    public void rename(String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new BusinessRuleException("course title is required");
        }
        String clean = newTitle.strip();
        if (clean.length() < 3 || clean.length() > 120) {
            throw new BusinessRuleException("course title must have 3 to 120 characters");
        }
        this.title = clean;
        this.slug = Slugs.slugify(clean);
    }

    public void changeSummary(String newSummary) {
        this.summary = newSummary == null ? "" : newSummary.strip();
    }

    public void changeLevel(Level newLevel) {
        if (newLevel == null) {
            throw new BusinessRuleException("course level is required");
        }
        this.level = newLevel;
    }

    public boolean isPublished() {
        return status == CourseStatus.PUBLISHED;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getSummary() {
        return summary;
    }

    public Level getLevel() {
        return level;
    }

    public long getInstructorId() {
        return instructorId;
    }

    public CourseStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return title + " [" + level.label() + ", " + status + "]";
    }
}
