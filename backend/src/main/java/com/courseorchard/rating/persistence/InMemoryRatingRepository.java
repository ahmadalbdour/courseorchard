package com.courseorchard.rating.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.rating.model.CourseRating;
import com.courseorchard.rating.repository.RatingRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryRatingRepository extends InMemoryRepository<CourseRating> implements RatingRepository {

    @Override
    public List<CourseRating> findByCourse(long courseId) {
        return items.values().stream().filter(r -> r.getCourseId() == courseId).toList();
    }

    @Override
    public Optional<CourseRating> findByStudentAndCourse(long studentId, long courseId) {
        return items.values().stream()
                .filter(r -> r.getStudentId() == studentId && r.getCourseId() == courseId)
                .findFirst();
    }
}
