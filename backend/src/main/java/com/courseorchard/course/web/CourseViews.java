package com.courseorchard.course.web;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.learningpath.model.LearningPath;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Turns domain objects into the JSON records of the API contract (plan, section 6).
 * The domain never knows about JSON; the JSON never shows a field we did not choose.
 */
@Component
public class CourseViews {

    // ---- the response records: their fields ARE the JSON --------------------------------
    public record RatingView(Double average, int count) { }

    public record CourseSummary(long id, String slug, String title, String summary, String level, String price,
                                String instructorName, int lessonCount, int totalMinutes, RatingView rating) { }

    public record InstructorView(long id, String fullName) { }

    public record LessonView(long id, int position, String title, int durationMinutes) { }

    public record CourseLink(String slug, String title) { }

    public record CourseDetails(long id, String slug, String title, String summary, String level, String price,
                                String status, InstructorView instructor, List<LessonView> lessons,
                                int totalMinutes, List<CourseLink> prerequisites, RatingView rating) { }

    public record PathStep(String slug, String title, int totalMinutes) { }

    public record LearningPathView(long courseId, List<PathStep> steps, int totalMinutes) { }

    // ---- mapping ------------------------------------------------------------------------
    private final UserService users;
    private final CourseService courses;
    private final RatingService ratings;

    public CourseViews(UserService users, CourseService courses, RatingService ratings) {
        this.users = users;
        this.courses = courses;
        this.ratings = ratings;
    }

    public CourseSummary summary(Course c) {
        return new CourseSummary(c.getId(), c.getSlug(), c.getTitle(), c.getSummary(), c.getLevel().name(),
                price(c.getPrice()), users.getUser(c.getInstructorId()).getFullName(), c.getLessons().size(),
                c.totalMinutes(), rating(c.getId()));
    }

    public CourseDetails details(Course c) {
        User instructor = users.getUser(c.getInstructorId());
        List<LessonView> lessons = c.getLessons().stream()
                .map(l -> new LessonView(l.getId(), l.getPosition(), l.getTitle(), l.getDurationMinutes()))
                .toList();
        List<CourseLink> prerequisites = c.getPrerequisiteIds().stream().sorted()
                .map(courses::getCourse)
                .map(p -> new CourseLink(p.getSlug(), p.getTitle()))
                .toList();
        return new CourseDetails(c.getId(), c.getSlug(), c.getTitle(), c.getSummary(), c.getLevel().name(),
                price(c.getPrice()), c.getStatus().name(), new InstructorView(instructor.getId(),
                instructor.getFullName()), lessons, c.totalMinutes(), prerequisites, rating(c.getId()));
    }

    public LearningPathView learningPath(long courseId, LearningPath path) {
        List<PathStep> steps = path.courses().stream()
                .map(c -> new PathStep(c.getSlug(), c.getTitle(), c.totalMinutes()))
                .toList();
        return new LearningPathView(courseId, steps, path.totalMinutes());
    }

    public RatingView rating(long courseId) {
        int count = ratings.count(courseId);
        Double average = count == 0 ? null
                : Math.round(ratings.averageStars(courseId).orElseThrow() * 10) / 10.0;   // 4.5, not 4.4999
        return new RatingView(average, count);
    }

    /** "29.99" as a string: JSON numbers are doubles in JavaScript, money must not lose cents. */
    static String price(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

}
