package com.courseorchard.course.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.course.model.Course;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends Repository<Course> {

    Optional<Course> findBySlug(String slug);

    List<Course> findByInstructor(long instructorId);
}
