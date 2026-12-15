package com.courseorchard.course.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.model.PrerequisiteGraph;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;

/** Use cases about courses: create, add lessons, publish, browse, search. */
public class CourseService {

    private final CourseRepository courses;
    private final UserRepository users;
    private final Clock clock;
    private final CourseSearchIndex searchIndex = new CourseSearchIndex();

    public CourseService(CourseRepository courses, UserRepository users, Clock clock) {
        this.courses = courses;
        this.users = users;
        this.clock = clock;
        for (Course c : catalog()) {                    // index the courses that already exist
            searchIndex.add(c.getId(), c.getTitle());
        }
    }

    public Course createCourse(long instructorId, String title, String summary, Level level, BigDecimal price) {
        User instructor = users.findById(instructorId)
                .orElseThrow(() -> new NotFoundException("User", instructorId));
        if (!instructor.getRole().canTeach()) {
            throw new BusinessRuleException(instructor.getFullName() + " is not an instructor");
        }
        Course course = new Course(title, summary, level, instructorId);
        course.changePrice(price);
        if (courses.findBySlug(course.getSlug()).isPresent()) {
            throw new BusinessRuleException("a course with the address '" + course.getSlug() + "' already exists");
        }
        course.markCreated(clock.instant());
        return courses.save(course);
    }

    public Lesson addLesson(long actorId, long courseId, String title, int durationMinutes) {
        Course course = getEditableCourse(actorId, courseId);
        Lesson lesson = course.addLesson(title, durationMinutes);
        courses.save(course);
        return lesson;
    }

    public void addPrerequisite(long actorId, long courseId, long requiredCourseId) {
        Course course = getEditableCourse(actorId, courseId);
        getCourse(requiredCourseId);                    // must exist
        if (PrerequisiteGraph.of(courses.findAll()).reaches(requiredCourseId, courseId)) {
            throw new BusinessRuleException("that prerequisite would create a cycle");
        }
        course.addPrerequisite(requiredCourseId);
        courses.save(course);
    }

    public Course publish(long actorId, long courseId) {
        Course course = getEditableCourse(actorId, courseId);
        course.publish();
        searchIndex.add(course.getId(), course.getTitle());
        return courses.save(course);
    }

    public Course archive(long actorId, long courseId) {
        Course course = getEditableCourse(actorId, courseId);
        course.archive();
        searchIndex.remove(course.getId(), course.getTitle());
        return courses.save(course);
    }

    /** Only the course's own instructor, or an admin, may change a course. */
    private Course getEditableCourse(long actorId, long courseId) {
        Course course = getCourse(courseId);
        User actor = users.findById(actorId).orElseThrow(() -> new NotFoundException("User", actorId));
        if (course.getInstructorId() != actorId && actor.getRole() != Role.ADMIN) {
            throw new BusinessRuleException("only the instructor of '" + course.getTitle() + "' can change it");
        }
        return course;
    }

    public Course getCourse(long id) {
        return courses.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    public Course getBySlug(String slug) {
        return courses.findBySlug(slug).orElseThrow(() -> new NotFoundException("Course", slug));
    }

    /** The catalog: published courses, sorted by title. */
    public List<Course> catalog() {
        return courses.findAll().stream()
                .filter(Course::isPublished)
                .sorted(Comparator.comparing(Course::getTitle))
                .toList();
    }

    /** Published courses whose title or summary contains the text (any letter case). */
    public List<Course> search(String text) {
        String wanted = text.strip().toLowerCase();
        return catalog().stream()
                .filter(c -> c.getTitle().toLowerCase().contains(wanted)
                          || c.getSummary().toLowerCase().contains(wanted))
                .toList();
    }

    /** Search as you type: published courses with a title word starting with the prefix (a trie). */
    public List<Course> suggest(String prefix, int limit) {
        return searchIndex.suggest(prefix, limit).stream().map(this::getCourse).toList();
    }

    public List<Course> coursesOf(long instructorId) {
        return courses.findByInstructor(instructorId);
    }
}
