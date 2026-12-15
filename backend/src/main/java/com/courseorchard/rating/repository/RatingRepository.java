package com.courseorchard.rating.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.rating.model.CourseRating;
import java.util.List;
import java.util.Optional;

public interface RatingRepository extends Repository<CourseRating> {

    List<CourseRating> findByCourse(long courseId);

    Optional<CourseRating> findByStudentAndCourse(long studentId, long courseId);
}
