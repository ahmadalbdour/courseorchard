package com.courseorchard.course.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.Slugs;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** A course an instructor teaches on CourseOrchard. */
public final class Course extends BaseEntity {

    private String title;
    private String slug;
    private String summary;
    private Level level;
    private final long instructorId;
    private CourseStatus status = CourseStatus.DRAFT;   // every course starts as a draft
    private BigDecimal price = BigDecimal.ZERO;          // 0 means free
    private final List<Lesson> lessons = new ArrayList<>();
    private final Set<Long> prerequisiteIds = new LinkedHashSet<>();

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

    /** Price in US dollars with 2 decimals. Zero means the course is free. */
    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.signum() < 0) {
            throw new BusinessRuleException("price must be zero or more");
        }
        this.price = newPrice.setScale(2, RoundingMode.HALF_UP);
    }

    public Lesson addLesson(String lessonTitle, int durationMinutes) {
        if (status == CourseStatus.ARCHIVED) {
            throw new BusinessRuleException("cannot add lessons to an archived course");
        }
        Lesson lesson = new Lesson(lessons.size() + 1, lessonTitle, durationMinutes);
        lessons.add(lesson);
        return lesson;
    }

    /** "Take course X first". A course cannot require itself. */
    public void addPrerequisite(long courseId) {
        if (getId() != null && getId() == courseId) {
            throw new BusinessRuleException("a course cannot require itself");
        }
        prerequisiteIds.add(courseId);
    }

    public void removePrerequisite(long courseId) {
        prerequisiteIds.remove(courseId);
    }

    /** A draft becomes visible to students. It needs at least one lesson. */
    public void publish() {
        if (status != CourseStatus.DRAFT) {
            throw new BusinessRuleException("only a draft can be published (status is " + status + ")");
        }
        if (lessons.isEmpty()) {
            throw new BusinessRuleException("add at least one lesson before publishing");
        }
        status = CourseStatus.PUBLISHED;
    }

    /** Hidden from the catalog; students who enrolled keep their progress. */
    public void archive() {
        if (status == CourseStatus.ARCHIVED) {
            throw new BusinessRuleException("course is already archived");
        }
        status = CourseStatus.ARCHIVED;
    }

    public Optional<Lesson> findLesson(long lessonId) {
        return lessons.stream()
                .filter(lesson -> lesson.getId() != null && lesson.getId() == lessonId)
                .findFirst();
    }

    public int totalMinutes() {
        return lessons.stream().mapToInt(Lesson::getDurationMinutes).sum();
    }

    public boolean isFree() {
        return price.signum() == 0;
    }

    /** Only the course's own instructor, or an admin, may change a course and its content. */
    public void requireEditableBy(User actor) {
        if (actor.getId() == null || (actor.getId() != instructorId && actor.getRole() != Role.ADMIN)) {
            throw new BusinessRuleException("only the instructor of '" + title + "' can change it");
        }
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

    public BigDecimal getPrice() {
        return price;
    }

    public List<Lesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }

    public Set<Long> getPrerequisiteIds() {
        return Collections.unmodifiableSet(prerequisiteIds);
    }

    @Override
    public String toString() {
        return title + " [" + level.label() + ", " + status + "]";
    }
}
