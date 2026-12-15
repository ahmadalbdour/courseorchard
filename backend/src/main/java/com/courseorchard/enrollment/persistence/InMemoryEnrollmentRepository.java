package com.courseorchard.enrollment.persistence;

import com.courseorchard.common.InMemoryRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryEnrollmentRepository extends InMemoryRepository<Enrollment>
        implements EnrollmentRepository {

    @Override
    public Optional<Enrollment> findByStudentAndCourse(long studentId, long courseId) {
        return items.values().stream()
                .filter(e -> e.getStudentId() == studentId && e.getCourseId() == courseId)
                .findFirst();
    }

    @Override
    public List<Enrollment> findByStudent(long studentId) {
        return items.values().stream().filter(e -> e.getStudentId() == studentId).toList();
    }

    @Override
    public List<Enrollment> findByCourse(long courseId) {
        return items.values().stream().filter(e -> e.getCourseId() == courseId).toList();
    }
}
