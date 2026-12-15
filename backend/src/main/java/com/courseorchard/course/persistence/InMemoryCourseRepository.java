package com.courseorchard.course.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.repository.CourseRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryCourseRepository extends InMemoryRepository<Course> implements CourseRepository {

    private long nextLessonId = 1;

    /** Saving a course also gives ids to its new lessons. */
    @Override
    public Course save(Course course) {
        for (Lesson lesson : course.getLessons()) {
            if (lesson.isNew()) {
                lesson.assignId(nextLessonId++);
            } else {
                nextLessonId = Math.max(nextLessonId, lesson.getId() + 1);
            }
        }
        return super.save(course);
    }

    @Override
    public Optional<Course> findBySlug(String slug) {
        return items.values().stream()
                .filter(course -> course.getSlug().equals(slug))
                .findFirst();
    }

    @Override
    public List<Course> findByInstructor(long instructorId) {
        return items.values().stream()
                .filter(course -> course.getInstructorId() == instructorId)
                .toList();
    }
}
