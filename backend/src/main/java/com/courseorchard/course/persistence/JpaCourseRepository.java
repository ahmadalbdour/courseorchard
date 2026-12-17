package com.courseorchard.course.persistence;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.CourseStatus;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.repository.CourseRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

/**
 * CourseRepository over Spring Data JPA. The domain Course stays free of annotations:
 * this adapter copies between Course and CourseEntity, like JdbcCourseRepository copied between Course and rows.
 */
@Transactional
public class JpaCourseRepository implements CourseRepository {

    private final CourseJpaRepository jpa;

    public JpaCourseRepository(CourseJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Course save(Course course) {
        CourseEntity e = course.isNew() ? new CourseEntity() : jpa.findById(course.getId()).orElseThrow();
        e.title = course.getTitle();
        e.slug = course.getSlug();
        e.summary = course.getSummary();
        e.level = course.getLevel().name();
        e.instructorId = course.getInstructorId();
        e.status = course.getStatus().name();
        e.price = course.getPrice();
        e.createdAt = course.getCreatedAt();
        for (Lesson lesson : course.getLessons()) {
            if (lesson.isNew()) {
                e.lessons.add(new LessonEntity(e, lesson.getPosition(), lesson.getTitle(), lesson.getDurationMinutes()));
            } else {
                LessonEntity le = e.lessons.stream().filter(l -> l.id.equals(lesson.getId())).findFirst().orElseThrow();
                le.title = lesson.getTitle();
                le.durationMinutes = lesson.getDurationMinutes();
            }
        }
        e.prerequisiteIds = new HashSet<>(course.getPrerequisiteIds());
        CourseEntity saved = jpa.saveAndFlush(e);              // flush: the database gives the ids now
        if (course.isNew()) {
            course.assignId(saved.id);
        }
        for (Lesson lesson : course.getLessons()) {
            if (lesson.isNew()) {
                saved.lessons.stream().filter(l -> l.position == lesson.getPosition()).findFirst()
                        .ifPresent(l -> lesson.assignId(l.id));
            }
        }
        return course;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Course> findById(long id) {
        return jpa.findById(id).map(JpaCourseRepository::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Course> findBySlug(String slug) {
        return jpa.findBySlug(slug).map(JpaCourseRepository::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> findByInstructor(long instructorId) {
        return jpa.findByInstructorIdOrderById(instructorId).stream().map(JpaCourseRepository::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> findAll() {
        return jpa.findAllByOrderById().stream().map(JpaCourseRepository::toDomain).toList();
    }

    @Override
    public void deleteById(long id) {
        jpa.deleteById(id);
    }

    /** Rebuilds a Course through its own rules (addLesson, publish...), exactly like the JDBC and file adapters. */
    static Course toDomain(CourseEntity e) {
        Course course = new Course(e.title, e.summary, Level.valueOf(e.level), e.instructorId);
        course.assignId(e.id);
        course.changePrice(e.price);
        if (e.createdAt != null) {
            course.markCreated(e.createdAt);
        }
        for (LessonEntity l : e.lessons) {
            course.addLesson(l.title, l.durationMinutes).assignId(l.id);
        }
        e.prerequisiteIds.forEach(course::addPrerequisite);
        CourseStatus status = CourseStatus.valueOf(e.status);
        if (status == CourseStatus.PUBLISHED) {
            course.publish();
        } else if (status == CourseStatus.ARCHIVED) {
            course.archive();
        }
        return course;
    }
}
