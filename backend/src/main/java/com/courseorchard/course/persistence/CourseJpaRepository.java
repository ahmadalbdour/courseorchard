package com.courseorchard.course.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Derived queries: Spring Data reads the method name and writes the SQL. */
public interface CourseJpaRepository extends JpaRepository<CourseEntity, Long> {

    Optional<CourseEntity> findBySlug(String slug);

    List<CourseEntity> findByInstructorIdOrderById(long instructorId);

    List<CourseEntity> findAllByOrderById();
}
